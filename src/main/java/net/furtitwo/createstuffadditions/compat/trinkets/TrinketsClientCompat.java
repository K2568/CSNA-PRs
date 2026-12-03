package net.furtitwo.createstuffadditions.compat.trinkets;

import net.furtitwo.createstuffadditions.client.equipment.BackJetpackRenderer;
import net.furtitwo.createstuffadditions.init.CreateSaModItems;

import dev.emi.trinkets.api.client.TrinketRendererRegistry;

/** Client half of the Trinkets compat. Only loaded on the client when Trinkets is present. */
final class TrinketsClientCompat {
	private TrinketsClientCompat() {
	}

	static void registerRenderers() {
		TrinketRendererRegistry.registerRenderer(CreateSaModItems.CURIOS_JETPACK.get(),
				(stack, slot, parentModel, ms, buffer, light, entity, limbSwing, limbSwingAmount, partialTicks, ageInTicks, netHeadYaw, headPitch)
						-> BackJetpackRenderer.render(stack, entity, parentModel, ms, buffer, light));
	}
}
