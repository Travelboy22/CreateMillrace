package dev.travelboy.createmillrace.network;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

import dev.travelboy.createmillrace.CreateMillrace;
import dev.travelboy.createmillrace.material.WheelMaterials;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

/** Sends the datapack wheel materials (as JSON text) to clients. */
public final class MillraceNetwork {
	private static final String VERSION = "1";
	public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(CreateMillrace.id("main"),
		() -> VERSION, v -> true, v -> true);

	private MillraceNetwork() {}

	public static void register() {
		CHANNEL.messageBuilder(MaterialSync.class, 0, NetworkDirection.PLAY_TO_CLIENT)
			.encoder(MaterialSync::encode)
			.decoder(MaterialSync::decode)
			.consumerMainThread(MaterialSync::handle)
			.add();
	}

	public record MaterialSync(Map<ResourceLocation, String> materials) {
		void encode(FriendlyByteBuf buf) {
			buf.writeMap(materials, FriendlyByteBuf::writeResourceLocation, (b, s) -> b.writeUtf(s, 65536));
		}

		static MaterialSync decode(FriendlyByteBuf buf) {
			return new MaterialSync(buf.readMap(HashMap::new, FriendlyByteBuf::readResourceLocation, b -> b.readUtf(65536)));
		}

		void handle(Supplier<NetworkEvent.Context> ctx) {
			// In single player the integrated server already filled the same map.
			if (net.minecraftforge.server.ServerLifecycleHooks.getCurrentServer() == null)
				WheelMaterials.load(materials);
			ctx.get().setPacketHandled(true);
		}
	}
}
