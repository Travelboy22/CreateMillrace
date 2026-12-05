package dev.travelboy.createmillrace;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import dev.travelboy.createmillrace.bearing.WheelAttachment;
import dev.travelboy.createmillrace.client.MillraceClient;
import dev.travelboy.createmillrace.material.WheelMaterials;
import dev.travelboy.createmillrace.network.MillraceNetwork;
import dev.travelboy.createmillrace.registry.MillraceBlockEntities;
import dev.travelboy.createmillrace.registry.MillraceBlocks;
import dev.travelboy.createmillrace.registry.MillraceCreativeTab;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

/**
 * Mod entry point: registers the blocks, items, block entities, creative tab, the guide book's recipe serializer and the
 * server and client configs, and hooks the data reload listeners (wheel materials, settings) and the material sync to
 * clients. Client-only setup is in {@link MillraceClient}.
 */
@Mod(CreateMillrace.MOD_ID)
public class CreateMillrace {
	public static final String MOD_ID = "createmillrace";
	public static final Logger LOGGER = LogUtils.getLogger();

	public CreateMillrace() {
		IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
		MillraceBlocks.BLOCKS.register(modBus);
		MillraceBlocks.ITEMS.register(modBus);
		MillraceBlockEntities.TYPES.register(modBus);
		MillraceCreativeTab.TABS.register(modBus);
		dev.travelboy.createmillrace.book.BookRegistry.register(modBus);

		ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, MillraceConfig.SPEC);
		ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, MillraceConfig.CLIENT_SPEC);

		modBus.addListener((FMLCommonSetupEvent e) -> e.enqueueWork(() -> {
			WheelAttachment.register();
			MillraceNetwork.register();
		}));
		MinecraftForge.EVENT_BUS.addListener(WheelMaterials::onAddReloadListeners);
		MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.AddReloadListenerEvent e) -> e.addListener(new MillraceSettings()));
		MinecraftForge.EVENT_BUS.addListener(WheelMaterials::onDatapackSync);

		DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> MillraceClient.init(modBus));
	}

	public static ResourceLocation id(String path) {
		return new ResourceLocation(MOD_ID, path);
	}
}
