package dev.travelboy.createmillrace;

import dev.travelboy.createmillrace.wheel.WheelSize;
import net.minecraftforge.common.ForgeConfigSpec;

/**
 * The configs. Server (synced to clients): speed, stress and upgrade cost of every big wheel size, the spin rule, the
 * bearing's formula, limits and shape rules, and global multipliers. Client: the render inset of turning bearing
 * wheels. Per-material multipliers live in datapacks (data/<namespace>/millrace/wheel_materials).
 * <p>
 * Every server value can also be overridden from a datapack or a KubeJS script through {@link MillraceSettings}: the
 * getters here read the setting first and fall back to the config file.
 */
public final class MillraceConfig {
	public static final ForgeConfigSpec SPEC;
	/** Client config (each player's own): looks only. */
	public static final ForgeConfigSpec CLIENT_SPEC;
	public static final ForgeConfigSpec.DoubleValue CLIENT_RENDER_INSET;

	public static final ForgeConfigSpec.DoubleValue[] WHEEL_SPEED = new ForgeConfigSpec.DoubleValue[WheelSize.values().length];
	public static final ForgeConfigSpec.IntValue[] WHEEL_STRESS = new ForgeConfigSpec.IntValue[WheelSize.values().length];
	public static final ForgeConfigSpec.IntValue[] WHEEL_UPGRADE_COST = new ForgeConfigSpec.IntValue[WheelSize.values().length];
	public static final ForgeConfigSpec.IntValue BEARING_UPGRADE_COST;

	public static final ForgeConfigSpec.DoubleValue SPIN_WATER_FRACTION;
	public static final ForgeConfigSpec.BooleanValue SPIN_BOTH_SIDES_CANCEL;
	public static final ForgeConfigSpec.BooleanValue SPIN_SIDE_NEEDS_MOVING;
	public static final ForgeConfigSpec.BooleanValue SPIN_BOTTOM_FLOW;
	public static final ForgeConfigSpec.BooleanValue SPIN_RIVER_IGNORES_PUSH;
	public static final ForgeConfigSpec.BooleanValue COMPAT_PICKY_WHEELS;

	public static final ForgeConfigSpec.DoubleValue GLOBAL_SPEED;
	public static final ForgeConfigSpec.DoubleValue GLOBAL_STRESS;

	public static final ForgeConfigSpec.DoubleValue BEARING_EFFICIENCY;
	public static final ForgeConfigSpec.DoubleValue BEARING_LAYER_BONUS;
	public static final ForgeConfigSpec.IntValue BEARING_MAX_LAYERS;
	public static final ForgeConfigSpec.IntValue BEARING_MAX_RADIUS;
	public static final ForgeConfigSpec.IntValue BEARING_MAX_DEPTH;
	public static final ForgeConfigSpec.DoubleValue BEARING_BASE_STRESS;
	public static final ForgeConfigSpec.DoubleValue BEARING_SPEED_FACTOR;
	public static final ForgeConfigSpec.BooleanValue BEARING_GLUELESS;
	public static final ForgeConfigSpec.DoubleValue BEARING_MIN_RIM_FILL;
	public static final ForgeConfigSpec.IntValue BEARING_MIN_SPOKES;
	public static final ForgeConfigSpec.IntValue BEARING_SPOKE_PER_REACH;
	public static final ForgeConfigSpec.IntValue BEARING_RULES_FROM_REACH;
	public static final ForgeConfigSpec.IntValue BEARING_WATER_INSET_MAX;
	public static final ForgeConfigSpec.IntValue BEARING_WATER_INSET_PER_REACH;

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
			WHEEL_UPGRADE_COST[size.ordinal()] = b.comment("A material upgrade costs this many times the material's count")
				.defineInRange("upgradeCost", size.upgradeCostFactor(), 0, 64);
			b.pop();
		}
		b.pop();

		b.comment("The spin rule, for big wheels and bearing wheels alike: water under the wheel and moving water down one side.")
			.push("spin");
		SPIN_WATER_FRACTION = b.comment("Share of the cells along the bottom edge, and along one side edge, that must hold water")
			.defineInRange("waterFraction", 0.5, 0.01, 1.0);
		SPIN_BOTH_SIDES_CANCEL = b.comment("Moving water down both sides cancels out and stops the wheel")
			.define("bothSidesCancel", true);
		SPIN_SIDE_NEEDS_MOVING = b.comment("The side water must be moving (flowing or falling); false lets source blocks count too")
			.define("sideNeedsMovingWater", true);
		SPIN_BOTTOM_FLOW = b.comment("River mode: a wheel also turns, at full speed, when at least waterFraction of its bottom cells hold water",
			"moving across its face (a river or flowing water, read like Create's wheels read flow), with no waterfall.",
			"The flow sets the direction. Off by default")
			.define("bottomFlowSpins", false);
		SPIN_RIVER_IGNORES_PUSH = b.comment("River water (fluid tag createmillrace:river_water, TerraFirmaCraft's by default) at the surface counts",
			"only its horizontal flow, for Millrace's wheels and Create's own. TFC's river water is always 'falling', so next",
			"to a bank, a block or another wheel it otherwise reads as a waterfall and Create's wheels stop. Off by default")
			.define("riverIgnoresWaterfallPush", false);
		b.pop();

		b.comment("Water Wheel Bearing. A wheel whose blocks reach N blocks from the axis needs water in ring N+1,",
			"like a big wheel of the same size: it turns at speedFactor/(N+1) RPM and gives",
			"baseStress * ((N+1)/2)^2 SU * efficiency * (1 + layerBonus * (extra layers)).")
			.push("bearing");
		BEARING_EFFICIENCY = b.comment("Fraction of a fixed big wheel's stress that a bearing wheel of the same size gives")
			.defineInRange("efficiency", 0.75, 0.0, 100.0);
		BEARING_LAYER_BONUS = b.comment("Extra stress for every additional layer of wheel depth (0.5 = +50%)")
			.defineInRange("layerBonus", 0.5, 0.0, 100.0);
		BEARING_MAX_LAYERS = b.comment("Most layers of depth that add stress")
			.defineInRange("maxLayers", 3, 1, 32);
		BEARING_MAX_RADIUS = b.comment("Largest wheel radius (blocks from the axis) that still turns")
			.defineInRange("maxRadius", 15, 1, 64);
		BEARING_MAX_DEPTH = b.comment("Deepest wheel (layers along the axle) that still turns")
			.defineInRange("maxDepth", 32, 1, 256);
		BEARING_BASE_STRESS = b.comment("SU of a bearing wheel with its water ring 2 blocks out (Create's large wheel: 512)")
			.defineInRange("baseStress", 512.0, 0.0, 1_000_000.0);
		BEARING_SPEED_FACTOR = b.comment("RPM times the ring distance (Create's wheels: 8, so a ring 2 out turns at 4 RPM)")
			.defineInRange("speedFactor", 8.0, 0.01, 1024.0);
		BEARING_UPGRADE_COST = b.comment("A material upgrade on a bearing costs this many times the material's count")
			.defineInRange("upgradeCost", 1, 0, 64);
		BEARING_GLUELESS = b.comment("Blocks touching each other in the bearing's front layer join the wheel without super glue",
			"(deeper layers still need glue or chassis, so the channel walls are not picked up)")
			.define("gluelessFrontLayer", true);
		BEARING_MIN_RIM_FILL = b.comment("Share of the wheel's outer edge (all the way round, averaged over its layers) that must reach",
			"out to the water ring. 0 turns the rule off")
			.defineInRange("minRimFill", 0.7, 0.0, 1.0);
		BEARING_MIN_SPOKES = b.comment("Fewest separate spokes joining the rim to the hub, counted halfway out (a solid disc always passes)")
			.defineInRange("minSpokes", 3, 0, 64);
		BEARING_SPOKE_PER_REACH = b.comment("One more spoke is needed for every this many blocks of reach (0: never more than minSpokes)")
			.defineInRange("spokePerReach", 4, 0, 64);
		BEARING_RULES_FROM_REACH = b.comment("The rim and spoke rules apply to wheels that reach at least this far from the axis",
			"(2: the one-block and 3x3 wheels are not checked)")
			.defineInRange("shapeRulesFromReach", 2, 0, 64);
		BEARING_WATER_INSET_MAX = b.comment("Water may also run up to this many cells inside the water ring, through the wheel's outer blocks",
			"(the cells counted: 1 + reach / waterInsetPerReach, at most this, never next to the hub)")
			.defineInRange("waterInsetMax", 3, 0, 16);
		BEARING_WATER_INSET_PER_REACH = b.comment("One more cell of water inside the ring for every this many blocks of reach (0: always 1)")
			.defineInRange("waterInsetPerReach", 6, 0, 64);
		b.pop();

		b.comment("Other mods").push("compat");
		COMPAT_PICKY_WHEELS = b.comment("With Create Picky Wheels installed, Millrace's wheels follow its water wheel rules too: its biome tags",
			"(no power outside its whitelist, boost in its boosted biomes) and its body-of-water boost or penalty, read from",
			"its own config")
			.define("followPickyWheels", true);
		b.pop();

		b.push("general");
		GLOBAL_SPEED = b.comment("Multiplies the speed of every wheel and bearing").defineInRange("speedMultiplier", 1.0, 0.01, 100.0);
		GLOBAL_STRESS = b.comment("Multiplies the stress capacity of every wheel and bearing").defineInRange("stressMultiplier", 1.0, 0.0, 1000.0);
		WATER_CHECK_INTERVAL = b.comment("Ticks between water checks").defineInRange("waterCheckInterval", 20, 1, 1200);
		b.pop();

		SPEC = b.build();

		ForgeConfigSpec.Builder c = new ForgeConfigSpec.Builder();
		CLIENT_RENDER_INSET = c.comment("How far (in blocks) a turning bearing wheel is drawn inside its outer faces, so the water",
			"beside and through it draws over it instead of flickering. 0 turns it off")
			.defineInRange("wheelRenderInset", 0.02, 0.0, 0.25);
		CLIENT_SPEC = c.build();
	}

	public static float renderInset() {
		return CLIENT_SPEC.isLoaded() ? CLIENT_RENDER_INSET.get().floatValue() : 0.02f;
	}

	private MillraceConfig() {}

	private static double get(ForgeConfigSpec.DoubleValue v, double fallback) {
		return SPEC.isLoaded() ? v.get() : fallback;
	}

	private static int get(ForgeConfigSpec.IntValue v, int fallback) {
		return SPEC.isLoaded() ? v.get() : fallback;
	}

	private static String key(WheelSize size) {
		return size.span() + "x" + size.span();
	}

	public static double speedMultiplier() {
		return MillraceSettings.number(get(GLOBAL_SPEED, 1), "speed_multiplier");
	}

	public static double stressMultiplier() {
		return MillraceSettings.number(get(GLOBAL_STRESS, 1), "stress_multiplier");
	}

	public static float wheelSpeed(WheelSize size) {
		double speed = MillraceSettings.number(get(WHEEL_SPEED[size.ordinal()], size.defaultSpeed()), "wheels", key(size), "speed");
		return (float) (speed * speedMultiplier());
	}

	public static float wheelStress(WheelSize size) {
		double stress = MillraceSettings.number(get(WHEEL_STRESS[size.ordinal()], size.defaultStress()), "wheels", key(size), "stress");
		return (float) (stress * stressMultiplier());
	}

	/** Speed of a bearing wheel whose water ring is {@code ring} blocks from the axis. */
	public static float bearingSpeed(int ring) {
		double factor = MillraceSettings.number(get(BEARING_SPEED_FACTOR, 8), "bearing", "speed_factor");
		return (float) (factor / ring * speedMultiplier());
	}

	/** Stress of a bearing wheel whose water ring is {@code ring} blocks from the axis, {@code layers} deep. */
	public static float bearingStress(int ring, int layers) {
		int maxLayers = (int) MillraceSettings.number(get(BEARING_MAX_LAYERS, 3), "bearing", "max_layers");
		int extra = Math.max(0, Math.min(layers, maxLayers) - 1);
		double baseStress = MillraceSettings.number(get(BEARING_BASE_STRESS, 512), "bearing", "base_stress");
		double efficiency = MillraceSettings.number(get(BEARING_EFFICIENCY, 0.75), "bearing", "efficiency");
		double layerBonus = MillraceSettings.number(get(BEARING_LAYER_BONUS, 0.5), "bearing", "layer_bonus");
		double base = baseStress * (ring / 2.0) * (ring / 2.0);
		return (float) (base * efficiency * (1 + layerBonus * extra) * stressMultiplier());
	}

	public static int bearingMaxRadius() {
		return (int) MillraceSettings.number(get(BEARING_MAX_RADIUS, 15), "bearing", "max_radius");
	}

	public static int bearingMaxDepth() {
		return (int) MillraceSettings.number(get(BEARING_MAX_DEPTH, 32), "bearing", "max_depth");
	}

	public static double bearingMinRimFill() {
		return MillraceSettings.number(get(BEARING_MIN_RIM_FILL, 0.7), "bearing", "min_rim_fill");
	}

	public static int bearingMinSpokes() {
		return (int) MillraceSettings.number(get(BEARING_MIN_SPOKES, 3), "bearing", "min_spokes");
	}

	public static int bearingSpokePerReach() {
		return (int) MillraceSettings.number(get(BEARING_SPOKE_PER_REACH, 4), "bearing", "spoke_per_reach");
	}

	public static int bearingShapeRulesFromReach() {
		return (int) MillraceSettings.number(get(BEARING_RULES_FROM_REACH, 2), "bearing", "shape_rules_from_reach");
	}

	public static int bearingWaterInsetMax() {
		return (int) MillraceSettings.number(get(BEARING_WATER_INSET_MAX, 3), "bearing", "water_inset_max");
	}

	public static int bearingWaterInsetPerReach() {
		return (int) MillraceSettings.number(get(BEARING_WATER_INSET_PER_REACH, 6), "bearing", "water_inset_per_reach");
	}

	/** Material items a big wheel's upgrade costs, as a multiple of the material's count. */
	public static int upgradeCost(WheelSize size) {
		return (int) MillraceSettings.number(get(WHEEL_UPGRADE_COST[size.ordinal()], size.upgradeCostFactor()), "wheels", key(size), "upgrade_cost");
	}

	public static int bearingUpgradeCost() {
		return (int) MillraceSettings.number(get(BEARING_UPGRADE_COST, 1), "bearing", "upgrade_cost");
	}

	public static double spinWaterFraction() {
		return MillraceSettings.number(get(SPIN_WATER_FRACTION, 0.5), "spin", "water_fraction");
	}

	public static boolean spinBothSidesCancel() {
		return MillraceSettings.bool(!SPEC.isLoaded() || SPIN_BOTH_SIDES_CANCEL.get(), "spin", "both_sides_cancel");
	}

	public static boolean spinSideNeedsMovingWater() {
		return MillraceSettings.bool(!SPEC.isLoaded() || SPIN_SIDE_NEEDS_MOVING.get(), "spin", "side_needs_moving_water");
	}

	public static boolean followPickyWheels() {
		return MillraceSettings.bool(!SPEC.isLoaded() || COMPAT_PICKY_WHEELS.get(), "compat", "follow_picky_wheels");
	}

	public static boolean riverIgnoresWaterfallPush() {
		return MillraceSettings.bool(SPEC.isLoaded() && SPIN_RIVER_IGNORES_PUSH.get(), "spin", "river_ignores_waterfall_push");
	}

	public static boolean spinBottomFlowSpins() {
		return MillraceSettings.bool(SPEC.isLoaded() && SPIN_BOTTOM_FLOW.get(), "spin", "bottom_flow_spins");
	}

	public static boolean glueless() {
		return MillraceSettings.bool(!SPEC.isLoaded() || BEARING_GLUELESS.get(), "bearing", "glueless_front_layer");
	}

	public static int waterCheckInterval() {
		return Math.max(1, (int) MillraceSettings.number(get(WATER_CHECK_INTERVAL, 20), "water_check_interval"));
	}
}
