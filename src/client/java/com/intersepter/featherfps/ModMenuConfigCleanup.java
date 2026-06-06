package com.intersepter.featherfps;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

final class ModMenuConfigCleanup {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	private ModMenuConfigCleanup() {
	}

	static void apply() {
		if (!FabricLoader.getInstance().isModLoaded("modmenu")) {
			return;
		}

		Path configPath = FabricLoader.getInstance().getConfigDir().resolve("modmenu.json");
		if (!Files.exists(configPath)) {
			return;
		}

		try {
			JsonObject root = readConfig(configPath);
			if (!root.has("hidden_mods") || !root.get("hidden_mods").isJsonArray()) {
				return;
			}

			List<String> hidden = new ArrayList<>();
			boolean changed = false;

			for (JsonElement element : root.getAsJsonArray("hidden_mods")) {
				if (!element.isJsonPrimitive()) {
					continue;
				}

				String modId = element.getAsString();
				if (FeatherFpsMod.MOD_ID.equals(modId)) {
					changed = true;
					continue;
				}

				hidden.add(modId);
			}

			if (!changed) {
				return;
			}

			JsonArray updatedHiddenMods = new JsonArray();
			for (String modId : hidden) {
				updatedHiddenMods.add(modId);
			}

			root.add("hidden_mods", updatedHiddenMods);
			writeConfig(configPath, root);
		} catch (IOException exception) {
			FeatherFpsMod.LOGGER.debug("Could not update Mod Menu hidden mod list", exception);
		}
	}

	private static JsonObject readConfig(Path configPath) throws IOException {
		try (Reader reader = Files.newBufferedReader(configPath)) {
			JsonElement parsed = JsonParser.parseReader(reader);
			return parsed != null && parsed.isJsonObject() ? parsed.getAsJsonObject() : new JsonObject();
		}
	}

	private static void writeConfig(Path configPath, JsonObject root) throws IOException {
		try (Writer writer = Files.newBufferedWriter(configPath)) {
			GSON.toJson(root, writer);
		}
	}
}
