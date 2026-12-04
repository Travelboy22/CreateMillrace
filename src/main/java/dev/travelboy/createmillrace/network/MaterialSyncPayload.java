package dev.travelboy.createmillrace.network;

import java.util.Map;

import dev.travelboy.createmillrace.CreateMillrace;
import dev.travelboy.createmillrace.material.WheelMaterials;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Sends the datapack wheel materials (as JSON text) to clients. */
public record MaterialSyncPayload(Map<ResourceLocation, String> materials) implements CustomPacketPayload {
	public static final Type<MaterialSyncPayload> TYPE = new Type<>(CreateMillrace.id("materials"));

	public static final StreamCodec<ByteBuf, MaterialSyncPayload> STREAM_CODEC = ByteBufCodecs
		.<ByteBuf, ResourceLocation, String, Map<ResourceLocation, String>>map(java.util.HashMap::new,
			ResourceLocation.STREAM_CODEC, ByteBufCodecs.stringUtf8(65536))
		.map(MaterialSyncPayload::new, MaterialSyncPayload::materials);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public static void register(RegisterPayloadHandlersEvent event) {
		event.registrar("1").optional().playToClient(TYPE, STREAM_CODEC, MaterialSyncPayload::handle);
	}

	private static void handle(MaterialSyncPayload payload, IPayloadContext context) {
		context.enqueueWork(() -> {
			// In single player the integrated server already filled the same map.
			if (net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer() != null)
				return;
			WheelMaterials.load(payload.materials());
		});
	}
}
