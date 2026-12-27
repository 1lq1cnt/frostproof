package com.oleg.frostproof.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.TorchBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public class FrostTorchBlock extends TorchBlock {
	public FrostTorchBlock(BlockBehaviour.Properties properties) {
		super(ParticleTypes.SOUL_FIRE_FLAME, properties);
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		double x = pos.getX() + 0.5;
		double y = pos.getY() + 0.7;
		double z = pos.getZ() + 0.5;
		level.addParticle(this.flameParticle, x, y, z, 0.0, 0.0, 0.0);
		if (random.nextInt(3) == 0) {
			level.addParticle(
				ParticleTypes.SNOWFLAKE,
				x,
				y + 0.08,
				z,
				(random.nextDouble() - 0.5) * 0.015,
				0.01,
				(random.nextDouble() - 0.5) * 0.015
			);
		}
	}
}
