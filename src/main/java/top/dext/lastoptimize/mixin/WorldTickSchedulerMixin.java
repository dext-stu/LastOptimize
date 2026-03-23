package top.dext.lastoptimize.mixin;

import java.util.function.BiConsumer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.tick.OrderedTick;
import net.minecraft.world.tick.WorldTickScheduler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.dext.lastoptimize.config.ConfigManager;
import top.dext.lastoptimize.config.OptimizationTier;

@Mixin(WorldTickScheduler.class)
public abstract class WorldTickSchedulerMixin<T> {
    @Inject(method = "scheduleTick", at = @At("HEAD"), cancellable = true)
    private void lastoptimize$cancelScheduledWorldTicks(OrderedTick<T> tick, CallbackInfo ci) {
        if (ConfigManager.getTier().atLeast(OptimizationTier.PERFORMANCE)) {
            ci.cancel();
        }
    }

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void lastoptimize$cancelWorldTickExecution(long time, int maxTicks, BiConsumer<BlockPos, T> ticker, CallbackInfo ci) {
        if (ConfigManager.getTier().atLeast(OptimizationTier.PERFORMANCE)) {
            ci.cancel();
        }
    }
}
