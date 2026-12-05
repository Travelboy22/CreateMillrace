package dev.travelboy.createmillrace;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import dev.travelboy.createmillrace.bearing.WheelAttachment;
import dev.travelboy.createmillrace.client.MillraceClient;
import dev.travelboy.createmillrace.material.WheelMaterials;
import dev.travelboy.createmillrace.network.MaterialSyncPayload;
import dev.travelboy.createmillrace.registry.MillraceBlockEntities;
import dev.travelboy.createmillrace.registry.MillraceBlocks;
import dev.travelboy.createmillrace.registry.MillraceCreativeTab;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Mod entry point: registers the blocks, items, block entities, creative tab, the guide book's recipe serializer and the
 * server and client configs, and hooks the data reload listeners (wheel materials, settings) and the material sync to
 * clients. Client-only setup is in {@link MillraceClient}.
 */
@Mod(CreateMillrace.MOD_ID)
public class CreateMillrace {
	public static final String MOD_ID = "createmillrace";
	public static final Logger LOGGER = LogUtils.getLogger();

	public CreateMillrace(IEventBus modBus, ModContainer container) {
		MillraceBlocks.BLOCKS.register(modBus);
		MillraceBlocks.ITEMS.register(modBus);
		MillraceBlockEntities.TYPES.register(modBus);
		MillraceCreativeTab.TABS.register(modBus);
		dev.travelboy.createmillrace.book.BookRegistry.register(modBus);

		container.registerConfig(ModConfig.Type.SERVER, MillraceConfig.SPEC);
		container.registerConfig(ModConfig.Type.CLIENT, MillraceConfig.CLIENT_SPEC);

		modBus.addListener(FMLCommonSetupEvent.class, e -> e.enqueueWork(WheelAttachment::register));
		modBus.addListener(MaterialSyncPayload::register);
		NeoForge.EVENT_BUS.addListener(WheelMaterials::onAddReloadListeners);
		NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.AddReloadListenerEvent e) -> e.addListener(new MillraceSettings()));
		NeoForge.EVENT_BUS.addListener(WheelMaterials::onDatapackSync);

		if (FMLEnvironment.dist.isClient())
			MillraceClient.init(modBus);
	}

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}
}
