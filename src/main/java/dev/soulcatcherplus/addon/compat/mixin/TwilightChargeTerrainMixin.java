// SPDX-License-Identifier: MIT
package dev.soulcatcherplus.addon.compat.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.soulcatcherplus.addon.compat.CompanionTerrain;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.GameRules;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = {"twilightforest.entity.ai.goal.ChargeAttackGoal"})
abstract class TwilightChargeTerrainMixin {
    @Shadow @Final private PathfinderMob charger;

    @WrapOperation(method = "tick",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/GameRules;getBoolean(Lnet/minecraft/world/level/GameRules$Key;)Z"))
    private boolean allowGriefing(GameRules rules, GameRules.Key<GameRules.BooleanValue> key, Operation<Boolean> original) {
        return (key != GameRules.RULE_MOBGRIEFING || !CompanionTerrain.isProtectedSoul(charger))
            && original.call(rules, key);
    }
}
