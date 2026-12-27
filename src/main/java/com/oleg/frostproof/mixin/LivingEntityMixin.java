package com.oleg.frostproof.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.oleg.frostproof.ModEnchantments;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
	@ModifyExpressionValue(
		method = "travelInAir",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/level/block/Block;getFriction()F"
		)
	)
	private float frostproof$normalizeIceFriction(float original) {
		if (original > 0.6F) {
			LivingEntity self = (LivingEntity) (Object) this;
			if (self.level().getBlockState(self.getBlockPosBelowThatAffectsMyMovement()).is(BlockTags.ICE)
				&& ModEnchantments.hasIceCleats(self)) {
				return 0.6F;
			}
		}
		return original;
	}
}
