// SPDX-License-Identifier: MIT
package dev.soulcatcherplus.addon.compat.mixin.client;

import dev.soulcatcherplus.companion.CompanionBrain;
import net.minecraft.client.audio.TickableSound;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "lykrast.meetyourfight.misc.BossMusic", remap = false)
public abstract class MeetYourFightBossMusicMixin extends TickableSound {
    @Shadow @Final private LivingEntity boss;

    protected MeetYourFightBossMusicMixin(SoundEvent sound, SoundCategory category) {
        super(sound, category);
    }

    @Override public boolean canPlaySound() {
        return !CompanionBrain.isSoul(boss);
    }

    @Inject(method = {"tick()V", "func_73660_a()V"}, at = @At("HEAD"), cancellable = true, remap = false)
    private void soulcatcherplus$stopCompanionMusic(CallbackInfo callback) {
        // Forge's spawn data can start this sound before the core syncs soul ownership.
        if (CompanionBrain.isSoul(boss)) {
            stop();
            callback.cancel();
        }
    }
}
