package dev.kizuna.meridian.decor;

import dev.kizuna.meridian.decor.prop.BeastTrapBlock;
import dev.kizuna.meridian.decor.prop.PropBlock;
import dev.kizuna.meridian.decor.prop.PropSpec;
import dev.kizuna.meridian.decor.prop.Props;
import java.util.HashSet;
import java.util.List;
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
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** 多格摆件：放下铺满、拆任一格全拆且只掉一份、来路和掉落对得上、四个朝向、挡住就放不下、模板逐格写不碎。 */
public final class PropGameTest {
    private static final String TALL = "turtle_stele";
    private static final BlockPos AT = new BlockPos(3, 1, 3);
    /** 扛不走的场景，敲掉只剩碎料。 */
    private static final TagKey<Block> LEAVES_DEBRIS = TagKey.create(Registries.BLOCK,
            Identifier.fromNamespaceAndPath(DecorMod.MOD_ID, "leaves_debris"));
    /** 古物：没有配方，只在野外捡得到。 */
    private static final TagKey<Block> RELICS = TagKey.create(Registries.BLOCK,
            Identifier.fromNamespaceAndPath(DecorMod.MOD_ID, "relics"));

    /** 没有配方、也不算古物，只在场景里捡得到。 */
    private static final TagKey<Block> FOUND = TagKey.create(Registries.BLOCK,
            Identifier.fromNamespaceAndPath(DecorMod.MOD_ID, "found"));

    /** 扛得走的掉自己；扛不走的只掉碎料，带精准采集敲才掉它自己；响得了的都有声音。 */
    @GameTest
    public void dropsMatchWhetherItCanBeCarried(GameTestHelper test) {
        test.assertTrue(!Props.all().isEmpty(), "一件摆件都没登记");
        var silk = new ItemStack(Items.IRON_PICKAXE);
        silk.enchant(test.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(Enchantments.SILK_TOUCH), 1);
        for (PropBlock block : Props.all()) {
            var spec = block.spec();
            var state = block.defaultBlockState();
            var whole = Block.getDrops(state, test.getLevel(), test.absolutePos(AT), null, null, silk);
            test.assertTrue(whole.size() == 1 && whole.getFirst().is(block.asItem()),
                    spec.id() + " 带精准采集敲掉的不是自己：" + whole);
            var drops = Block.getDrops(state, test.getLevel(), test.absolutePos(AT), null);
            if (state.is(LEAVES_DEBRIS)) {
                // 灰上的脚印一扫就没，什么也不剩。
                test.assertTrue(drops.isEmpty() == spec.id().startsWith("dust_footprints") && drops.stream().noneMatch(drop -> drop.getItem() instanceof BlockItem item
                        && item.getBlock() instanceof PropBlock), spec.id() + " 应当只掉碎料：" + drops);
            } else {
                test.assertTrue(drops.size() == 1 && drops.getFirst().is(block.asItem()),
                        spec.id() + " 掉的不是自己：" + drops);
            }
            test.assertTrue(spec.sound().isEmpty()
                    || BuiltInRegistries.SOUND_EVENT.containsKey(Identifier.parse(spec.sound())), spec.id() + " 没有这个声音");
        }
        for (var id : List.of("buddha_seated", "bronze_bell_giant", "stone_sarcophagus", "turtle_stele")) {
            test.assertTrue(Props.block(id).defaultBlockState().is(LEAVES_DEBRIS), id + " 还能整件扛走");
        }
        test.succeed();
    }

    /** 创造页里的摆件都有来路：能做的有配方，照配方摆出来得到的就是它，没被别家的配方抢走。 */
    @GameTest
    public void craftedPropsComeOutOfTheirOwnRecipes(GameTestHelper test) {
        var level = test.getLevel();
        var recipes = level.getServer().getRecipeManager();
        int crafted = 0;
        for (PropBlock block : Props.shown()) {
            var spec = block.spec();
            var state = block.defaultBlockState();
            // 废剑座世上一座；车船器械的摆设版由能用的那件拆出来。
            boolean found = state.is(LEAVES_DEBRIS) || state.is(RELICS) || state.is(FOUND) || spec.id().equals("sword_throne")
                    || spec.replica() && !spec.handheld();
            var recipe = recipes.byKey(ResourceKey.create(Registries.RECIPE,
                    Identifier.fromNamespaceAndPath(DecorMod.MOD_ID, spec.id())));
            test.assertTrue(recipe.isPresent() != found, spec.id() + (found ? " 不该有配方" : " 没有配方"));
            if (recipe.isEmpty() || !(recipe.get().value() instanceof ShapedRecipe shaped)) {
                continue;
            }
            var stacks = shaped.getIngredients().stream().map(slot -> slot
                    .map(ingredient -> new ItemStack(ingredient.items().findFirst().orElseThrow()))
                    .orElse(ItemStack.EMPTY)).toList();
            var input = CraftingInput.of(shaped.getWidth(), shaped.getHeight(), stacks);
            var made = recipes.getRecipeFor(RecipeType.CRAFTING, input, level).orElseThrow().value().assemble(input);
            test.assertTrue(made.is(block.asItem()), spec.id() + " 照配方摆出来的是 " + made);
            crafted++;
        }
        test.assertTrue(crafted > 0, "一件都没做出来");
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
        placeAndBreak(test, Props.block(TALL));
        placeAndBreak(test, Props.block("coffin_black"));
        test.succeed();
    }

    private static void placeAndBreak(GameTestHelper test, PropBlock block) {
        int parts = block.spec().parts().size();
        test.assertTrue(parts > 1, block.spec().id() + " 应该是多格的");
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
                test.assertTrue(count == (state.is(LEAVES_DEBRIS) ? 0 : 1) && !items.isEmpty(), "拆第 " + broken + " 格掉了 " + count + " 份");
                items.forEach(item -> item.discard());
            }
        }
    }

    /** 废剑座点哪一格都坐到正中，背朝靠背；座位拆了人站起来。 */
    @GameTest(maxTicks = 100)
    public void theSwordThroneCanBeSatOn(GameTestHelper test) {
        var block = Props.block("sword_throne");
        var player = test.makeMockPlayer(GameType.SURVIVAL);
        test.assertTrue(place(test, player, block, Direction.EAST), "没放下");
        var pos = test.absolutePos(AT);
        var cells = block.cells(pos, test.getLevel().getBlockState(pos));
        for (var cell : cells) {
            var hit = new BlockHitResult(Vec3.atCenterOf(cell), Direction.UP, cell, false);
            test.getLevel().getBlockState(cell).useWithoutItem(test.getLevel(), player, hit);
            var seat = player.getVehicle();
            test.assertTrue(seat instanceof SeatEntity && seat.blockPosition().equals(cells.getFirst())
                    && seat.getDirection() == Direction.EAST, "点 " + cell + " 坐得不对：" + seat);
            player.stopRiding();
            seat.discard();
        }
        var hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
        test.getLevel().getBlockState(pos).useWithoutItem(test.getLevel(), player, hit);
        var sat = player.getVehicle().position().subtract(Vec3.atBottomCenterOf(cells.getFirst()));
        test.assertTrue(sat.distanceTo(new Vec3(-2.6 / 16, 9.4 / 16, 0)) < 0.01, "没坐在坐面当中：" + sat);
        test.runAfterDelay(10, () -> {
            test.assertTrue(player.isPassenger(), "坐下没坐稳");
            test.getLevel().destroyBlock(pos, false);
        });
        test.runAfterDelay(20, () -> {
            test.assertTrue(!player.isPassenger(), "座位没了人还坐着");
            player.discard();
            test.succeed();
        });
    }

    @GameTest
    public void aBlockedCellStopsPlacement(GameTestHelper test) {
        var block = Props.block(TALL);
        test.setBlock(AT.above(), Blocks.STONE);
        test.assertTrue(!place(test, test.makeMockPlayer(GameType.SURVIVAL), block, Direction.NORTH), "上面挡着还放得下");
        test.assertBlockPresent(Blocks.AIR, AT);
        test.succeed();
    }

    /** 铺首、挂轴只贴墙，沙袋、红绸只挂在方块底下；墙或梁没了就掉一份。 */
    @GameTest
    public void mountedPropsNeedAWallOrABeam(GameTestHelper test) {
        for (var id : List.of("door_knocker", "hanging_scroll_blank", "hanging_scroll_landscape", "hanging_scroll_blossom",
                "sand_bag", "wish_ribbons")) {
            var block = Props.block(id);
            boolean wall = block.spec().mount() == PropSpec.Mount.WALL;
            test.assertTrue(wall || block.spec().mount() == PropSpec.Mount.HANG, id + " 没写要靠墙还是要挂着");
            var player = test.makeMockPlayer(GameType.SURVIVAL);
            test.assertTrue(!place(test, player, block, Direction.NORTH), id + " 没有依托也放下了");
            var held = wall ? List.of(AT.south(), AT.south().above()) : List.of(AT.above());
            held.forEach(at -> test.setBlock(at, Blocks.STONE));
            // 贴墙的侧着身也找得到那面墙。
            test.assertTrue(place(test, player, block, wall ? Direction.EAST : Direction.NORTH), id + " 有依托却放不下");
            var pos = test.absolutePos(AT);
            var state = test.getLevel().getBlockState(pos);
            test.assertTrue(state.is(block) && state.getValue(PropBlock.FACING) == Direction.NORTH, id + " 没贴着墙：" + state);
            var cells = block.cells(pos, state);
            for (var cell : cells) {
                test.assertTrue(test.getLevel().getBlockState(cell).is(block), id + " 没铺满 " + cell);
            }
            // 两格高的挂轴拆掉它背后最高的那块墙也得掉。
            test.setBlock(held.get(wall ? cells.size() - 1 : 0), Blocks.AIR);
            for (var cell : cells) {
                test.assertTrue(test.getLevel().getBlockState(cell).isAir(), id + " 没了依托还悬着 " + cell);
            }
            var items = test.getEntities(EntityTypes.ITEM);
            int count = items.stream().filter(item -> item.getItem().is(block.asItem()))
                    .mapToInt(item -> item.getItem().getCount()).sum();
            test.assertTrue(count == 1 && items.size() == 1, id + " 掉了 " + items.size() + " 份");
            items.forEach(item -> item.discard());
            held.forEach(at -> test.setBlock(at, Blocks.AIR));
        }
        test.succeed();
    }

    /** 藤没有碰撞，照样挂得住，占两格见方的大果子也只靠系绳那一格；藤断了就掉。 */
    @GameTest
    public void hangingPropsHoldOnToVines(GameTestHelper test) {
        for (var id : List.of("wish_ribbons", "hanging_fruit_l")) {
            var hung = Props.block(id);
            test.setBlock(AT.above(2), Blocks.STONE);
            test.setBlock(AT.above(), Blocks.VINE.defaultBlockState().setValue(VineBlock.UP, true));
            test.assertTrue(place(test, test.makeMockPlayer(GameType.SURVIVAL), hung, Direction.NORTH), id + " 藤下挂不住");
            test.assertBlockPresent(hung, AT);
            test.setBlock(AT.above(), Blocks.AIR);
            test.assertBlockNotPresent(hung, AT);
        }
        test.succeed();
    }

    /** 月洞门中间那一列走得过去：一格宽的人从南往北，不跳。 */
    @GameTest
    public void theMoonGateCanBeWalkedThrough(GameTestHelper test) {
        var gate = Props.block("moon_gate");
        var state = gate.defaultBlockState();
        var at = test.absolutePos(AT);
        test.getLevel().setBlock(at, state, Block.UPDATE_ALL);
        gate.setPlacedBy(test.getLevel(), at, state, null, ItemStack.EMPTY);
        for (int z = 0; z <= 6; z++) {
            test.setBlock(new BlockPos(3, 0, z), Blocks.STONE);
        }
        var walker = test.spawnWithNoFreeWill(EntityTypes.ZOMBIE, new BlockPos(3, 1, 5));
        walker.setNoGravity(true);
        walker.move(MoverType.SELF, new Vec3(0, -0.2, 0));
        for (int i = 0; i < 40; i++) {
            walker.move(MoverType.SELF, new Vec3(0, -0.2, -0.1));
        }
        test.assertTrue(walker.getZ() < at.getZ() - 0.5, "被月洞门挡住了，停在 " + (walker.getZ() - at.getZ()));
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

    /** 捕兽夹：猪踩上去就合拢、受伤、挪不开，伤算在腿脚；猪没了夹子空合着，掰开又能用。 */
    @GameTest(maxTicks = 100)
    public void theBeastTrapBitesAndHolds(GameTestHelper test) {
        var trap = Props.block("beast_trap");
        for (int x = 1; x <= 6; x++) {
            test.setBlock(x, 0, 3, Blocks.STONE);
        }
        test.setBlock(AT, trap);
        var pig = test.spawn(EntityTypes.PIG, AT);
        test.runAfterDelay(5, () -> {
            test.assertTrue(jaws(test) == BeastTrapBlock.Jaws.BITING, "猪踩上去夹子没合：" + jaws(test));
            var source = pig.getLastDamageSource();
            test.assertTrue(source != null && source.is(BeastTrapBlock.BITE) && pig.getHealth() < pig.getMaxHealth(),
                    "夹子没伤到猪：" + source);
            test.assertTrue(source.is(TagKey.create(Registries.DAMAGE_TYPE,
                    Identifier.fromNamespaceAndPath("meridian", "aim/legs"))), "伤没算在腿脚");
            pig.setDeltaMovement(1, 0, 0);
        });
        test.runAfterDelay(15, () -> {
            test.assertTrue(pig.position().distanceTo(Vec3.atBottomCenterOf(test.absolutePos(AT))) < 0.5, "猪没夹住，跑了");
            pig.discard();
        });
        test.runAfterDelay(60, () -> {
            test.assertTrue(jaws(test) == BeastTrapBlock.Jaws.SHUT, "猪没了夹子还咬着：" + jaws(test));
            var player = test.makeMockPlayer(GameType.SURVIVAL);
            test.useBlock(AT, player);
            test.assertTrue(jaws(test) == BeastTrapBlock.Jaws.OPEN, "空夹子掰不开");
            test.useBlock(AT, player);
            test.assertTrue(jaws(test) == BeastTrapBlock.Jaws.SHUT, "张着的夹子合不上");
            test.setBlock(AT, trap.defaultBlockState().setValue(BeastTrapBlock.JAWS, BeastTrapBlock.Jaws.BITING));
            for (int i = 0; i < 300 && jaws(test) == BeastTrapBlock.Jaws.BITING; i++) {
                test.useBlock(AT, player);
            }
            test.assertTrue(jaws(test) == BeastTrapBlock.Jaws.SHUT, "咬着的夹子掰不松");
            test.succeed();
        });
    }

    private static BeastTrapBlock.Jaws jaws(GameTestHelper test) {
        return test.getBlockState(AT).getValue(BeastTrapBlock.JAWS);
    }
}
