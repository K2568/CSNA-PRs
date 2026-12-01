package net.furtitwo.createstuffadditions.init;

import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.common.extensions.IForgeMenuType;

import net.minecraft.world.inventory.MenuType;
import net.minecraft.core.registries.Registries;

import net.furtitwo.createstuffadditions.world.inventory.VaultModuleGUIMenu;
import net.furtitwo.createstuffadditions.world.inventory.BrassDroneGUIMenu;
import net.furtitwo.createstuffadditions.CreateSaMod;

public class CreateSaModMenus {
	public static final DeferredRegister<MenuType<?>> REGISTRY = DeferredRegister.create(Registries.MENU, CreateSaMod.MODID);
	public static final RegistryObject<MenuType<BrassDroneGUIMenu>> BRASS_DRONE_GUI = REGISTRY.register("brass_drone_gui", () -> IForgeMenuType.create(BrassDroneGUIMenu::new));
	public static final RegistryObject<MenuType<VaultModuleGUIMenu>> VAULT_MODULE_GUI = REGISTRY.register("vault_module_gui", () -> IForgeMenuType.create(VaultModuleGUIMenu::new));
}
