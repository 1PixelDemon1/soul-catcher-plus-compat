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
    "com.github.L_Ender.cataclysm.entity.AnimationMonster.BossMonsters.The_Leviathan.Abyss_Blast_Entity",
    "com.github.L_Ender.cataclysm.entity.BossMonsters.The_Leviathan.Abyss_Blast_Entity",
    "com.github.L_Ender.cataclysm.entity.AnimationMonster.BossMonsters.The_Leviathan.Portal_Abyss_Blast_Entity",
    "com.github.L_Ender.cataclysm.entity.BossMonsters.The_Leviathan.Portal_Abyss_Blast_Entity"
}, remap = false)
public abstract class CataclysmLeviathanBeamsMixin {
    @Shadow(remap = false) public LivingEntity caster;

    // Cataclysm asks Forge about the beam entity rather than its caster.
    @Inject(method = "setCasterID(I)V", at = @At("RETURN"), require = 0)
    private void soulcatcherplus$rememberCaster(int casterId, CallbackInfo callback) {
        CompanionTerrain.protectAttack((Entity)(Object)this, caster);
    }
}
