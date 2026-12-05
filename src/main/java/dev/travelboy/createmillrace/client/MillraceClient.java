package dev.travelboy.createmillrace.client;

import com.simibubi.create.content.contraptions.bearing.BearingRenderer;
import com.simibubi.create.content.contraptions.bearing.BearingVisual;

import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import dev.travelboy.createmillrace.registry.MillraceBlockEntities;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
/**
 * Client setup: the big wheels' block entity renderer and partial models, the Water Wheel Bearing's renderer and
 * Flywheel visual (Create's own bearing visuals), and the Ponder scenes.
 */

public final class MillraceClient {
	private MillraceClient() {}

	public static void init(IEventBus modBus) {
		MillracePartials.init();
		net.createmod.catnip.render.SuperByteBufferCache.getInstance().registerCompartment(BigWaterWheelRenderer.BIG_WHEEL);
		modBus.addListener(MillraceClient::registerRenderers);
		modBus.addListener(MillraceClient::clientSetup);
	}

	private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
		event.registerBlockEntityRenderer(MillraceBlockEntities.BIG_WATER_WHEEL.get(), BigWaterWheelRenderer::new);
		event.registerBlockEntityRenderer(MillraceBlockEntities.WATER_WHEEL_BEARING.get(), BearingRenderer::new);
	}

	private static void clientSetup(FMLClientSetupEvent event) {
		net.createmod.ponder.foundation.PonderIndex.addPlugin(new dev.travelboy.createmillrace.client.ponder.MillracePonderPlugin());
		event.enqueueWork(() -> SimpleBlockEntityVisualizer.builder(MillraceBlockEntities.WATER_WHEEL_BEARING.get())
			.factory(BearingVisual::new)
			.skipVanillaRender(be -> true)
			.apply());
	}
}
