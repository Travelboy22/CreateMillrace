package dev.travelboy.createmillrace.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.contraptions.ControlledContraptionEntity;

import dev.travelboy.createmillrace.client.WheelRenderInset;
import net.minecraft.core.BlockPos;

/** Client only: draws a bearing wheel a hair smaller across its face (see {@link WheelRenderInset}). */
@Mixin(value = ControlledContraptionEntity.class, remap = false)
public abstract class ControlledContraptionEntityMixin {
	@Shadow
	protected BlockPos controllerPos;

	@Inject(method = "applyLocalTransforms", at = @At("RETURN"))
	private void createmillrace$insetWheel(PoseStack pose, float partialTicks, CallbackInfo ci) {
		WheelRenderInset.apply((ControlledContraptionEntity) (Object) this, controllerPos, pose);
	}
}
