package dev.travelboy.createmillrace.material;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.google.gson.JsonElement;

import dev.travelboy.createmillrace.CreateMillrace;
import dev.travelboy.createmillrace.network.MillraceNetwork;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.event.OnDatapackSyncEvent;
import net.minecraftforge.network.PacketDistributor;

/**
 * All wheel materials from datapacks ({@code data/<namespace>/millrace/wheel_materials/*.json}). The server
 * loads them; clients get a copy on join and on /reload so they can predict right-clicks.
 */
public final class WheelMaterials extends SimpleJsonResourceReloadListener {
	public static final String DIRECTORY = "millrace/wheel_materials";

	private static volatile Map<ResourceLocation, WheelMaterial> materials = Map.of();
	/** Everything clients get: the datapack files plus script materials, as JSON text. */
	private static volatile Map<ResourceLocation, String> rawJson = Map.of();
	/** The datapack files alone, and materials added by scripts (MillraceAPI.addMaterial, cleared on script reload). */
	private static volatile Map<ResourceLocation, String> datapackJson = Map.of();
	private static final Map<ResourceLocation, String> SCRIPT_JSON = new java.util.concurrent.ConcurrentHashMap<>();

	private WheelMaterials() {
		super(new com.google.gson.Gson(), DIRECTORY);
	}

	public static void onAddReloadListeners(AddReloadListenerEvent event) {
		event.addListener(new WheelMaterials());
	}

	public static void onDatapackSync(OnDatapackSyncEvent event) {
		MillraceNetwork.MaterialSync payload = new MillraceNetwork.MaterialSync(rawJson);
		if (event.getPlayer() != null)
			MillraceNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(event::getPlayer), payload);
		else
			MillraceNetwork.CHANNEL.send(PacketDistributor.ALL.noArg(), payload);
	}

	@Override
	protected void apply(Map<ResourceLocation, JsonElement> jsons, ResourceManager manager, ProfilerFiller profiler) {
		Map<ResourceLocation, String> raw = new LinkedHashMap<>();
		jsons.forEach((id, json) -> raw.put(id, json.toString()));
		datapackJson = Map.copyOf(raw);
		rebuild();
		CreateMillrace.LOGGER.info("Loaded {} wheel materials", materials.size());
	}

	public static void putScript(ResourceLocation id, JsonElement json) {
		SCRIPT_JSON.put(id, json.toString());
		rebuild();
	}

	public static void clearScript() {
		if (!SCRIPT_JSON.isEmpty()) {
			SCRIPT_JSON.clear();
			rebuild();
		}
	}

	/** Datapack materials with the script ones on top (a script material replaces a datapack one of the same id). */
	private static void rebuild() {
		Map<ResourceLocation, String> merged = new LinkedHashMap<>(datapackJson);
		merged.putAll(SCRIPT_JSON);
		load(merged);
	}

	/** Parses materials from JSON text (datapack load on the server, sync payload on clients). */
	public static void load(Map<ResourceLocation, String> raw) {
		Map<ResourceLocation, WheelMaterial> parsed = new LinkedHashMap<>();
		raw.forEach((id, text) -> {
			try {
				JsonElement json = com.google.gson.JsonParser.parseString(text);
				parsed.put(id, WheelMaterial.fromJson(json.getAsJsonObject()));
			} catch (RuntimeException e) {
				CreateMillrace.LOGGER.error("Bad wheel material {}: {}", id, e.getMessage());
			}
		});
		materials = Map.copyOf(parsed);
		rawJson = Map.copyOf(raw);
	}

	public static Map<ResourceLocation, WheelMaterial> all() {
		return materials;
	}

	public static Optional<WheelMaterial> get(ResourceLocation id) {
		return Optional.ofNullable(materials.get(id));
	}

	/** Sorted by tier, then id. */
	public static List<Map.Entry<ResourceLocation, WheelMaterial>> sorted() {
		return materials.entrySet().stream()
			.sorted(Comparator.<Map.Entry<ResourceLocation, WheelMaterial>>comparingInt(e -> e.getValue().tier())
				.thenComparing(e -> e.getKey().toString()))
			.toList();
	}

	/** The material that the held stack applies, for a wheel ({@code forWheel}) or a bearing. */
	public static Optional<Map.Entry<ResourceLocation, WheelMaterial>> find(ItemStack stack, boolean forWheel) {
		if (stack.isEmpty())
			return Optional.empty();
		for (Map.Entry<ResourceLocation, WheelMaterial> e : sorted()) {
			WheelMaterial m = e.getValue();
			if (m.enabled() && (forWheel ? m.wheels() : m.bearings()) && m.ingredient().test(stack))
				return Optional.of(e);
		}
		return Optional.empty();
	}

	public interface Target {
		AppliedMaterial getMaterial();

		void setMaterial(AppliedMaterial material);
	}

	/**
	 * Right-click handling shared by wheels and bearings: applies the held material, takes {@code count *
	 * costFactor} items (not in creative) and plays Create's material-change particles.
	 */
	public static InteractionResult tryApply(Level level, net.minecraft.core.BlockPos pos, Player player,
		InteractionHand hand, ItemStack stack, Target target, boolean forWheel, int costFactor) {
		Optional<Map.Entry<ResourceLocation, WheelMaterial>> found = find(stack, forWheel);
		if (found.isEmpty())
			return InteractionResult.PASS;
		ResourceLocation id = found.get().getKey();
		WheelMaterial material = found.get().getValue();
		Optional<BlockState> planks = stack.getItem() instanceof BlockItem bi
			? Optional.of(bi.getBlock().defaultBlockState())
			: Optional.empty();
		AppliedMaterial applied = AppliedMaterial.of(id, material, planks);
		if (applied.sameAs(target.getMaterial()))
			return InteractionResult.PASS;

		int cost = Math.max(0, material.count() * Math.max(1, costFactor));
		boolean creative = player != null && player.getAbilities().instabuild;
		if (!creative && stack.getCount() < cost) {
			if (player != null && level.isClientSide)
				player.displayClientMessage(Component.translatable("createmillrace.material.needs", cost,
					stack.getHoverName()).withStyle(ChatFormatting.RED), true);
			// CONSUME, not FAIL: FAIL lets the game go on to use the held item, which placed planks or other
			// block materials against the wheel when there were too few of them
			return InteractionResult.CONSUME;
		}
		if (level.isClientSide)
			return InteractionResult.SUCCESS;
		if (!dev.travelboy.createmillrace.api.MillraceHooks.materialApplying(level, pos, player, id, !forWheel))
			return InteractionResult.CONSUME; // refused by a script: end the click here too

		if (!creative)
			stack.shrink(cost);
		target.setMaterial(applied);
		if (!id.equals(AppliedMaterial.WOOD))
			dev.travelboy.createmillrace.book.MillraceTrigger.fire(player, "material_upgraded");
		BlockState particleState = planks.orElse(level.getBlockState(pos));
		level.levelEvent(LevelEvent.PARTICLES_DESTROY_BLOCK, pos, net.minecraft.world.level.block.Block.getId(particleState));
		return InteractionResult.SUCCESS;
	}
}
