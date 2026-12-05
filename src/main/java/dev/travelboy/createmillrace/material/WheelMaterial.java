package dev.travelboy.createmillrace.material;

import java.util.Optional;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.crafting.Ingredient;

/**
 * A wheel material, loaded from {@code data/<namespace>/millrace/wheel_materials/<name>.json}.
 * <pre>
 * {
 *   "ingredient": { "tag": "forge:plates/brass" },  // what you right-click a wheel or bearing with
 *   "count": 4,                                     // items per upgrade (big wheels: x2 / x3 / x4 for 7x7 / 9x9 / 11x11)
 *   "tier": 3,                                      // sort order
 *   "stress_multiplier": 3.0,
 *   "speed_multiplier": 1.0,
 *   "textures": { "planks": "create:block/brass_casing", "log": "create:block/brass_block", "log_top": "create:block/brass_block" },
 *   "retexture_from_item": false,                   // true: take the look from the clicked block (planks), like Create's wheels
 *   "wheels": true, "bearings": true,               // what it can be applied to
 *   "enabled": true                                 // false switches the material off (modpacks, KubeJS)
 * }
 * </pre>
 */
public record WheelMaterial(Ingredient ingredient, int count, int tier, float stressMultiplier, float speedMultiplier,
	Optional<Textures> textures, boolean retextureFromItem, boolean wheels, boolean bearings, boolean enabled) {

	public record Textures(ResourceLocation planks, ResourceLocation log, ResourceLocation logTop) {}

	public static WheelMaterial fromJson(JsonObject json) {
		Ingredient ingredient = Ingredient.fromJson(GsonHelper.getNonNull(json, "ingredient"), false);
		int count = GsonHelper.getAsInt(json, "count", 1);
		if (count < 0 || count > 64)
			throw new JsonParseException("count must be 0..64");
		float stress = GsonHelper.getAsFloat(json, "stress_multiplier", 1f);
		float speed = GsonHelper.getAsFloat(json, "speed_multiplier", 1f);
		if (stress < 0 || speed < 0.01f)
			throw new JsonParseException("stress_multiplier must be >= 0 and speed_multiplier >= 0.01");
		Optional<Textures> textures = Optional.empty();
		if (json.has("textures")) {
			JsonObject t = GsonHelper.getAsJsonObject(json, "textures");
			textures = Optional.of(new Textures(new ResourceLocation(GsonHelper.getAsString(t, "planks")),
				new ResourceLocation(GsonHelper.getAsString(t, "log")),
				new ResourceLocation(GsonHelper.getAsString(t, "log_top"))));
		}
		return new WheelMaterial(ingredient, count, GsonHelper.getAsInt(json, "tier", 0), stress, speed, textures,
			GsonHelper.getAsBoolean(json, "retexture_from_item", false), GsonHelper.getAsBoolean(json, "wheels", true),
			GsonHelper.getAsBoolean(json, "bearings", true), GsonHelper.getAsBoolean(json, "enabled", true));
	}
}
