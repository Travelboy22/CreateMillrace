package dev.travelboy.createmillrace.client;

import com.simibubi.create.content.contraptions.bearing.BearingRenderer;
import com.simibubi.create.content.contraptions.bearing.BearingVisual;

import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import dev.travelboy.createmillrace.registry.MillraceBlockEntities;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public final class MillraceClient {
	private MillraceClient() {}

	public static void init(IEventBus modBus) {
		MillracePartials.init();
		net.createmod.catnip.render.SuperByteBufferCache.getInstance().registerCompartment(BigWaterWheelRenderer.BIG_WHEEL);
		modBus.addListener(MillraceClient::registerRenderers);
		modBus.addListener(MillraceClient::clientSetup);
		modBus.addListener((net.neoforged.neoforge.client.event.RegisterMenuScreensEvent e) ->
			e.register(dev.travelboy.createmillrace.book.BookRegistry.HANDBOOK_MENU.get(), HandbookScreen::new));
	}

	private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
		event.registerBlockEntityRenderer(MillraceBlockEntities.BIG_WATER_WHEEL.get(), BigWaterWheelRenderer::new);
		event.registerBlockEntityRenderer(MillraceBlockEntities.WATER_WHEEL_BEARING.get(), BearingRenderer::new);
	}

	private static void clientSetup(FMLClientSetupEvent event) {
		event.enqueueWork(() -> SimpleBlockEntityVisualizer.builder(MillraceBlockEntities.WATER_WHEEL_BEARING.get())
			.factory(BearingVisual::new)
			.skipVanillaRender(be -> true)
			.apply());
	}
}
