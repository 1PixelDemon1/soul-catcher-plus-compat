// SPDX-License-Identifier: MIT
package dev.soulcatcherplus.addon.compat.mixin;

import dev.soulcatcherplus.companion.CompanionBrain;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "twilightforest.entity.boss.SnowQueenIceShield")
public abstract class TwilightSnowQueenIceShieldMixin {
    @Inject(method = "hurt",
        at = @At("HEAD"), cancellable = true, require = 0)
    private void soulcatcherplus$ignorePlayerHits(DamageSource source, float amount,
            CallbackInfoReturnable<Boolean> callback) {
        Entity queen = ((twilightforest.entity.TFPart<?>)(Object)this).getParent();
        if (source.getEntity() instanceof Player && CompanionBrain.isSoul(queen)) {
            callback.setReturnValue(false);
        }
    }
}
