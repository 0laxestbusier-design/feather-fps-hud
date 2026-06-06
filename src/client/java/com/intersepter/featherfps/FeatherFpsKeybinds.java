package com.intersepter.featherfps;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import com.mojang.blaze3d.platform.InputConstants;
import org.lwjgl.glfw.GLFW;

public final class FeatherFpsKeybinds {
	public static KeyMapping EDIT_HUD;

	private FeatherFpsKeybinds() {
	}

	public static void register() {
		EDIT_HUD = KeyBindingHelper.registerKeyBinding(new KeyMapping(
				"key.betterf3.edit_hud",
				InputConstants.Type.KEYSYM,
				GLFW.GLFW_KEY_H,
				KeyMapping.Category.MISC
		));
	}
}
