package net.satisfy.nethervinery.forge.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.satisfy.nethervinery.core.NetherVinery;
import net.satisfy.nethervinery.client.NetherVineryClient;

@EventBusSubscriber(modid = NetherVinery.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public class NetherVineryClientForge {

    @SubscribeEvent
    public static void beforeClientSetup(RegisterEvent event) {
    NetherVineryClient.preInitClient();
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        NetherVineryClient.onInitializeClient();
    }

}
