package com.oleg.frostproof.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.oleg.frostproof.ColdLightHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.SnowLayerBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SnowLayerBlock.class)
public class SnowLayerBlockMixin {
	@WrapOperation(
		method = "randomTick",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/server/level/ServerLevel;getBrightness(Lnet/minecraft/world/level/LightLayer;Lnet/minecraft/core/BlockPos;)I"
		)
	)
	private int frostproof$useWarmBlockLight(
		ServerLevel level, LightLayer layer, BlockPos pos, Operation<Integer> original
	) {
		int raw = original.call(level, layer, pos);
		if (layer == LightLayer.BLOCK) {
			return ColdLightHelper.getWarmBlockBrightness(level, pos, 11, raw);
		}
		return raw;
	}
}
