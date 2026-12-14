// SPDX-License-Identifier: MIT
package dev.soulcatcherplus.addon.compat.mixin;

import dev.soulcatcherplus.companion.CompanionBrain;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.DamageSource;
import net.minecraftforge.entity.PartEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "twilightforest.entity.boss.SnowQueenIceShieldEntity", remap = false)
public abstract class TwilightSnowQueenIceShieldMixin {
    @Inject(method = {"hurt(Lnet/minecraft/util/DamageSource;F)Z", "func_70097_a(Lnet/minecraft/util/DamageSource;F)Z"},
        at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void soulcatcherplus$ignorePlayerHits(DamageSource source, float amount,
            CallbackInfoReturnable<Boolean> callback) {
        Entity queen = ((PartEntity<?>)(Object)this).getParent();
        if (source.getEntity() instanceof PlayerEntity && CompanionBrain.isSoul(queen)) {
            callback.setReturnValue(false);
        }
    }
}
