// SPDX-License-Identifier: MIT
package dev.soulcatcherplus.addon.compat.mixin;

import dev.soulcatcherplus.addon.compat.CompanionTerrain;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "twilightforest.entity.projectile.FallingIce")
public abstract class TwilightFallingIceLandingMixin {

    @Inject(method = "tick()V", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/Level;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z"),
        cancellable = true, require = 0)
    private void soulcatcherplus$finishFallingIce(CallbackInfo callback) {
        Entity ice = (Entity)(Object)this;
        // Native landing discards only after successful placement.
        if (CompanionTerrain.protectsTerrain(ice)) {
            ice.discard();
            callback.cancel();
        }
    }
}
