package dev.travelboy.createmillrace.material;

import java.util.Optional;

import dev.travelboy.createmillrace.CreateMillrace;
import net.minecraft.core.HolderGetter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The material a wheel or bearing has, as stored on its block entity. It keeps its own copy of the look and the
 * multipliers so clients can render it without the datapack, and so a removed material keeps working.
 * The server refreshes the multipliers from the datapack on every water check.
 */
public record AppliedMaterial(ResourceLocation id, Optional<BlockState> planks,
	Optional<WheelMaterial.Textures> textures, float stressMultiplier, float speedMultiplier) {

	public static final ResourceLocation WOOD = CreateMillrace.id("wood");
	public static final AppliedMaterial DEFAULT =
		new AppliedMaterial(WOOD, Optional.of(Blocks.SPRUCE_PLANKS.defaultBlockState()), Optional.empty(), 1, 1);

	public static AppliedMaterial of(ResourceLocation id, WheelMaterial material, Optional<BlockState> planks) {
		return new AppliedMaterial(id, material.retextureFromItem() ? planks : Optional.empty(), material.textures(),
			material.stressMultiplier(), material.speedMultiplier());
	}

	/** Same material and same look. */
	public boolean sameAs(AppliedMaterial other) {
		return id.equals(other.id) && planks.equals(other.planks) && textures.equals(other.textures);
	}

	/** This material with the datapack's current stats and look (the clicked planks stay for wood-style materials). */
	public AppliedMaterial withStats(WheelMaterial material) {
		Optional<WheelMaterial.Textures> look = material.retextureFromItem() ? textures : material.textures();
		return new AppliedMaterial(id, planks, look, material.stressMultiplier(), material.speedMultiplier());
	}

	public Component displayName() {
		return name(id);
	}

	public static Component name(ResourceLocation id) {
		String path = id.getPath();
		String fallback = Character.toUpperCase(path.charAt(0)) + path.substring(1).replace('_', ' ');
		return Component.translatableWithFallback("material." + id.getNamespace() + "." + path, fallback);
	}

	public CompoundTag write() {
		CompoundTag tag = new CompoundTag();
		tag.putString("Id", id.toString());
		planks.ifPresent(s -> tag.put("Planks", NbtUtils.writeBlockState(s)));
		textures.ifPresent(t -> {
			tag.putString("TexPlanks", t.planks().toString());
			tag.putString("TexLog", t.log().toString());
			tag.putString("TexLogTop", t.logTop().toString());
		});
		tag.putFloat("Stress", stressMultiplier);
		tag.putFloat("Speed", speedMultiplier);
		return tag;
	}

	public static AppliedMaterial read(CompoundTag tag, HolderGetter<Block> blocks) {
		if (!tag.contains("Id"))
			return DEFAULT;
		ResourceLocation id = ResourceLocation.tryParse(tag.getString("Id"));
		if (id == null)
			return DEFAULT;
		Optional<BlockState> planks = Optional.empty();
		if (tag.contains("Planks")) {
			BlockState s = NbtUtils.readBlockState(blocks, tag.getCompound("Planks"));
			if (!s.isAir())
				planks = Optional.of(s);
		}
		Optional<WheelMaterial.Textures> textures = Optional.empty();
		if (tag.contains("TexPlanks")) {
			ResourceLocation p = ResourceLocation.tryParse(tag.getString("TexPlanks"));
			ResourceLocation l = ResourceLocation.tryParse(tag.getString("TexLog"));
			ResourceLocation t = ResourceLocation.tryParse(tag.getString("TexLogTop"));
			if (p != null && l != null && t != null)
				textures = Optional.of(new WheelMaterial.Textures(p, l, t));
		}
		float stress = tag.contains("Stress") ? tag.getFloat("Stress") : 1;
		float speed = tag.contains("Speed") ? tag.getFloat("Speed") : 1;
		return new AppliedMaterial(id, planks, textures, stress, speed);
	}
}
