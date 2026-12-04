package dev.travelboy.createmillrace.book;

import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/**
 * Advancement criterion {@code createmillrace:millrace} with an {@code event} name, fired when a player builds a
 * wheel or watches one start turning. Used by the tutorials in The Millwright's Handbook. Events: wheel_built,
 * wheel_turning, big_wheel_turning, material_upgraded, bearing_assembled, bearing_turning.
 */
public class MillraceTrigger extends SimpleCriterionTrigger<MillraceTrigger.Instance> {
	/** How far from a wheel a player may be to see it start turning. */
	private static final double NEARBY = 32;

	public record Instance(Optional<ContextAwarePredicate> player, String event) implements SimpleInstance {
		public static final Codec<Instance> CODEC = RecordCodecBuilder.create(i -> i.group(
			EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(Instance::player),
			Codec.STRING.fieldOf("event").forGetter(Instance::event)
		).apply(i, Instance::new));
	}

	@Override
	public Codec<Instance> codec() {
		return Instance.CODEC;
	}

	public void trigger(ServerPlayer player, String event) {
		trigger(player, inst -> inst.event().equals(event));
	}

	/** Fires {@code event} for a player who caused it (ignored for fake or absent players). */
	public static void fire(Player player, String event) {
		if (player instanceof ServerPlayer sp && !(sp instanceof net.neoforged.neoforge.common.util.FakePlayer))
			BookRegistry.MILLRACE_TRIGGER.get().trigger(sp, event);
	}

	/** Fires {@code event} for every player near {@code pos}. */
	public static void fireNear(Level level, BlockPos pos, String event) {
		if (!(level instanceof ServerLevel server))
			return;
		for (ServerPlayer p : server.getEntitiesOfClass(ServerPlayer.class, new AABB(pos).inflate(NEARBY)))
			fire(p, event);
	}
}
