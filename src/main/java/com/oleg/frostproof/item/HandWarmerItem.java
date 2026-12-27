package com.oleg.frostproof.item;

import com.oleg.frostproof.ModItems;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

public class HandWarmerItem extends Item {
	public static final int MAX_CHARGE = 240;
	public static final int COAL_RECHARGE = 60;
	public static final int BLAZE_POWDER_RECHARGE = 240;
	private static final int ACTIVE_BAR_COLOR = 0xFF9933;
	private static final int INACTIVE_BAR_COLOR = 0x6699CC;

	public HandWarmerItem(Item.Properties properties) {
		super(properties);
	}

	public static int getCharge(ItemStack stack) {
		return Math.clamp(stack.getOrDefault(ModItems.WARMER_CHARGE, MAX_CHARGE), 0, MAX_CHARGE);
	}

	public static void setCharge(ItemStack stack, int charge) {
		int clamped = Math.clamp(charge, 0, MAX_CHARGE);
		stack.set(ModItems.WARMER_CHARGE, clamped);
		if (clamped <= 0) {
			stack.set(ModItems.WARMER_ACTIVE, false);
		}
	}

	public static boolean isActive(ItemStack stack) {
		return stack.getOrDefault(ModItems.WARMER_ACTIVE, false);
	}

	public static void setActive(ItemStack stack, boolean active) {
		stack.set(ModItems.WARMER_ACTIVE, active && getCharge(stack) > 0);
	}

	public static int getFuelValue(ItemStack fuel) {
		if (fuel.is(Items.COAL) || fuel.is(Items.CHARCOAL)) {
			return COAL_RECHARGE;
		}
		if (fuel.is(Items.BLAZE_POWDER)) {
			return BLAZE_POWDER_RECHARGE;
		}
		return 0;
	}

	public static boolean refuel(ItemStack warmer, ItemStack fuel) {
		if (warmer.getCount() != 1 || fuel.isEmpty()) {
			return false;
		}
		int gain = getFuelValue(fuel);
		if (gain <= 0) {
			return false;
		}
		int charge = getCharge(warmer);
		if (charge >= MAX_CHARGE) {
			return false;
		}
		fuel.shrink(1);
		setCharge(warmer, Math.min(MAX_CHARGE, charge + gain));
		return true;
	}

	public static boolean tickPlayer(ServerLevel level, Player player) {
		if (player.isSpectator()) {
			return false;
		}
		boolean cold = player.getTicksFrozen() > 0 || player.hasEffect(MobEffects.FREEZING) || player.isInPowderSnow;
		if (!cold) {
			return false;
		}
		Inventory inv = player.getInventory();
		for (int i = 0; i < inv.getContainerSize(); i++) {
			ItemStack stack = inv.getItem(i);
			if (stack.is(ModItems.HAND_WARMER) && isActive(stack)) {
				int charge = getCharge(stack);
				if (charge > 0) {
					player.clearFreeze();
					player.removeEffect(MobEffects.FREEZING);
					setCharge(stack, charge - 1);
					return true;
				}
			}
		}
		return false;
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		boolean currentlyActive = isActive(stack);
		if (!currentlyActive && getCharge(stack) <= 0) {
			if (!level.isClientSide()) {
				level.playSound(
					null,
					player.getX(),
					player.getY(),
					player.getZ(),
					SoundEvents.BUNDLE_INSERT_FAIL,
					SoundSource.PLAYERS,
					0.7F,
					1.0F
				);
			}
			return InteractionResult.FAIL;
		}
		boolean nextActive = !currentlyActive;
		stack.set(ModItems.WARMER_ACTIVE, nextActive);
		if (!level.isClientSide()) {
			SoundEvent sound = nextActive ? SoundEvents.FLINTANDSTEEL_USE : SoundEvents.FIRE_EXTINGUISH;
			float pitch = nextActive ? 1.2F : 1.4F;
			level.playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS, 0.5F, pitch);
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	public boolean overrideOtherStackedOnMe(
		ItemStack self, ItemStack other, Slot slot, ClickAction clickAction, Player player, SlotAccess carriedItem
	) {
		if (clickAction != ClickAction.SECONDARY || !slot.allowModification(player) || other.isEmpty()) {
			return false;
		}
		if (!refuel(self, other)) {
			return false;
		}
		player.playSound(SoundEvents.EXPERIENCE_ORB_PICKUP, 0.5F, 1.2F);
		AbstractContainerMenu menu = player.containerMenu;
		if (menu != null) {
			menu.slotsChanged(player.getInventory());
		}
		return true;
	}

	@Override
	public boolean isFoil(ItemStack stack) {
		return isActive(stack) && getCharge(stack) > 0;
	}

	@Override
	public boolean isBarVisible(ItemStack stack) {
		return getCharge(stack) < MAX_CHARGE;
	}

	@Override
	public int getBarWidth(ItemStack stack) {
		return Math.clamp(Math.round(13.0F * getCharge(stack) / MAX_CHARGE), 0, 13);
	}

	@Override
	public int getBarColor(ItemStack stack) {
		return isActive(stack) && getCharge(stack) > 0 ? ACTIVE_BAR_COLOR : INACTIVE_BAR_COLOR;
	}

	@Override
	@SuppressWarnings("deprecation")
	public void appendHoverText(
		ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag tooltipFlag
	) {
		boolean active = isActive(stack) && getCharge(stack) > 0;
		builder.accept(
			Component.translatable(active ? "tooltip.frostproof.hand_warmer.state_on" : "tooltip.frostproof.hand_warmer.state_off")
				.withStyle(active ? ChatFormatting.GOLD : ChatFormatting.GRAY)
		);
		builder.accept(
			Component.translatable("tooltip.frostproof.hand_warmer.charge", getCharge(stack), MAX_CHARGE)
				.withStyle(ChatFormatting.AQUA)
		);
		builder.accept(
			Component.translatable("tooltip.frostproof.hand_warmer.refuel")
				.withStyle(ChatFormatting.DARK_GRAY)
		);
	}
}
