// SPDX-License-Identifier: MIT
package dev.soulcatcherplus.addon.compat.mixin.client;

import dev.soulcatcherplus.companion.CompanionBrain;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "L_Ender.cataclysm.ClientProxy", remap = false)
public abstract class CataclysmBossMusicMixin {
    @Shadow @Final public static Map<Integer, ? extends ISound> MONSTROSITY_SOUND_MAP;
    @Shadow @Final public static Map<Integer, ? extends ISound> GUARDIAN_SOUND_MAP;
    @Shadow @Final public static Map<Integer, ? extends ISound> IGNIS_SOUND_MAP;

    @Inject(method = "onEntityStatus(Lnet/minecraft/entity/Entity;B)V", at = @At("HEAD"),
        cancellable = true, remap = false, require = 0)
    private void soulcatcherplus$muteSoulBoss(Entity entity, byte status, CallbackInfo callback) {
        if (status != 67 || !CompanionBrain.isSoul(entity)) return;
        // A status received before the core's ownership packet can already have started the track.
        int id = entity.getId();
        soulcatcherplus$stop(MONSTROSITY_SOUND_MAP.remove(id));
        soulcatcherplus$stop(GUARDIAN_SOUND_MAP.remove(id));
        soulcatcherplus$stop(IGNIS_SOUND_MAP.remove(id));
        callback.cancel();
    }

    @Unique
    private static void soulcatcherplus$stop(ISound sound) {
        if (sound != null) Minecraft.getInstance().getSoundManager().stop(sound);
    }
}
