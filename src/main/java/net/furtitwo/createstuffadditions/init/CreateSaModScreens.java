package net.furtitwo.createstuffadditions.init;

import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.client.gui.screens.MenuScreens;

import net.furtitwo.createstuffadditions.client.gui.VaultModuleGUIScreen;
import net.furtitwo.createstuffadditions.client.gui.BrassDroneGUIScreen;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class CreateSaModScreens {
	@SubscribeEvent
	public static void clientLoad(FMLClientSetupEvent event) {
		event.enqueueWork(() -> {
			MenuScreens.register(CreateSaModMenus.BRASS_DRONE_GUI.get(), BrassDroneGUIScreen::new);
			MenuScreens.register(CreateSaModMenus.VAULT_MODULE_GUI.get(), VaultModuleGUIScreen::new);
		});
	}

	public interface WidgetScreen {
		java.util.HashMap<String, Object> getWidgets();
	}
}
