// SPDX-License-Identifier: MIT
package dev.soulcatcherplus.addon.compat.mixin;

import dev.soulcatcherplus.addon.compat.CataclysmCompat;
import net.minecraft.entity.projectile.ProjectileEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "L_Ender.cataclysm.entity.projectile.Lava_Bomb_Entity", remap = false)
public abstract class CataclysmLavaBombMixin {
    @Inject(method = "doTerrainEffects()V", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void soulcatcherplus$preventLava(CallbackInfo callback) {
        if (CataclysmCompat.protectsTerrain((ProjectileEntity)(Object)this)) callback.cancel();
    }
}
