// SPDX-License-Identifier: MIT
package dev.soulcatcherplus.addon.compat.mixin;

import dev.soulcatcherplus.addon.compat.CompanionTerrain;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = {
    "com.github.L_Ender.cataclysm.entity.AnimationMonster.BossMonsters.The_Leviathan.Dimensional_Rift_Entity",
    "com.github.L_Ender.cataclysm.entity.BossMonsters.The_Leviathan.Dimensional_Rift_Entity"
}, remap = false)
public abstract class CataclysmLeviathanRiftMixin {
    @Shadow(remap = false) public abstract LivingEntity getOwner();

    @Inject(method = "setOwner(Lnet/minecraft/world/entity/LivingEntity;)V", at = @At("RETURN"), require = 0)
    private void soulcatcherplus$rememberOwner(LivingEntity owner, CallbackInfo callback) {
        CompanionTerrain.protectAttack((Entity)(Object)this, owner);
    }

    @Inject(method = "berserkBlockBreaking(III)V", at = @At("HEAD"), cancellable = true, require = 0)
    private void soulcatcherplus$keepTerrain(int x, int y, int z, CallbackInfo callback) {
        if (CompanionTerrain.protectsTerrain((Entity)(Object)this) || CompanionTerrain.protectsTerrain(getOwner())) {
            callback.cancel();
        }
    }
}
