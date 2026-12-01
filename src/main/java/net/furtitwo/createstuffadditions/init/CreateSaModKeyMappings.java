package net.furtitwo.createstuffadditions.init;

import org.lwjgl.glfw.GLFW;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;

import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;

import com.mojang.blaze3d.platform.InputConstants;

import net.createmod.catnip.client.ConflictSafeKeyMapping;

import net.furtitwo.createstuffadditions.client.CreateSaClientNetwork;
import net.furtitwo.createstuffadditions.network.IncreaseReachMessage;
import net.furtitwo.createstuffadditions.network.FlyingMessage;
import net.furtitwo.createstuffadditions.network.DecreaseReachMessage;

/** Client only: the mod key bindings. Registered by {@link #init()} from the ClientModInitializer. */
public class CreateSaModKeyMappings {
	// PORT: on Forge, KeyMapping.MAP is multi-valued so ESPACE triggered both key.jump and FLYING.setDown. On Fabric the
	// vanilla MAP keeps a single KeyMapping per key, so a plain KeyMapping on SPACE would steal (or lose) the jump.
	// FLYING is therefore a Ponder ConflictSafeKeyMapping (kept out of KeyMapping.MAP by Ponder's KeyMappingMixin) and its
	// press/release edges are detected by polling the bound key every client tick (see pollFlying()).
	public static final KeyMapping FLYING = new ConflictSafeKeyMapping("key.create_sa.flying", GLFW.GLFW_KEY_SPACE, "key.categories.movement");
	private static boolean flyingDownOld = false;
	public static final KeyMapping INCREASE_REACH = new KeyMapping("key.create_sa.increase_reach", GLFW.GLFW_KEY_UP, "key.categories.gameplay") {
		private boolean isDownOld = false;

		@Override
		public void setDown(boolean isDown) {
			super.setDown(isDown);
			if (isDownOld != isDown && isDown) {
				CreateSaClientNetwork.sendToServer(IncreaseReachMessage.ID, new IncreaseReachMessage(0, 0).toBuf());
				IncreaseReachMessage.pressAction(Minecraft.getInstance().player, 0, 0);
			}
			isDownOld = isDown;
		}
	};
	public static final KeyMapping DECREASE_REACH = new KeyMapping("key.create_sa.decrease_reach", GLFW.GLFW_KEY_DOWN, "key.categories.gameplay") {
		private boolean isDownOld = false;

		@Override
		public void setDown(boolean isDown) {
			super.setDown(isDown);
			if (isDownOld != isDown && isDown) {
				CreateSaClientNetwork.sendToServer(DecreaseReachMessage.ID, new DecreaseReachMessage(0, 0).toBuf());
				DecreaseReachMessage.pressAction(Minecraft.getInstance().player, 0, 0);
			}
			isDownOld = isDown;
		}
	};
	private static long FLYING_LASTPRESS = 0;

	/** Called from the ClientModInitializer (replaces RegisterKeyMappingsEvent and the ClientTickEvent END listener). */
	public static void init() {
		KeyBindingHelper.registerKeyBinding(FLYING);
		KeyBindingHelper.registerKeyBinding(INCREASE_REACH);
		KeyBindingHelper.registerKeyBinding(DECREASE_REACH);
		ClientTickEvents.END_CLIENT_TICK.register(minecraft -> {
			pollFlying(minecraft);
			if (minecraft.screen == null) {
				INCREASE_REACH.consumeClick();
				DECREASE_REACH.consumeClick();
			}
		});
	}

	/** Replaces the Forge setDown override of FLYING: sends FlyingMessage on press (0) and release (1, held time). */
	private static void pollFlying(Minecraft minecraft) {
		// Like vanilla KeyMapping.releaseAll() when a screen opens: a key is never "down" while a screen is shown.
		boolean isDown = minecraft.screen == null && minecraft.player != null && isBoundKeyDown(minecraft, FLYING);
		if (flyingDownOld != isDown) {
			if (isDown) {
				CreateSaClientNetwork.sendToServer(FlyingMessage.ID, new FlyingMessage(0, 0).toBuf());
				FlyingMessage.pressAction(minecraft.player, 0, 0);
				FLYING_LASTPRESS = System.currentTimeMillis();
			} else {
				int dt = (int) (System.currentTimeMillis() - FLYING_LASTPRESS);
				if (minecraft.player != null) {
					CreateSaClientNetwork.sendToServer(FlyingMessage.ID, new FlyingMessage(1, dt).toBuf());
					FlyingMessage.pressAction(minecraft.player, 1, dt);
				}
			}
			flyingDownOld = isDown;
		}
	}

	private static boolean isBoundKeyDown(Minecraft minecraft, KeyMapping mapping) {
		InputConstants.Key key = KeyBindingHelper.getBoundKeyOf(mapping);
		if (key == InputConstants.UNKNOWN)
			return false;
		long window = minecraft.getWindow().getWindow();
		if (key.getType() == InputConstants.Type.MOUSE)
			return GLFW.glfwGetMouseButton(window, key.getValue()) == GLFW.GLFW_PRESS;
		if (key.getType() == InputConstants.Type.KEYSYM)
			return InputConstants.isKeyDown(window, key.getValue());
		return false; // SCANCODE bindings are not polled (vanilla does not produce them for key mappings)
	}
}
