package net.furtitwo.createstuffadditions.world.inventory;

import io.netty.buffer.Unpooled;

import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;

/**
 * Replaces Forge's {@code NetworkHooks.openScreen(serverPlayer, provider, buf -> ...)} for the drone module menus.
 * The opening data keeps the Forge order read by the menus: player BlockPos, a hand byte (0), then the module entity id.
 * The server side menu is built from the same data written to a local buffer, as in the Forge code.
 */
public final class ModuleMenuProvider implements ExtendedScreenHandlerFactory {
	@FunctionalInterface
	public interface MenuFactory {
		AbstractContainerMenu create(int id, Inventory inventory, FriendlyByteBuf extraData);
	}

	private final Component title;
	private final Player opener;
	private final Entity module;
	private final MenuFactory factory;

	public ModuleMenuProvider(Component title, Player opener, Entity module, MenuFactory factory) {
		this.title = title;
		this.opener = opener;
		this.module = module;
		this.factory = factory;
	}

	/** Opens the module menu (server side only, the client is opened by the vanilla open screen packet). */
	public static void open(ServerPlayer player, Entity module, Component title, MenuFactory factory) {
		player.openMenu(new ModuleMenuProvider(title, player, module, factory));
	}

	private void writeData(FriendlyByteBuf buf) {
		buf.writeBlockPos(opener.blockPosition());
		buf.writeByte(0);
		buf.writeVarInt(module.getId());
	}

	@Override
	public void writeScreenOpeningData(ServerPlayer player, FriendlyByteBuf buf) {
		writeData(buf);
	}

	@Override
	public Component getDisplayName() {
		return title;
	}

	@Override
	public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
		FriendlyByteBuf packetBuffer = new FriendlyByteBuf(Unpooled.buffer());
		writeData(packetBuffer);
		return factory.create(id, inventory, packetBuffer);
	}
}
