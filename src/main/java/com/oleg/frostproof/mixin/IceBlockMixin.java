package com.oleg.frostproof.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.oleg.frostproof.ColdLightHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.IceBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(IceBlock.class)
public class IceBlockMixin {
	@WrapOperation(
		method = "randomTick",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/server/level/ServerLevel;getBrightness(Lnet/minecraft/world/level/LightLayer;Lnet/minecraft/core/BlockPos;)I"
		)
	)
	private int frostproof$useWarmBlockLight(
		ServerLevel level,
		LightLayer layer,
		BlockPos pos,
		Operation<Integer> original,
		@Local(argsOnly = true) BlockState state
	) {
		int raw = original.call(level, layer, pos);
		if (layer == LightLayer.BLOCK) {
			return ColdLightHelper.getWarmBlockBrightness(level, pos, 11 - state.getLightDampening(), raw);
		}
		return raw;
	}
}
