// SPDX-License-Identifier: MIT
package dev.soulcatcherplus.addon.compat.mixin;

import dev.soulcatcherplus.companion.CompanionBrain;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "twilightforest.entity.boss.SnowQueen", remap = false)
public abstract class TwilightSnowQueenShieldCollisionMixin {
    @Inject(method = "applyShieldCollision(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity;)V",
        at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void soulcatcherplus$passThroughAllies(Entity shield, Entity target, CallbackInfo callback) {
        Mob queen = (Mob)(Object)this;
        if (CompanionBrain.isSoul(queen) && (target instanceof Player || CompanionBrain.isSoul(target)
                || CompanionBrain.allied(queen, target))) {
            callback.cancel();
        }
    }
}
