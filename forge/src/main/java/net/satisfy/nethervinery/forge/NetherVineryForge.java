package net.satisfy.nethervinery.forge;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.satisfy.nethervinery.core.NetherVinery;
import net.satisfy.nethervinery.core.util.NetherVineryPre;

@Mod(NetherVinery.MODID)
public class NetherVineryForge {
    public NetherVineryForge(IEventBus modEventBus, ModContainer modContainer) {
        NetherVineryPre.preInit();
        NetherVinery.init();
        modEventBus.addListener(this::commonSetup);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(NetherVinery::commonSetup);
    }
}
