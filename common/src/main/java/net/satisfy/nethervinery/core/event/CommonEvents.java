package net.satisfy.nethervinery.core.event;

import dev.architectury.event.events.common.LootEvent;

public class CommonEvents {

    public static void init() {
        LootEvent.MODIFY_LOOT_TABLE.register((key, context, builtin) -> LoottableInjector.injectLoot(key, context));
    }
}
