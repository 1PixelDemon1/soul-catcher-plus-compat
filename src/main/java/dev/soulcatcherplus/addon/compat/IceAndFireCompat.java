// SPDX-License-Identifier: MIT
package dev.soulcatcherplus.addon.compat;

import dev.soulcatcherplus.api.SoulAdapters;
import dev.soulcatcherplus.companion.CompanionBrain;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;

/** Optional Ice and Fire Fabric 1.0.6-beta integration; loaded only when that mod is present. */
public final class IceAndFireCompat {
    public static void register() {
        for (String dragon : new String[]{"fire_dragon", "ice_dragon", "lightning_dragon"})
            SoulAdapters.register(Identifier.fromNamespaceAndPath("iceandfire_fabric", dragon), new IceAndFireDragonAdapter());
        SoulAdapters.register(Identifier.fromNamespaceAndPath("iceandfire_fabric", "hydra"), new IceAndFireHydraAdapter());
        SoulAdapters.register(Identifier.fromNamespaceAndPath("iceandfire_fabric", "siren"), new IceAndFireSirenAdapter());
    }

    public static boolean isSoul(Entity entity) {
        if (entity == null || !CompanionBrain.isSoul(entity)) return false;
        Identifier type = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
        return type != null && type.getNamespace().equals("iceandfire_fabric");
    }

    private IceAndFireCompat() {}
}
