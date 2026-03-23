package top.dext.lastoptimize.mixin;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.dext.lastoptimize.config.ConfigManager;
import top.dext.lastoptimize.config.OptimizationTier;

@Mixin(Entity.class)
public abstract class EntityCollisionMixin {
    @Inject(method = "isCollidable", at = @At("HEAD"), cancellable = true)
    private void lastoptimize$makeLivingNonCollidable(CallbackInfoReturnable<Boolean> cir) {
        Entity self = (Entity) (Object) this;
        if (ConfigManager.getTier().atLeast(OptimizationTier.NORMAL) && self instanceof LivingEntity && !(self instanceof PlayerEntity)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "isPushable", at = @At("HEAD"), cancellable = true)
    private void lastoptimize$makeLivingNonPushable(CallbackInfoReturnable<Boolean> cir) {
        Entity self = (Entity) (Object) this;
        if (ConfigManager.getTier().atLeast(OptimizationTier.NORMAL) && self instanceof LivingEntity && !(self instanceof PlayerEntity)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "collidesWith", at = @At("HEAD"), cancellable = true)
    private void lastoptimize$skipCollisionChecks(Entity other, CallbackInfoReturnable<Boolean> cir) {
        if (!ConfigManager.getTier().atLeast(OptimizationTier.NORMAL)) {
            return;
        }

        Entity self = (Entity) (Object) this;
        boolean selfDisabled = self instanceof LivingEntity && !(self instanceof PlayerEntity);
        boolean otherDisabled = other instanceof LivingEntity && !(other instanceof PlayerEntity);
        if (selfDisabled || otherDisabled) {
            cir.setReturnValue(false);
        }
    }
}
