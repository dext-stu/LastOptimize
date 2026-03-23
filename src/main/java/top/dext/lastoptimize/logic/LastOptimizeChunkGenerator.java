package top.dext.lastoptimize.logic;

import java.util.Collections;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.Heightmap;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkStatus;
import top.dext.lastoptimize.config.OptimizationTier;

public final class LastOptimizeChunkGenerator {
    private LastOptimizeChunkGenerator() {
    }

    public static void generateOptimizedTerrain(Chunk chunk, long seed, OptimizationTier tier) {
        chunk.setStructureStarts(Collections.emptyMap());
        chunk.setStructureReferences(Collections.emptyMap());

        if (tier == OptimizationTier.STRICT) {
            fillStrict(chunk);
        } else if (tier == OptimizationTier.PERFORMANCE) {
            fillPerformance(chunk, seed);
        }

        Heightmap.populateHeightmaps(chunk, ChunkStatus.NOISE.getHeightmapTypes());
        chunk.refreshSurfaceY();
        chunk.setNeedsSaving(true);
    }

    private static void fillStrict(Chunk chunk) {
        BlockPos.Mutable mutable = new BlockPos.Mutable();
        ChunkPos chunkPos = chunk.getPos();
        int startX = chunkPos.getStartX();
        int startZ = chunkPos.getStartZ();
        int bottomY = chunk.getBottomY();
        int topY = bottomY + chunk.getHeight();

        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                for (int y = bottomY; y < topY; y++) {
                    mutable.set(startX + x, y, startZ + z);
                    chunk.setBlockState(mutable, Blocks.AIR.getDefaultState(), false);
                }
            }
        }
    }

    private static void fillPerformance(Chunk chunk, long seed) {
        BlockPos.Mutable mutable = new BlockPos.Mutable();
        ChunkPos chunkPos = chunk.getPos();
        int startX = chunkPos.getStartX();
        int startZ = chunkPos.getStartZ();
        int bottomY = chunk.getBottomY();
        int topY = bottomY + chunk.getHeight();

        for (int localX = 0; localX < 16; localX++) {
            for (int localZ = 0; localZ < 16; localZ++) {
                int worldX = startX + localX;
                int worldZ = startZ + localZ;
                int surfaceY = cheapSurfaceY(seed, worldX, worldZ, bottomY, topY);

                for (int y = bottomY; y < topY; y++) {
                    BlockState state = chooseCheapState(y, bottomY, surfaceY);
                    mutable.set(worldX, y, worldZ);
                    chunk.setBlockState(mutable, state, false);
                }

                if (localX >= 3 && localX <= 12 && localZ >= 3 && localZ <= 12 && shouldPlaceTree(seed, worldX, worldZ)) {
                    placeTree(chunk, mutable, worldX, surfaceY + 1, worldZ, topY);
                }
            }
        }
    }

    private static int cheapSurfaceY(long seed, int x, int z, int bottomY, int topY) {
        double seedPhaseA = ((seed >>> 16) & 1023L) * 0.0008D;
        double seedPhaseB = ((seed >>> 32) & 1023L) * 0.0006D;
        double rolling =
            Math.sin((x * 0.031D) + seedPhaseA) * 3.2D +
            Math.cos((z * 0.029D) - seedPhaseB) * 3.0D +
            Math.sin(((x + z) * 0.017D) + seedPhaseA * 0.5D) * 2.4D +
            Math.cos(((x - z) * 0.013D) - seedPhaseB * 0.5D) * 1.8D;
        int surface = 63 + (int) Math.round(rolling);
        return Math.max(bottomY + 3, Math.min(topY - 8, surface));
    }

    private static BlockState chooseCheapState(int y, int bottomY, int surfaceY) {
        if (y == bottomY) {
            return Blocks.BEDROCK.getDefaultState();
        }
        if (y < surfaceY - 3) {
            return Blocks.STONE.getDefaultState();
        }
        if (y < surfaceY) {
            return Blocks.DIRT.getDefaultState();
        }
        if (y == surfaceY) {
            return Blocks.GRASS_BLOCK.getDefaultState();
        }
        return Blocks.AIR.getDefaultState();
    }

    private static boolean shouldPlaceTree(long seed, int x, int z) {
        long hash = seed ^ (x * 341873128712L) ^ (z * 132897987541L);
        return Math.floorMod(hash, 71L) == 0L;
    }

    private static void placeTree(Chunk chunk, BlockPos.Mutable mutable, int x, int y, int z, int topY) {
        if (y + 3 >= topY) {
            return;
        }

        for (int trunkY = 0; trunkY < 3; trunkY++) {
            mutable.set(x, y + trunkY, z);
            chunk.setBlockState(mutable, Blocks.OAK_LOG.getDefaultState(), false);
        }

        mutable.set(x, y + 3, z);
        chunk.setBlockState(mutable, Blocks.OAK_LEAVES.getDefaultState(), false);
    }
}
