package net.furtitwo.createstuffadditions.client.renderer.item;

import net.minecraft.world.item.Item;

import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;

import net.furtitwo.createstuffadditions.init.CreateSaModItems;

import com.simibubi.create.foundation.item.render.CustomRenderedItemModelRenderer;
import com.simibubi.create.foundation.item.render.CustomRenderedItems;

/**
 * Create-style animated item renderers of the gadgets.
 * PORT: Forge's {@code Item#initializeClient} + {@code SimpleCustomRenderer.create(item, renderer)} -> Create Fabric's way
 * (same as {@code CreateRegistrate.CustomRendererRegistrationHelper}): the renderer goes to Fabric's
 * {@link BuiltinItemRendererRegistry} and the item to {@link CustomRenderedItems}, so Create's ModelSwapper wraps its baked
 * model in a {@code CustomRenderedItemModel} at model bake time.
 * Must run from the client initializer (after item registration, before the first model bake): creating the renderers also
 * class-loads their {@code PartialModel}s so Flywheel bakes them.
 */
public final class CreateSaItemRenderers {
	private CreateSaItemRenderers() {
	}

	public static void register() {
		register(CreateSaModItems.BLOCK_PICKER.get(), new BlockPickerItemRenderer());
		register(CreateSaModItems.GRAPPLIN_WHISK.get(), new GrapplinWhiskItemRenderer());
		register(CreateSaModItems.PORTABLE_DRILL.get(), new PortableDrillItemRenderer());
	}

	private static void register(Item item, CustomRenderedItemModelRenderer renderer) {
		BuiltinItemRendererRegistry.INSTANCE.register(item, renderer);
		CustomRenderedItems.register(item);
	}
}
