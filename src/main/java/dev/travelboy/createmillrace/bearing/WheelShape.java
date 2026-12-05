package dev.travelboy.createmillrace.bearing;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

/**
 * Shape rules for bearing wheels, so a few sticks poking into the water don't count as a wheel. Positions are
 * (across, up) offsets from the axle in the wheel's plane; a wheel several layers deep gives one set per layer.
 * <ul>
 * <li><b>Outer ring</b>: rays are cast outward all around the axle; a ray counts if it meets a block in the outer
 * band (within half a block of the wheel's reach). The fraction of rays that count, averaged over the layers, must be
 * at least {@code minRimFill} (70% by default). A round rim, a ring of paddles and a disc pass; a star of spokes
 * does not, and nor does a square, whose corners make it measure as the bigger circle around it.</li>
 * <li><b>Spokes</b>: the rim (all layers seen together) must be held on by at least
 * {@code minSpokes + reach / spokePerReach} separate spokes (3, plus one for every 4 blocks of reach), see
 * {@link #spokes}. A solid disc counts as fully joined. A rim held on by one line of blocks does not pass.</li>
 * </ul>
 * Sizes are measured as circles ({@link #reach}).
 * Wheels that reach less than {@code fromReach} blocks (2 by default: the one-block and 3x3 wheels) are not checked.
 */
public final class WheelShape {
	public static final int SOLID = 99;

	private WheelShape() {}

	public static long key(int u, int v) {
		return ((long) u << 32) | (v & 0xffffffffL);
	}

	private static int rays(double radius) {
		return Math.max(16, (int) Math.round(4 * Math.PI * radius));
	}

	/** Fraction (0..1) of the outer edge that a single layer fills. */
	public static float rimFill(Set<Long> cells, int reach) {
		if (reach < 1)
			return 1;
		int n = rays(reach), hit = 0;
		for (int k = 0; k < n; k++) {
			double a = 2 * Math.PI * (k + 0.5) / n, c = Math.cos(a), s = Math.sin(a);
			for (double t = reach - 0.5; t <= reach + 0.5 + 1e-9; t += 0.05) {
				if (cells.contains(key((int) Math.round(t * c), (int) Math.round(t * s)))) {
					hit++;
					break;
				}
			}
		}
		return hit / (float) n;
	}

	/** The outer edge fill averaged over the layers. */
	public static float rimFill(Collection<Set<Long>> layers, int reach) {
		if (layers.isEmpty())
			return 0;
		float sum = 0;
		for (Set<Long> layer : layers)
			sum += rimFill(layer, reach);
		return sum / layers.size();
	}

	private static float circleCover(Set<Long> cells, double m) {
		int n = rays(m), covered = 0;
		for (int k = 0; k < n; k++) {
			double a = 2 * Math.PI * (k + 0.5) / n;
			if (cells.contains(key((int) Math.round(m * Math.cos(a)), (int) Math.round(m * Math.sin(a)))))
				covered++;
		}
		return covered / (float) n;
	}

	/**
	 * Spokes: the separate groups of blocks (touching through faces) between 40% of the way out and the rim that run
	 * from near the inner edge of that band out to the rim (so the rim's own stepped inner edge doesn't count). The rim starts at the first circle, from halfway out, that is 90% filled. {@link #SOLID} when every
	 * circle from halfway out is that full, or the wheel is filled right up to its rim.
	 */
	public static int spokes(Collection<Set<Long>> layers, int reach) {
		Set<Long> all = new HashSet<>();
		layers.forEach(all::addAll);
		double rim = -1;
		boolean allFull = true;
		for (double m = reach * 0.5; m <= reach + 1e-9; m += 0.5) {
			if (circleCover(all, m) >= 0.9f) {
				if (rim < 0)
					rim = m;
			} else
				allFull = false;
		}
		if (allFull)
			return SOLID;
		if (rim < 0)
			rim = reach + 0.5;
		double lo = Math.max(1, reach * 0.4);
		if (rim - 0.5 < lo)
			return SOLID;
		Set<Long> band = new HashSet<>();
		for (long k : all) {
			double d = Math.hypot((int) (k >> 32), (int) k);
			if (d >= lo && d <= rim - 0.5)
				band.add(k);
		}
		Set<Long> seen = new HashSet<>();
		int count = 0;
		java.util.ArrayDeque<Long> stack = new java.util.ArrayDeque<>();
		for (long start : band) {
			if (!seen.add(start))
				continue;
			stack.push(start);
			double far = 0, near = Double.MAX_VALUE;
			while (!stack.isEmpty()) {
				long c = stack.pop();
				int u = (int) (c >> 32), v = (int) c;
				double d = Math.hypot(u, v);
				far = Math.max(far, d);
				near = Math.min(near, d);
				for (long nb : new long[] { key(u + 1, v), key(u - 1, v), key(u, v + 1), key(u, v - 1) })
					if (band.contains(nb) && seen.add(nb))
						stack.push(nb);
			}
			if (far >= rim - 1.5 && near <= lo + 1.5) // runs from near the hub out to the rim
				count++;
		}
		return count;
	}

	/**
	 * A wheel's size: its farthest block from the axle as the crow flies, rounded. A square's corners count, so a
	 * square wheel measures as the bigger circle around it.
	 */
	public static int reach(Collection<Set<Long>> layers) {
		double max = 0;
		for (Set<Long> layer : layers)
			for (long k : layer) {
				int u = (int) (k >> 32), v = (int) k;
				max = Math.max(max, Math.hypot(u, v));
			}
		return (int) Math.round(max);
	}

	/**
	 * How many cells inside its water ring a wheel may also take its water: {@code 1 + reach / perReach}, at most
	 * {@code max}, and never closer to the axle than the block next to the hub. The water then runs right through
	 * the wheel's outer blocks.
	 */
	public static int waterInset(int reach, int max, int perReach) {
		int n = 1 + (perReach > 0 ? reach / perReach : 0);
		return Math.max(0, Math.min(Math.min(max, n), reach - 1));
	}

	public static int requiredSpokes(int reach, int minSpokes, int spokePerReach) {
		return minSpokes + (spokePerReach > 0 ? reach / spokePerReach : 0);
	}
}
