package top.dext.lastoptimize.mixin;

import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.dext.lastoptimize.config.ConfigManager;
import top.dext.lastoptimize.config.OptimizationTier;

@Mixin(ServerWorld.class)
public abstract class ServerWorldSpawnMixin {
    @Inject(method = "spawnEntity", at = @At("HEAD"), cancellable = true)
    private void lastoptimize$trimSpawns(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        OptimizationTier tier = ConfigManager.getTier();
        if (entity instanceof PlayerEntity) {
            return;
        }

        if (tier == OptimizationTier.STRICT) {
            entity.discard();
            cir.setReturnValue(false);
            return;
        }

        if (tier.atLeast(OptimizationTier.PERFORMANCE) && entity instanceof MobEntity) {
            entity.discard();
            cir.setReturnValue(false);
            return;
        }

        if (tier.atLeast(OptimizationTier.NORMAL) && entity instanceof IronGolemEntity) {
            entity.discard();
            cir.setReturnValue(false);
        }
    }
}
