// SPDX-License-Identifier: MIT
package dev.soulcatcherplus.addon.compat.mixin;

import dev.soulcatcherplus.addon.compat.CompanionTerrain;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import twilightforest.entity.monster.TowerwoodBorer;

@Pseudo
@Mixin(targets = {"twilightforest.entity.monster.TowerwoodBorer$HideInTowerwoodGoal",
    "twilightforest.entity.monster.TowerwoodBorer$SummonBorersGoal"})
abstract class TwilightBorerTerrainMixin {
    @Unique private TowerwoodBorer soulcatcherplus$owner;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void rememberOwner(TowerwoodBorer borer, CallbackInfo ci) {
        soulcatcherplus$owner = borer;
    }

    // Even the no-griefing branch replaces infested towerwood. Skip both goals for souls.
    @Inject(method = "canUse", at = @At("HEAD"), cancellable = true)
    private void preserveTowerwood(CallbackInfoReturnable<Boolean> ci) {
        if (CompanionTerrain.isProtectedSoul(soulcatcherplus$owner)) ci.setReturnValue(false);
    }
}
