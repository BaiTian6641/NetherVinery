package net.satisfy.nethervinery.core.util;

import net.minecraft.resources.ResourceLocation;
import net.satisfy.nethervinery.core.NetherVinery;

public final class NetherVineryIdentifier {
    private NetherVineryIdentifier() {
    }

    public static ResourceLocation of(String path) {
        return ResourceLocation.fromNamespaceAndPath(NetherVinery.MODID, path);
    }
}
