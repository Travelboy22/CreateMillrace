package dev.travelboy.createmillrace.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.simibubi.create.content.kinetics.waterwheel.WaterWheelBlockEntity;

import dev.travelboy.createmillrace.wheel.RiverFlow;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

/**
 * Create's own water wheels (and its Large Water Wheel, which inherits this) read river water's horizontal flow, so a
 * TerraFirmaCraft river turns them even beside a bank, a block or another wheel. See {@link RiverFlow}; off unless the
 * setting spin.riverIgnoresWaterfallPush is on.
 */
@Mixin(value = WaterWheelBlockEntity.class, remap = false)
public abstract class WaterWheelBlockEntityMixin {
	@Inject(method = "getFlowVectorAtPosition", at = @At("RETURN"), cancellable = true)
	private void createmillrace$riverFlow(BlockPos pos, CallbackInfoReturnable<Vec3> cir) {
		Vec3 flow = cir.getReturnValue();
		Vec3 adjusted = RiverFlow.adjust(((WaterWheelBlockEntity) (Object) this).getLevel(), pos, flow);
		if (adjusted != flow)
			cir.setReturnValue(adjusted);
	}
}
