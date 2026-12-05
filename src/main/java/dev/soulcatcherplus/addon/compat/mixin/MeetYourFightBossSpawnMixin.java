// SPDX-License-Identifier: MIT
package dev.soulcatcherplus.addon.compat.mixin;

import dev.soulcatcherplus.companion.CompanionBrain;
import net.minecraft.world.entity.Entity;
import net.minecraft.network.FriendlyByteBuf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = {
    "lykrast.meetyourfight.entity.BossEntity",
    "lykrast.meetyourfight.entity.BossFlyingEntity"
}, remap = false)
public abstract class MeetYourFightBossSpawnMixin {
    @Unique private static final int soulcatcherplus$MUTE_MUSIC = 0x5343504D;

    @Inject(method = "writeSpawnData(Lnet/minecraft/network/FriendlyByteBuf;)V", at = @At("TAIL"), remap = false, require = 0)
    private void soulcatcherplus$writeMuteMarker(FriendlyByteBuf buffer, CallbackInfo callback) {
        if (CompanionBrain.isSoul((Entity)(Object)this)) buffer.writeInt(soulcatcherplus$MUTE_MUSIC);
    }

    // The verified Forge readers only start music. The marker is available before ownership sync.
    @Inject(method = "readSpawnData(Lnet/minecraft/network/FriendlyByteBuf;)V", at = @At("HEAD"),
        cancellable = true, remap = false, require = 0)
    private void soulcatcherplus$skipSpawnMusic(FriendlyByteBuf buffer, CallbackInfo callback) {
        if (buffer.readableBytes() >= Integer.BYTES
                && buffer.getInt(buffer.writerIndex() - Integer.BYTES) == soulcatcherplus$MUTE_MUSIC) {
            callback.cancel();
        }
    }
}
