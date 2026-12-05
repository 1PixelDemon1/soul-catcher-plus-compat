// SPDX-License-Identifier: MIT
package dev.soulcatcherplus.addon.compat.mixin.client;

import dev.soulcatcherplus.companion.CompanionBrain;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "lykrast.meetyourfight.misc.BossMusic", remap = false)
public abstract class MeetYourFightBossMusicMixin extends AbstractTickableSoundInstance {
    @Shadow @Final private LivingEntity boss;

    protected MeetYourFightBossMusicMixin(SoundEvent sound, SoundSource category) {
        super(sound, category, net.minecraft.util.RandomSource.create());
    }

    @Override public boolean canPlaySound() {
        return !CompanionBrain.isSoul(boss);
    }

    @Inject(method = {"tick()V", "m_7788_()V"}, at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void soulcatcherplus$stopCompanionMusic(CallbackInfo callback) {
        // Forge's spawn data can start this sound before the core syncs soul ownership.
        if (CompanionBrain.isSoul(boss)) {
            stop();
            callback.cancel();
        }
    }
}
