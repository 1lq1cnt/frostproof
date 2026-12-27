package com.oleg.frostproof.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.oleg.frostproof.ColdLightHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.IcicleBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(IcicleBlock.class)
public class IcicleBlockMixin {
	@WrapOperation(
		method = "isTooBright",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/level/LevelReader;getBrightness(Lnet/minecraft/world/level/LightLayer;Lnet/minecraft/core/BlockPos;)I"
		)
	)
	private int frostproof$useWarmBlockLight(
		LevelReader level, LightLayer layer, BlockPos pos, Operation<Integer> original
	) {
		int raw = original.call(level, layer, pos);
		if (layer == LightLayer.BLOCK) {
			return ColdLightHelper.getWarmBlockBrightness(level, pos, 4, raw);
		}
		return raw;
	}
}
