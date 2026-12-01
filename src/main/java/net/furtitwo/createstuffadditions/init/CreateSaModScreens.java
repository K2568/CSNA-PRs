package net.furtitwo.createstuffadditions.init;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import net.minecraft.client.gui.screens.MenuScreens;

import net.furtitwo.createstuffadditions.client.gui.VaultModuleGUIScreen;
import net.furtitwo.createstuffadditions.client.gui.BrassDroneGUIScreen;

// PORT: FMLClientSetupEvent + enqueueWork -> direct call from CreateSaClient#onInitializeClient.
// MenuScreens.register is private in vanilla 1.20.1; Fabric API (fabric-screen-handler-api-v1) makes it accessible through its transitive access widener.
@Environment(EnvType.CLIENT)
public class CreateSaModScreens {
	public static void register() {
		MenuScreens.register(CreateSaModMenus.BRASS_DRONE_GUI.get(), BrassDroneGUIScreen::new);
		MenuScreens.register(CreateSaModMenus.VAULT_MODULE_GUI.get(), VaultModuleGUIScreen::new);
	}

	public interface WidgetScreen {
		java.util.HashMap<String, Object> getWidgets();
	}
}
