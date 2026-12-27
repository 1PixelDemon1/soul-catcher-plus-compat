// SPDX-License-Identifier: MIT
package dev.soulcatcherplus.addon.compat.mixin;

import dev.soulcatcherplus.companion.CompanionBrain;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Captured bosses can retain their original arena in HomePos, including in older saves. */
@Pseudo
@Mixin(targets = {
    "com.github.L_Ender.cataclysm.entity.AnimationMonster.BossMonsters.LLibrary_Boss_Monster",
    "com.github.L_Ender.cataclysm.entity.InternalAnimationMonster.IABossMonsters.IABoss_monster"
}, remap = false)
public abstract class CataclysmBossHomeMixin {
    @Inject(method = "ReturnToHome()V", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void soulcatcherplus$stayWithSummoner(CallbackInfo callback) {
        if (CompanionBrain.isSoul((Entity)(Object)this)) callback.cancel();
    }
}
