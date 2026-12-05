package panorama.switcher.client;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.Identifier;

import panorama.switcher.PanoramaSwitcher;

/**
 * The panorama folder inside the game directory. Every .zip placed there is offered as a
 * custom panorama; the archive name (without .zip) is shown in the selection screen.
 */
public final class CustomPanoramas {
	private static final Path DIRECTORY = FabricLoader.getInstance().getGameDir().resolve("panorama");

	private CustomPanoramas() {
	}

	public static Path directory() {
		ensureDirectory();
		return DIRECTORY;
	}

	public static void ensureDirectory() {
		try {
			Files.createDirectories(DIRECTORY);
		} catch (IOException exception) {
			PanoramaSwitcher.LOGGER.warn("Could not create the panorama folder {}", DIRECTORY, exception);
		}
	}

	/** Lists every .zip in the panorama folder, sorted by file name. */
	public static List<PanoramaPreset> scan() {
		ensureDirectory();

		if (!Files.isDirectory(DIRECTORY)) {
			return List.of();
		}

		try (Stream<Path> files = Files.list(DIRECTORY)) {
			return files
				.filter(Files::isRegularFile)
				.filter(CustomPanoramas::isArchive)
				.sorted(Comparator.comparing(path -> path.getFileName().toString(), String.CASE_INSENSITIVE_ORDER))
				.map(CustomPanoramas::toPreset)
				.toList();
		} catch (IOException exception) {
			PanoramaSwitcher.LOGGER.warn("Could not list the panorama folder {}", DIRECTORY, exception);
			return List.of();
		}
	}

	public static PanoramaPreset byId(String id) {
		for (PanoramaPreset preset : scan()) {
			if (preset.id().equals(id)) {
				return preset;
			}
		}

		return null;
	}

	private static boolean isArchive(Path path) {
		return path.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".zip");
	}

	private static PanoramaPreset toPreset(Path archive) {
		String fileName = archive.getFileName().toString();
		String label = fileName.substring(0, fileName.length() - 4);
		String safe = label.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_.-]", "_");
		safe = safe.isEmpty() ? "zip" : safe;
		String hash = Integer.toHexString(fileName.hashCode());
		Identifier texture = PanoramaSwitcher.id("textures/custom/" + safe + "_" + hash);
		return PanoramaPreset.custom("zip:" + fileName, texture, label, archive);
	}

	/** Copies an uploaded archive into the panorama folder, renaming it if the name is taken. */
	public static Path importArchive(Path source) throws IOException {
		Path directory = directory();
		String fileName = source.getFileName().toString();
		Path target = directory.resolve(fileName);

		for (int index = 2; Files.exists(target); index++) {
			int dot = fileName.toLowerCase(Locale.ROOT).lastIndexOf(".zip");
			String base = dot > 0 ? fileName.substring(0, dot) : fileName;
			target = directory.resolve(base + " (" + index + ").zip");
		}

		Files.copy(source, target);
		return target;
	}
}
