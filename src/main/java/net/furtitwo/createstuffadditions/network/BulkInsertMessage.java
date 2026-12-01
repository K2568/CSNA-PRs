package net.furtitwo.createstuffadditions.network;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.network.NetworkEvent;

import net.minecraft.network.FriendlyByteBuf;

import net.furtitwo.createstuffadditions.CreateSaMod;
import net.furtitwo.createstuffadditions.fuel.BulkInsert;

import java.util.function.Supplier;

/** Client to server: the CTRL key (insert the whole stack when refuelling) was pressed or released. */
@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD)
public record BulkInsertMessage(boolean held) {
	public BulkInsertMessage(FriendlyByteBuf buffer) {
		this(buffer.readBoolean());
	}

	public static void buffer(BulkInsertMessage message, FriendlyByteBuf buffer) {
		buffer.writeBoolean(message.held());
	}

	public static void handler(BulkInsertMessage message, Supplier<NetworkEvent.Context> contextSupplier) {
		NetworkEvent.Context context = contextSupplier.get();
		context.enqueueWork(() -> {
			if (context.getSender() != null)
				BulkInsert.setHeld(context.getSender(), message.held());
		});
		context.setPacketHandled(true);
	}

	@SubscribeEvent
	public static void registerMessage(FMLCommonSetupEvent event) {
		CreateSaMod.addNetworkMessage(BulkInsertMessage.class, BulkInsertMessage::buffer, BulkInsertMessage::new, BulkInsertMessage::handler);
	}
}
