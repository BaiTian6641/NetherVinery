package net.satisfy.nethervinery.core.event;

import dev.architectury.event.events.common.LootEvent;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.entries.NestedLootTable;
import net.satisfy.nethervinery.core.util.NetherVineryIdentifier;

public class LoottableInjector {
    public static void injectLoot(ResourceKey<LootTable> key, LootEvent.LootTableModificationContext context) {
        ResourceLocation id = key.location();
        if (!"minecraft".equals(id.getNamespace())) {
            return;
        }

        String path = id.getPath();
        if (!path.startsWith("chests/")) {
            return;
        }

        String file = path.substring("chests/".length());
        switch (file) {
            case "bastion_treasure", "ruined_portal", "bastion_other", "bastion_hoglin_stable" -> context.addPool(getPool(file));
            default -> {
            }
        }
    }

    public static LootPool.Builder getPool(String entryName) {
        return LootPool.lootPool().add(getPoolEntry(entryName));
    }

    private static LootPoolEntryContainer.Builder<?> getPoolEntry(String name) {
        ResourceKey<LootTable> table = ResourceKey.create(Registries.LOOT_TABLE, NetherVineryIdentifier.of("chests/" + name));
        return NestedLootTable.lootTableReference(table);
    }
}

