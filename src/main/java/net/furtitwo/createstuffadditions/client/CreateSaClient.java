package net.furtitwo.createstuffadditions.client;

import net.minecraft.client.renderer.RenderType;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;

import net.furtitwo.createstuffadditions.client.equipment.CreateSAPartialModels;
import net.furtitwo.createstuffadditions.client.renderer.item.CreateSaItemRenderers;
import net.furtitwo.createstuffadditions.compat.accessories.Accessories;
import net.furtitwo.createstuffadditions.events.ClientEvents;
import net.furtitwo.createstuffadditions.init.CreateSaModBlocks;
import net.furtitwo.createstuffadditions.init.CreateSaModEntityRenderers;
import net.furtitwo.createstuffadditions.init.CreateSaModKeyMappings;
import net.furtitwo.createstuffadditions.init.CreateSaModModels;
import net.furtitwo.createstuffadditions.init.CreateSaModParticles;
import net.furtitwo.createstuffadditions.init.CreateSaModScreens;

/**
 * Client entrypoint ({@code "client"} in fabric.mod.json). Runs after {@code CreateSaMod#onInitialize} (registries filled) and
 * before the first resource load, so the partial models exist before model baking.
 */
public final class CreateSaClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		init();
	}

	public static void init() {
		// Partial models first: Flywheel must know them before the first model bake
		CreateSAPartialModels.init();
		// Entity model layers before entity renderers are baked
		CreateSaModModels.register();
		CreateSaModEntityRenderers.register();
		CreateSaModParticles.register();
		CreateSaModScreens.register();
		CreateSaModKeyMappings.init();
		// S2C receivers (payload types registered by CreateSaMod#onInitialize)
		CreateSaClientNetwork.init();
		BulkInsertClient.init();
		// Gadget item renderers (also class-loads their own PartialModels)
		CreateSaItemRenderers.register();
		// Powered chestplates: armour model, back render layer
		ClientEvents.register();
		GrapplinChainRenderer.register();
		DisabledEnchantmentTooltip.register();
		// PORT: "render_type": "cutout_mipped" of the brass_cube block model is NeoForge/Forge-only
		BlockRenderLayerMap.INSTANCE.putBlock(CreateSaModBlocks.BRASS_CUBE.get(), RenderType.cutoutMipped());
		// Optional Accessories back jetpack renderer (was Curios)
		Accessories.initClient();
	}
}
