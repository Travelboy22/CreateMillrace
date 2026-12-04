package dev.travelboy.createmillrace.bearing;

import com.simibubi.create.api.contraption.BlockMovementChecks;
import com.simibubi.create.api.contraption.BlockMovementChecks.CheckResult;

import dev.travelboy.createmillrace.MillraceConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * While a Water Wheel Bearing assembles, solid blocks that touch each other in the bearing's front layer count as
 * attached, so a wheel can be built without super glue. The rule is only active during that one assembly
 * (thread-local), and never reaches deeper layers, so the channel walls next to a wheel are not picked up.
 */
public final class WheelAttachment {
	private record Context(BlockPos anchor, Direction facing, int maxRadius) {}

	private static final ThreadLocal<Context> ACTIVE = new ThreadLocal<>();

	private WheelAttachment() {}

	public static void register() {
		BlockMovementChecks.registerAttachedCheck(WheelAttachment::check);
	}

	public static void begin(BlockPos anchor, Direction facing) {
		if (MillraceConfig.glueless())
			ACTIVE.set(new Context(anchor, facing, MillraceConfig.bearingMaxRadius()));
	}

	public static void end() {
		ACTIVE.remove();
	}

	private static CheckResult check(BlockState state, Level level, BlockPos pos, Direction direction) {
		Context ctx = ACTIVE.get();
		if (ctx == null)
			return CheckResult.PASS;
		if (direction.getAxis() == ctx.facing.getAxis())
			return CheckResult.PASS;
		if (!inFrontLayer(ctx, pos) || !inFrontLayer(ctx, pos.relative(direction)))
			return CheckResult.PASS;
		if (state.isAir() || state.canBeReplaced() || !state.getFluidState().isEmpty())
			return CheckResult.PASS;
		return CheckResult.SUCCESS;
	}

	private static boolean inFrontLayer(Context ctx, BlockPos pos) {
		BlockPos d = pos.subtract(ctx.anchor);
		Direction.Axis axis = ctx.facing.getAxis();
		if (axis.choose(d.getX(), d.getY(), d.getZ()) != 0)
			return false;
		int r = Math.max(Math.abs(d.getX()), Math.max(Math.abs(d.getY()), Math.abs(d.getZ())));
		return r <= ctx.maxRadius;
	}
}
