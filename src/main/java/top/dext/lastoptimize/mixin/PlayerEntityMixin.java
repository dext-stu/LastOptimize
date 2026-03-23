package top.dext.lastoptimize.mixin;

import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.dext.lastoptimize.config.ConfigManager;
import top.dext.lastoptimize.config.OptimizationTier;

@Mixin(PlayerEntity.class)
public abstract class PlayerEntityMixin {
    @Inject(method = "damage", at = @At("HEAD"), cancellable = true)
    private void lastoptimize$disablePlayerDamage(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (ConfigManager.getTier().atLeast(OptimizationTier.PERFORMANCE)) {
            cir.setReturnValue(false);
        }
    }
}
