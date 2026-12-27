// SPDX-License-Identifier: MIT
package dev.soulcatcherplus.addon.compat.mixin;

import com.iafabric.entity.EntityMyrmexWorker;
import dev.soulcatcherplus.addon.compat.IceAndFireCompat;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "com.iafabric.entity.ai.MyrmexAIForage")
abstract class IceAndFireForageMixin {
    @Shadow @Final private EntityMyrmexWorker myrmex;

    // Harvesting also awards drops. Stop the goal before either side effect.
    @Inject(method = "canUse", at = @At("HEAD"), cancellable = true)
    private void preventHarvest(CallbackInfoReturnable<Boolean> ci) {
        if (IceAndFireCompat.isSoul(myrmex)) ci.setReturnValue(false);
    }
}
