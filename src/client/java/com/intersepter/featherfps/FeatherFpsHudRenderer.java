package com.intersepter.featherfps;

import com.intersepter.featherfps.mixin.MinecraftDebugAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

public final class FeatherFpsHudRenderer {
	private static final int TEXT_COLOR = 0xFFFFFFFF;
	private static final int BACKGROUND_COLOR = 0xB0121218;
	private static final int BORDER_COLOR = 0x552A2A35;

	private static final int PADDING_X = 6;
	private static final int PADDING_Y = 4;

	private static final int EDIT_OUTLINE = 0xAA6C8CFF;
	private static final int EDIT_FILL = 0x332A4A8C;

	private FeatherFpsHudRenderer() {
	}

	public static void renderFpsCounter(
			GuiGraphics graphics,
			Minecraft client,
			HudEditor hudEditor,
			HudEditScreen.HudMetricsProvider metricsProvider,
			boolean editHighlight
	) {
		if (isF3OverlayOpen(client)) {
			return;
		}

		HudEditScreen.HudMetrics metrics = metricsProvider.measure(client);
		int boxLeft = hudEditor.getX();
		int boxTop = hudEditor.getY();
		int boxRight = boxLeft + metrics.width();
		int boxBottom = boxTop + metrics.height();

		if (editHighlight) {
			graphics.fill(boxLeft, boxTop, boxRight, boxBottom, EDIT_FILL);
			drawOutline(graphics, boxLeft, boxTop, boxRight, boxBottom, EDIT_OUTLINE);
		}

		if (editHighlight && !hudEditor.isVisible()) {
			drawFeatherBackground(graphics, boxLeft, boxTop, boxRight, boxBottom);
			Font font = client.font;
			String hiddenLabel = "Hidden";
			int textX = boxLeft + (metrics.width() - font.width(hiddenLabel)) / 2;
			int textY = boxTop + (metrics.height() - font.lineHeight) / 2;
			graphics.drawString(font, hiddenLabel, textX, textY, 0xAAFFFFFF, true);
			return;
		}

		if (!editHighlight && !hudEditor.isVisible()) {
			return;
		}

		drawFeatherBackground(graphics, boxLeft, boxTop, boxRight, boxBottom);

		Font font = client.font;
		int textX = boxLeft + PADDING_X;
		int textY = boxTop + PADDING_Y;
		graphics.drawString(font, metrics.fpsValue(), textX, textY, TEXT_COLOR, true);
		graphics.drawString(font, metrics.label(), textX + metrics.valueWidth(), textY, TEXT_COLOR, true);
	}

	public static HudEditScreen.HudMetrics measure(Minecraft client, FakeFpsGenerator fpsGenerator) {
		fpsGenerator.update(client);
		Font font = client.font;
		String fpsValue = Integer.toString(fpsGenerator.getDisplayedFps());
		String label = " FPS";
		int valueWidth = font.width(fpsValue);
		int labelWidth = font.width(label);
		int width = valueWidth + labelWidth + PADDING_X * 2;
		int height = font.lineHeight + PADDING_Y * 2;
		return new HudEditScreen.HudMetrics(fpsValue, label, valueWidth, width, height);
	}

	private static void drawFeatherBackground(GuiGraphics graphics, int left, int top, int right, int bottom) {
		graphics.fill(left, top, right, bottom, BACKGROUND_COLOR);
		graphics.fill(left, top, right, top + 1, BORDER_COLOR);
		graphics.fill(left, bottom - 1, right, bottom, BORDER_COLOR);
		graphics.fill(left, top, left + 1, bottom, BORDER_COLOR);
		graphics.fill(right - 1, top, right, bottom, BORDER_COLOR);
	}

	private static boolean isF3OverlayOpen(Minecraft client) {
		return ((MinecraftDebugAccessor) (Object) client).featherfps$getDebugEntries().isOverlayVisible();
	}

	private static void drawOutline(GuiGraphics graphics, int left, int top, int right, int bottom, int color) {
		graphics.fill(left, top, right, top + 1, color);
		graphics.fill(left, bottom - 1, right, bottom, color);
		graphics.fill(left, top, left + 1, bottom, color);
		graphics.fill(right - 1, top, right, bottom, color);
	}
}
