package net.furtitwo.createstuffadditions.init;

import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.MenuType;

import net.furtitwo.createstuffadditions.util.RegistryEntry;
import net.furtitwo.createstuffadditions.world.inventory.VaultModuleGUIMenu;
import net.furtitwo.createstuffadditions.world.inventory.BrassDroneGUIMenu;

/**
 * Menus opened with extra data: ExtendedScreenHandlerType hands the client the FriendlyByteBuf written by the
 * server's ExtendedScreenHandlerFactory.writeScreenOpeningData (was IForgeMenuType.create + NetworkHooks.openScreen).
 */
public class CreateSaModMenus {
	public static final RegistryEntry<MenuType<BrassDroneGUIMenu>> BRASS_DRONE_GUI = RegistryEntry.register(BuiltInRegistries.MENU, "brass_drone_gui", () -> new ExtendedScreenHandlerType<>(BrassDroneGUIMenu::new));
	public static final RegistryEntry<MenuType<VaultModuleGUIMenu>> VAULT_MODULE_GUI = RegistryEntry.register(BuiltInRegistries.MENU, "vault_module_gui", () -> new ExtendedScreenHandlerType<>(VaultModuleGUIMenu::new));

	/** Forces class loading (and so registration) from {@code CreateSaMod.onInitialize()}. */
	public static void init() {
	}
}
