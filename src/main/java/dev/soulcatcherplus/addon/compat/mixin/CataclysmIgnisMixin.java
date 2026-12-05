// SPDX-License-Identifier: MIT
package dev.soulcatcherplus.addon.compat.mixin;

import dev.soulcatcherplus.addon.compat.CataclysmCompat;
import net.minecraft.entity.MobEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "L_Ender.cataclysm.entity.Ignis_Entity", remap = false)
public abstract class CataclysmIgnisMixin {
    @Inject(method = "Poke(FFI)V", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void soulcatcherplus$protectOwnerFromGrab(float range, float arc, int stun, CallbackInfo callback) {
        MobEntity ignis = (MobEntity)(Object)this;
        if (CataclysmCompat.isOwner(ignis, ignis.getTarget())) callback.cancel();
    }
}
