// SPDX-License-Identifier: MIT
package dev.soulcatcherplus.addon.compat.mixin;

import dev.soulcatcherplus.addon.compat.CompanionTerrain;
import net.minecraft.world.level.ServerExplosion;
import net.minecraft.core.BlockPos;
import java.util.List;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerExplosion.class)
abstract class CompanionExplosionMixin {
    @Inject(method = "calculateExplodedPositions", at = @At("HEAD"), cancellable = true)
    private void protectBlocks(CallbackInfoReturnable<List<BlockPos>> ci) {
        ServerExplosion explosion = (ServerExplosion)(Object)this;
        if (CompanionTerrain.protectsTerrain(explosion.getDirectSourceEntity())
                || CompanionTerrain.protectsTerrain(explosion.getIndirectSourceEntity())) {
            ci.setReturnValue(new java.util.ArrayList<>());
        }
    }
}
