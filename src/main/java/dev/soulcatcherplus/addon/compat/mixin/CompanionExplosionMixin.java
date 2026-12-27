// SPDX-License-Identifier: MIT
package dev.soulcatcherplus.addon.compat.mixin;

import dev.soulcatcherplus.addon.compat.CompanionTerrain;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Explosion;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Explosion.class)
abstract class CompanionExplosionMixin {
    @Shadow @Final private Entity source;

    @Inject(method = "finalizeExplosion", at = @At("HEAD"))
    private void protectBlocks(CallbackInfo ci) {
        Explosion explosion = (Explosion)(Object)this;
        if (CompanionTerrain.protectsTerrain(source)
                || CompanionTerrain.protectsTerrain(explosion.getSourceMob())) {
            explosion.clearToBlow();
        }
    }
}
