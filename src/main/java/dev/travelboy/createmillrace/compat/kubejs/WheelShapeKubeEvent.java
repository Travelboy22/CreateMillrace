package dev.travelboy.createmillrace.compat.kubejs;

import org.jetbrains.annotations.Nullable;

import dev.latvian.mods.kubejs.level.KubeLevelEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/**
 * {@code MillraceEvents.wheelShape}: a bearing wheel's shape was checked against the outer edge and spoke rules
 * (every water check). {@code setAllowed(true)} lets a wheel the rules turn down turn anyway, {@code setAllowed(false)}
 * stops one they pass. The size and depth limits still apply.
 */
public class WheelShapeKubeEvent implements KubeLevelEvent {
	private final Level level;
	private final BlockPos pos;
	private final int reach, layers, spokes, spokesNeeded;
	private final float rimFill;
	private final boolean passes;
	@Nullable
	private Boolean allowed;

	WheelShapeKubeEvent(Level level, BlockPos pos, int reach, int layers, float rimFill, int spokes, int spokesNeeded,
		boolean passes) {
		this.level = level;
		this.pos = pos;
		this.reach = reach;
		this.layers = layers;
		this.rimFill = rimFill;
		this.spokes = spokes;
		this.spokesNeeded = spokesNeeded;
		this.passes = passes;
	}

	@Override
	public Level getLevel() {
		return level;
	}

	/** The bearing's position. */
	public BlockPos getPos() {
		return pos;
	}

	public int getReach() {
		return reach;
	}

	public int getLayers() {
		return layers;
	}

	/** Share (0 to 1) of the outer edge the wheel fills. */
	public float getRimFill() {
		return rimFill;
	}

	/** Spokes from hub to rim; 99 for a solid wheel. */
	public int getSpokes() {
		return spokes;
	}

	public int getSpokesNeeded() {
		return spokesNeeded;
	}

	/** Whether the shape passes the configured rules. */
	public boolean getPasses() {
		return passes;
	}

	public void setAllowed(boolean allowed) {
		this.allowed = allowed;
	}

	@Nullable
	public Boolean getAllowed() {
		return allowed;
	}
}
