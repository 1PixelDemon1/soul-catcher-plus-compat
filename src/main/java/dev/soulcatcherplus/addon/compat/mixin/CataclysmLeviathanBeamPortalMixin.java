// SPDX-License-Identifier: MIT
package dev.soulcatcherplus.addon.compat.mixin;

import dev.soulcatcherplus.addon.compat.CompanionTerrain;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = {
    "com.github.L_Ender.cataclysm.entity.AnimationMonster.BossMonsters.The_Leviathan.Abyss_Blast_Portal_Entity",
    "com.github.L_Ender.cataclysm.entity.BossMonsters.The_Leviathan.Abyss_Blast_Portal_Entity"
}, remap = false)
public abstract class CataclysmLeviathanBeamPortalMixin {
    @Inject(method = "setCaster(Lnet/minecraft/world/entity/LivingEntity;)V", at = @At("RETURN"), require = 0)
    private void soulcatcherplus$rememberCaster(LivingEntity caster, CallbackInfo callback) {
        CompanionTerrain.protectAttack((Entity)(Object)this, caster);
    }

    // The portal can still fire after the caster disappears or the chunk reloads.
    @ModifyArg(method = {"tick()V", "m_8119_()V"}, at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/Level;m_7967_(Lnet/minecraft/world/entity/Entity;)Z"),
        index = 0, require = 0)
    private Entity soulcatcherplus$markPortalBeamSrg(Entity beam) {
        CompanionTerrain.protectAttack(beam, (Entity)(Object)this);
        return beam;
    }

    @ModifyArg(method = {"tick()V", "m_8119_()V"}, at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"),
        index = 0, require = 0)
    private Entity soulcatcherplus$markPortalBeamNamed(Entity beam) {
        CompanionTerrain.protectAttack(beam, (Entity)(Object)this);
        return beam;
    }
}
