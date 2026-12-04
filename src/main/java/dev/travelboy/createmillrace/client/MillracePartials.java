package dev.travelboy.createmillrace.client;

import java.util.EnumMap;
import java.util.Map;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.travelboy.createmillrace.CreateMillrace;
import dev.travelboy.createmillrace.wheel.WheelSize;

public final class MillracePartials {
	public static final Map<WheelSize, PartialModel> WHEELS = new EnumMap<>(WheelSize.class);

	static {
		for (WheelSize size : WheelSize.values())
			WHEELS.put(size, PartialModel.of(CreateMillrace.id("block/" + size.id() + "/wheel")));
	}

	public static void init() {}

	private MillracePartials() {}
}
