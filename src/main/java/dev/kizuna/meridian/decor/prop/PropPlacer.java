package dev.kizuna.meridian.decor.prop;

import dev.kizuna.meridian.decor.DecorKind;
import dev.kizuna.meridian.decor.HangingBlock;
import dev.kizuna.meridian.decor.LampBlock;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.material.Fluids;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** 不经玩家的手摆东西：世界生成和指令式的摆放都走这里。 */
final class PropPlacer {
    private static final Logger LOGGER = LoggerFactory.getLogger("meridian_decor");
    /** 不通知邻格：生成时邻区块可能还没好，贴墙的、挂着的一更新就掉了。 */
    private static final int FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
    /** 报过的错不再报，一座城里同一件要写上百遍。 */
    private static final Set<String> REPORTED = ConcurrentHashMap.newKeySet();

    private PropPlacer() { }

    static boolean place(ServerLevelAccessor level, BlockPos head, Identifier id, Direction facing) {
        var state = state(id, facing, Map.of());
        if (state == null) {
            return false;
        }
        var cells = cells(head, state, Map.of());
        for (var cell : cells.entrySet()) {
            var pos = cell.getKey();
            if (level.isOutsideBuildHeight(pos) || level instanceof WorldGenLevel region && !region.ensureCanWrite(pos)
                    || !level.getBlockState(pos).canBeReplaced() || !cell.getValue().canSurvive(level, pos)) {
                return false;
            }
        }
        cells.forEach((pos, cell) -> level.setBlock(pos, wet(level, pos, cell), FLAGS));
        cells.keySet().forEach(pos -> join(level, pos));
        return true;
    }

    static void placeAll(ServerLevelAccessor level, BoundingBox chunk, BlockPos origin, Rotation rotation,
            Mirror mirror, List<PropPlacement> props, RandomSource random) {
        var written = new ArrayList<BlockPos>();
        for (var prop : draw(props, random)) {
            var state = state(prop.id(), prop.facing(), prop.state());
            if (state == null) {
                continue;
            }
            var head = StructureTemplate.transform(prop.pos(), mirror, rotation, BlockPos.ZERO).offset(origin);
            cells(head, state.mirror(mirror).rotate(rotation), prop.state()).forEach((pos, cell) -> {
                if (chunk.isInside(pos) && !level.isOutsideBuildHeight(pos)) {
                    level.setBlock(pos, wet(level, pos, cell), FLAGS);
                    written.add(pos);
                }
            });
        }
        written.forEach(pos -> join(level, pos));
    }

    /** 抽哪几件放。用掉几个随机数只看表，和落在哪个区块无关，各区块抽到的才一样。 */
    private static List<PropPlacement> draw(List<PropPlacement> props, RandomSource random) {
        var groups = new LinkedHashMap<String, List<Integer>>();
        for (int i = 0; i < props.size(); i++) {
            int index = i;
            props.get(i).group().ifPresent(group -> groups.computeIfAbsent(group, name -> new ArrayList<>()).add(index));
        }
        var left = new HashSet<Integer>();
        for (var members : groups.values()) {
            int pick = Math.min(props.get(members.getFirst()).pick(), members.size());
            Util.shuffle(members, random);
            left.addAll(members.subList(pick, members.size()));
        }
        var drawn = new ArrayList<PropPlacement>();
        for (int i = 0; i < props.size(); i++) {
            boolean hit = random.nextFloat() < props.get(i).chance();
            if (hit && !left.contains(i)) {
                drawn.add(props.get(i));
            }
        }
        return drawn;
    }

    /** 没有这个方块、属性写错都只记一条日志：抛出去会毁掉整个区块。 */
    private static BlockState state(Identifier id, Direction facing, Map<String, String> changes) {
        var found = BuiltInRegistries.BLOCK.getOptional(id);
        if (found.isEmpty()) {
            report("没有这件摆件：" + id);
            return null;
        }
        var block = found.get();
        var state = block.defaultBlockState();
        if (state.hasProperty(HorizontalDirectionalBlock.FACING)) {
            state = state.setValue(HorizontalDirectionalBlock.FACING, facing);
        }
        // 灯烛放下就是亮的，糊纸的窗先暗着，和手放一样。
        if (block instanceof LampBlock lamp && lamp.kind() != DecorKind.PAPER_WINDOW) {
            state = state.setValue(LampBlock.LIT, true);
        }
        for (var change : changes.entrySet()) {
            var property = block.getStateDefinition().getProperty(change.getKey());
            var changed = property == null ? null : with(state, property, change.getValue());
            if (changed == null) {
                report(id + " 没有这个样子：" + change);
            } else {
                state = changed;
            }
        }
        return state;
    }

    private static <T extends Comparable<T>> BlockState with(BlockState state, Property<T> property, String value) {
        return property.getValue(value).map(parsed -> state.setValue(property, parsed)).orElse(null);
    }

    private static Map<BlockPos, BlockState> cells(BlockPos head, BlockState state, Map<String, String> changes) {
        if (state.getBlock() instanceof PropBlock prop) {
            boolean anyHead = prop.spec().heads() && !changes.containsKey(PropBlock.HEAD.getName());
            return prop.spread(head, anyHead ? state.setValue(PropBlock.HEAD, PropBlock.headAt(head)) : state);
        }
        var cells = new LinkedHashMap<BlockPos, BlockState>();
        cells.put(head, state);
        if (state.getBlock() instanceof BedBlock) {
            cells.put(head.relative(state.getValue(BedBlock.FACING)), state.setValue(BedBlock.PART, BedPart.HEAD));
        }
        return cells;
    }

    private static BlockState wet(ServerLevelAccessor level, BlockPos pos, BlockState state) {
        return state.hasProperty(BlockStateProperties.WATERLOGGED)
                ? state.setValue(BlockStateProperties.WATERLOGGED, level.getFluidState(pos).is(Fluids.WATER)) : state;
    }

    /** 垂绳、梅花桩一段接一段，写的时候没通知邻格，梢头这里补：挂着的往下看，立着的往上看。 */
    private static void join(ServerLevelAccessor level, BlockPos pos) {
        var state = level.getBlockState(pos);
        if (state.hasProperty(HangingBlock.END)) {
            var next = level.getBlockState(state.getBlock() instanceof HangingBlock ? pos.below() : pos.above());
            level.setBlock(pos, state.setValue(HangingBlock.END, !next.is(state.getBlock())), FLAGS);
        }
    }

    private static void report(String message) {
        if (REPORTED.add(message)) {
            LOGGER.error(message);
        }
    }
}
