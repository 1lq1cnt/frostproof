package com.oleg.frostproof;

import com.oleg.frostproof.block.FrostTorchBlock;
import com.oleg.frostproof.block.FrostWallTorchBlock;
import java.util.function.Function;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;

public final class ModBlocks {
	public static final ResourceKey<Block> FROST_TORCH_KEY = ResourceKey.create(
		Registries.BLOCK, Frostproof.id("frost_torch")
	);
	public static final ResourceKey<Block> FROST_WALL_TORCH_KEY = ResourceKey.create(
		Registries.BLOCK, Frostproof.id("frost_wall_torch")
	);

	public static final Block FROST_TORCH = register(
		FROST_TORCH_KEY,
		FrostTorchBlock::new,
		BlockBehaviour.Properties.of()
			.noCollision()
			.instabreak()
			.lightLevel(state -> 14)
			.sound(BlockSoundSets.WOOD)
			.pushReaction(PushReaction.POPPED)
	);

	public static final Block FROST_WALL_TORCH = register(
		FROST_WALL_TORCH_KEY,
		FrostWallTorchBlock::new,
		BlockBehaviour.Properties.ofFullCopy(FROST_TORCH)
			.overrideLootTable(FROST_TORCH.getLootTable())
			.overrideDescription(FROST_TORCH.getDescriptionId())
	);

	private ModBlocks() {
	}

	private static Block register(
		ResourceKey<Block> key,
		Function<BlockBehaviour.Properties, Block> factory,
		BlockBehaviour.Properties properties
	) {
		return Registry.register(BuiltInRegistries.BLOCK, key, factory.apply(properties.setId(key)));
	}

	public static void register() {
		// Triggers static initialization of mod blocks.
	}
}
