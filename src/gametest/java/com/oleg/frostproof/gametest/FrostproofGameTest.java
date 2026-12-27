package com.oleg.frostproof.gametest;

import com.oleg.frostproof.Frostproof;
import com.oleg.frostproof.ModBlocks;
import com.oleg.frostproof.ModEnchantments;
import com.oleg.frostproof.ModItems;
import com.oleg.frostproof.item.HandWarmerItem;
import java.util.List;
import java.util.Optional;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CrackingIceBlock;
import net.minecraft.world.level.block.SpeleothemBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.SpeleothemThickness;

public class FrostproofGameTest {
	@GameTest(maxTicks = 100)
	public void frostTorchLightAndNoMelt(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();

		helper.assertTrue(
			ModBlocks.FROST_TORCH.defaultBlockState().is(BlockTags.WASHED_AWAY_BY_FLUIDS),
			"FROST_TORCH must be in WASHED_AWAY_BY_FLUIDS"
		);
		helper.assertTrue(
			ModBlocks.FROST_WALL_TORCH.defaultBlockState().is(BlockTags.WASHED_AWAY_BY_FLUIDS),
			"FROST_WALL_TORCH must be in WASHED_AWAY_BY_FLUIDS"
		);
		helper.assertTrue(
			ModBlocks.FROST_TORCH.defaultBlockState().is(BlockTags.WALL_POST_OVERRIDE),
			"FROST_TORCH must be in WALL_POST_OVERRIDE"
		);

		BlockPos frostTorchPos = new BlockPos(2, 2, 1);
		BlockPos frostIcePos = new BlockPos(3, 2, 1);
		BlockPos frostSnowPos = new BlockPos(2, 2, 2);
		BlockPos frostIcicleCeiling = new BlockPos(1, 4, 1);
		BlockPos frostIcicleBase = new BlockPos(1, 3, 1);
		BlockPos frostIcicleTip = new BlockPos(1, 2, 1);

		helper.setBlock(frostTorchPos.below(), Blocks.STONE);
		helper.setBlock(frostIcePos.below(), Blocks.STONE);
		helper.setBlock(frostSnowPos.below(), Blocks.STONE);
		helper.setBlock(frostIcicleCeiling, Blocks.STONE);

		helper.setBlock(frostTorchPos, ModBlocks.FROST_TORCH);
		helper.setBlock(frostIcePos, Blocks.ICE);
		helper.setBlock(frostSnowPos, Blocks.SNOW);
		placeHangingIcicle(helper, frostIcicleBase, frostIcicleTip);

		BlockPos coexistTorchPos = frostIcePos.east();
		BlockPos vanillaTorchPos = new BlockPos(6, 2, 6);
		BlockPos vanillaIcePos = new BlockPos(5, 2, 6);
		BlockPos vanillaIcicleCeiling = new BlockPos(6, 4, 5);
		BlockPos vanillaIcicleBase = new BlockPos(6, 3, 5);
		BlockPos vanillaIcicleTip = new BlockPos(6, 2, 5);

		helper.startSequence()
			.thenWaitUntil(() -> {
				helper.assertValueEqual(blockLight(helper, level, frostTorchPos), 14, "frost torch block light");
				helper.assertTrue(blockLight(helper, level, frostIcePos) >= 11, "frost ice should receive block light >= 11");
				helper.assertTrue(blockLight(helper, level, frostSnowPos) >= 12, "frost snow should receive block light >= 12");
				helper.assertTrue(blockLight(helper, level, frostIcicleTip) >= 5, "frost icicle should receive block light >= 5");
			})
			.thenExecute(() -> {
				helper.assertValueEqual(blockLight(helper, level, frostTorchPos), 14, "frost torch light level");
				helper.randomTick(frostIcePos);
				helper.randomTick(frostSnowPos);
				helper.randomTick(frostIcicleTip);

				helper.assertBlockPresent(Blocks.ICE, frostIcePos);
				helper.assertBlockPresent(Blocks.SNOW, frostSnowPos);
				helper.assertBlockPresent(Blocks.ICICLE, frostIcicleTip);

				BlockPos glowstonePos = frostSnowPos.below();
				helper.setBlock(glowstonePos.below(), Blocks.STONE);
				helper.setBlock(glowstonePos.north(), Blocks.STONE);
				helper.setBlock(glowstonePos.south(), Blocks.STONE);
				helper.setBlock(glowstonePos.west(), Blocks.STONE);
				helper.setBlock(glowstonePos.east(), Blocks.STONE);
				helper.setBlock(glowstonePos, Blocks.GLOWSTONE);
			})
			.thenIdle(2)
			.thenExecute(() -> {
				helper.assertTrue(blockLight(helper, level, frostSnowPos) >= 12, "frost snow should still receive block light >= 12");
				helper.randomTick(frostSnowPos);
				helper.assertBlockPresent(Blocks.SNOW, frostSnowPos);

				helper.setBlock(coexistTorchPos.below(), Blocks.STONE);
				helper.setBlock(coexistTorchPos, Blocks.TORCH);

				helper.setBlock(vanillaTorchPos.below(), Blocks.STONE);
				helper.setBlock(vanillaIcePos.below(), Blocks.STONE);
				helper.setBlock(vanillaIcicleCeiling, Blocks.STONE);
				helper.setBlock(vanillaTorchPos, Blocks.TORCH);
				helper.setBlock(vanillaIcePos, Blocks.ICE);
				placeHangingIcicle(helper, vanillaIcicleBase, vanillaIcicleTip);
			})
			.thenWaitUntil(() -> {
				helper.assertValueEqual(blockLight(helper, level, coexistTorchPos), 14, "coexisting vanilla torch block light");
				helper.assertValueEqual(blockLight(helper, level, vanillaTorchPos), 14, "vanilla torch block light");
				helper.assertTrue(blockLight(helper, level, vanillaIcePos) >= 11, "vanilla ice should receive block light >= 11");
				helper.assertTrue(blockLight(helper, level, vanillaIcicleTip) >= 5, "vanilla icicle should receive block light >= 5");
			})
			.thenExecute(() -> {
				helper.randomTick(frostIcePos);
				helper.assertBlockPresent(Blocks.WATER, frostIcePos);

				helper.randomTick(vanillaIcePos);
				helper.randomTick(vanillaIcicleTip);

				helper.assertBlockPresent(Blocks.WATER, vanillaIcePos);
				helper.assertBlockNotPresent(Blocks.ICICLE, vanillaIcicleTip);
			})
			.thenSucceed();
	}

	@GameTest
	public void handWarmerWarmingAndRefuel(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		Player player = helper.makeMockPlayer(GameType.SURVIVAL);

		ItemStack warmer = new ItemStack(ModItems.HAND_WARMER);
		HandWarmerItem.setCharge(warmer, HandWarmerItem.MAX_CHARGE);
		HandWarmerItem.setActive(warmer, true);
		player.getInventory().setItem(0, warmer);

		player.setTicksFrozen(80);
		player.addEffect(new MobEffectInstance(MobEffects.FREEZING, 200));
		helper.assertTrue(player.hasEffect(MobEffects.FREEZING), "Player should have FREEZING before tickPlayer");

		helper.assertTrue(HandWarmerItem.tickPlayer(level, player), "Active charged warmer should warm freezing player");
		helper.assertValueEqual(player.getTicksFrozen(), 0, "ticksFrozen after warming");
		helper.assertFalse(player.hasEffect(MobEffects.FREEZING), "FREEZING effect should be cleared");
		helper.assertValueEqual(HandWarmerItem.getCharge(warmer), 239, "warmer charge after 1 warming tick");

		helper.assertFalse(HandWarmerItem.tickPlayer(level, player), "Warm player should not consume warmer charge");
		helper.assertValueEqual(HandWarmerItem.getCharge(warmer), 239, "warmer charge should stay 239 when warm");

		HandWarmerItem.setActive(warmer, false);
		player.setTicksFrozen(80);
		helper.assertFalse(HandWarmerItem.tickPlayer(level, player), "Inactive warmer should not warm player");
		helper.assertTrue(player.getTicksFrozen() > 0, "ticksFrozen should remain > 0 when warmer is inactive");
		helper.assertValueEqual(HandWarmerItem.getCharge(warmer), 239, "inactive warmer charge should stay 239");

		ItemStack firstWarmer = new ItemStack(ModItems.HAND_WARMER);
		HandWarmerItem.setCharge(firstWarmer, 100);
		HandWarmerItem.setActive(firstWarmer, true);
		ItemStack secondWarmer = new ItemStack(ModItems.HAND_WARMER);
		HandWarmerItem.setCharge(secondWarmer, 100);
		HandWarmerItem.setActive(secondWarmer, true);

		player.getInventory().clearContent();
		player.getInventory().setItem(0, firstWarmer);
		player.getInventory().setItem(1, secondWarmer);
		player.setTicksFrozen(80);

		helper.assertTrue(HandWarmerItem.tickPlayer(level, player), "Active warmers should warm freezing player");
		helper.assertValueEqual(HandWarmerItem.getCharge(firstWarmer), 99, "first warmer charge");
		helper.assertValueEqual(HandWarmerItem.getCharge(secondWarmer), 100, "second warmer charge");
		int totalSpent = (100 - HandWarmerItem.getCharge(firstWarmer)) + (100 - HandWarmerItem.getCharge(secondWarmer));
		helper.assertValueEqual(totalSpent, 1, "total charge spent across two warmers");

		ItemStack offhandWarmer = new ItemStack(ModItems.HAND_WARMER);
		HandWarmerItem.setCharge(offhandWarmer, 50);
		HandWarmerItem.setActive(offhandWarmer, true);
		player.getInventory().clearContent();
		player.getInventory().setItem(Inventory.SLOT_OFFHAND, offhandWarmer);
		player.setTicksFrozen(80);

		helper.assertTrue(HandWarmerItem.tickPlayer(level, player), "Offhand active warmer should warm freezing player");
		helper.assertValueEqual(player.getTicksFrozen(), 0, "ticksFrozen after offhand warming");
		helper.assertValueEqual(HandWarmerItem.getCharge(offhandWarmer), 49, "offhand warmer charge after 1 tick");

		ItemStack refuelWarmer = new ItemStack(ModItems.HAND_WARMER);
		HandWarmerItem.setCharge(refuelWarmer, 100);
		ItemStack coal = new ItemStack(Items.COAL, 2);
		helper.assertTrue(HandWarmerItem.refuel(refuelWarmer, coal), "Coal should refuel warmer at 100");
		helper.assertValueEqual(HandWarmerItem.getCharge(refuelWarmer), 160, "charge after coal refuel");
		helper.assertValueEqual(coal.getCount(), 1, "remaining coal count");

		ItemStack blazePowder = new ItemStack(Items.BLAZE_POWDER, 2);
		helper.assertTrue(HandWarmerItem.refuel(refuelWarmer, blazePowder), "Blaze powder should refuel warmer to cap");
		helper.assertValueEqual(HandWarmerItem.getCharge(refuelWarmer), HandWarmerItem.MAX_CHARGE, "charge capped at 240");
		helper.assertValueEqual(blazePowder.getCount(), 1, "remaining blaze powder count");

		ItemStack extraCoal = new ItemStack(Items.COAL, 2);
		helper.assertFalse(HandWarmerItem.refuel(refuelWarmer, extraCoal), "Full warmer should reject refuel");
		helper.assertValueEqual(HandWarmerItem.getCharge(refuelWarmer), HandWarmerItem.MAX_CHARGE, "charge stays 240 when full");
		helper.assertValueEqual(extraCoal.getCount(), 2, "coal count untouched when warmer is full");

		helper.succeed();
	}

	@GameTest
	public void iceCleatsProtectsBrittleIce(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		Holder<Enchantment> iceCleats = level.registryAccess()
			.lookupOrThrow(Registries.ENCHANTMENT)
			.getOrThrow(ModEnchantments.ICE_CLEATS);

		helper.assertTrue(iceCleats.is(EnchantmentTags.IN_ENCHANTING_TABLE), "ICE_CLEATS must be in IN_ENCHANTING_TABLE");
		helper.assertTrue(iceCleats.is(EnchantmentTags.TRADEABLE), "ICE_CLEATS must be in TRADEABLE");
		helper.assertTrue(iceCleats.is(EnchantmentTags.ON_RANDOM_LOOT), "ICE_CLEATS must be in ON_RANDOM_LOOT");

		BlockPos protectedIcePos = new BlockPos(2, 1, 2);
		BlockPos unprotectedIcePos = new BlockPos(5, 1, 2);
		helper.setBlock(protectedIcePos, Blocks.BRITTLE_ICE);
		helper.setBlock(unprotectedIcePos, Blocks.BRITTLE_ICE);

		Mob cleatsZombie = helper.spawnWithNoFreeWill(EntityTypes.ZOMBIE, protectedIcePos.above());
		ItemStack cleatsBoots = new ItemStack(Items.IRON_BOOTS);
		cleatsBoots.enchant(iceCleats, 1);
		cleatsZombie.setItemSlot(EquipmentSlot.FEET, cleatsBoots);

		BlockPos absProtected = helper.absolutePos(protectedIcePos);
		BlockState protectedState = level.getBlockState(absProtected);
		protectedState.getBlock().stepOn(level, absProtected, protectedState, cleatsZombie);

		helper.assertBlockPresent(Blocks.BRITTLE_ICE, protectedIcePos);
		helper.assertBlockProperty(protectedIcePos, CrackingIceBlock.AGE, 0);

		Mob bareZombie = helper.spawnWithNoFreeWill(EntityTypes.ZOMBIE, unprotectedIcePos.above());
		bareZombie.setItemSlot(EquipmentSlot.FEET, ItemStack.EMPTY);

		BlockPos absUnprotected = helper.absolutePos(unprotectedIcePos);
		BlockState unprotectedState = level.getBlockState(absUnprotected);
		unprotectedState.getBlock().stepOn(level, absUnprotected, unprotectedState, bareZombie);

		helper.assertBlockPresent(Blocks.BRITTLE_ICE, unprotectedIcePos);
		helper.assertTrue(
			helper.getBlockState(unprotectedIcePos).getValue(CrackingIceBlock.AGE) > 0,
			"Unenchanted zombie should crack brittle ice (AGE > 0)"
		);

		helper.succeed();
	}

	@GameTest
	public void frostproofRecipesLoaded(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		RecipeManager recipes = level.recipeAccess();

		ResourceKey<Recipe<?>> frostTorchKey = ResourceKey.create(Registries.RECIPE, Frostproof.id("frost_torch"));
		ResourceKey<Recipe<?>> handWarmerKey = ResourceKey.create(Registries.RECIPE, Frostproof.id("hand_warmer"));
		helper.assertTrue(recipes.byKey(frostTorchKey).isPresent(), "frostproof:frost_torch recipe must exist");
		helper.assertTrue(recipes.byKey(handWarmerKey).isPresent(), "frostproof:hand_warmer recipe must exist");

		CraftingInput frostTorchInput = CraftingInput.of(3, 3, List.of(
			ItemStack.EMPTY, new ItemStack(Items.TORCH), ItemStack.EMPTY,
			new ItemStack(Items.TORCH), new ItemStack(Items.SNOW_BLOCK), new ItemStack(Items.TORCH),
			ItemStack.EMPTY, new ItemStack(Items.TORCH), ItemStack.EMPTY
		));
		Optional<RecipeHolder<CraftingRecipe>> frostTorchMatch = recipes.getRecipeFor(
			RecipeType.CRAFTING, frostTorchInput, level
		);
		helper.assertTrue(frostTorchMatch.isPresent(), "Frost torch crafting pattern should match a recipe");
		ItemStack frostTorchResult = frostTorchMatch.get().value().assemble(frostTorchInput);
		helper.assertTrue(frostTorchResult.is(ModItems.FROST_TORCH), "Frost torch recipe should produce FROST_TORCH");
		helper.assertValueEqual(frostTorchResult.getCount(), 4, "frost torch recipe output count");

		CraftingInput handWarmerInput = CraftingInput.of(3, 3, List.of(
			ItemStack.EMPTY, new ItemStack(Items.COPPER_INGOT), ItemStack.EMPTY,
			new ItemStack(Items.COPPER_INGOT), new ItemStack(Items.CAMPFIRE), new ItemStack(Items.COPPER_INGOT),
			ItemStack.EMPTY, new ItemStack(Items.COPPER_INGOT), ItemStack.EMPTY
		));
		Optional<RecipeHolder<CraftingRecipe>> handWarmerMatch = recipes.getRecipeFor(
			RecipeType.CRAFTING, handWarmerInput, level
		);
		helper.assertTrue(handWarmerMatch.isPresent(), "Hand warmer crafting pattern should match a recipe");
		ItemStack handWarmerResult = handWarmerMatch.get().value().assemble(handWarmerInput);
		helper.assertTrue(handWarmerResult.is(ModItems.HAND_WARMER), "Hand warmer recipe should produce HAND_WARMER");
		helper.assertValueEqual(handWarmerResult.getCount(), 1, "hand warmer recipe output count");
		helper.assertValueEqual(
			HandWarmerItem.getCharge(handWarmerResult), HandWarmerItem.MAX_CHARGE, "crafted hand warmer charge"
		);

		helper.succeed();
	}

	private static int blockLight(GameTestHelper helper, ServerLevel level, BlockPos relativePos) {
		return level.getBrightness(LightLayer.BLOCK, helper.absolutePos(relativePos));
	}

	private static void placeHangingIcicle(GameTestHelper helper, BlockPos basePos, BlockPos tipPos) {
		BlockState base = Blocks.ICICLE.defaultBlockState()
			.setValue(SpeleothemBlock.TIP_DIRECTION, Direction.DOWN)
			.setValue(SpeleothemBlock.THICKNESS, SpeleothemThickness.FRUSTUM)
			.setValue(BlockStateProperties.ATTACHED, true);
		BlockState tip = Blocks.ICICLE.defaultBlockState()
			.setValue(SpeleothemBlock.TIP_DIRECTION, Direction.DOWN)
			.setValue(SpeleothemBlock.THICKNESS, SpeleothemThickness.TIP)
			.setValue(BlockStateProperties.ATTACHED, false);
		helper.setBlock(basePos, base);
		helper.setBlock(tipPos, tip);
	}
}
