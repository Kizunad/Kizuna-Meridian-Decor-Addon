package dev.kizuna.meridian.decor;

import dev.kizuna.meridian.decor.prop.PropBlock;
import dev.kizuna.meridian.decor.prop.Props;
import java.util.HashSet;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.dialog.DialogListDialog;
import net.minecraft.server.dialog.body.ItemBody;
import net.minecraft.tags.DialogTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** 多格摆件：放下铺满、拆任一格全拆且只掉一份、四个朝向、挡住就放不下、模板逐格写不碎。 */
public final class PropGameTest {
    private static final String TALL = "turtle_stele";
    private static final BlockPos AT = new BlockPos(3, 1, 3);

    @GameTest
    public void everyPropDropsItselfAndItsSoundExists(GameTestHelper test) {
        test.assertTrue(!Props.all().isEmpty(), "一件摆件都没登记");
        for (PropBlock block : Props.all()) {
            var spec = block.spec();
            var drops = Block.getDrops(block.defaultBlockState(), test.getLevel(), test.absolutePos(AT), null);
            test.assertTrue(drops.size() == 1 && drops.getFirst().is(block.asItem()), spec.id() + " 掉的不是自己：" + drops);
            test.assertTrue(spec.sound().isEmpty()
                    || BuiltInRegistries.SOUND_EVENT.containsKey(Identifier.parse(spec.sound())), spec.id() + " 没有这个声音");
        }
        test.succeed();
    }

    /** 创造页有的图鉴里都有、一件不多，图鉴挂在暂停菜单上；车船器械的摆设版排在最后。 */
    @GameTest
    public void guideListsEverythingOnTheCreativePage(GameTestHelper test) {
        var expected = new HashSet<Item>();
        for (var kind : DecorKind.values()) {
            expected.add(DecorMod.block(kind).asItem());
        }
        boolean replicas = false;
        for (var block : Props.shown()) {
            expected.add(block.asItem());
            test.assertTrue(block.spec().replica() || !replicas, block.spec().id() + " 排在摆设版后面了");
            replicas |= block.spec().replica();
        }
        test.assertTrue(replicas, "创造页里没有车船器械的摆设版");
        var dialogs = test.getLevel().registryAccess().lookupOrThrow(Registries.DIALOG);
        var guide = dialogs.getOrThrow(ResourceKey.create(Registries.DIALOG,
                Identifier.fromNamespaceAndPath(DecorMod.MOD_ID, "guide")));
        test.assertTrue(guide.is(DialogTags.PAUSE_SCREEN_ADDITIONS), "图鉴没挂上暂停菜单");
        var listed = new HashSet<Item>();
        for (var page : ((DialogListDialog) guide.value()).dialogs()) {
            for (var body : page.value().common().body()) {
                var item = ((ItemBody) body).item().create().getItem();
                test.assertTrue(listed.add(item), "图鉴里重了 " + item);
            }
        }
        for (var item : expected) {
            test.assertTrue(listed.contains(item), "图鉴里没有 " + item);
        }
        test.assertTrue(listed.size() == expected.size(), "图鉴里多了 " + (listed.size() - expected.size()) + " 件");
        test.succeed();
    }

    @GameTest
    public void placingFillsEveryCellAndBreakingAnyClearsAll(GameTestHelper test) {
        var block = Props.block(TALL);
        int parts = block.spec().parts().size();
        test.assertTrue(parts > 1, TALL + " 应该是多格的");
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            for (int broken = 0; broken < parts; broken++) {
                var player = test.makeMockPlayer(GameType.SURVIVAL);
                test.assertTrue(place(test, player, block, facing), facing + " 没放下");
                var pos = test.absolutePos(AT);
                var state = test.getLevel().getBlockState(pos);
                test.assertTrue(state.is(block) && state.getValue(PropBlock.FACING) == facing, "朝向不对：" + state);
                var cells = block.cells(pos, state);
                for (int i = 0; i < parts; i++) {
                    var there = test.getLevel().getBlockState(cells.get(i));
                    test.assertTrue(there.is(block) && block.part(there) == i, facing + " 第 " + i + " 格是 " + there);
                }
                test.getLevel().destroyBlock(cells.get(broken), true);
                for (var cell : cells) {
                    test.assertTrue(test.getLevel().getBlockState(cell).isAir(), "拆了第 " + broken + " 格还剩 " + cell);
                }
                var items = test.getEntities(EntityTypes.ITEM);
                int count = items.stream().filter(item -> item.getItem().is(block.asItem()))
                        .mapToInt(item -> item.getItem().getCount()).sum();
                test.assertTrue(count == 1, "拆第 " + broken + " 格掉了 " + count + " 份");
                items.forEach(item -> item.discard());
            }
        }
        test.succeed();
    }

    @GameTest
    public void aBlockedCellStopsPlacement(GameTestHelper test) {
        var block = Props.block(TALL);
        test.setBlock(AT.above(), Blocks.STONE);
        test.assertTrue(!place(test, test.makeMockPlayer(GameType.SURVIVAL), block, Direction.NORTH), "上面挡着还放得下");
        test.assertBlockPresent(Blocks.AIR, AT);
        test.succeed();
    }

    /** 模板是从低到高一格格写的：先写一格，过几刻不能自己没了。 */
    @GameTest
    public void aLonePartStays(GameTestHelper test) {
        test.setBlock(AT, Props.block(TALL).defaultBlockState());
        test.runAfterDelay(5, () -> {
            test.assertBlockPresent(Props.block(TALL), AT);
            test.succeed();
        });
    }

    private static boolean place(GameTestHelper test, Player player, PropBlock block, Direction facing) {
        var pos = test.absolutePos(AT);
        player.setYRot(facing.getOpposite().toYRot());
        var stack = new ItemStack(block);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        var hit = new BlockHitResult(Vec3.atBottomCenterOf(pos), Direction.UP, pos, false);
        return ((BlockItem) stack.getItem()).place(new BlockPlaceContext(player, InteractionHand.MAIN_HAND, stack, hit))
                .consumesAction();
    }
}
