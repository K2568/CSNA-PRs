package net.furtitwo.createstuffadditions.network;

import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

import net.furtitwo.createstuffadditions.CreateSaMod;
import net.furtitwo.createstuffadditions.fuel.BulkInsert;

/** Client to server: the CTRL key (insert the whole stack when refuelling) was pressed or released. */
public record BulkInsertMessage(boolean held) {
	public static final ResourceLocation ID = new ResourceLocation(CreateSaMod.MODID, "bulk_insert");

	public BulkInsertMessage(FriendlyByteBuf buffer) {
		this(buffer.readBoolean());
	}

	public static void buffer(BulkInsertMessage message, FriendlyByteBuf buffer) {
		buffer.writeBoolean(message.held());
	}

	public FriendlyByteBuf toBuf() {
		FriendlyByteBuf buf = PacketByteBufs.create();
		buffer(this, buf);
		return buf;
	}

	/** Common side (onInitialize). The Fabric handler runs on the network thread: decode there, act on the server thread. */
	public static void register() {
		ServerPlayNetworking.registerGlobalReceiver(ID, (server, player, handler, buf, responseSender) -> {
			BulkInsertMessage message = new BulkInsertMessage(buf);
			server.execute(() -> BulkInsert.setHeld(player, message.held()));
		});
	}
}
