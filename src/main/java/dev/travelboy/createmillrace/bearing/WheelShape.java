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
 * at least {@code minRimFill} (70% by default). A round rim, a square rim and a disc all pass; a star of spokes does
 * not.</li>
 * <li><b>Spokes</b>: halfway out, the wheel (all layers seen together) must cross the circle in at least
 * {@code minSpokes + reach / spokePerReach} separate places (3, plus one for every 4 blocks of reach). A solid disc
 * counts as fully joined. A rim held on by one line of blocks does not pass.</li>
 * </ul>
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

	/** Separate places where the wheel crosses the circle halfway out; {@link #SOLID} if it fills the circle. */
	public static int spokes(Collection<Set<Long>> layers, int reach) {
		Set<Long> all = new HashSet<>();
		layers.forEach(all::addAll);
		double m = Math.max(1, reach / 2.0);
		int n = rays(m);
		boolean[] cov = new boolean[n];
		int covered = 0;
		for (int k = 0; k < n; k++) {
			double a = 2 * Math.PI * (k + 0.5) / n;
			cov[k] = all.contains(key((int) Math.round(m * Math.cos(a)), (int) Math.round(m * Math.sin(a))));
			if (cov[k])
				covered++;
		}
		if (covered == n)
			return SOLID;
		int runs = 0;
		for (int k = 0; k < n; k++)
			if (cov[k] && !cov[(k + n - 1) % n])
				runs++;
		return runs;
	}

	public static int requiredSpokes(int reach, int minSpokes, int spokePerReach) {
		return minSpokes + (spokePerReach > 0 ? reach / spokePerReach : 0);
	}
}
