// SPDX-License-Identifier: MIT
package dev.soulcatcherplus.addon.compat.mixin.client;

import dev.soulcatcherplus.companion.CompanionBrain;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "com.github.L_Ender.cataclysm.client.sound.BossMusicSound", remap = false)
public abstract class CataclysmBossSoundMixin extends AbstractTickableSoundInstance {
    @Unique private Entity soulcatcherplus$boss;

    protected CataclysmBossSoundMixin(SoundEvent event, SoundSource source, RandomSource random) {
        super(event, source, random);
    }

    @Inject(method = "<init>(Lnet/minecraft/sounds/SoundEvent;Lcom/github/L_Ender/cataclysm/entity/etc/Animation_Monsters;)V",
        at = @At("RETURN"), require = 0)
    private void soulcatcherplus$trackBoss(SoundEvent sound, @Coerce Entity boss, CallbackInfo callback) {
        soulcatcherplus$boss = boss;
    }

    @Inject(method = "setBoss(Lcom/github/L_Ender/cataclysm/entity/etc/Animation_Monsters;)V",
        at = @At("RETURN"), require = 0)
    private void soulcatcherplus$trackChangedBoss(@Coerce Entity boss, CallbackInfo callback) {
        soulcatcherplus$boss = boss;
    }

    @Inject(method = {"canPlaySound()Z", "m_7767_()Z"}, at = @At("HEAD"), cancellable = true, require = 0)
    private void soulcatcherplus$muteCompanionTrack(CallbackInfoReturnable<Boolean> callback) {
        if (soulcatcherplus$isCompanionTrack()) callback.setReturnValue(false);
    }

    @Unique
    private boolean soulcatcherplus$isCompanionTrack() {
        return soulcatcherplus$boss != null && CompanionBrain.isSoul(soulcatcherplus$boss);
    }

    @Redirect(method = {"tick()V", "m_7788_()V"}, at = @At(value = "INVOKE",
        target = "Lcom/github/L_Ender/cataclysm/entity/etc/Animation_Monsters;isAlive()Z"), require = 0)
    private boolean soulcatcherplus$releaseCompanionTrackOfficial(@Coerce Entity boss) {
        return soulcatcherplus$isAudibleBoss(boss);
    }

    @Redirect(method = {"tick()V", "m_7788_()V"}, at = @At(value = "INVOKE",
        target = "Lcom/github/L_Ender/cataclysm/entity/etc/Animation_Monsters;m_6084_()Z"), require = 0)
    private boolean soulcatcherplus$releaseCompanionTrackSrg(@Coerce Entity boss) {
        return soulcatcherplus$isAudibleBoss(boss);
    }

    @Unique
    private boolean soulcatcherplus$isAudibleBoss(Entity boss) {
        return !CompanionBrain.isSoul(boss) && boss.isAlive();
    }

    @Inject(method = {"tick()V", "m_7788_()V"}, at = @At("TAIL"), require = 0)
    private void soulcatcherplus$muteWhenOwnerArrives(CallbackInfo callback) {
        // Keep the native fade running so it also releases Cataclysm's shared track.
        if (soulcatcherplus$isCompanionTrack()) volume = 0;
    }
}
