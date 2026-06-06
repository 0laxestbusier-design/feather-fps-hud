package com.intersepter.featherfps;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public final class HudPositionConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path CONFIG_PATH = FabricLoader.getInstance()
			.getConfigDir()
			.resolve(FeatherFpsMod.MOD_ID + ".json");

	public int x = 4;
	public int y = 4;
	public boolean visible = true;

	public static HudPositionConfig load() {
		if (!Files.exists(CONFIG_PATH)) {
			return new HudPositionConfig();
		}

		try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
			HudPositionConfig config = GSON.fromJson(reader, HudPositionConfig.class);
			return config != null ? config : new HudPositionConfig();
		} catch (IOException exception) {
			FeatherFpsMod.LOGGER.warn("Failed to load HUD position config, using defaults", exception);
			return new HudPositionConfig();
		}
	}

	public void save() {
		try {
			Files.createDirectories(CONFIG_PATH.getParent());
			try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
				GSON.toJson(this, writer);
			}
		} catch (IOException exception) {
			FeatherFpsMod.LOGGER.warn("Failed to save HUD position config", exception);
		}
	}
}
