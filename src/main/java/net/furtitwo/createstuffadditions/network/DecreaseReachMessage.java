package net.furtitwo.createstuffadditions.network;

import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import net.minecraft.world.level.Level;
import net.minecraft.world.entity.player.Player;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.FriendlyByteBuf;

import net.furtitwo.createstuffadditions.logic.control.KeyActions;
import net.furtitwo.createstuffadditions.CreateSaMod;

/** Client to server: the decrease reach key was pressed. */
public class DecreaseReachMessage {
	public static final ResourceLocation ID = new ResourceLocation(CreateSaMod.MODID, "decrease_reach");

	private final int eventType, pressedms;

	public DecreaseReachMessage(int eventType, int pressedms) {
		this.eventType = eventType;
		this.pressedms = pressedms;
	}

	public DecreaseReachMessage(FriendlyByteBuf buffer) {
		this(buffer.readInt(), buffer.readInt());
	}

	public static void buffer(DecreaseReachMessage message, FriendlyByteBuf buffer) {
		buffer.writeInt(message.eventType);
		buffer.writeInt(message.pressedms);
	}

	public FriendlyByteBuf toBuf() {
		FriendlyByteBuf buf = PacketByteBufs.create();
		buffer(this, buf);
		return buf;
	}

	public static void pressAction(Player entity, int type, int pressedms) {
		if (entity == null)
			return;
		Level world = entity.level();
		// security measure to prevent arbitrary chunk generation
		if (!world.hasChunkAt(entity.blockPosition()))
			return;
		if (type == 0)
			KeyActions.onReachKey(entity, false);
	}

	/** Common side (onInitialize). The Fabric handler runs on the network thread: decode there, act on the server thread. */
	public static void register() {
		ServerPlayNetworking.registerGlobalReceiver(ID, (server, player, handler, buf, responseSender) -> {
			DecreaseReachMessage message = new DecreaseReachMessage(buf);
			server.execute(() -> pressAction(player, message.eventType, message.pressedms));
		});
	}
}
