// SPDX-License-Identifier: MIT
package dev.soulcatcherplus.addon.compat.mixin;

import dev.soulcatcherplus.addon.compat.CompanionTerrain;
import net.minecraft.world.level.Explosion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Explosion.class)
abstract class CompanionExplosionMixin {
    @Inject(method = "finalizeExplosion", at = @At("HEAD"))
    private void protectBlocks(CallbackInfo ci) {
        Explosion explosion = (Explosion)(Object)this;
        if (CompanionTerrain.protectsTerrain(explosion.getDirectSourceEntity())
                || CompanionTerrain.protectsTerrain(explosion.getIndirectSourceEntity())) {
            explosion.clearToBlow();
        }
    }
}
