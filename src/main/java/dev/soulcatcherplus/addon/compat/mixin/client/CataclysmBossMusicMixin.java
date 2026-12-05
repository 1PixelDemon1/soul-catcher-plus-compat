// SPDX-License-Identifier: MIT
package dev.soulcatcherplus.addon.compat.mixin.client;

import dev.soulcatcherplus.companion.CompanionBrain;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.github.L_Ender.cataclysm.client.sound.BossMusicPlayer", remap = false)
public abstract class CataclysmBossMusicMixin {
    @Inject(method = "playBossMusic(Lcom/github/L_Ender/cataclysm/entity/etc/Animation_Monsters;)V",
        at = @At("HEAD"), cancellable = true, require = 0)
    private static void soulcatcherplus$muteSoulBoss(@Coerce Entity boss, CallbackInfo callback) {
        if (CompanionBrain.isSoul(boss)) callback.cancel();
    }
}
