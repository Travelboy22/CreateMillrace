package dev.travelboy.createmillrace.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.contraptions.ControlledContraptionEntity;

import dev.travelboy.createmillrace.bearing.WaterWheelBearingBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.Level;

/**
 * A wheel on a Water Wheel Bearing turns in and through its water. The wheel's own cells count as air, so the water
 * draws its faces on the same block boundaries as the wheel's faces, and the two flicker (z-fighting). The wheel is
 * drawn a little smaller (the client config's wheelRenderInset, 0.02 of a block by default) at every outer face: across its face around the axle, and along the axle
 * around the middle of its depth. Each wheel face then sits just inside the water's face, so the water always draws
 * over the wheel. The turn is unchanged, and nothing else, collisions included, moves.
 */
public final class WheelRenderInset {

	private WheelRenderInset() {}

	public static void apply(ControlledContraptionEntity entity, BlockPos controller, PoseStack pose) {
		Level level = entity.level();
		Axis axis = entity.getRotationAxis();
		if (level == null || controller == null || axis == null)
			return;
		if (!(level.getBlockEntity(controller) instanceof WaterWheelBearingBlockEntity bearing) || bearing.ring() < 1)
			return;
		float inset = dev.travelboy.createmillrace.MillraceConfig.renderInset();
		if (inset <= 0)
			return;
		float edge = bearing.ring() - 0.5f; // the outer face, from the axle
		float s = 1 - inset / edge;
		int layers = bearing.depthMax() - bearing.depthMin() + 1;
		float a = 1 - 2 * inset / Math.max(1, layers);
		float mid = (bearing.depthMin() + bearing.depthMax() + 1) / 2f; // middle of the depth, along the axle
		float mx = axis == Axis.X ? mid : 0.5f, my = axis == Axis.Y ? mid : 0.5f, mz = axis == Axis.Z ? mid : 0.5f;
		pose.translate(mx, my, mz);
		pose.scale(axis == Axis.X ? a : s, axis == Axis.Y ? a : s, axis == Axis.Z ? a : s);
		pose.translate(-mx, -my, -mz);
	}
}
