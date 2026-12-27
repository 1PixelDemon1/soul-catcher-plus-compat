// SPDX-License-Identifier: MIT
package dev.soulcatcherplus.addon.compat.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.soulcatcherplus.addon.compat.CompanionTerrain;
import net.minecraft.world.level.GameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import twilightforest.entity.boss.Naga;

@Pseudo
@Mixin(targets = {"twilightforest.entity.ai.goal.NagaMovementPattern",
    "twilightforest.entity.ai.goal.NagaSmashGoal"})
abstract class TwilightNagaTerrainMixin {
    @Unique private Naga soulcatcherplus$owner;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void rememberOwner(Naga naga, CallbackInfo ci) {
        soulcatcherplus$owner = naga;
    }

    @WrapOperation(method = {"crumbleBelowTarget", "canUse"},
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/GameRules;getBoolean(Lnet/minecraft/world/level/GameRules$Key;)Z"))
    private boolean allowGriefing(GameRules rules, GameRules.Key<GameRules.BooleanValue> key, Operation<Boolean> original) {
        return (key != GameRules.RULE_MOBGRIEFING || !CompanionTerrain.isProtectedSoul(soulcatcherplus$owner))
            && original.call(rules, key);
    }
}
