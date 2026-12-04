package dev.travelboy.createmillrace;

import dev.travelboy.createmillrace.wheel.WheelSize;
import net.minecraftforge.common.ForgeConfigSpec;

/**
 * Server config (synced to clients): base speed and stress of every wheel size, the bearing's formula and
 * global multipliers. Per-material multipliers live in datapacks (data/<namespace>/millrace/wheel_materials).
 */
public final class MillraceConfig {
	public static final ForgeConfigSpec SPEC;

	public static final ForgeConfigSpec.DoubleValue[] WHEEL_SPEED = new ForgeConfigSpec.DoubleValue[WheelSize.values().length];
	public static final ForgeConfigSpec.IntValue[] WHEEL_STRESS = new ForgeConfigSpec.IntValue[WheelSize.values().length];

	public static final ForgeConfigSpec.DoubleValue GLOBAL_SPEED;
	public static final ForgeConfigSpec.DoubleValue GLOBAL_STRESS;

	public static final ForgeConfigSpec.DoubleValue BEARING_EFFICIENCY;
	public static final ForgeConfigSpec.DoubleValue BEARING_LAYER_BONUS;
	public static final ForgeConfigSpec.IntValue BEARING_MAX_LAYERS;
	public static final ForgeConfigSpec.IntValue BEARING_MAX_RADIUS;
	public static final ForgeConfigSpec.BooleanValue BEARING_GLUELESS;

	public static final ForgeConfigSpec.IntValue WATER_CHECK_INTERVAL;

	static {
		ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();

		b.comment("Big water wheels. Speed is in RPM, stress is the total SU the wheel gives at that speed",
			"(before material multipliers). Create's own wheels: small 8 RPM / 256 SU, large 4 RPM / 512 SU.")
			.push("wheels");
		for (WheelSize size : WheelSize.values()) {
			b.push(size.id());
			WHEEL_SPEED[size.ordinal()] = b.comment("Rotation speed in RPM")
				.defineInRange("speed", size.defaultSpeed(), 0.1, 256.0);
			WHEEL_STRESS[size.ordinal()] = b.comment("Stress capacity in SU at full speed")
				.defineInRange("stress", size.defaultStress(), 0, 1_000_000);
			b.pop();
		}
		b.pop();

		b.comment("Water Wheel Bearing. A wheel whose blocks reach N blocks from the axis needs water in ring N+1,",
			"like a big wheel of the same size: it turns at 8/(N+1) RPM and gives",
			"512 * ((N+1)/2)^2 SU * efficiency * (1 + layerBonus * (extra layers)).")
			.push("bearing");
		BEARING_EFFICIENCY = b.comment("Fraction of a fixed big wheel's stress that a bearing wheel of the same size gives")
			.defineInRange("efficiency", 0.75, 0.0, 100.0);
		BEARING_LAYER_BONUS = b.comment("Extra stress for every additional layer of wheel depth (0.5 = +50%)")
			.defineInRange("layerBonus", 0.5, 0.0, 100.0);
		BEARING_MAX_LAYERS = b.comment("Most layers of depth that add stress")
			.defineInRange("maxLayers", 3, 1, 32);
		BEARING_MAX_RADIUS = b.comment("Largest wheel radius (blocks from the axis) that still turns")
			.defineInRange("maxRadius", 15, 1, 64);
		BEARING_GLUELESS = b.comment("Blocks touching each other in the bearing's front layer join the wheel without super glue",
			"(deeper layers still need glue or chassis, so the channel walls are not picked up)")
			.define("gluelessFrontLayer", true);
		b.pop();

		b.push("general");
		GLOBAL_SPEED = b.comment("Multiplies the speed of every wheel and bearing").defineInRange("speedMultiplier", 1.0, 0.01, 100.0);
		GLOBAL_STRESS = b.comment("Multiplies the stress capacity of every wheel and bearing").defineInRange("stressMultiplier", 1.0, 0.0, 1000.0);
		WATER_CHECK_INTERVAL = b.comment("Ticks between water checks").defineInRange("waterCheckInterval", 20, 1, 1200);
		b.pop();

		SPEC = b.build();
	}

	private MillraceConfig() {}

	private static double get(ForgeConfigSpec.DoubleValue v, double fallback) {
		return SPEC.isLoaded() ? v.get() : fallback;
	}

	public static float wheelSpeed(WheelSize size) {
		return (float) (get(WHEEL_SPEED[size.ordinal()], size.defaultSpeed()) * get(GLOBAL_SPEED, 1));
	}

	public static float wheelStress(WheelSize size) {
		int stress = SPEC.isLoaded() ? WHEEL_STRESS[size.ordinal()].get() : size.defaultStress();
		return (float) (stress * get(GLOBAL_STRESS, 1));
	}

	/** Speed of a bearing wheel whose water ring is {@code ring} blocks from the axis. */
	public static float bearingSpeed(int ring) {
		return (float) (8.0 / ring * get(GLOBAL_SPEED, 1));
	}

	/** Stress of a bearing wheel whose water ring is {@code ring} blocks from the axis, {@code layers} deep. */
	public static float bearingStress(int ring, int layers) {
		int maxLayers = SPEC.isLoaded() ? BEARING_MAX_LAYERS.get() : 3;
		int extra = Math.max(0, Math.min(layers, maxLayers) - 1);
		double base = 512.0 * (ring / 2.0) * (ring / 2.0);
		return (float) (base * get(BEARING_EFFICIENCY, 0.75) * (1 + get(BEARING_LAYER_BONUS, 0.5) * extra)
			* get(GLOBAL_STRESS, 1));
	}

	public static int bearingMaxRadius() {
		return SPEC.isLoaded() ? BEARING_MAX_RADIUS.get() : 15;
	}

	public static boolean glueless() {
		return !SPEC.isLoaded() || BEARING_GLUELESS.get();
	}

	public static int waterCheckInterval() {
		return SPEC.isLoaded() ? WATER_CHECK_INTERVAL.get() : 20;
	}
}
