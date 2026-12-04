package dev.travelboy.createmillrace.wheel;

/**
 * The big wheel sizes. "7x7" counts like Create's wheels: the wheel plus the ring of water around it.
 * Create's small wheel is 1 block with water checked 1 block out (3x3); the large one is 3x3 blocks with water
 * checked 2 blocks out (5x5). A 7x7 wheel is 5x5 solid blocks with water checked 3 blocks out, and so on.
 */
public enum WheelSize {
	SEVEN(3, 1152),
	NINE(4, 2048),
	ELEVEN(5, 3200);

	/** Distance from the centre to the ring of water cells (3, 4 or 5). */
	public final int ring;
	private final int defaultStress;

	WheelSize(int ring, int defaultStress) {
		this.ring = ring;
		this.defaultStress = defaultStress;
	}

	/** Half-width of the solid structure: blocks fill |u|,|v| &lt;= halfWidth around the centre. */
	public int halfWidth() {
		return ring - 1;
	}

	/** Side length as players count it (7, 9 or 11). */
	public int span() {
		return ring * 2 + 1;
	}

	public String id() {
		return "water_wheel_" + span() + "x" + span();
	}

	/** Create's curve: small wheel 8 RPM (ring 1), large 4 RPM (ring 2), so 8 / ring. */
	public double defaultSpeed() {
		return 8.0 / ring;
	}

	public int defaultStress() {
		return defaultStress;
	}

	/** Material items an upgrade costs, as a multiple of the material's base count. */
	public int upgradeCostFactor() {
		return ring - 1;
	}
}
