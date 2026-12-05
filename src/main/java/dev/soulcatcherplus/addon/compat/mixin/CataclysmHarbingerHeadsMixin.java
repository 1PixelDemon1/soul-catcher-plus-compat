// SPDX-License-Identifier: MIT
package dev.soulcatcherplus.addon.compat.mixin;

import dev.soulcatcherplus.companion.CompanionBrain;
import dev.soulcatcherplus.pylon.PylonSouls;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = {
    "com.github.L_Ender.cataclysm.entity.AnimationMonster.BossMonsters.The_Harbinger_Entity",
    "com.github.L_Ender.cataclysm.entity.BossMonsters.The_Harbinger_Entity"
}, remap = false)
public abstract class CataclysmHarbingerHeadsMixin {
    @Shadow(remap = false) public abstract void setAlternativeTarget(int head, int targetId);

    @Inject(method = "getAlternativeTarget(I)I", at = @At("HEAD"), cancellable = true, require = 0)
    private void soulcatcherplus$useOrderedTarget(int head, CallbackInfoReturnable<Integer> callback) {
        Mob harbinger = (Mob)(Object)this;
        if (!harbinger.level().isClientSide && CompanionBrain.isSoul(harbinger)) {
            callback.setReturnValue(soulcatcherplus$orderedTargetId(harbinger));
        }
    }

    @Inject(method = {"customServerAiStep()V", "m_8024_()V"}, at = @At("RETURN"), require = 0)
    private void soulcatcherplus$syncOrderedHeads(CallbackInfo callback) {
        Mob harbinger = (Mob)(Object)this;
        if (!CompanionBrain.isSoul(harbinger)) return;
        int targetId = soulcatcherplus$orderedTargetId(harbinger);
        for (int head = 0; head < 3; head++) {
            setAlternativeTarget(head, targetId);
        }
    }

    @Unique
    private static int soulcatcherplus$orderedTargetId(Mob harbinger) {
        if (CompanionBrain.mode(harbinger) == CompanionBrain.Mode.WAIT) return 0;
        if (!PylonSouls.isPylon(harbinger)
                && harbinger.getServer().getPlayerList().getPlayer(CompanionBrain.owner(harbinger)) == null) return 0;
        LivingEntity target = harbinger.getTarget();
        return target != null && CompanionBrain.canAttack(harbinger, target) ? target.getId() : 0;
    }
}
