package com.intersepter.featherfps;

/**
 * Stores and persists HUD position.
 */
public final class HudEditor {
	private final HudPositionConfig config;

	public HudEditor(HudPositionConfig config) {
		this.config = config;
	}

	public int getX() {
		return config.x;
	}

	public int getY() {
		return config.y;
	}

	public void setPosition(int x, int y) {
		config.x = x;
		config.y = y;
	}

	public boolean isVisible() {
		return config.visible;
	}

	public void setVisible(boolean visible) {
		config.visible = visible;
	}

	public void savePosition() {
		config.save();
	}
}
