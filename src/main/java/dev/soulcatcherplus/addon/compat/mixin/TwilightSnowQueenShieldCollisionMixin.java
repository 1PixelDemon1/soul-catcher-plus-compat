// SPDX-License-Identifier: MIT
package dev.soulcatcherplus.addon.compat.mixin;

import dev.soulcatcherplus.companion.CompanionBrain;
import net.minecraft.entity.Entity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "twilightforest.entity.boss.SnowQueenEntity", remap = false)
public abstract class TwilightSnowQueenShieldCollisionMixin {
    @Inject(method = "applyShieldCollision(Lnet/minecraft/entity/Entity;Lnet/minecraft/entity/Entity;)V",
        at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void soulcatcherplus$passThroughAllies(Entity shield, Entity target, CallbackInfo callback) {
        MobEntity queen = (MobEntity)(Object)this;
        if (CompanionBrain.isSoul(queen) && (target instanceof PlayerEntity || CompanionBrain.isSoul(target)
                || CompanionBrain.allied(queen, target))) {
            callback.cancel();
        }
    }
}
