package dev.travelboy.createmillrace.compat.kubejs;

import dev.latvian.mods.kubejs.event.EventGroup;
import dev.latvian.mods.kubejs.event.EventHandler;

/** The {@code MillraceEvents} script events (server scripts). */
public interface MillraceJSEvents {
	EventGroup GROUP = EventGroup.of("MillraceEvents");

	/** A wheel worked out its speed and stress: read them, or change them with setSpeed / setStress. */
	EventHandler WHEEL_OUTPUT = GROUP.server("wheelOutput", () -> WheelOutputKubeEvent.class);
	/** A player is putting a material on a wheel or bearing; event.cancel() stops it. */
	EventHandler MATERIAL_APPLIED = GROUP.server("materialApplied", () -> MaterialAppliedKubeEvent.class).hasResult();
	/** A bearing wheel's shape was checked; event.setAllowed(true or false) overrides the rules. */
	EventHandler WHEEL_SHAPE = GROUP.server("wheelShape", () -> WheelShapeKubeEvent.class);
}
