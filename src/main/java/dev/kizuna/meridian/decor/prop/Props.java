package dev.kizuna.meridian.decor.prop;

import dev.kizuna.meridian.decor.DecorMod;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.PlaceOnWaterBlockItem;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

/** 照表登记的摆件：读 data/meridian_decor/prop/ 下的表，一条一个方块加一个物品。 */
public final class Props {
    private static final Map<String, PropBlock> BLOCKS = new LinkedHashMap<>();

    private Props() { }

    public static void register() {
        for (var spec : PropSpec.load()) {
            var id = Identifier.fromNamespaceAndPath(DecorMod.MOD_ID, spec.id());
            var block = Registry.register(BuiltInRegistries.BLOCK, id,
                    create(spec, properties(spec).setId(ResourceKey.create(Registries.BLOCK, id))));
            BLOCKS.put(spec.id(), block);
            Registry.register(BuiltInRegistries.ITEM, id, item(block, new Item.Properties()
                    .useBlockDescriptionPrefix().setId(ResourceKey.create(Registries.ITEM, id))
                    .component(DataComponents.LORE, new ItemLore(List.of(
                            Component.translatable(block.getDescriptionId() + ".description")
                                    .withStyle(style -> style.withColor(ChatFormatting.GRAY).withItalic(false)))))));
        }
    }

    private static PropBlock create(PropSpec spec, BlockBehaviour.Properties properties) {
        return spec.trap() ? new BeastTrapBlock(spec, properties) : new PropBlock(spec, properties);
    }

    private static BlockItem item(PropBlock block, Item.Properties properties) {
        return block.spec().water() ? new PlaceOnWaterBlockItem(block, properties) : new BlockItem(block, properties);
    }

    public static Collection<PropBlock> all() {
        return Collections.unmodifiableCollection(BLOCKS.values());
    }

    public static PropBlock block(String id) {
        var block = BLOCKS.get(id);
        if (block == null) {
            throw new IllegalArgumentException("没有这件摆件：" + id);
        }
        return block;
    }

    /** 物品图标成样的都进创造页，其余只能用指令拿；车船器械的摆设版排在最后。 */
    public static List<PropBlock> shown() {
        return BLOCKS.values().stream().filter(block -> block.spec().icon())
                .sorted(Comparator.comparing(block -> block.spec().replica())).toList();
    }

    /** 单放一件，和玩家手放一样挑剔：有一格写不了、被占着或没有依托，就整件不放，返回 false。 */
    public static boolean place(ServerLevelAccessor level, BlockPos head, Identifier id, Direction facing) {
        return PropPlacer.place(level, head, id, facing);
    }

    /**
     * 把一座建筑的摆件写进 chunk 这个范围，生成到哪个区块就调一次，random 每次都要从同一个种子起。
     * 落在范围外的格留给那个区块自己那一趟；不查有没有被占，模板里要留好空。
     */
    public static void placeAll(ServerLevelAccessor level, BoundingBox chunk, BlockPos origin, Rotation rotation,
            Mirror mirror, List<PropPlacement> props, RandomSource random) {
        PropPlacer.placeAll(level, chunk, origin, rotation, mirror, props, random);
    }

    private static BlockBehaviour.Properties properties(PropSpec spec) {
        var properties = BlockBehaviour.Properties.of().lightLevel(state -> spec.light());
        properties = (switch (spec.material()) {
            case STONE -> properties.mapColor(MapColor.STONE).strength(2, 6).sound(SoundType.STONE);
            case METAL -> properties.mapColor(MapColor.WARPED_NYLIUM).strength(3, 6).sound(SoundType.COPPER);
            case WOOD -> properties.mapColor(MapColor.COLOR_BROWN).strength(1.5F, 3).sound(SoundType.WOOD)
                    .ignitedByLava();
            case CERAMIC -> properties.mapColor(MapColor.TERRACOTTA_BROWN).strength(1.2F).sound(SoundType.DECORATED_POT);
            case CLOTH -> properties.mapColor(MapColor.WOOL).strength(0.5F).sound(SoundType.WOOL).ignitedByLava();
        }).noOcclusion().pushReaction(PushReaction.BLOCK);
        return spec.handheld() ? properties.instabreak().pushReaction(PushReaction.DESTROY) : properties;
    }
}
