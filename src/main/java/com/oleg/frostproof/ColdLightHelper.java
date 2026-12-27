package com.oleg.frostproof;

import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LightEngine;
import net.minecraft.world.phys.shapes.Shapes;

public final class ColdLightHelper {
	private static final int MAX_LIGHT = 15;
	private static final Direction[] DIRECTIONS = Direction.values();

	private ColdLightHelper() {
	}

	public static int getWarmBlockBrightness(LevelReader level, BlockPos pos, int threshold) {
		return getWarmBlockBrightness(level, pos, threshold, level.getBrightness(LightLayer.BLOCK, pos));
	}

	@SuppressWarnings("deprecation")
	public static int getWarmBlockBrightness(LevelReader level, BlockPos pos, int threshold, int raw) {
		if (raw <= threshold) {
			return raw;
		}

		int maxAtten = MAX_LIGHT - 1 - threshold;
		if (maxAtten < 0) {
			return raw;
		}

		LongArrayList[] buckets = new LongArrayList[maxAtten + 1];
		long originKey = pos.asLong();
		buckets[0] = new LongArrayList(1);
		buckets[0].add(originKey);

		Long2IntOpenHashMap bestDist = new Long2IntOpenHashMap();
		bestDist.defaultReturnValue(Integer.MAX_VALUE);
		bestDist.put(originKey, 0);

		BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
		BlockPos.MutableBlockPos nextCursor = new BlockPos.MutableBlockPos();
		boolean sawFrostTorch = false;
		int bestWarm = 0;

		for (int d = 0; d <= maxAtten; d++) {
			LongArrayList bucket = buckets[d];
			if (bucket == null) {
				continue;
			}
			for (int i = 0; i < bucket.size(); i++) {
				long packed = bucket.getLong(i);
				if (bestDist.get(packed) < d) {
					continue;
				}
				cursor.set(packed);
				BlockState state = level.getBlockState(cursor);

				if (isFrostTorch(state)) {
					if (state.getLightEmission() - d > threshold) {
						sawFrostTorch = true;
					}
				} else {
					int emission = state.getLightEmission();
					if (emission > 0) {
						int warm = emission - d;
						if (warm > bestWarm) {
							bestWarm = warm;
							if (bestWarm > threshold) {
								return bestWarm;
							}
						}
					}
				}

				int nextDist = d + Math.max(1, state.getLightDampening());
				if (nextDist > maxAtten) {
					continue;
				}

				int cx = cursor.getX();
				int cy = cursor.getY();
				int cz = cursor.getZ();
				for (Direction dir : DIRECTIONS) {
					int nx = cx + dir.getStepX();
					int ny = cy + dir.getStepY();
					int nz = cz + dir.getStepZ();
					if (!level.isInsideBuildHeight(ny)) {
						continue;
					}
					long nextPacked = BlockPos.asLong(nx, ny, nz);
					if (bestDist.get(nextPacked) <= nextDist) {
						continue;
					}
					if (!level.hasChunkAt(nx, nz)) {
						continue;
					}
					BlockState nextState = level.getBlockState(nextCursor.set(nx, ny, nz));
					if ((nextState.useShapeForLightOcclusion() || state.useShapeForLightOcclusion())
						&& Shapes.faceShapeOccludes(
							LightEngine.getOcclusionShape(nextState, dir.getOpposite()),
							LightEngine.getOcclusionShape(state, dir)
						)) {
						continue;
					}
					bestDist.put(nextPacked, nextDist);
					LongArrayList nextBucket = buckets[nextDist];
					if (nextBucket == null) {
						nextBucket = new LongArrayList();
						buckets[nextDist] = nextBucket;
					}
					nextBucket.add(nextPacked);
				}
			}
		}

		return sawFrostTorch ? bestWarm : raw;
	}

	private static boolean isFrostTorch(BlockState state) {
		return state.is(ModBlocks.FROST_TORCH) || state.is(ModBlocks.FROST_WALL_TORCH);
	}
}
