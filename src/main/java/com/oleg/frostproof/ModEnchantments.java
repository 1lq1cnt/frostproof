package com.oleg.frostproof;

import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

public final class ModEnchantments {
	public static final ResourceKey<Enchantment> ICE_CLEATS = ResourceKey.create(
		Registries.ENCHANTMENT, Frostproof.id("ice_cleats")
	);

	private ModEnchantments() {
	}

	public static void bootstrap(BootstrapContext<Enchantment> context) {
		HolderGetter<Item> items = context.lookup(Registries.ITEM);
		context.register(
			ICE_CLEATS,
			Enchantment.enchantment(
				Enchantment.definition(
					items.getOrThrow(ItemTags.FOOT_ARMOR_ENCHANTABLE),
					5,
					1,
					Enchantment.constantCost(15),
					Enchantment.constantCost(50),
					2,
					EquipmentSlotGroup.FEET
				)
			).build(ICE_CLEATS.identifier())
		);
	}

	public static boolean hasIceCleats(LivingEntity entity) {
		return entity.level()
			.registryAccess()
			.lookup(Registries.ENCHANTMENT)
			.flatMap(registry -> registry.get(ICE_CLEATS))
			.map(holder -> EnchantmentHelper.getEnchantmentLevel(holder, entity) > 0)
			.orElse(false);
	}
}
