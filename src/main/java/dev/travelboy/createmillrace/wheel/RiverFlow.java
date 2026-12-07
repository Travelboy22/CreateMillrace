package dev.travelboy.createmillrace.wheel;

import dev.travelboy.createmillrace.CreateMillrace;
import dev.travelboy.createmillrace.MillraceConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;

/**
 * Reads a river's flow the way a water wheel should see it.
 * <p>
 * TerraFirmaCraft's river water is always in its "falling" state. Its {@code getFlow} then applies the waterfall rule
 * next to any solid face (a riverbank, a block, another wheel): the flow turns almost straight down, about
 * (0.16, -0.99, 0) instead of (1, 0, 0), and Create's wheels, which only count the part across their face, stop.
 * <p>
 * When the setting {@code spin.riverIgnoresWaterfallPush} is on, a fluid in the tag {@code createmillrace:river_water}
 * (TFC's river water by default) at the surface keeps only its horizontal flow. A real waterfall keeps its downward
 * push: there the cell above holds the same fluid, falling into it.
 */
public final class RiverFlow {
	public static final TagKey<Fluid> RIVER_FLUIDS = TagKey.create(Registries.FLUID, CreateMillrace.id("river_water"));

	private RiverFlow() {}

	/** The flow a wheel should use at {@code pos}, given the fluid's own {@code flow}. */
	public static Vec3 adjust(Level level, BlockPos pos, Vec3 flow) {
		if (level == null || flow.y >= 0 || !MillraceConfig.riverIgnoresWaterfallPush())
			return flow;
		FluidState state = level.getFluidState(pos);
		if (state.isEmpty() || !state.is(RIVER_FLUIDS))
			return flow;
		return horizontal(level, pos, state, flow);
	}

	/** The river rule itself (also used by the tests with ordinary water). */
	static Vec3 horizontal(Level level, BlockPos pos, FluidState state, Vec3 flow) {
		if (level.getFluidState(pos.above()).getType().isSame(state.getType()))
			return flow; // water falling into this cell: a real waterfall
		Vec3 h = new Vec3(flow.x, 0, flow.z);
		return h.lengthSqr() < 1e-8 ? flow : h.normalize();
	}

	/** For tests: {@link #horizontal} without the tag and setting checks. */
	public static Vec3 horizontalForTest(Level level, BlockPos pos, Vec3 flow) {
		return horizontal(level, pos, level.getFluidState(pos), flow);
	}
}
