package dev.travelboy.createmillrace.compat.kubejs;

import org.jetbrains.annotations.Nullable;

import dev.latvian.mods.kubejs.level.KubeLevelEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** {@code MillraceEvents.materialApplied}: a player is putting a material on a wheel or bearing; cancel to stop it. */
public class MaterialAppliedKubeEvent implements KubeLevelEvent {
	private final Level level;
	private final BlockPos pos;
	@Nullable
	private final Player player;
	private final ResourceLocation material;
	private final boolean bearing;

	MaterialAppliedKubeEvent(Level level, BlockPos pos, @Nullable Player player, ResourceLocation material, boolean bearing) {
		this.level = level;
		this.pos = pos;
		this.player = player;
		this.material = material;
		this.bearing = bearing;
	}

	@Override
	public Level getLevel() {
		return level;
	}

	public BlockPos getPos() {
		return pos;
	}

	@Nullable
	public Player getPlayer() {
		return player;
	}

	public String getMaterial() {
		return material.toString();
	}

	public boolean isBearing() {
		return bearing;
	}
}
