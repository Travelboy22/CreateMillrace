package dev.travelboy.createmillrace.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.contraptions.ControlledContraptionEntity;

import dev.travelboy.createmillrace.bearing.WaterWheelBearingBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.Level;

/**
 * A wheel on a Water Wheel Bearing turns inside its water: the falling water beside it sits in the very next cell, and
 * as the wheel's own cells count as air, the water draws its side face exactly where the wheel's outer face is, so
 * the two flicker (z-fighting). The wheel is drawn {@link #INSET} of a block smaller at its outer edge, across its face
 * only (scaling around the axle, so the turn and the depth are unchanged). Nothing else, collisions included, moves.
 */
public final class WheelRenderInset {
	public static final float INSET = 0.02f;

	private WheelRenderInset() {}

	public static void apply(ControlledContraptionEntity entity, BlockPos controller, PoseStack pose) {
		Level level = entity.level();
		Axis axis = entity.getRotationAxis();
		if (level == null || controller == null || axis == null)
			return;
		if (!(level.getBlockEntity(controller) instanceof WaterWheelBearingBlockEntity bearing) || bearing.ring() < 1)
			return;
		float edge = bearing.ring() - 0.5f; // the outer face, from the axle
		float s = 1 - INSET / edge;
		pose.translate(0.5, 0.5, 0.5);
		pose.scale(axis == Axis.X ? 1 : s, axis == Axis.Y ? 1 : s, axis == Axis.Z ? 1 : s);
		pose.translate(-0.5, -0.5, -0.5);
	}
}
