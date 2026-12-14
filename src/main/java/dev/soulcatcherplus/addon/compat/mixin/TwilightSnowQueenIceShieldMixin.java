// SPDX-License-Identifier: MIT
package dev.soulcatcherplus.addon.compat.mixin;

import dev.soulcatcherplus.companion.CompanionBrain;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraftforge.entity.PartEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "twilightforest.entity.boss.SnowQueenIceShield", remap = false)
public abstract class TwilightSnowQueenIceShieldMixin {
    @Inject(method = {"hurt(Lnet/minecraft/world/damagesource/DamageSource;F)Z", "m_6469_(Lnet/minecraft/world/damagesource/DamageSource;F)Z"},
        at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void soulcatcherplus$ignorePlayerHits(DamageSource source, float amount,
            CallbackInfoReturnable<Boolean> callback) {
        Entity queen = ((PartEntity<?>)(Object)this).getParent();
        if (source.getEntity() instanceof Player && CompanionBrain.isSoul(queen)) {
            callback.setReturnValue(false);
        }
    }
}
