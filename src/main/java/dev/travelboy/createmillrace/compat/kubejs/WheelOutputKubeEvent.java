package dev.travelboy.createmillrace.compat.kubejs;

import dev.latvian.mods.kubejs.level.KubeLevelEvent;
import dev.travelboy.createmillrace.api.MillraceHooks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/**
 * {@code MillraceEvents.wheelOutput}: posted when a big wheel or bearing wheel works out its speed (RPM) and stress
 * capacity (SU at that speed), at most once a tick per wheel. The values already include config and material.
 */
public class WheelOutputKubeEvent implements KubeLevelEvent {
	private final MillraceHooks.WheelOutput output;

	WheelOutputKubeEvent(MillraceHooks.WheelOutput output) {
		this.output = output;
	}

	@Override
	public Level getLevel() {
		return output.level;
	}

	public BlockPos getPos() {
		return output.pos;
	}

	/** True for a Water Wheel Bearing, false for a fixed big wheel. */
	public boolean isBearing() {
		return output.bearing;
	}

	/** Blocks the wheel reaches from its axle (2, 3 or 4 for the 7x7, 9x9 and 11x11). */
	public int getReach() {
		return output.reach;
	}

	/** Layers of depth (1 for a big wheel). */
	public int getLayers() {
		return output.layers;
	}

	/** The material's id, such as createmillrace:brass. */
	public String getMaterial() {
		return output.material.toString();
	}

	public float getSpeed() {
		return output.speed();
	}

	public float getStress() {
		return output.stress();
	}

	public void setSpeed(float speed) {
		output.setSpeed(speed);
	}

	public void setStress(float stress) {
		output.setStress(stress);
	}
}
