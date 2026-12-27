package com.oleg.frostproof;

import com.mojang.serialization.Codec;
import com.oleg.frostproof.item.HandWarmerItem;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.StandingAndWallBlockItem;

public final class ModItems {
	public static final DataComponentType<Integer> WARMER_CHARGE = Registry.register(
		BuiltInRegistries.DATA_COMPONENT_TYPE,
		Frostproof.id("warmer_charge"),
		DataComponentType.<Integer>builder()
			.persistent(ExtraCodecs.NON_NEGATIVE_INT)
			.networkSynchronized(ByteBufCodecs.VAR_INT)
			.ignoreSwapAnimation()
			.build()
	);

	public static final DataComponentType<Boolean> WARMER_ACTIVE = Registry.register(
		BuiltInRegistries.DATA_COMPONENT_TYPE,
		Frostproof.id("warmer_active"),
		DataComponentType.<Boolean>builder()
			.persistent(Codec.BOOL)
			.networkSynchronized(ByteBufCodecs.BOOL)
			.ignoreSwapAnimation()
			.build()
	);

	public static final ResourceKey<Item> FROST_TORCH_KEY = ResourceKey.create(
		Registries.ITEM, Frostproof.id("frost_torch")
	);
	public static final ResourceKey<Item> HAND_WARMER_KEY = ResourceKey.create(
		Registries.ITEM, Frostproof.id("hand_warmer")
	);

	public static final Item FROST_TORCH = registerFrostTorch();

	public static final Item HAND_WARMER = Registry.register(
		BuiltInRegistries.ITEM,
		HAND_WARMER_KEY,
		new HandWarmerItem(
			new Item.Properties()
				.setId(HAND_WARMER_KEY)
				.stacksTo(1)
				.component(WARMER_CHARGE, HandWarmerItem.MAX_CHARGE)
				.component(WARMER_ACTIVE, false)
		)
	);

	private ModItems() {
	}

	private static Item registerFrostTorch() {
		StandingAndWallBlockItem item = new StandingAndWallBlockItem(
			ModBlocks.FROST_TORCH,
			ModBlocks.FROST_WALL_TORCH,
			Direction.DOWN,
			new Item.Properties().setId(FROST_TORCH_KEY).useBlockDescriptionPrefix()
		);
		item.registerBlocks(Item.BY_BLOCK, item);
		return Registry.register(BuiltInRegistries.ITEM, FROST_TORCH_KEY, item);
	}

	public static void register() {
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS)
			.register(output -> output.accept(FROST_TORCH));
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES)
			.register(output -> output.accept(HAND_WARMER));
	}
}
