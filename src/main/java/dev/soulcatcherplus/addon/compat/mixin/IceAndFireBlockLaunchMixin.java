// SPDX-License-Identifier: MIT
package dev.soulcatcherplus.addon.compat.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.soulcatcherplus.addon.compat.IceAndFireCompat;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "com.iafabric.entity.util.BlockLaunchExplosion")
abstract class IceAndFireBlockLaunchMixin {
    @Shadow @Final private Mob exploder;

    // The native explosion has already dealt damage. Only suppress the falling-block pass.
    @ModifyExpressionValue(method = "explode", at = @At(value = "FIELD",
        target = "Lcom/iafabric/entity/util/BlockLaunchExplosion;destroy:Z"))
    private boolean allowBlockLaunch(boolean destroy) {
        return destroy && !IceAndFireCompat.isSoul(exploder);
    }
}
