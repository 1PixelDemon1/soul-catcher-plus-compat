// SPDX-License-Identifier: MIT
package dev.soulcatcherplus.addon.compat;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.minecraft.world.entity.projectile.Projectile;

public final class CompatAddon implements ModInitializer {
    @Override public void onInitialize() {
        IntegrationSettings.register("iceandfire", () -> IceAndFireCompat.register());
        IntegrationSettings.register("twilightforest", () -> TwilightForestCompat.register());
        ServerEntityEvents.ENTITY_LOAD.register((entity, level) -> {
            if (entity instanceof Projectile projectile)
                CompanionTerrain.protectAttack(projectile, projectile.getOwner());
        });
    }
}
