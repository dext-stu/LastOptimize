package top.dext.lastoptimize.logic;

import java.util.ArrayList;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import top.dext.lastoptimize.config.ConfigManager;
import top.dext.lastoptimize.config.OptimizationTier;

public final class LastOptimizeServerController {
    private static final int STRICT_HOVER_Y = 96;

    public void onEndWorldTick(ServerWorld world) {
        ConfigManager.reloadIfChanged();
        OptimizationTier tier = ConfigManager.getTier();

        if (tier == OptimizationTier.LITE) {
            restoreStrictPlayers(world);
            restoreMobAi(world);
            return;
        }

        if (tier.atLeast(OptimizationTier.PERFORMANCE)) {
            world.setWeather(0, 0, false, false);
            forceNoon(world);
            stabilizePlayerVitals(world);
        } else {
            restoreStrictPlayers(world);
        }

        if (tier == OptimizationTier.STRICT) {
            clearNonPlayerEntities(world);
            stabilizePlayers(world);
            return;
        }

        processEntities(world, tier);
    }

    private void restoreMobAi(ServerWorld world) {
        for (Entity entity : world.iterateEntities()) {
            if (entity instanceof MobEntity mob) {
                if (mob.isAiDisabled()) {
                    mob.setAiDisabled(false);
                }
                if (mob.isSilent()) {
                    mob.setSilent(false);
                }
            }
        }
    }

    private void processEntities(ServerWorld world, OptimizationTier tier) {
        ArrayList<Entity> snapshot = new ArrayList<>();
        world.iterateEntities().forEach(snapshot::add);

        for (Entity entity : snapshot) {
            if (!entity.isAlive() || entity.isRemoved()) {
                continue;
            }

            if (entity instanceof ServerPlayerEntity) {
                continue;
            }

            if (entity instanceof ItemEntity itemEntity) {
                pushItemIntoInventory(world, itemEntity);
                continue;
            }

            if (!(entity instanceof MobEntity mob)) {
                continue;
            }

            if (tier.atLeast(OptimizationTier.PERFORMANCE)) {
                entity.discard();
                continue;
            }

            if (mob instanceof IronGolemEntity) {
                mob.discard();
                continue;
            }

            mob.setAiDisabled(true);
            mob.setSilent(true);
            mob.setTarget(null);
            mob.getNavigation().stop();

            if (!hasNearbyPlayer(world, mob, getServerCullDistance(tier))) {
                mob.discard();
                continue;
            }

            shoveMobSomewhereElse(world, mob);

            if (mob instanceof ZombieEntity) {
                applyZombieAuraDamage(world, mob);
            }
        }
    }

    private void clearNonPlayerEntities(ServerWorld world) {
        ArrayList<Entity> snapshot = new ArrayList<>();
        world.iterateEntities().forEach(snapshot::add);
        for (Entity entity : snapshot) {
            if (!(entity instanceof ServerPlayerEntity)) {
                entity.discard();
            }
        }
    }

    private void pushItemIntoInventory(ServerWorld world, ItemEntity itemEntity) {
        if (!ConfigManager.getTier().atLeast(OptimizationTier.NORMAL)) {
            return;
        }

        ServerPlayerEntity closest = getClosestPlayer(world, itemEntity, 8.0D);
        if (closest == null) {
            return;
        }

        ItemStack stack = itemEntity.getStack().copy();
        boolean accepted = closest.getInventory().insertStack(stack);
        if (accepted || stack.getCount() != itemEntity.getStack().getCount()) {
            itemEntity.setStack(stack);
            if (stack.isEmpty()) {
                itemEntity.discard();
            }
        }
    }

    private void shoveMobSomewhereElse(ServerWorld world, MobEntity mob) {
        if (mob.age % 4 != 0) {
            return;
        }

        double angle = ((mob.getId() * 31L) + world.getTime()) * 0.3141592653589793D;
        double stepLength = 0.72D + (mob.getId() & 3) * 0.16D;
        double nextX = mob.getX() + Math.cos(angle) * stepLength;
        double nextZ = mob.getZ() + Math.sin(angle) * stepLength;
        double nextY = mob.getY();
        BlockPos nextPos = BlockPos.ofFloored(nextX, nextY, nextZ);

        if (world.getBlockState(nextPos).blocksMovement()) {
            nextY += 1.15D;
        }

        float yaw = (float) Math.toDegrees(angle);
        mob.refreshPositionAndAngles(nextX, nextY, nextZ, yaw, mob.getPitch());
        mob.requestTeleport(nextX, nextY, nextZ);
        mob.setYaw(yaw);
        mob.setBodyYaw(mob.getYaw());
        mob.setHeadYaw(mob.getYaw());
        mob.setVelocity(0.0D, 0.0D, 0.0D);

        if (mob.isInsideWall() || mob.horizontalCollision || world.getBlockState(mob.getBlockPos()).blocksMovement()) {
            mob.requestTeleport(mob.getX(), mob.getY() + 1.35D, mob.getZ());
        }
    }

    private void applyZombieAuraDamage(ServerWorld world, MobEntity zombie) {
        if (world.getTime() % 10L != 0L) {
            return;
        }

        for (ServerPlayerEntity player : world.getPlayers()) {
            if (!player.isAlive() || player.isSpectator()) {
                continue;
            }
            if (player.squaredDistanceTo(zombie) <= 2.25D) {
                player.damage(world.getDamageSources().mobAttackNoAggro(zombie), 2.0F);
            }
        }
    }

    private boolean hasNearbyPlayer(ServerWorld world, Entity entity, double range) {
        return getClosestPlayer(world, entity, range) != null;
    }

    private ServerPlayerEntity getClosestPlayer(ServerWorld world, Entity entity, double range) {
        double bestDistance = range * range;
        ServerPlayerEntity best = null;
        for (ServerPlayerEntity player : world.getPlayers()) {
            if (!player.isAlive() || player.isSpectator()) {
                continue;
            }
            double distance = player.squaredDistanceTo(entity);
            if (distance <= bestDistance) {
                bestDistance = distance;
                best = player;
            }
        }
        return best;
    }

    private double getServerCullDistance(OptimizationTier tier) {
        return switch (tier) {
            case LITE -> 64.0D;
            case NORMAL -> 40.0D;
            case PERFORMANCE -> 24.0D;
            case STRICT -> 12.0D;
        };
    }

    private void forceNoon(ServerWorld world) {
        long day = world.getTimeOfDay() / 24000L;
        long noon = day * 24000L + 6000L;
        if (world.getTimeOfDay() != noon) {
            world.setTimeOfDay(noon);
        }
    }

    private void stabilizePlayerVitals(ServerWorld world) {
        for (ServerPlayerEntity player : world.getPlayers()) {
            player.getHungerManager().setFoodLevel(20);
            player.getHungerManager().setSaturationLevel(20.0F);
            player.getHungerManager().setExhaustion(0.0F);
            if (player.getHealth() < player.getMaxHealth()) {
                player.setHealth(player.getMaxHealth());
            }
        }
    }

    private void stabilizePlayers(ServerWorld world) {
        for (ServerPlayerEntity player : world.getPlayers()) {
            player.setNoGravity(true);
            player.setVelocity(0.0D, 0.0D, 0.0D);
            if (player.getY() < STRICT_HOVER_Y - 1 || player.isInsideWall()) {
                player.requestTeleport(player.getX(), STRICT_HOVER_Y, player.getZ());
                player.setVelocity(0.0D, 0.0D, 0.0D);
            }
        }
    }

    private void restoreStrictPlayers(ServerWorld world) {
        for (ServerPlayerEntity player : world.getPlayers()) {
            if (player.hasNoGravity()) {
                player.setNoGravity(false);
            }
        }
    }
}
