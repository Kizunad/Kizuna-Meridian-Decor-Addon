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
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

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
            Registry.register(BuiltInRegistries.ITEM, id, new BlockItem(block, new Item.Properties()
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

    public static Block block(DecorKind kind) {
        return BLOCKS.get(kind);
    }

    private static Block create(DecorKind kind, BlockBehaviour.Properties properties) {
        return switch (kind.turn) {
            case SIDED -> new SidedDecorBlock(kind, properties);
            case POST -> new RailingPostBlock(properties);
            case SEAT -> new SeatBlock(kind, properties);
            default -> kind == DecorKind.RIDGE_DRAGON_EVEN ? new EvenRidgeDragonBlock(kind, properties)
                    : new DecorBlock(kind, properties);
        };
    }

    private static BlockBehaviour.Properties properties(DecorKind kind) {
        var properties = switch (kind.material) {
            case TILE -> BlockBehaviour.Properties.of().mapColor(MapColor.DEEPSLATE).strength(1.5F, 6)
                    .sound(SoundType.DEEPSLATE_TILES);
            case WOOD -> BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).strength(1.5F, 3)
                    .sound(SoundType.WOOD).ignitedByLava();
            case CERAMIC -> BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_BROWN).strength(0.6F)
                    .sound(SoundType.DECORATED_POT);
        };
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
