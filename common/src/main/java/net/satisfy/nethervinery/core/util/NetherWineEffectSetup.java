package net.satisfy.nethervinery.core.util;

import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.item.Item;
import net.satisfy.nethervinery.core.block.NetherDrinkBlockItem;
import net.satisfy.nethervinery.core.registry.NetherObjectRegistry;
import net.satisfy.vinery.core.registry.MobEffectRegistry;

public final class NetherWineEffectSetup {
    private NetherWineEffectSetup() {
    }

    public static void setupWineEffects() {
        setupWineItem(NetherObjectRegistry.GHASTLY_GRENACHE_ITEM, MobEffectRegistry.getHolder(MobEffectRegistry.IMPROVED_JUMP_BOOST), 1600, 0);
        setupWineItem(NetherObjectRegistry.BLAZEWINE_PINOT_ITEM, MobEffectRegistry.getHolder(MobEffectRegistry.LAVA_WALKER), 1600, 0);
        setupWineItem(NetherObjectRegistry.NETHERITE_NECTAR_ITEM, getNetherEffectHolder("netherite"), 240, 0);
        setupWineItem(NetherObjectRegistry.NETHER_FIZZ_ITEM, getNetherEffectHolder("hearthstone"), 30, 0);
        setupWineItem(NetherObjectRegistry.LAVA_FIZZ_ITEM, getNetherEffectHolder("gravedigger"), 30, 0);
        setupWineItem(NetherObjectRegistry.IMPROVED_NETHER_FIZZ_ITEM, getNetherEffectHolder("improved_hearthstone"), 30, 0);
        setupWineItem(NetherObjectRegistry.IMPROVED_LAVA_FIZZ_ITEM, getNetherEffectHolder("improved_gravedigger"), 30, 0);
    }

    private static void setupWineItem(RegistrySupplier<Item> itemSupplier, Holder<MobEffect> effect, int baseDuration, int baseAmplifier) {
        Item item = itemSupplier.get();
        if (item instanceof NetherDrinkBlockItem drinkBlockItem) {
            drinkBlockItem.setEffectSupplier(() -> effect, baseDuration, baseAmplifier);
        }
    }

    private static Holder<MobEffect> getNetherEffectHolder(String path) {
        return BuiltInRegistries.MOB_EFFECT.getHolder(ResourceKey.create(Registries.MOB_EFFECT, NetherVineryIdentifier.of(path))).orElseThrow();
    }
}