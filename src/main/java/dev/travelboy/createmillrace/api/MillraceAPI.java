package dev.travelboy.createmillrace.api;

import java.util.List;
import java.util.Map;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;

import dev.travelboy.createmillrace.MillraceConfig;
import dev.travelboy.createmillrace.MillraceSettings;
import dev.travelboy.createmillrace.material.WheelMaterials;
import dev.travelboy.createmillrace.wheel.WheelSize;

/**
 * Static helpers for scripts and other mods; the KubeJS integration binds this class as {@code Millrace}.
 * <p>
 * Settings and materials set here sit on top of the datapack ones and are cleared whenever server scripts reload, so
 * a server script sets them again each time:
 * <pre>
 * Millrace.setting('bearing.min_rim_fill', 0.5)
 * Millrace.addMaterial('kubejs:gold', { ingredient: { item: 'minecraft:gold_ingot' }, count: 4, stress_multiplier: 2.5 })
 * </pre>
 */
public final class MillraceAPI {
	private MillraceAPI() {}

	/** Sets a setting by dotted path, as in the settings JSON ({@code "wheels.7x7.stress"}, {@code "bearing.max_radius"}). */
	public static void setting(String path, Object value) {
		MillraceSettings.setScript(path.split("\\."), toJson(value));
	}

	/** The current value of a numeric setting (script, then datapack, then config), or {@code fallback}. */
	public static double getSetting(String path, double fallback) {
		return MillraceSettings.number(fallback, path.split("\\."));
	}

	/** Removes every setting and material scripts added (done automatically before server scripts load). */
	public static void clearScripts() {
		MillraceSettings.clearScript();
		WheelMaterials.clearScript();
	}

	/**
	 * Adds or replaces a wheel material, in the same format as a {@code millrace/wheel_materials} file. Takes a script
	 * object or a JSON string. Clients get it with the next material sync (on join and on /reload).
	 */
	public static void addMaterial(String id, Object json) {
		JsonElement element = json instanceof CharSequence s ? JsonParser.parseString(s.toString()) : toJson(json);
		WheelMaterials.putScript(net.minecraft.resources.ResourceLocation.parse(id), element);
	}

	/** Ids of every loaded material, datapack and script. */
	public static List<String> getMaterials() {
		return WheelMaterials.all().keySet().stream().map(Object::toString).sorted().toList();
	}

	/** Speed (RPM) of a fixed big wheel, {@code "7x7"}, {@code "9x9"} or {@code "11x11"}, before materials. */
	public static float wheelSpeed(String size) {
		return MillraceConfig.wheelSpeed(size(size));
	}

	/** Stress capacity (SU) of a fixed big wheel at full speed, before materials. */
	public static float wheelStress(String size) {
		return MillraceConfig.wheelStress(size(size));
	}

	/** Speed (RPM) of a bearing wheel that reaches {@code reach} blocks from the axle. */
	public static float bearingSpeed(int reach) {
		return MillraceConfig.bearingSpeed(reach + 1);
	}

	/** Stress capacity (SU) of a bearing wheel that reaches {@code reach} blocks, {@code layers} deep, before materials. */
	public static float bearingStress(int reach, int layers) {
		return MillraceConfig.bearingStress(reach + 1, layers);
	}

	private static WheelSize size(String size) {
		for (WheelSize s : WheelSize.values())
			if ((s.span() + "x" + s.span()).equals(size) || s.id().equals(size))
				return s;
		throw new IllegalArgumentException("Unknown wheel size " + size + " (7x7, 9x9 or 11x11)");
	}

	/** Script values (maps, lists, numbers, strings, booleans) to JSON. */
	public static JsonElement toJson(Object value) {
		if (value == null)
			return JsonNull.INSTANCE;
		if (value instanceof JsonElement e)
			return e;
		if (value instanceof Boolean b)
			return new JsonPrimitive(b);
		if (value instanceof Number n) {
			double d = n.doubleValue();
			if (d == Math.rint(d) && Math.abs(d) < 1e15)
				return new JsonPrimitive(n.longValue()); // scripts hand over whole numbers as doubles
			return new JsonPrimitive(d);
		}
		if (value instanceof CharSequence s)
			return new JsonPrimitive(s.toString());
		if (value instanceof Map<?, ?> map) {
			JsonObject o = new JsonObject();
			map.forEach((k, v) -> o.add(String.valueOf(k), toJson(v)));
			return o;
		}
		if (value instanceof Iterable<?> it) {
			JsonArray a = new JsonArray();
			it.forEach(v -> a.add(toJson(v)));
			return a;
		}
		if (value.getClass().isArray()) {
			JsonArray a = new JsonArray();
			for (int i = 0; i < java.lang.reflect.Array.getLength(value); i++)
				a.add(toJson(java.lang.reflect.Array.get(value, i)));
			return a;
		}
		return new JsonPrimitive(String.valueOf(value));
	}
}
