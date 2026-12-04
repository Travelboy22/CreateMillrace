package dev.travelboy.createmillrace.client.ponder;

import com.simibubi.create.infrastructure.ponder.AllCreatePonderTags;

import dev.travelboy.createmillrace.CreateMillrace;
import dev.travelboy.createmillrace.registry.MillraceBlocks;
import dev.travelboy.createmillrace.wheel.WheelSize;
import net.createmod.ponder.api.registration.PonderPlugin;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/** Ponder scenes (hold W over an item) for the big wheels and the Water Wheel Bearing. */
public class MillracePonderPlugin implements PonderPlugin {
	public static final ResourceLocation TAG = CreateMillrace.id("millrace");

	@Override
	public String getModId() {
		return CreateMillrace.MOD_ID;
	}

	@Override
	public void registerScenes(PonderSceneRegistrationHelper<ResourceLocation> helper) {
		ResourceLocation[] wheels = new ResourceLocation[WheelSize.values().length];
		for (WheelSize size : WheelSize.values())
			wheels[size.ordinal()] = MillraceBlocks.WHEELS.get(size).getId();
		helper.forComponents(wheels)
			.addStoryBoard("big_water_wheel", MillraceScenes::bigWheel, TAG, AllCreatePonderTags.KINETIC_SOURCES)
			.addStoryBoard("big_water_wheel", MillraceScenes::materials, TAG);
		helper.forComponents(MillraceBlocks.WATER_WHEEL_BEARING.getId())
			.addStoryBoard("water_wheel_bearing", MillraceScenes::bearing, TAG, AllCreatePonderTags.KINETIC_SOURCES,
				AllCreatePonderTags.MOVEMENT_ANCHOR);
	}

	@Override
	public void registerTags(PonderTagRegistrationHelper<ResourceLocation> helper) {
		helper.registerTag(TAG)
			.addToIndex()
			.item(MillraceBlocks.WHEELS.get(WheelSize.ELEVEN).get(), true, false)
			.title("Create: Millrace")
			.description("Big water wheels and the Water Wheel Bearing")
			.register();
		PonderTagRegistrationHelper<ResourceLocation> h = helper;
		for (WheelSize size : WheelSize.values())
			h.addToTag(TAG).add(MillraceBlocks.WHEELS.get(size).getId());
		h.addToTag(TAG).add(MillraceBlocks.WATER_WHEEL_BEARING.getId());
	}
}
