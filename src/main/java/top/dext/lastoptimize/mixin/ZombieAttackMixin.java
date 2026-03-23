package top.dext.lastoptimize.mixin;

import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.ZombieEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.dext.lastoptimize.config.ConfigManager;
import top.dext.lastoptimize.config.OptimizationTier;

@Mixin(ZombieEntity.class)
public abstract class ZombieAttackMixin {
    @Inject(method = "tryAttack", at = @At("HEAD"), cancellable = true)
    private void lastoptimize$disableZombieAttack(Entity target, CallbackInfoReturnable<Boolean> cir) {
        if (ConfigManager.getTier().atLeast(OptimizationTier.NORMAL)) {
            cir.setReturnValue(false);
        }
    }
}
