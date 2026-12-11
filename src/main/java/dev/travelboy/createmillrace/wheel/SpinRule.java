package dev.travelboy.createmillrace.wheel;

import dev.travelboy.createmillrace.CreateMillrace;
import net.createmod.catnip.math.VecHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;

/**
 * The spin rule for big wheels and bearing wheels.
 * <p>
 * Water can't pass over the top of a wheel this big. It turns when:
 * <ul>
 * <li>at least half of the cells along the bottom edge of the water ring hold water (source or flowing), and</li>
 * <li>at least half of the cells along ONE side edge hold moving water (flowing or falling, not source).</li>
 * </ul>
 * The side with the moving water sets the direction, the same way water falling past that side of one of
 * Create's own wheels would turn it. Moving water on both sides cancels out and the wheel stops.
 * <p>
 * The ring is the square of cells {@code ring} blocks from the axis. The bottom and side edges leave out the
 * corners: they span {@code -halfWidth..halfWidth}. A wheel several layers deep needs that water across its depth
 * too: every layer's cells count on their own, so a 5 wide, 9 deep wheel has 45 cells per edge and needs 23.
 * Which fluids count is set by the fluid tag {@code createmillrace:drives_water_wheels}.
 * <p>
 * River mode (config {@code spin.bottomFlowSpins}, off by default): a wheel also turns, at full speed, when enough of
 * its bottom cells hold water that moves across the wheel's face, with no waterfall needed. The movement is the
 * fluid's own flow ({@code FluidState.getFlow}, as Create's wheels read it), so flowing vanilla water and rivers that
 * report a flow (TerraFirmaCraft's river water) both count. The net flow along the face sets the direction.
 */
public final class SpinRule {
	public static final TagKey<Fluid> DRIVING_FLUIDS = TagKey.create(Registries.FLUID, CreateMillrace.id("drives_water_wheels"));

	/**
	 * One evaluation. {@code bottomFlow} counts bottom cells whose water moves across the wheel's face; it is only
	 * worked out when river mode ({@code flowMode}) is on, and {@code byFlow} says the river drove the wheel.
	 */
	public record Result(int direction, int bottom, int positiveSide, int negativeSide, int needed, int cells,
		int bottomFlow, boolean flowMode, boolean byFlow) {
		public static final Result NONE = new Result(0, 0, 0, 0, 1, 1, 0, false, false);

		public boolean bottomFlowOk() {
			return bottomFlow >= needed;
		}

		public boolean bottomOk() {
			return bottom >= needed;
		}

		public boolean positiveOk() {
			return positiveSide >= needed;
		}

		public boolean negativeOk() {
			return negativeSide >= needed;
		}

		public CompoundTag write() {
			CompoundTag tag = new CompoundTag();
			tag.putInt("Dir", direction);
			tag.putInt("Bottom", bottom);
			tag.putInt("Pos", positiveSide);
			tag.putInt("Neg", negativeSide);
			tag.putInt("Needed", needed);
			tag.putInt("Cells", cells);
			tag.putInt("Flow", bottomFlow);
			tag.putBoolean("FlowMode", flowMode);
			tag.putBoolean("ByFlow", byFlow);
			return tag;
		}

		public static Result read(CompoundTag tag) {
			if (!tag.contains("Cells"))
				return NONE;
			return new Result(tag.getInt("Dir"), tag.getInt("Bottom"), tag.getInt("Pos"), tag.getInt("Neg"),
				tag.getInt("Needed"), tag.getInt("Cells"), tag.getInt("Flow"), tag.getBoolean("FlowMode"),
				tag.getBoolean("ByFlow"));
		}
	}

	private SpinRule() {}

	/** The horizontal direction across the wheel face, for a wheel turning around {@code axis}. */
	public static Direction across(Axis axis) {
		return axis == Axis.X ? Direction.SOUTH : Direction.EAST;
	}

	/**
	 * Evaluates the rule around {@code centre}. {@code depthMin..depthMax} are offsets along the positive
	 * direction of {@code axis} of the layers to check (0..0 for a one-layer wheel).
	 */
	public static Result evaluate(Level level, BlockPos centre, Axis axis, int ring, int halfWidth, int depthMin,
		int depthMax) {
		return evaluate(level, centre, axis, ring, halfWidth, depthMin, depthMax, 0);
	}

	/**
	 * As above, but a cell of an edge also counts when its water is up to {@code inset} cells further in, towards the
	 * axle, along the same line (water running through a bearing wheel's outer blocks).
	 */
	public static Result evaluate(Level level, BlockPos centre, Axis axis, int ring, int halfWidth, int depthMin,
		int depthMax, int inset) {
		if (axis == Axis.Y || ring < 1)
			return Result.NONE;
		Direction across = across(axis);
		Direction along = Direction.fromAxisAndDirection(axis, Direction.AxisDirection.POSITIVE);
		int cells = (halfWidth * 2 + 1) * (depthMax - depthMin + 1);
		// half the cells by default (rounded up), set by the spin.waterFraction config
		int needed = Math.max(1, (int) Math.ceil(cells * dev.travelboy.createmillrace.MillraceConfig.spinWaterFraction() - 1e-9));

		boolean flowMode = dev.travelboy.createmillrace.MillraceConfig.spinBottomFlowSpins();
		Vec3 acrossNormal = Vec3.atLowerCornerOf(across.getNormal());
		int bottom = 0, bottomFlow = 0;
		double flowSum = 0;
		for (int u = -halfWidth; u <= halfWidth; u++) {
			for (int d = depthMin; d <= depthMax; d++) {
				for (int k = 0; k <= inset; k++) {
					BlockPos p = centre.relative(across, u).below(ring - k).relative(along, d);
					FluidState fluid = level.getFluidState(p);
					if (isDriving(fluid)) {
						bottom++;
						if (flowMode) {
							// the water's own movement across the wheel's face (vertical and along-axle parts don't turn it)
							double c = RiverFlow.adjust(level, p, fluid.getFlow(level, p)).dot(acrossNormal);
							if (Math.abs(c) > 1e-3) {
								bottomFlow++;
								flowSum += c;
							}
						}
						break;
					}
				}
			}
		}

		int pos = countSide(level, centre, across, along, ring, halfWidth, depthMin, depthMax, 1, inset);
		int neg = countSide(level, centre, across, along, ring, halfWidth, depthMin, depthMax, -1, inset);

		int direction = 0;
		boolean byFlow = false;
		boolean posOk = pos >= needed, negOk = neg >= needed;
		if (flowMode && bottomFlow >= needed && Math.abs(flowSum) > 1e-6) {
			direction = bottomDirection(axis, flowSum > 0 ? 1 : -1);
			return new Result(direction, bottom, pos, neg, needed, cells, bottomFlow, true, true);
		}
		if (bottom >= needed && posOk != negOk)
			direction = sideDirection(axis, posOk ? 1 : -1);
		else if (bottom >= needed && posOk && !dev.travelboy.createmillrace.MillraceConfig.spinBothSidesCancel() && pos != neg)
			direction = sideDirection(axis, pos > neg ? 1 : -1); // both sides wet, cancelling off: the wetter side wins
		return new Result(direction, bottom, pos, neg, needed, cells, bottomFlow, flowMode, byFlow);
	}

	/** Every cell of a wheel's water ring along its bottom and side edges (where water can drive it). */
	public static java.util.List<BlockPos> ringCells(BlockPos centre, Axis axis, int ring, int halfWidth, int depthMin,
		int depthMax) {
		java.util.List<BlockPos> cells = new java.util.ArrayList<>();
		if (axis == Axis.Y || ring < 1)
			return cells;
		Direction across = across(axis);
		Direction along = Direction.fromAxisAndDirection(axis, Direction.AxisDirection.POSITIVE);
		for (int d = depthMin; d <= depthMax; d++)
			for (int i = -halfWidth; i <= halfWidth; i++) {
				cells.add(centre.relative(across, i).below(ring).relative(along, d));
				cells.add(centre.relative(across, ring).above(i).relative(along, d));
				cells.add(centre.relative(across, -ring).above(i).relative(along, d));
			}
		return cells;
	}

	/**
	 * Sign of the rotation when the water under a wheel moves along {@code flow} (+1 / -1 along {@link #across}): the
	 * flow dotted with the wheel's motion at its bottom point, as for the sides.
	 */
	public static int bottomDirection(Axis axis, int flow) {
		Vec3 positiveMotion = VecHelper.rotate(new Vec3(0, -1, 0), 90, axis);
		double dot = Vec3.atLowerCornerOf(across(axis).getNormal()).scale(flow).dot(positiveMotion);
		return (int) Math.signum(dot);
	}

	private static int countSide(Level level, BlockPos centre, Direction across, Direction along, int ring,
		int halfWidth, int depthMin, int depthMax, int side, int inset) {
		int count = 0;
		for (int v = -halfWidth; v <= halfWidth; v++) {
			for (int d = depthMin; d <= depthMax; d++) {
				for (int k = 0; k <= inset; k++) {
					BlockPos p = centre.relative(across, side * (ring - k)).above(v).relative(along, d);
					if (dev.travelboy.createmillrace.MillraceConfig.spinSideNeedsMovingWater() ? isMoving(level.getFluidState(p))
						: isDriving(level.getFluidState(p))) {
						count++;
						break;
					}
				}
			}
		}
		return count;
	}

	/**
	 * Sign of the rotation when water falls past the {@code side} (+1 / -1 along {@link #across}) of a wheel.
	 * This is the same maths Create's water wheels use (flow direction dotted with the wheel's motion at that point).
	 */
	public static int sideDirection(Axis axis, int side) {
		Vec3 normal = Vec3.atLowerCornerOf(across(axis).getNormal()).scale(side);
		Vec3 positiveMotion = VecHelper.rotate(normal, 90, axis);
		double dot = new Vec3(0, -1, 0).dot(positiveMotion);
		return (int) Math.signum(dot);
	}

	public static boolean isDriving(FluidState state) {
		return !state.isEmpty() && state.is(DRIVING_FLUIDS);
	}

	public static boolean isMoving(FluidState state) {
		return isDriving(state) && !state.isSource();
	}
}
