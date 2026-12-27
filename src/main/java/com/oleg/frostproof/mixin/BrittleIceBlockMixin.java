package com.oleg.frostproof.mixin;

import com.oleg.frostproof.ModEnchantments;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.BrittleIceBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BrittleIceBlock.class)
public class BrittleIceBlockMixin {
	@Inject(method = "shouldEntityIncreaseCracking", at = @At("HEAD"), cancellable = true)
	private void frostproof$preventCrackingWithIceCleats(
		Entity entity, BlockPos pos, ServerLevel level, CallbackInfoReturnable<Boolean> cir
	) {
		if (entity instanceof LivingEntity living && ModEnchantments.hasIceCleats(living)) {
			cir.setReturnValue(false);
		}
	}
}
