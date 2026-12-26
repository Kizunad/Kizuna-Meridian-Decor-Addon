package dev.kizuna.meridian.decor;

import dev.kizuna.meridian.decor.prop.Props;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.BedItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

/** 登记摆设、构件和它们的创造标签页。 */
public final class DecorMod implements ModInitializer {
    public static final String MOD_ID = "meridian_decor";
    public static final Identifier TAB = id("decor");
    public static final EntityType<SeatEntity> SEAT = seat();
    private static final Map<DecorKind, Block> BLOCKS = new EnumMap<>(DecorKind.class);

    @Override
    public void onInitialize() {
        Registry.register(BuiltInRegistries.ENTITY_TYPE, id("seat"), SEAT);
        for (DecorKind kind : DecorKind.values()) {
            var id = id(kind.path());
            var block = Registry.register(BuiltInRegistries.BLOCK, id,
                    create(kind, properties(kind).setId(ResourceKey.create(Registries.BLOCK, id))));
            BLOCKS.put(kind, block);
            Registry.register(BuiltInRegistries.ITEM, id, item(kind, block, new Item.Properties()
                    .useBlockDescriptionPrefix().setId(ResourceKey.create(Registries.ITEM, id))
                    .component(DataComponents.LORE, new ItemLore(List.of(
                            Component.translatable("block." + MOD_ID + "." + kind.path() + ".description")
                                    .withStyle(style -> style.withColor(ChatFormatting.GRAY).withItalic(false)))))));
        }
        Props.register();
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, TAB, FabricCreativeModeTab.builder()
                .title(Component.translatable("itemGroup." + MOD_ID))
                .icon(() -> new ItemStack(block(DecorKind.TILE_ROOF_EAVE)))
                .displayItems((context, output) -> {
                    BLOCKS.values().forEach(output::accept);
                    Props.shown().forEach(output::accept);
                })
                .build());
    }

    private static BlockItem item(DecorKind kind, Block block, Item.Properties properties) {
        return switch (kind.turn) {
            case DOOR -> new DoubleHighBlockItem(block, properties);
            case BED -> new BedItem(block, properties.stacksTo(1));
            default -> new BlockItem(block, properties);
        };
    }

    public static Block block(DecorKind kind) {
        return BLOCKS.get(kind);
    }

    private static Block create(DecorKind kind, BlockBehaviour.Properties properties) {
        return switch (kind.turn) {
            case SIDED -> new SidedDecorBlock(kind, properties);
            case POST -> new RailingPostBlock(kind, properties);
            case SEAT -> new SeatBlock(kind, properties);
            // 原版门的构造方法不公开，只能派生。
            case DOOR -> new DoorBlock(BlockSetType.CHERRY, properties) { };
            case BLIND -> new BlindBlock(kind, properties);
            case FIRE -> new SmelterMouthBlock(kind, properties);
            case HANG -> new HangingBlock(kind, properties);
            case LAMP -> new LampBlock(kind, properties);
            case BED -> new CanopyBedBlock(properties);
            case STAKE -> new StakeBlock(kind, properties);
            case SPIKE -> new SharpStakesBlock(kind, properties);
            case TURF -> new FalseTurfBlock(kind, properties);
            default -> kind.base == DecorKind.RIDGE_DRAGON_EVEN ? new EvenRidgeDragonBlock(kind, properties)
                    : new DecorBlock(kind, properties);
        };
    }

    private static BlockBehaviour.Properties properties(DecorKind kind) {
        var properties = switch (kind.material) {
            case TILE -> BlockBehaviour.Properties.of().mapColor(MapColor.DEEPSLATE).strength(1.5F, 6)
                    .sound(SoundType.DEEPSLATE_TILES);
            case GLAZED_TILE -> BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(1.5F, 6)
                    .sound(SoundType.DEEPSLATE_TILES);
            case STONE -> BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(2, 6)
                    .sound(SoundType.STONE);
            case CLOTH -> BlockBehaviour.Properties.of().mapColor(MapColor.WOOL).strength(0.2F)
                    .sound(SoundType.WOOL).ignitedByLava();
            case WOOD -> BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).strength(1.5F, 3)
                    .sound(SoundType.WOOD).ignitedByLava();
            case CERAMIC -> BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_BROWN).strength(0.6F)
                    .sound(SoundType.DECORATED_POT);
            case METAL -> BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(2, 6)
                    .sound(SoundType.IRON);
            case TURF -> BlockBehaviour.Properties.of().mapColor(MapColor.GRASS).strength(0.3F)
                    .sound(SoundType.GRASS).ignitedByLava();
        };
        if (kind.turn == DecorKind.Turn.FIRE) {
            properties = properties.lightLevel(SmelterMouthBlock::light);
        } else if (kind.turn == DecorKind.Turn.DOOR || kind.turn == DecorKind.Turn.HANG) {
            properties = properties.pushReaction(PushReaction.DESTROY);
        }
        if (kind.turn == DecorKind.Turn.LAMP) {
            properties = properties.lightLevel(state -> LampBlock.light(kind, state));
        } else if (kind.turn == DecorKind.Turn.BED || kind.turn == DecorKind.Turn.TURF) {
            properties = properties.pushReaction(PushReaction.DESTROY);
        }
        if (kind.solid()) {
            return properties;
        }
        // 屋面留着遮挡，天光才照不进屋；雨雪看「是否挡路」，一律算实心。
        return kind.roof() ? properties.forceSolidOn() : properties.noOcclusion();
    }

    /** 不能标 noSave：原版不许坐上存不了档的实体。 */
    private static EntityType<SeatEntity> seat() {
        return EntityType.Builder.<SeatEntity>of(SeatEntity::new, MobCategory.MISC).sized(0.1F, 0.1F)
                .passengerAttachments(0).noSummon().noLootTable().fireImmune()
                .clientTrackingRange(10).updateInterval(20)
                .build(ResourceKey.create(Registries.ENTITY_TYPE, id("seat")));
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
