// SPDX-License-Identifier: MIT
package dev.soulcatcherplus.addon.compat.mixin;

import dev.soulcatcherplus.addon.compat.TwilightForestCompat;
import java.util.List;
import java.util.stream.Collectors;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import twilightforest.entity.boss.Lich;

@Pseudo
@Mixin(targets = "twilightforest.entity.monster.LichMinion")
public abstract class TwilightLichMinionSearchMixin {
    @Redirect(method = "findNewMaster()V", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/Level;getEntitiesOfClass(Ljava/lang/Class;Lnet/minecraft/world/phys/AABB;)Ljava/util/List;"), require = 0)
    private List<Lich> soulcatcherplus$masters(Level world, Class<Lich> type, AABB bounds) {
        return world.getEntitiesOfClass(type, bounds).stream()
            .filter(candidate -> TwilightForestCompat.allowsMaster((Mob)(Object)this, candidate)).collect(Collectors.toList());
    }
}
