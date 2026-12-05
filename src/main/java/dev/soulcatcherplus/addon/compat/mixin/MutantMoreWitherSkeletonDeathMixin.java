// SPDX-License-Identifier: MIT
package dev.soulcatcherplus.addon.compat.mixin;

import dev.soulcatcherplus.companion.CompanionBrain;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.alexander.mutantmore.entities.MutantWitherSkeleton", remap = false)
public abstract class MutantMoreWitherSkeletonDeathMixin {
    @Inject(method = "createBodyPart(IFFF)V", at = @At("HEAD"), cancellable = true, require = 0)
    private void soulcatcherplus$omitDeathParts(int part, float x, float y, float z, CallbackInfo callback) {
        if (CompanionBrain.isSoul((Entity)(Object)this)) callback.cancel();
    }
}
