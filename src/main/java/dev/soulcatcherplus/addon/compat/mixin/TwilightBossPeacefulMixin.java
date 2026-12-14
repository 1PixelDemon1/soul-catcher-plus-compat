// SPDX-License-Identifier: MIT
package dev.soulcatcherplus.addon.compat.mixin;

import dev.soulcatcherplus.companion.CompanionBrain;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.Difficulty;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = {
    "twilightforest.entity.boss.AlphaYeti",
    "twilightforest.entity.boss.Hydra",
    "twilightforest.entity.boss.KnightPhantom",
    "twilightforest.entity.boss.Lich",
    "twilightforest.entity.boss.Minoshroom",
    "twilightforest.entity.boss.Naga",
    "twilightforest.entity.boss.PlateauBoss",
    "twilightforest.entity.boss.SnowQueen",
    "twilightforest.entity.boss.UrGhast"
}, remap = false)
public abstract class TwilightBossPeacefulMixin {
    // Native boss overrides may restore a structure spawner before removing the boss.
    @Inject(method = {"checkDespawn()V", "m_6043_()V"}, at = @At("HEAD"),
        cancellable = true, remap = false, require = 0)
    private void soulcatcherplus$keepSoulBoss(CallbackInfo callback) {
        Mob boss = (Mob)(Object)this;
        if (boss.level().getDifficulty() == Difficulty.PEACEFUL && CompanionBrain.isSoul(boss)) {
            callback.cancel();
        }
    }
}
