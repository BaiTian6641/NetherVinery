package net.satisfy.nethervinery.core.registry;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.Registrar;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.food.Foods;
import net.minecraft.world.item.BundleItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.satisfy.nethervinery.core.block.NetherNineBottleStorageBlock;
import net.satisfy.nethervinery.core.NetherVinery;
import net.satisfy.nethervinery.core.block.*;
import net.satisfy.nethervinery.core.util.NetherVineryIdentifier;
import net.satisfy.vinery.core.block.*;
import net.satisfy.vinery.core.item.GrapeBushSeedItem;
import net.satisfy.vinery.core.item.GrapeItem;
import net.satisfy.vinery.core.util.GeneralUtil;

import java.util.function.Consumer;
import java.util.function.Supplier;

@SuppressWarnings("unused")
public class NetherObjectRegistry {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(NetherVinery.MODID, Registries.ITEM);
    public static final Registrar<Item> ITEM_REGISTRAR = ITEMS.getRegistrar();
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(NetherVinery.MODID, Registries.BLOCK);
    public static final Registrar<Block> BLOCK_REGISTRAR = BLOCKS.getRegistrar();

    public static final RegistrySupplier<Block> OBSIDIAN_STEM = registerWithItem("obsidian_stem", () -> new PaleStemBlock(getGrapevineSettings()));
    public static final RegistrySupplier<Item> CRIMSON_NETHER_BAG = registerItem("crimson_nether_bag", () -> new BundleItem(getSettings().stacksTo(1)));
    public static final RegistrySupplier<Item> WARPED_NETHER_BAG = registerItem("warped_nether_bag", () -> new BundleItem(getSettings().stacksTo(1)));
    public static final RegistrySupplier<Block> CRIMSON_GRAPE_BUSH = registerBlock("crimson_grape_bush", () -> new CrimsonGrapeBush(getBushSettings(), NetherGrapeTypes.CRIMSON));
    public static final RegistrySupplier<Block> WARPED_GRAPE_BUSH = registerBlock("warped_grape_bush", () -> new WarpedGrapeBush(getBushSettings(), NetherGrapeTypes.WARPED));
    public static final RegistrySupplier<Item> CRIMSON_GRAPE_SEEDS = registerItem("crimson_grape_seeds", () -> new GrapeBushSeedItem(CRIMSON_GRAPE_BUSH.get(), getSettings(), NetherGrapeTypes.CRIMSON));
    public static final RegistrySupplier<Item> CRIMSON_GRAPE = registerItem("crimson_grape", () -> new GrapeItem(getSettings().food(Foods.SWEET_BERRIES), NetherGrapeTypes.CRIMSON, CRIMSON_GRAPE_SEEDS.get()));
    public static final RegistrySupplier<Item> WARPED_GRAPE_SEEDS = registerItem("warped_grape_seeds", () -> new GrapeBushSeedItem(WARPED_GRAPE_BUSH.get(), getSettings(), NetherGrapeTypes.WARPED));
    public static final RegistrySupplier<Item> WARPED_GRAPE = registerItem("warped_grape", () -> new GrapeItem(getSettings().food(Foods.SWEET_BERRIES), NetherGrapeTypes.WARPED, WARPED_GRAPE_SEEDS.get()));
    public static final RegistrySupplier<Block> WARPED_GRAPE_CRATE = registerWithItem("warped_grape_crate", () -> new FacingBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.RED_WOOL)));
    public static final RegistrySupplier<Block> CRIMSON_GRAPE_GRATE = registerWithItem("crimson_grape_crate", () -> new FacingBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.RED_WOOL)));
    public static final RegistrySupplier<Item> WARPED_GRAPEJUICE = registerItem("warped_grapejuice", () -> new Item(getSettings()));
    public static final RegistrySupplier<Item> CRIMSON_GRAPEJUICE = registerItem("crimson_grapejuice", () -> new Item(getSettings()));
    public static final RegistrySupplier<Block> GHASTLY_GRENACHE = registerBlock("ghastly_grenache", () -> new  NetherWineBottleBlock(getWineSettings(), 2));
    public static final RegistrySupplier<Block> NETHERITE_NECTAR = registerBlock("netherite_nectar", () -> new NetherWineBottleBlock(getWineSettings(), 3));
    public static final RegistrySupplier<Block> BLAZEWINE_PINOT = registerBlock("blazewine_pinot", () -> new NetherWineBottleBlock(getWineSettings(), 1));
    public static final RegistrySupplier<Block> NETHER_FIZZ = registerBlock("nether_fizz", () -> new NetherWineBottleBlock(getWineSettings(), 2));
    public static final RegistrySupplier<Block> LAVA_FIZZ = registerBlock("lava_fizz", () -> new NetherWineBottleBlock(getWineSettings(), 3));
    public static final RegistrySupplier<Block> IMPROVED_NETHER_FIZZ = registerBlock("improved_nether_fizz", () -> new NetherWineBottleBlock(getWineSettings(), 3));
    public static final RegistrySupplier<Block> IMPROVED_LAVA_FIZZ = registerBlock("improved_lava_fizz", () -> new NetherWineBottleBlock(getWineSettings(), 3));
    public static final RegistrySupplier<Item> GHASTLY_GRENACHE_ITEM = registerWineItem("ghastly_grenache", GHASTLY_GRENACHE, true);
    public static final RegistrySupplier<Item> BLAZEWINE_PINOT_ITEM = registerWineItem("blazewine_pinot", BLAZEWINE_PINOT, true);
    public static final RegistrySupplier<Item> NETHERITE_NECTAR_ITEM = registerFixedDurationWineItem("netherite_nectar", NETHERITE_NECTAR, 240);
    public static final RegistrySupplier<Item> NETHER_FIZZ_ITEM = registerFixedDurationWineItem("nether_fizz", NETHER_FIZZ, 30);
    public static final RegistrySupplier<Item> LAVA_FIZZ_ITEM = registerFixedDurationWineItem("lava_fizz", LAVA_FIZZ, 30);
    public static final RegistrySupplier<Item> IMPROVED_NETHER_FIZZ_ITEM = registerFixedDurationWineItem("improved_nether_fizz", IMPROVED_NETHER_FIZZ, 30);
    public static final RegistrySupplier<Item> IMPROVED_LAVA_FIZZ_ITEM = registerFixedDurationWineItem("improved_lava_fizz", IMPROVED_LAVA_FIZZ, 30);
    public static final RegistrySupplier<Block> CRIMSON_FERMENTATION_BARREL = registerWithItem("crimson_fermentation_barrel", () -> new NetherFermentationBarrelBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.BARREL).noOcclusion()));
    public static final RegistrySupplier<Block> CRIMSON_GRAPEVINE_POT = registerWithItem("crimson_grapevine_pot", () -> new NetherGrapevinePotBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.CRIMSON_PLANKS).noOcclusion()));
    public static final RegistrySupplier<Block> CRIMSON_APPLE_PRESS = registerWithItem("crimson_apple_press", () -> new NetherApplePressBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.CRIMSON_PLANKS).noOcclusion()));
    public static final RegistrySupplier<Block> CRIMSON_WINE_RACK_BIG = registerWithItem("crimson_wine_rack_big", () -> new NetherNineBottleStorageBlock(BlockBehaviour.Properties.of().strength(2.0F, 3.0F).sound(SoundType.WOOD).noOcclusion()));
    public static final RegistrySupplier<Block> CRIMSON_WINE_RACK_SMALL = registerWithItem("crimson_wine_rack_small", () -> new NetherFourBottleStorageBlock(BlockBehaviour.Properties.of().strength(2.0F, 3.0F).sound(SoundType.WOOD).noOcclusion()));
    public static final RegistrySupplier<Block> CRIMSON_WINE_RACK_MID = registerWithItem("crimson_wine_rack_mid", () -> new NetherBigBottleStorageBlock(BlockBehaviour.Properties.of().strength(2.0F, 3.0F).sound(SoundType.WOOD).noOcclusion()));
    public static final RegistrySupplier<Block> REINFORCED_CRIMSON_PLANKS = registerWithItem("reinforced_crimson_planks", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.CRIMSON_PLANKS)));
    public static final RegistrySupplier<Block> CRESTED_CRIMSON_PLANKS = registerWithItem("crested_crimson_planks", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.CRIMSON_PLANKS)));
    public static final RegistrySupplier<Block> CRIMSON_BARREL = registerWithItem("crimson_barrel", () -> new BarrelBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.BARREL)));
    public static final RegistrySupplier<Block> WARPED_FERMENTATION_BARREL = registerWithItem("warped_fermentation_barrel", () -> new NetherFermentationBarrelBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.BARREL).noOcclusion()));
    public static final RegistrySupplier<Block> WARPED_GRAPEVINE_POT = registerWithItem("warped_grapevine_pot", () -> new NetherGrapevinePotBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.CRIMSON_PLANKS).noOcclusion()));
    public static final RegistrySupplier<Block> WARPED_APPLE_PRESS = registerWithItem("warped_apple_press", () -> new NetherApplePressBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.CRIMSON_PLANKS).noOcclusion()));
    public static final RegistrySupplier<Block> WARPED_WINE_RACK_BIG = registerWithItem("warped_wine_rack_big", () -> new NetherNineBottleStorageBlock(BlockBehaviour.Properties.of().strength(2.0F, 3.0F).sound(SoundType.WOOD).noOcclusion()));
    public static final RegistrySupplier<Block> WARPED_WINE_RACK_SMALL = registerWithItem("warped_wine_rack_small", () -> new NetherFourBottleStorageBlock(BlockBehaviour.Properties.of().strength(2.0F, 3.0F).sound(SoundType.WOOD).noOcclusion()));
    public static final RegistrySupplier<Block> WARPED_WINE_RACK_MID = registerWithItem("warped_wine_rack_mid", () -> new NetherBigBottleStorageBlock(BlockBehaviour.Properties.of().strength(2.0F, 3.0F).sound(SoundType.WOOD).noOcclusion()));
    public static final RegistrySupplier<Block> REINFORCED_WARPED_PLANKS = registerWithItem("reinforced_warped_planks", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.CRIMSON_PLANKS)));
    public static final RegistrySupplier<Block> CRESTED_WARPED_PLANKS = registerWithItem("crested_warped_planks", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.CRIMSON_PLANKS)));
    public static final RegistrySupplier<Block> WARPED_BARREL = registerWithItem("warped_barrel", () -> new BarrelBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.BARREL)));
    public static final RegistrySupplier<Block> WARPED_LATTICE = registerWithItem("warped_lattice", () -> new NetherLatticeBlock(BlockBehaviour.Properties.of().strength(2.0F, 3.0F).sound(SoundType.STEM).noOcclusion()));
    public static final RegistrySupplier<Block> CRIMSON_LATTICE = registerWithItem("crimson_lattice", () -> new NetherLatticeBlock(BlockBehaviour.Properties.of().strength(2.0F, 3.0F).sound(SoundType.STEM).noOcclusion()));

    private static <T extends Item> RegistrySupplier<T> registerItem(String path, Supplier<T> item) {
        final ResourceLocation id = NetherVineryIdentifier.of(path);
        return ITEM_REGISTRAR.register(id, item);
    }

    private static <T extends Block> RegistrySupplier<T> registerBlock(String path, Supplier<T> block) {
        final ResourceLocation id = NetherVineryIdentifier.of(path);
        return BLOCK_REGISTRAR.register(id, block);
    }

    public static void init() {
        ITEMS.register();
        BLOCKS.register();
    }

    private static Item.Properties getSettings(Consumer<Item.Properties> consumer) {
        Item.Properties settings = new Item.Properties();
        consumer.accept(settings);
        return settings;
    }

    private static Item.Properties getSettings() {
        return getSettings(settings -> {
        });
    }

    private static RegistrySupplier<Item> registerWineItem(String name, Supplier<Block> wineBlock, boolean scaleDurationWithAge) {
        return registerItemtem(name, () -> new NetherDrinkBlockItem(
                wineBlock.get(),
                new Item.Properties().food(new FoodProperties.Builder().alwaysEdible().build()),
                0,
                scaleDurationWithAge
        ));
    }

    private static RegistrySupplier<Item> registerFixedDurationWineItem(
            String name,
            Supplier<Block> wineBlock,
            int fixedDurationTicks
    ) {
        return registerItemtem(name, () -> new NetherDrinkBlockItem(
                wineBlock.get(),
                new Item.Properties().food(new FoodProperties.Builder().alwaysEdible().build()),
                fixedDurationTicks,
                false
        ));
    }

    private static BlockBehaviour.Properties getGrapevineSettings() {
        return BlockBehaviour.Properties.of().strength(3.0F).randomTicks().sound(SoundType.STONE).noOcclusion();
    }

    private static BlockBehaviour.Properties getBushSettings() {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.SWEET_BERRY_BUSH);
    }

    private static BlockBehaviour.Properties getWineSettings() {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS).noOcclusion().instabreak();
    }

    public static <T extends Block> RegistrySupplier<T> registerWithItem(String path, Supplier<T> block) {
        return GeneralUtil.registerWithItem(BLOCKS, BLOCK_REGISTRAR, ITEMS, ITEM_REGISTRAR, NetherVineryIdentifier.of(path), block);
    }

    public static <T extends Item> RegistrySupplier<T> registerItemtem(String path, Supplier<T> itemSupplier) {
        return GeneralUtil.registerItem(ITEMS, ITEM_REGISTRAR, NetherVineryIdentifier.of(path), itemSupplier);
    }
}

