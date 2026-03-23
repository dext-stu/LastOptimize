package top.dext.lastoptimize.mixin;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.dext.lastoptimize.config.ConfigManager;
import top.dext.lastoptimize.config.OptimizationTier;

@Mixin(AbstractBlock.AbstractBlockState.class)
public abstract class AbstractBlockStateRedstoneMixin {
    @Inject(method = "emitsRedstonePower", at = @At("HEAD"), cancellable = true)
    private void lastoptimize$disableRedstoneEmission(CallbackInfoReturnable<Boolean> cir) {
        if (ConfigManager.getTier().atLeast(OptimizationTier.NORMAL)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "getWeakRedstonePower", at = @At("HEAD"), cancellable = true)
    private void lastoptimize$zeroWeakPower(BlockView world, BlockPos pos, Direction direction, CallbackInfoReturnable<Integer> cir) {
        if (ConfigManager.getTier().atLeast(OptimizationTier.NORMAL)) {
            cir.setReturnValue(0);
        }
    }

    @Inject(method = "getStrongRedstonePower", at = @At("HEAD"), cancellable = true)
    private void lastoptimize$zeroStrongPower(BlockView world, BlockPos pos, Direction direction, CallbackInfoReturnable<Integer> cir) {
        if (ConfigManager.getTier().atLeast(OptimizationTier.NORMAL)) {
            cir.setReturnValue(0);
        }
    }

    @Inject(method = "hasComparatorOutput", at = @At("HEAD"), cancellable = true)
    private void lastoptimize$disableComparatorOutput(CallbackInfoReturnable<Boolean> cir) {
        if (ConfigManager.getTier().atLeast(OptimizationTier.NORMAL)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "getComparatorOutput", at = @At("HEAD"), cancellable = true)
    private void lastoptimize$zeroComparatorOutput(World world, BlockPos pos, CallbackInfoReturnable<Integer> cir) {
        if (ConfigManager.getTier().atLeast(OptimizationTier.NORMAL)) {
            cir.setReturnValue(0);
        }
    }

    @Inject(method = "hasRandomTicks", at = @At("HEAD"), cancellable = true)
    private void lastoptimize$disableRandomTicks(CallbackInfoReturnable<Boolean> cir) {
        if (ConfigManager.getTier().atLeast(OptimizationTier.NORMAL)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "randomTick", at = @At("HEAD"), cancellable = true)
    private void lastoptimize$cancelRandomTick(net.minecraft.server.world.ServerWorld world, BlockPos pos, net.minecraft.util.math.random.Random random, CallbackInfo ci) {
        if (ConfigManager.getTier().atLeast(OptimizationTier.NORMAL)) {
            ci.cancel();
        }
    }

    @Inject(method = "scheduledTick", at = @At("HEAD"), cancellable = true)
    private void lastoptimize$cancelScheduledTick(net.minecraft.server.world.ServerWorld world, BlockPos pos, net.minecraft.util.math.random.Random random, CallbackInfo ci) {
        if (ConfigManager.getTier().atLeast(OptimizationTier.PERFORMANCE)) {
            ci.cancel();
        }
    }

    @Inject(method = "neighborUpdate", at = @At("HEAD"), cancellable = true)
    private void lastoptimize$cancelNeighborUpdate(World world, BlockPos pos, net.minecraft.block.Block sourceBlock, BlockPos sourcePos, boolean notify, CallbackInfo ci) {
        if (ConfigManager.getTier().atLeast(OptimizationTier.PERFORMANCE)) {
            ci.cancel();
        }
    }

    @Inject(method = "prepare(Lnet/minecraft/world/WorldAccess;Lnet/minecraft/util/math/BlockPos;II)V", at = @At("HEAD"), cancellable = true)
    private void lastoptimize$cancelPrepare(WorldAccess world, BlockPos pos, int flags, int maxUpdateDepth, CallbackInfo ci) {
        if (ConfigManager.getTier().atLeast(OptimizationTier.PERFORMANCE)) {
            ci.cancel();
        }
    }

    @Inject(method = "getStateForNeighborUpdate", at = @At("HEAD"), cancellable = true)
    private void lastoptimize$skipNeighborStateUpdate(Direction direction, BlockState neighborState, WorldAccess world, BlockPos pos, BlockPos neighborPos, CallbackInfoReturnable<BlockState> cir) {
        if (ConfigManager.getTier().atLeast(OptimizationTier.PERFORMANCE)) {
            cir.setReturnValue((BlockState) (Object) this);
        }
    }
}
