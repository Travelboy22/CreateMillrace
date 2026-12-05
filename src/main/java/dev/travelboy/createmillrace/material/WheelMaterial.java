package dev.travelboy.createmillrace.material;

import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Ingredient;

/**
 * A wheel material, loaded from {@code data/<namespace>/millrace/wheel_materials/<name>.json}.
 * <pre>
 * {
 *   "ingredient": { "tag": "c:plates/brass" },   // what you right-click a wheel or bearing with
 *   "count": 2,                                  // items per upgrade (big wheels: x2 / x3 / x4 for 7x7 / 9x9 / 11x11)
 *   "tier": 3,                                   // sort order in tooltips and JEI-style lists
 *   "stress_multiplier": 3.0,
 *   "speed_multiplier": 1.0,
 *   "textures": { "planks": "create:block/brass_casing", "log": "create:block/brass_block", "log_top": "create:block/brass_block" },
 *   "retexture_from_item": false,                // true: take the look from the clicked block (planks), like Create's wheels
 *   "wheels": true, "bearings": true,            // what it can be applied to
 *   "enabled": true                              // false switches the material off (modpacks, KubeJS)
 * }
 * </pre>
 */
public record WheelMaterial(Ingredient ingredient, int count, int tier, float stressMultiplier, float speedMultiplier,
	Optional<Textures> textures, boolean retextureFromItem, boolean wheels, boolean bearings, boolean enabled) {

	public record Textures(ResourceLocation planks, ResourceLocation log, ResourceLocation logTop) {
		public static final Codec<Textures> CODEC = RecordCodecBuilder.create(i -> i.group(
			ResourceLocation.CODEC.fieldOf("planks").forGetter(Textures::planks),
			ResourceLocation.CODEC.fieldOf("log").forGetter(Textures::log),
			ResourceLocation.CODEC.fieldOf("log_top").forGetter(Textures::logTop)
		).apply(i, Textures::new));
	}

	public static final Codec<WheelMaterial> CODEC = RecordCodecBuilder.create(i -> i.group(
		Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(WheelMaterial::ingredient),
		Codec.intRange(0, 64).optionalFieldOf("count", 1).forGetter(WheelMaterial::count),
		Codec.INT.optionalFieldOf("tier", 0).forGetter(WheelMaterial::tier),
		Codec.floatRange(0, 10000).optionalFieldOf("stress_multiplier", 1f).forGetter(WheelMaterial::stressMultiplier),
		Codec.floatRange(0.01f, 100).optionalFieldOf("speed_multiplier", 1f).forGetter(WheelMaterial::speedMultiplier),
		Textures.CODEC.optionalFieldOf("textures").forGetter(WheelMaterial::textures),
		Codec.BOOL.optionalFieldOf("retexture_from_item", false).forGetter(WheelMaterial::retextureFromItem),
		Codec.BOOL.optionalFieldOf("wheels", true).forGetter(WheelMaterial::wheels),
		Codec.BOOL.optionalFieldOf("bearings", true).forGetter(WheelMaterial::bearings),
		Codec.BOOL.optionalFieldOf("enabled", true).forGetter(WheelMaterial::enabled)
	).apply(i, WheelMaterial::new));
}
