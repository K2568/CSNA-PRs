package net.furtitwo.createstuffadditions.network;

import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import net.minecraft.world.level.Level;
import net.minecraft.world.entity.player.Player;
import net.minecraft.network.FriendlyByteBuf;

import net.furtitwo.createstuffadditions.logic.control.KeyActions;
import net.furtitwo.createstuffadditions.CreateSaMod;

import java.util.function.Supplier;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD)
public class DecreaseReachMessage {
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

	public static void handler(DecreaseReachMessage message, Supplier<NetworkEvent.Context> contextSupplier) {
		NetworkEvent.Context context = contextSupplier.get();
		context.enqueueWork(() -> {
			if (context.getSender() != null)
				pressAction(context.getSender(), message.eventType, message.pressedms);
		});
		context.setPacketHandled(true);
	}

	public static void pressAction(Player entity, int type, int pressedms) {
		Level world = entity.level();
		// security measure to prevent arbitrary chunk generation
		if (!world.hasChunkAt(entity.blockPosition()))
			return;
		if (type == 0)
			KeyActions.onReachKey(entity, false);
	}

	@SubscribeEvent
	public static void registerMessage(FMLCommonSetupEvent event) {
		CreateSaMod.addNetworkMessage(DecreaseReachMessage.class, DecreaseReachMessage::buffer, DecreaseReachMessage::new, DecreaseReachMessage::handler);
	}
}
