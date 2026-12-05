// SPDX-License-Identifier: MIT
package dev.soulcatcherplus.addon.compat.mixin;

import dev.soulcatcherplus.addon.compat.CataclysmCompat;
import dev.soulcatcherplus.companion.CompanionBrain;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "L_Ender.cataclysm.entity.Boss_monster", remap = false)
public abstract class CataclysmBossTargetsMixin {
    // Includes the Ender Guardian's GravityPull, which changes velocity without dealing damage.
    @Inject(method = "getEntityLivingBaseNearby(DDDD)Ljava/util/List;", at = @At("RETURN"),
        cancellable = true, remap = false, require = 0)
    private void soulcatcherplus$protectOwner(double x, double y, double z, double radius,
            CallbackInfoReturnable<List<LivingEntity>> callback) {
        Entity boss = (Entity)(Object)this;
        if (!CompanionBrain.isSoul(boss)) return;
        List<LivingEntity> targets = new ArrayList<>(callback.getReturnValue());
        if (targets.removeIf(target -> CataclysmCompat.isOwner(boss, target))) callback.setReturnValue(targets);
    }
}
