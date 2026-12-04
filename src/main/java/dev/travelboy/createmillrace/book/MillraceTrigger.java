package dev.travelboy.createmillrace.book;

import com.google.gson.JsonObject;
import dev.travelboy.createmillrace.CreateMillrace;
import net.minecraft.advancements.critereon.AbstractCriterionTriggerInstance;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.DeserializationContext;
import net.minecraft.advancements.critereon.SerializationContext;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

/**
 * Advancement criterion {@code createmillrace:millrace} with an {@code event} name, fired when a player builds a
 * wheel or watches one start turning. Used by the tutorials in The Millwright's Handbook. Events: wheel_built,
 * wheel_turning, big_wheel_turning, material_upgraded, bearing_assembled, bearing_turning.
 */
public class MillraceTrigger extends SimpleCriterionTrigger<MillraceTrigger.Instance> {
	public static final ResourceLocation ID = new ResourceLocation(CreateMillrace.MOD_ID, "millrace");
	public static final MillraceTrigger INSTANCE = new MillraceTrigger();
	/** How far from a wheel a player may be to see it start turning. */
	private static final double NEARBY = 32;

	public static class Instance extends AbstractCriterionTriggerInstance {
		private final String event;

		public Instance(ContextAwarePredicate player, String event) {
			super(ID, player);
			this.event = event;
		}

		@Override
		public JsonObject serializeToJson(SerializationContext ctx) {
			JsonObject json = super.serializeToJson(ctx);
			json.addProperty("event", event);
			return json;
		}
	}

	@Override
	public ResourceLocation getId() {
		return ID;
	}

	@Override
	protected Instance createInstance(JsonObject json, ContextAwarePredicate player, DeserializationContext ctx) {
		return new Instance(player, GsonHelper.getAsString(json, "event"));
	}

	public void trigger(ServerPlayer player, String event) {
		trigger(player, inst -> inst.event.equals(event));
	}

	/** Fires {@code event} for a player who caused it (ignored for fake or absent players). */
	public static void fire(Player player, String event) {
		if (player instanceof ServerPlayer sp && !(sp instanceof net.minecraftforge.common.util.FakePlayer)) INSTANCE.trigger(sp, event);
	}

	/** Fires {@code event} for every player near {@code pos}. */
	public static void fireNear(net.minecraft.world.level.Level level, BlockPos pos, String event) {
		if (!(level instanceof ServerLevel server)) return;
		for (ServerPlayer p : server.getEntitiesOfClass(ServerPlayer.class, new AABB(pos).inflate(NEARBY))) fire(p, event);
	}
}
