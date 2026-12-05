package panorama.switcher.client;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Locale;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import com.mojang.blaze3d.platform.NativeImage;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;

import panorama.switcher.PanoramaSwitcher;

/** Resolves the preview texture for a preset: face _1 of its panorama. */
public final class PanoramaThumbnails {
	private static final int THUMBNAIL_SIZE = 256;

	private PanoramaThumbnails() {
	}

	/**
	 * Extracts face _1 of a built-in panorama into the config cache and returns it, or null
	 * when the face is missing. Rendering the cached file through YACL's Path-based dynamic
	 * texture avoids relying on the texture manager's lazy Identifier loading.
	 */
	public static Path builtinPath(PanoramaPreset preset) {
		if (preset.isCustom()) {
			return null;
		}

		Identifier source = preset.texture().withSuffix("_1.png");

		try {
			Path directory = thumbnailDirectory();
			Path target = directory.resolve("builtin_" + builtinCacheName(preset.id()) + "_1.png");

			if (Files.isRegularFile(target) && Files.size(target) > 0L) {
				return target;
			}

			Resource resource = Minecraft.getInstance().getResourceManager().getResource(source).orElse(null);

			if (resource == null) {
				PanoramaSwitcher.LOGGER.warn("Could not find panorama face {} for its thumbnail", source);
				return null;
			}

			Path temporary = directory.resolve(target.getFileName() + ".tmp");

			try {
				writeThumbnail(resource, temporary);
				Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
			} catch (IOException | RuntimeException exception) {
				Files.deleteIfExists(temporary);
				PanoramaSwitcher.LOGGER.warn("Could not scale {}, copying the original face instead", source, exception);

				try (InputStream stream = resource.open()) {
					Files.copy(stream, target, StandardCopyOption.REPLACE_EXISTING);
				}
			}

			return Files.isRegularFile(target) ? target : null;
		} catch (IOException | RuntimeException exception) {
			PanoramaSwitcher.LOGGER.warn("Could not create a thumbnail for {}", preset.id(), exception);
			return null;
		}
	}

	/**
	 * Extracts face _1 of a custom archive into the config cache and returns it, or null when
	 * the archive cannot provide a usable second face.
	 */
	public static Path customPath(PanoramaPreset preset) {
		Path archive = preset.archive();

		if (archive == null || !Files.isRegularFile(archive)) {
			return null;
		}

		try {
			Path directory = thumbnailDirectory();
			Path target = directory.resolve(customCacheName(archive));

			if (Files.isRegularFile(target)
					&& Files.getLastModifiedTime(target).compareTo(Files.getLastModifiedTime(archive)) >= 0) {
				return target;
			}

			try (ZipFile zip = new ZipFile(archive.toFile())) {
				List<ZipEntry> entries = ZipCubeMapTexture.imageEntries(zip, archive);

				try (InputStream stream = zip.getInputStream(entries.get(1))) {
					Files.copy(stream, target, StandardCopyOption.REPLACE_EXISTING);
				}
			}

			return target;
		} catch (IOException | RuntimeException exception) {
			PanoramaSwitcher.LOGGER.warn("Could not create a thumbnail for {}", archive, exception);
			return null;
		}
	}

	private static void writeThumbnail(Resource resource, Path target) throws IOException {
		try (InputStream stream = resource.open(); NativeImage source = NativeImage.read(stream)) {
			int width = source.getWidth();
			int height = source.getHeight();

			if (width <= 0 || height <= 0) {
				throw new IOException("The panorama face is empty");
			}

			if (width == THUMBNAIL_SIZE && height == THUMBNAIL_SIZE) {
				source.writeToFile(target);
				return;
			}

			try (NativeImage scaled = new NativeImage(source.format(), THUMBNAIL_SIZE, THUMBNAIL_SIZE, false)) {
				source.resizeSubRectTo(0, 0, width, height, scaled);
				scaled.writeToFile(target);
			}
		}
	}

	private static Path thumbnailDirectory() throws IOException {
		Path directory = FabricLoader.getInstance().getConfigDir().resolve("panorama-switcher/thumbnails");
		Files.createDirectories(directory);
		return directory;
	}

	private static String builtinCacheName(String id) {
		return id.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_.-]", "_");
	}

	private static String customCacheName(Path archive) {
		String fileName = archive.getFileName().toString();
		String safe = fileName.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_.-]", "_");
		return safe + "_" + Integer.toHexString(fileName.hashCode()) + ".png";
	}
}
