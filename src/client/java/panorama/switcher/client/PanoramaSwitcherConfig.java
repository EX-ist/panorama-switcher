package panorama.switcher.client;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.fabricmc.loader.api.FabricLoader;

import panorama.switcher.PanoramaSwitcher;

/** Tiny JSON config: only remembers which panorama is selected. */
public final class PanoramaSwitcherConfig {
	private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("panorama-switcher.json");

	private static String selectedId = PanoramaPresets.DEFAULT_ID;
	private static boolean loaded;

	private PanoramaSwitcherConfig() {
	}

	public static String selectedId() {
		if (!loaded) {
			load();
		}

		return selectedId;
	}

	public static void setSelectedId(String id) {
		selectedId = id;
		save();
	}

	private static void load() {
		loaded = true;

		if (!Files.isRegularFile(CONFIG_PATH)) {
			return;
		}

		try {
			JsonObject json = JsonParser.parseString(Files.readString(CONFIG_PATH)).getAsJsonObject();

			if (json.has("panorama")) {
				String id = json.get("panorama").getAsString();

				if (PanoramaPresets.byId(id) != null) {
					selectedId = id;
				}
			}
		} catch (IOException | RuntimeException exception) {
			PanoramaSwitcher.LOGGER.warn("Could not read {}", CONFIG_PATH, exception);
		}
	}

	private static void save() {
		JsonObject json = new JsonObject();
		json.addProperty("panorama", selectedId);

		try {
			Files.createDirectories(CONFIG_PATH.getParent());
			Files.writeString(CONFIG_PATH, new GsonBuilder().setPrettyPrinting().create().toJson(json));
		} catch (IOException exception) {
			PanoramaSwitcher.LOGGER.warn("Could not write {}", CONFIG_PATH, exception);
		}
	}
}
