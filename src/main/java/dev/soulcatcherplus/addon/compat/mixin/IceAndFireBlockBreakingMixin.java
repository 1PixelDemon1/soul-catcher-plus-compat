// SPDX-License-Identifier: MIT
package dev.soulcatcherplus.addon.compat.mixin;

import dev.soulcatcherplus.addon.compat.IceAndFireCompat;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = {"com.iafabric.entity.EntitySeaSerpent", "com.iafabric.entity.EntityCyclops",
    "com.iafabric.entity.EntityDragonBase"})
public abstract class IceAndFireBlockBreakingMixin {
    @Inject(method = "breakBlock", at = @At("HEAD"), cancellable = true)
    private void soulcatcherplus$preserveBlocks(CallbackInfo callback) {
        if (IceAndFireCompat.isSoul((Entity)(Object)this)) callback.cancel();
    }
}
