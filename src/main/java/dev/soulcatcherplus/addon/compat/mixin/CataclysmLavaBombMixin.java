// SPDX-License-Identifier: MIT
package dev.soulcatcherplus.addon.compat.mixin;

import dev.soulcatcherplus.addon.compat.CompanionTerrain;
import net.minecraft.world.entity.projectile.Projectile;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.github.L_Ender.cataclysm.entity.projectile.Lava_Bomb_Entity", remap = false)
public abstract class CataclysmLavaBombMixin {
    @Inject(method = "doTerrainEffects()V", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void soulcatcherplus$preventLava(CallbackInfo callback) {
        if (CompanionTerrain.protectsTerrain((Projectile)(Object)this)) callback.cancel();
    }
}
