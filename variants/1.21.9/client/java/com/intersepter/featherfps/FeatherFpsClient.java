package com.intersepter.featherfps;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;

public class FeatherFpsClient implements ClientModInitializer {
	private static FakeFpsGenerator fpsGenerator;
	private static HudEditor hudEditor;

	@Override
	public void onInitializeClient() {
		fpsGenerator = new FakeFpsGenerator();
		FakeFpsHolder.setGenerator(fpsGenerator);
		hudEditor = new HudEditor(HudPositionConfig.load());
		ModMenuConfigCleanup.apply();
		FeatherFpsKeybinds.register();

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (client == null) {
				return;
			}

			while (FeatherFpsKeybinds.EDIT_HUD.consumeClick()) {
				toggleEditScreen(client);
			}
		});

		HudElementRegistry.attachElementBefore(
				VanillaHudElements.CHAT,
				ResourceLocation.fromNamespaceAndPath(FeatherFpsMod.MOD_ID, "fps_hud"),
				(graphics, tickCounter) -> renderInGameHud(graphics, Minecraft.getInstance())
		);
	}

	private static void renderInGameHud(net.minecraft.client.gui.GuiGraphics graphics, Minecraft client) {
		if (client.options.hideGui || client.screen != null || !hudEditor.isVisible()) {
			return;
		}

		FeatherFpsHudRenderer.renderFpsCounter(graphics, client, hudEditor, FeatherFpsClient::measureHud, false);
	}

	private static void toggleEditScreen(Minecraft client) {
		if (client.screen instanceof HudEditScreen editScreen) {
			editScreen.closeAndSave();
		} else {
			client.setScreen(new HudEditScreen(hudEditor, FeatherFpsClient::measureHud));
		}
	}

	private static HudEditScreen.HudMetrics measureHud(Minecraft client) {
		return FeatherFpsHudRenderer.measure(client, fpsGenerator);
	}
}
