package com.oleg.frostproof.client;

import com.oleg.frostproof.ModBlocks;
import com.oleg.frostproof.ModEnchantments;
import com.oleg.frostproof.ModItems;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootSubProvider;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricDynamicRegistryProvider;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.advancements.Advancement;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.enchantment.Enchantment;

public class FrostproofDataGenerator implements DataGeneratorEntrypoint {
	@Override
	public void onInitializeDataGenerator(FabricDataGenerator generator) {
		FabricDataGenerator.Pack pack = generator.createPack();
		pack.addProvider(RegistryProvider::new);
		pack.addProvider(BlockTagProvider::new);
		pack.addProvider(EnchantmentTagProvider::new);
		pack.addProvider(ModelProvider::new);
		pack.addProvider(RecipesProvider::new);
		pack.addProvider(BlockLootProvider::new);
		pack.addProvider(EnUsLangProvider::new);
		pack.addProvider(RuRuLangProvider::new);
	}

	@Override
	public void buildRegistry(RegistrySetBuilder registryBuilder) {
		registryBuilder.add(Registries.ENCHANTMENT, ModEnchantments::bootstrap);
	}

	private static final class RegistryProvider extends FabricDynamicRegistryProvider {
		RegistryProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
			super(output, registriesFuture);
		}

		@Override
		protected void configure(HolderLookup.Provider registries, Entries entries) {
			entries.addAll(registries.lookupOrThrow(Registries.ENCHANTMENT));
		}

		@Override
		public String getName() {
			return "Frostproof Dynamic Registries";
		}
	}

	private static final class BlockTagProvider extends FabricTagsProvider.BlockTagsProvider {
		BlockTagProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
			super(output, registriesFuture);
		}

		@Override
		protected void addTags(HolderLookup.Provider registries) {
			this.builder(BlockTags.WASHED_AWAY_BY_FLUIDS)
				.add(ModBlocks.FROST_TORCH_KEY, ModBlocks.FROST_WALL_TORCH_KEY);
			this.builder(BlockTags.WALL_POST_OVERRIDE)
				.add(ModBlocks.FROST_TORCH_KEY);
		}
	}

	private static final class EnchantmentTagProvider extends FabricTagsProvider<Enchantment> {
		EnchantmentTagProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
			super(output, Registries.ENCHANTMENT, registriesFuture);
		}

		@Override
		protected void addTags(HolderLookup.Provider registries) {
			this.builder(EnchantmentTags.NON_TREASURE).add(ModEnchantments.ICE_CLEATS);
			this.builder(EnchantmentTags.TRADES_SNOW_COMMON).add(ModEnchantments.ICE_CLEATS);
		}
	}

	private static final class ModelProvider extends FabricModelProvider {
		ModelProvider(FabricPackOutput output) {
			super(output);
		}

		@Override
		public void generateBlockStateModels(BlockModelGenerators blocks) {
			blocks.createNormalTorch(ModBlocks.FROST_TORCH, ModBlocks.FROST_WALL_TORCH);
		}

		@Override
		public void generateItemModels(ItemModelGenerators items) {
			items.generateFlatItem(ModItems.HAND_WARMER, ModelTemplates.FLAT_ITEM);
		}
	}

	private static final class RecipesProvider extends FabricRecipeProvider {
		RecipesProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
			super(output, registriesFuture);
		}

		@Override
		protected RecipeProvider createRecipeProvider(
			HolderLookup.Provider registries,
			BootstrapContext<Recipe<?>> recipes,
			BootstrapContext<Advancement> advancements
		) {
			return new RecipeProvider(recipes, advancements) {
				@Override
				public void buildRecipes() {
					this.shaped(RecipeCategory.DECORATIONS, ModItems.FROST_TORCH, 4)
						.define('T', Items.TORCH)
						.define('S', Items.SNOW_BLOCK)
						.pattern(" T ")
						.pattern("TST")
						.pattern(" T ")
						.unlockedBy(getHasName(Items.SNOW_BLOCK), this.has(Items.SNOW_BLOCK))
						.unlockedBy(getHasName(Items.TORCH), this.has(Items.TORCH))
						.save(this.output);

					this.shaped(RecipeCategory.TOOLS, ModItems.HAND_WARMER)
						.define('C', Items.COPPER_INGOT)
						.define('F', Items.CAMPFIRE)
						.pattern(" C ")
						.pattern("CFC")
						.pattern(" C ")
						.unlockedBy(getHasName(Items.COPPER_INGOT), this.has(Items.COPPER_INGOT))
						.unlockedBy(getHasName(Items.CAMPFIRE), this.has(Items.CAMPFIRE))
						.save(this.output);
				}
			};
		}
	}

	private static final class BlockLootProvider extends FabricBlockLootSubProvider {
		BlockLootProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
			super(output, registriesFuture);
		}

		@Override
		public void generate() {
			this.dropSelf(ModBlocks.FROST_TORCH);
		}
	}

	private static final class EnUsLangProvider extends FabricLanguageProvider {
		EnUsLangProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
			super(output, "en_us", registriesFuture);
		}

		@Override
		public void generateTranslations(HolderLookup.Provider registries, TranslationBuilder builder) {
			builder.add(ModBlocks.FROST_TORCH, "Frost Torch");
			builder.add(ModItems.HAND_WARMER, "Hand Warmer");
			builder.addEnchantment(ModEnchantments.ICE_CLEATS, "Ice Cleats");
			builder.add("tooltip.frostproof.hand_warmer.state_on", "Active (Right-click to turn off)");
			builder.add("tooltip.frostproof.hand_warmer.state_off", "Inactive (Right-click to turn on)");
			builder.add("tooltip.frostproof.hand_warmer.charge", "Charge: %1$s/%2$s");
			builder.add("tooltip.frostproof.hand_warmer.refuel", "Right-click with Coal (+60) or Blaze Powder (+240) to refuel");
		}
	}

	private static final class RuRuLangProvider extends FabricLanguageProvider {
		RuRuLangProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
			super(output, "ru_ru", registriesFuture);
		}

		@Override
		public void generateTranslations(HolderLookup.Provider registries, TranslationBuilder builder) {
			builder.add(ModBlocks.FROST_TORCH, "Холодный факел");
			builder.add(ModItems.HAND_WARMER, "Карманная грелка");
			builder.addEnchantment(ModEnchantments.ICE_CLEATS, "Ледоступы");
			builder.add("tooltip.frostproof.hand_warmer.state_on", "Включена (ПКМ — выключить)");
			builder.add("tooltip.frostproof.hand_warmer.state_off", "Выключена (ПКМ — включить)");
			builder.add("tooltip.frostproof.hand_warmer.charge", "Заряд: %1$s/%2$s");
			builder.add("tooltip.frostproof.hand_warmer.refuel", "ПКМ углём (+60) или огненным порошком (+240) для дозаправки");
		}
	}
}
