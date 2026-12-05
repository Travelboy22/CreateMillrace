package dev.travelboy.createmillrace.api;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Java hooks at Millrace's key moments, for other mods and for the optional KubeJS integration
 * ({@code compat.kubejs}, which turns them into {@code MillraceEvents} script events). The mod itself never refers to
 * KubeJS: it only calls these hooks, and they do nothing while no listener is registered.
 * <p>
 * All hooks run on the logical server only.
 */
public final class MillraceHooks {
	private static final List<Listener> LISTENERS = new CopyOnWriteArrayList<>();

	private MillraceHooks() {}

	public interface Listener {
		/** A wheel worked out its speed (RPM) and stress capacity (SU at that speed); change them on {@code output}. */
		default void wheelOutput(WheelOutput output) {}

		/** A player is putting a material on a wheel or bearing; return false to stop it. */
		default boolean materialApplying(Level level, BlockPos pos, @Nullable Player player, ResourceLocation material,
			boolean bearing) {
			return true;
		}

		/**
		 * A bearing wheel's shape was checked against the rules ({@code passes}); return true or false to decide
		 * yourself, or null to keep the result.
		 */
		@Nullable
		default Boolean wheelShape(Level level, BlockPos bearing, int reach, int layers, float rimFill, int spokes,
			int spokesNeeded, boolean passes) {
			return null;
		}
	}

	/** Speed and stress of one wheel, as the mod worked them out; listeners may change both. */
	public static final class WheelOutput {
		public final Level level;
		public final BlockPos pos;
		public final boolean bearing;
		public final int reach;
		public final int layers;
		public final ResourceLocation material;
		private float speed;
		private float stress;

		public WheelOutput(Level level, BlockPos pos, boolean bearing, int reach, int layers, ResourceLocation material,
			float speed, float stress) {
			this.level = level;
			this.pos = pos;
			this.bearing = bearing;
			this.reach = reach;
			this.layers = layers;
			this.material = material;
			this.speed = speed;
			this.stress = stress;
		}

		public float speed() {
			return speed;
		}

		public float stress() {
			return stress;
		}

		public void setSpeed(float speed) {
			this.speed = Math.max(0, speed);
		}

		public void setStress(float stress) {
			this.stress = Math.max(0, stress);
		}
	}

	public static void register(Listener listener) {
		LISTENERS.add(listener);
	}

	public static boolean active() {
		return !LISTENERS.isEmpty();
	}

	public static WheelOutput output(Level level, BlockPos pos, boolean bearing, int reach, int layers,
		ResourceLocation material, float speed, float stress) {
		WheelOutput out = new WheelOutput(level, pos, bearing, reach, layers, material, speed, stress);
		for (Listener l : LISTENERS)
			l.wheelOutput(out);
		return out;
	}

	public static boolean materialApplying(Level level, BlockPos pos, @Nullable Player player, ResourceLocation material,
		boolean bearing) {
		for (Listener l : LISTENERS)
			if (!l.materialApplying(level, pos, player, material, bearing))
				return false;
		return true;
	}

	@Nullable
	public static Boolean wheelShape(Level level, BlockPos bearing, int reach, int layers, float rimFill, int spokes,
		int spokesNeeded, boolean passes) {
		Boolean result = null;
		for (Listener l : LISTENERS) {
			Boolean r = l.wheelShape(level, bearing, reach, layers, rimFill, spokes, spokesNeeded, passes);
			if (r != null)
				result = r;
		}
		return result;
	}
}
