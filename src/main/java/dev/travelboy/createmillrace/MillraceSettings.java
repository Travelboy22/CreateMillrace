package dev.travelboy.createmillrace;

import java.util.Map;
import java.util.TreeMap;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

/**
 * Datapack overrides for the server config, so modpacks (and KubeJS, through its data events or the Millrace binding)
 * can set every number without touching the TOML. Files in {@code data/<namespace>/millrace/settings/*.json} are merged
 * in id order; a key that is present wins over the config file, a key that is left out keeps the config value. Values
 * set by scripts (MillraceAPI.setting) sit on top of both and are cleared when server scripts reload.
 * <pre>
 * {
 *   "wheels": { "7x7": { "speed": 2.6667, "stress": 1152, "upgrade_cost": 2 }, "9x9": { ... }, "11x11": { ... } },
 *   "spin": { "water_fraction": 0.5, "both_sides_cancel": true, "side_needs_moving_water": true, "bottom_flow_spins": false,
 *            "river_ignores_waterfall_push": false },
 *   "bearing": { "efficiency": 0.75, "layer_bonus": 0.5, "max_layers": 3, "max_radius": 15, "max_depth": 32,
 *                "base_stress": 512, "speed_factor": 8, "upgrade_cost": 1, "glueless_front_layer": true,
 *                "min_rim_fill": 0.7, "min_spokes": 3, "spoke_per_reach": 4, "shape_rules_from_reach": 2,
 *                "water_inset_max": 3, "water_inset_per_reach": 6 },
 *   "speed_multiplier": 1.0, "stress_multiplier": 1.0, "water_check_interval": 20
 * }
 * </pre>
 */
public final class MillraceSettings extends SimpleJsonResourceReloadListener {
	public static final String DIRECTORY = "millrace/settings";

	private static volatile JsonObject current = new JsonObject();
	/** Overrides set by scripts (MillraceAPI.setting); checked before the datapack ones, cleared on script reload. */
	private static volatile JsonObject script = new JsonObject();

	public MillraceSettings() {
		super(new com.google.gson.Gson(), DIRECTORY);
	}

	@Override
	protected void apply(Map<ResourceLocation, JsonElement> jsons, ResourceManager manager, ProfilerFiller profiler) {
		JsonObject merged = new JsonObject();
		new TreeMap<>(jsons).forEach((id, json) -> {
			if (json.isJsonObject())
				merge(merged, json.getAsJsonObject());
			else
				CreateMillrace.LOGGER.error("Millrace settings {} is not a JSON object", id);
		});
		current = merged;
		if (!jsons.isEmpty())
			CreateMillrace.LOGGER.info("Loaded Millrace settings overrides from {} file(s)", jsons.size());
	}

	/** Replaces the overrides directly (tests). */
	public static void set(JsonObject settings) {
		current = settings == null ? new JsonObject() : settings;
	}

	private static void merge(JsonObject into, JsonObject from) {
		from.entrySet().forEach(e -> {
			if (e.getValue().isJsonObject() && into.has(e.getKey()) && into.get(e.getKey()).isJsonObject())
				merge(into.getAsJsonObject(e.getKey()), e.getValue().getAsJsonObject());
			else
				into.add(e.getKey(), e.getValue().deepCopy());
		});
	}

	/** Sets one value by path in the script layer. */
	public static synchronized void setScript(String[] path, JsonElement value) {
		JsonObject copy = script.deepCopy();
		JsonObject o = copy;
		for (int i = 0; i < path.length - 1; i++) {
			if (!o.has(path[i]) || !o.get(path[i]).isJsonObject())
				o.add(path[i], new JsonObject());
			o = o.getAsJsonObject(path[i]);
		}
		o.add(path[path.length - 1], value);
		script = copy;
	}

	public static void clearScript() {
		script = new JsonObject();
	}

	private static JsonElement find(String... path) {
		JsonElement fromScript = find(script, path);
		return fromScript != null ? fromScript : find(current, path);
	}

	private static JsonElement find(JsonObject root, String... path) {
		JsonElement e = root;
		for (String key : path) {
			if (e == null || !e.isJsonObject())
				return null;
			e = e.getAsJsonObject().get(key);
		}
		return e;
	}

	public static double number(double fallback, String... path) {
		JsonElement e = find(path);
		try {
			return e != null && e.isJsonPrimitive() ? e.getAsDouble() : fallback;
		} catch (RuntimeException ex) {
			return fallback;
		}
	}

	public static boolean bool(boolean fallback, String... path) {
		JsonElement e = find(path);
		return e != null && e.isJsonPrimitive() && e.getAsJsonPrimitive().isBoolean() ? e.getAsBoolean() : fallback;
	}
}
