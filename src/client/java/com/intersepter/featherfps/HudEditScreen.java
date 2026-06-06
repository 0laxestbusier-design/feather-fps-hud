package com.intersepter.featherfps;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/**
 * Full-screen overlay for dragging the FPS HUD. Does not pause the game.
 */
public class HudEditScreen extends Screen {
	private static final int DRAG_THRESHOLD = 4;
	private static final int MENU_WIDTH = 72;
	private static final int MENU_ITEM_HEIGHT = 20;
	private static final int MENU_PADDING = 2;

	private final HudEditor hudEditor;
	private final HudMetricsProvider metricsProvider;

	private boolean dragging;
	private boolean clickStartedOnHud;
	private int dragOffsetX;
	private int dragOffsetY;
	private double clickStartX;
	private double clickStartY;

	private boolean contextMenuOpen;
	private int contextMenuX;
	private int contextMenuY;

	public HudEditScreen(HudEditor hudEditor, HudMetricsProvider metricsProvider) {
		super(Component.literal("Edit FPS HUD"));
		this.hudEditor = hudEditor;
		this.metricsProvider = metricsProvider;
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		FeatherFpsHudRenderer.renderFpsCounter(graphics, minecraft, hudEditor, metricsProvider, true);

		if (contextMenuOpen) {
			renderContextMenu(graphics, mouseX, mouseY);
		}

		Component hint = Component.literal("Drag to move • Click for Hide/Show • Press H to save");
		int hintWidth = font.width(hint);
		graphics.drawString(font, hint, (width - hintWidth) / 2, height - 24, 0xCCFFFFFF, true);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean isDoubleClick) {
		if (contextMenuOpen) {
			if (handleContextMenuClick(event.x(), event.y())) {
				return true;
			}

			contextMenuOpen = false;
		}

		if (event.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT && isOverHud(event.x(), event.y())) {
			clickStartedOnHud = true;
			clickStartX = event.x();
			clickStartY = event.y();
			dragOffsetX = (int) event.x() - hudEditor.getX();
			dragOffsetY = (int) event.y() - hudEditor.getY();
			return true;
		}

		return super.mouseClicked(event, isDoubleClick);
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
		if (clickStartedOnHud && event.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
			if (!dragging) {
				double movedX = event.x() - clickStartX;
				double movedY = event.y() - clickStartY;
				if (movedX * movedX + movedY * movedY >= DRAG_THRESHOLD * DRAG_THRESHOLD) {
					dragging = true;
				}
			}

			if (dragging) {
				updateDraggedPosition(event.x(), event.y());
				return true;
			}
		}

		return super.mouseDragged(event, dragX, dragY);
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		if (event.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
			if (clickStartedOnHud && !dragging) {
				openContextMenu((int) event.x(), (int) event.y());
			}

			dragging = false;
			clickStartedOnHud = false;
		}

		return super.mouseReleased(event);
	}

	@Override
	public void onClose() {
		closeAndSave();
	}

	public void closeAndSave() {
		hudEditor.savePosition();
		minecraft.setScreen(null);
	}

	private void updateDraggedPosition(double mouseX, double mouseY) {
		HudMetrics metrics = metricsProvider.measure(minecraft);
		int maxX = Math.max(0, width - metrics.width());
		int maxY = Math.max(0, height - metrics.height());
		hudEditor.setPosition(
				net.minecraft.util.Mth.clamp((int) mouseX - dragOffsetX, 0, maxX),
				net.minecraft.util.Mth.clamp((int) mouseY - dragOffsetY, 0, maxY)
		);
	}

	private void openContextMenu(int mouseX, int mouseY) {
		contextMenuOpen = true;
		contextMenuX = mouseX;
		contextMenuY = mouseY;

		int menuHeight = MENU_PADDING * 2 + MENU_ITEM_HEIGHT;
		if (contextMenuX + MENU_WIDTH > width) {
			contextMenuX = width - MENU_WIDTH;
		}
		if (contextMenuY + menuHeight > height) {
			contextMenuY = height - menuHeight;
		}
	}

	private void renderContextMenu(GuiGraphics graphics, int mouseX, int mouseY) {
		int menuTop = contextMenuY;
		int menuBottom = menuTop + MENU_PADDING * 2 + MENU_ITEM_HEIGHT;
		int menuRight = contextMenuX + MENU_WIDTH;

		graphics.fill(contextMenuX, menuTop, menuRight, menuBottom, 0xF0101018);
		drawOutline(graphics, contextMenuX, menuTop, menuRight, menuBottom, 0xFF6C8CFF);

		String label = hudEditor.isVisible() ? "Hide" : "Show";
		int itemTop = menuTop + MENU_PADDING;
		int itemBottom = itemTop + MENU_ITEM_HEIGHT;
		boolean hovered = mouseX >= contextMenuX && mouseX < menuRight && mouseY >= itemTop && mouseY < itemBottom;

		if (hovered) {
			graphics.fill(contextMenuX + 1, itemTop, menuRight - 1, itemBottom, 0x552A4A8C);
		}

		int textX = contextMenuX + (MENU_WIDTH - font.width(label)) / 2;
		int textY = itemTop + (MENU_ITEM_HEIGHT - font.lineHeight) / 2;
		graphics.drawString(font, label, textX, textY, 0xFFFFFFFF, true);
	}

	private boolean handleContextMenuClick(double mouseX, double mouseY) {
		int menuTop = contextMenuY + MENU_PADDING;
		int menuBottom = menuTop + MENU_ITEM_HEIGHT;

		if (mouseX >= contextMenuX && mouseX < contextMenuX + MENU_WIDTH && mouseY >= menuTop && mouseY < menuBottom) {
			hudEditor.setVisible(!hudEditor.isVisible());
			contextMenuOpen = false;
			return true;
		}

		return false;
	}

	private boolean isOverHud(double mouseX, double mouseY) {
		HudMetrics metrics = metricsProvider.measure(minecraft);
		return mouseX >= hudEditor.getX()
				&& mouseX < hudEditor.getX() + metrics.width()
				&& mouseY >= hudEditor.getY()
				&& mouseY < hudEditor.getY() + metrics.height();
	}

	private static void drawOutline(GuiGraphics graphics, int left, int top, int right, int bottom, int color) {
		graphics.fill(left, top, right, top + 1, color);
		graphics.fill(left, bottom - 1, right, bottom, color);
		graphics.fill(left, top, left + 1, bottom, color);
		graphics.fill(right - 1, top, right, bottom, color);
	}

	public interface HudMetricsProvider {
		HudMetrics measure(net.minecraft.client.Minecraft client);
	}

	public record HudMetrics(String fpsValue, String label, int valueWidth, int width, int height) {
	}
}
