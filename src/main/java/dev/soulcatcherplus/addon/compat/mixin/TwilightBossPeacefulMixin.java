// SPDX-License-Identifier: MIT
package dev.soulcatcherplus.addon.compat.mixin;

import dev.soulcatcherplus.companion.CompanionBrain;
import net.minecraft.entity.MobEntity;
import net.minecraft.world.Difficulty;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = {
    "twilightforest.entity.boss.AlphaYetiEntity",
    "twilightforest.entity.boss.HydraEntity",
    "twilightforest.entity.boss.KnightPhantomEntity",
    "twilightforest.entity.boss.LichEntity",
    "twilightforest.entity.boss.MinoshroomEntity",
    "twilightforest.entity.boss.NagaEntity",
    "twilightforest.entity.boss.PlateauBossEntity",
    "twilightforest.entity.boss.SnowQueenEntity",
    "twilightforest.entity.boss.UrGhastEntity"
}, remap = false)
public abstract class TwilightBossPeacefulMixin {
    // Native boss overrides may restore a structure spawner before removing the boss.
    @Inject(method = {"checkDespawn()V", "func_70623_bb()V"}, at = @At("HEAD"),
        cancellable = true, remap = false, require = 0)
    private void soulcatcherplus$keepSoulBoss(CallbackInfo callback) {
        MobEntity boss = (MobEntity)(Object)this;
        if (boss.level.getDifficulty() == Difficulty.PEACEFUL && CompanionBrain.isSoul(boss)) {
            callback.cancel();
        }
    }
}
