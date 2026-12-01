package net.furtitwo.createstuffadditions.client;

import net.furtitwo.createstuffadditions.client.equipment.CreateSAPartialModels;

/** Client-only setup, called from the mod constructor on the client (partial models must exist before model baking). */
public final class CreateSaClient {
	private CreateSaClient() {
	}

	public static void init() {
		CreateSAPartialModels.init();
	}
}
