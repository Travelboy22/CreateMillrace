package dev.travelboy.createmillrace.compat;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import dev.travelboy.createmillrace.CreateMillrace;
import dev.travelboy.createmillrace.MillraceConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/**
 * Create Picky Wheels support. That mod limits Create's own water wheels to certain biomes and rewards a large body of
 * water; when it is installed (and the setting compat.followPickyWheels is on), Millrace's big wheels and bearing
 * wheels follow the same rules, read from Picky Wheels' own config and biome tags so a pack tunes both mods at once:
 * <ul>
 * <li>outside the biome tag {@code createpickywheels:waterwheels_whitelist} a wheel gives no power;</li>
 * <li>in {@code createpickywheels:waterwheels_boosted} (rivers by default) it gets the biome boost, elsewhere in the
 * whitelist the biome penalty (speed and stress multipliers);</li>
 * <li>from the water under the wheel, the connected water is counted the way Picky Wheels counts it (source or
 * waterlogged blocks, and flowing water if it accepts that) up to its threshold within its range: reaching it gives
 * the source boost, falling short the source penalty, or no power if Picky Wheels doesn't allow default conditions.</li>
 * </ul>
 * Millrace's own spin rule still decides whether and which way a wheel turns; these rules scale its output. Picky
 * Wheels is never needed to build or run Millrace: its config is read by reflection, its tags by id.
 */
public final class PickyWheels {
	public static final String MOD_ID = "createpickywheels";
	private static final String CONFIG = "zeh.createpickywheels.common.Configuration";
	private static final TagKey<Biome> WHITELIST = TagKey.create(Registries.BIOME,
		ResourceLocation.fromNamespaceAndPath(MOD_ID, "waterwheels_whitelist"));
	private static final TagKey<Biome> BOOSTED = TagKey.create(Registries.BIOME,
		ResourceLocation.fromNamespaceAndPath(MOD_ID, "waterwheels_boosted"));

	/** 0: not applied; 1: outside its biomes; 2: small body of water (penalty); 3: large body of water (boost); 4: too little water. */
	public record Factors(float speed, float stress, int state) {
		public static final Factors NONE = new Factors(1, 1, 0);

		public boolean stops() {
			return state == 1 || state == 4;
		}

		public CompoundTag write() {
			CompoundTag tag = new CompoundTag();
			tag.putFloat("Speed", speed);
			tag.putFloat("Stress", stress);
			tag.putInt("State", state);
			return tag;
		}

		public static Factors read(CompoundTag tag) {
			return tag.contains("State") ? new Factors(tag.getFloat("Speed"), tag.getFloat("Stress"), tag.getInt("State")) : NONE;
		}
	}

	private static Boolean loaded;

	private PickyWheels() {}

	public static boolean loaded() {
		if (loaded == null)
			loaded = net.neoforged.fml.ModList.get() != null && net.neoforged.fml.ModList.get().isLoaded(MOD_ID);
		return loaded;
	}

	/**
	 * The multipliers for a wheel. {@code biomePos} is where the biome is read (the wheel's centre or the bearing),
	 * {@code waterStarts} the cells the water search starts from (the wheel's water ring).
	 */
	public static Factors evaluate(Level level, BlockPos biomePos, List<BlockPos> waterStarts) {
		if (level == null || !loaded() || !MillraceConfig.followPickyWheels() || !bool("WATERWHEELS_ENABLED", true))
			return Factors.NONE;
		Holder<Biome> biome = level.getBiome(biomePos);
		if (!biome.is(WHITELIST))
			return new Factors(0, 0, 1);
		boolean boosted = biome.is(BOOSTED);
		float speed = (float) (boosted ? dbl("WATERWHEELS_BIOME_RPM_BOOST", 1.0) : dbl("WATERWHEELS_BIOME_RPM_PENALTY", 0.75));
		float stress = (float) (boosted ? dbl("WATERWHEELS_BIOME_STRESS_BOOST", 1.25) : dbl("WATERWHEELS_BIOME_STRESS_PENALTY", 0.5));

		int threshold = Math.max(1, num("WATERWHEELS_SOURCE_THRESHOLD", 512));
		int range = Math.max(1, num("WATERWHEELS_SOURCE_RANGE", 64));
		if (countWater(level, biomePos, waterStarts, threshold, range) >= threshold)
			return new Factors(speed * (float) dbl("WATERWHEELS_SOURCE_RPM_BOOST", 1.5),
				stress * (float) dbl("WATERWHEELS_SOURCE_STRESS_BOOST", 1.25), 3);
		if (!bool("WATERWHEELS_LOSDOS", true))
			return new Factors(0, 0, 4);
		return new Factors(speed * (float) dbl("WATERWHEELS_SOURCE_RPM_PENALTY", 0.5),
			stress * (float) dbl("WATERWHEELS_SOURCE_STRESS_PENALTY", 0.5), 2);
	}

	/** Connected water from the starts, as Picky Wheels counts it, stopping at {@code threshold}. */
	static int countWater(Level level, BlockPos centre, List<BlockPos> starts, int threshold, int range) {
		boolean flowing = bool("WATERWHEELS_ACCEPTS_FLOWING", false);
		int shallowness = num("WATERWHEELS_MINIMUM_SHALLOWNESS", 3);
		Set<BlockPos> seen = new HashSet<>();
		ArrayDeque<BlockPos> todo = new ArrayDeque<>();
		for (BlockPos p : starts)
			if (seen.add(p) && counts(level.getBlockState(p), flowing, shallowness))
				todo.add(p);
		int count = 0;
		while (!todo.isEmpty() && count < threshold) {
			BlockPos p = todo.poll();
			count++;
			for (Direction d : Direction.values()) {
				BlockPos n = p.relative(d);
				if (n.distManhattan(centre) > range || !seen.add(n) || !level.isLoaded(n))
					continue;
				if (counts(level.getBlockState(n), flowing, shallowness))
					todo.add(n);
			}
		}
		return count;
	}

	/** Picky Wheels' rule for a block the wheel can draw on. */
	private static boolean counts(BlockState state, boolean flowing, int shallowness) {
		if (state.hasProperty(BlockStateProperties.WATERLOGGED))
			return state.getValue(BlockStateProperties.WATERLOGGED);
		if (!(state.getBlock() instanceof LiquidBlock) || state.getFluidState().isEmpty())
			return false;
		int level = state.getValue(LiquidBlock.LEVEL);
		return level == 0 || (flowing && level <= shallowness);
	}

	// ------------------------------------------------------------------ Picky Wheels' config, by reflection

	private static Object value(String field) {
		try {
			Object holder = Class.forName(CONFIG).getField(field).get(null);
			return holder == null ? null : holder.getClass().getMethod("get").invoke(holder);
		} catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
			CreateMillrace.LOGGER.debug("Picky Wheels config {} unavailable: {}", field, e.toString());
			return null;
		}
	}

	private static boolean bool(String field, boolean fallback) {
		return value(field) instanceof Boolean b ? b : fallback;
	}

	private static double dbl(String field, double fallback) {
		return value(field) instanceof Number n ? n.doubleValue() : fallback;
	}

	private static int num(String field, int fallback) {
		return value(field) instanceof Number n ? n.intValue() : fallback;
	}
}
