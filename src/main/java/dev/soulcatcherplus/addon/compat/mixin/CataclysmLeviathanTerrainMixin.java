// SPDX-License-Identifier: MIT
package dev.soulcatcherplus.addon.compat.mixin;

import dev.soulcatcherplus.addon.compat.CompanionTerrain;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = {
    "com.github.L_Ender.cataclysm.entity.AnimationMonster.BossMonsters.The_Leviathan.The_Leviathan_Entity",
    "com.github.L_Ender.cataclysm.entity.BossMonsters.The_Leviathan.The_Leviathan_Entity"
}, remap = false)
public abstract class CataclysmLeviathanTerrainMixin {
    @Inject(method = "blockbreak(DDD)V", at = @At("HEAD"), cancellable = true, require = 0)
    private void soulcatcherplus$keepTerrain(double x, double y, double z, CallbackInfo callback) {
        if (CompanionTerrain.protectsTerrain((Entity)(Object)this)) callback.cancel();
    }

    // Some releases can invoke these helpers even with mobGriefing denied.
    @Inject(method = {"blockbreak2()V", "chargeblockbreaking()V"}, at = @At("HEAD"),
        cancellable = true, require = 0)
    private void soulcatcherplus$keepTerrainDuringMovement(CallbackInfo callback) {
        if (CompanionTerrain.protectsTerrain((Entity)(Object)this)) callback.cancel();
    }
}
