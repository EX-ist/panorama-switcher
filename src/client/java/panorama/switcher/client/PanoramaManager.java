package panorama.switcher.client;

import java.io.IOException;
import java.io.InputStream;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.CubeMapTexture;
import net.minecraft.client.renderer.texture.TextureContents;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Loads the selected panorama into the slot the title screen renders from. */
public final class PanoramaManager {
	private static final Logger LOGGER = LoggerFactory.getLogger("panorama-switcher");

	private PanoramaManager() {
	}

	public static PanoramaPreset selected() {
		PanoramaPreset preset = PanoramaPresets.byId(PanoramaSwitcherConfig.selectedId());
		return preset != null ? preset : PanoramaPresets.CURRENT;
	}

	/**
	 * Replaces the texture registered under the vanilla panorama id. CubeMap queries the
	 * texture manager every frame, so this takes effect immediately, including on the title screen.
	 */
	public static void applyTo(TextureManager textureManager) {
		PanoramaPreset preset = selected();

		if (preset.isCustom()) {
			textureManager.registerAndLoad(PanoramaPresets.VANILLA_TEXTURE, new ZipCubeMapTexture(PanoramaPresets.VANILLA_TEXTURE, preset.archive()));
			return;
		}

		textureManager.registerAndLoad(PanoramaPresets.VANILLA_TEXTURE, new CubeMapTexture(PanoramaPresets.VANILLA_TEXTURE));
	}

	/**
	 * Applies a panorama and remembers it. The preset is only saved once its faces are known
	 * to be loadable, so a broken asset set or archive can never be persisted.
	 *
	 * @return whether the selection was applied
	 */
	public static boolean select(PanoramaPreset preset) {
		if (preset.isCustom()) {
			if (!hasValidArchive(preset)) {
				LOGGER.error("Refusing to switch to panorama {}: the archive is missing or does not hold six usable images", preset.id());
				return false;
			}
		} else if (!hasValidCubeMap(preset)) {
			LOGGER.error("Refusing to switch to panorama {}: its six faces are missing, not square, or differently sized", preset.id());
			return false;
		}

		String previous = PanoramaSwitcherConfig.selectedId();
		PanoramaSwitcherConfig.setSelectedId(preset.id());

		try {
			applyTo(Minecraft.getInstance().getTextureManager());
		} catch (RuntimeException exception) {
			logLoadFailure(preset, exception);
			PanoramaSwitcherConfig.setSelectedId(previous);
			return false;
		}

		return true;
	}

	/** Logs a panorama that failed to load, so a bad archive does not break the resource reload. */
	public static void logLoadFailure(PanoramaPreset preset, Throwable throwable) {
		LOGGER.error("Cannot load panorama {}", preset.id(), throwable);
	}

	private static boolean hasValidArchive(PanoramaPreset preset) {
		try {
			TextureContents contents = new ZipCubeMapTexture(PanoramaPresets.VANILLA_TEXTURE, preset.archive()).loadContents(Minecraft.getInstance().getResourceManager());
			contents.close();
			return true;
		} catch (IOException | RuntimeException exception) {
			LOGGER.error("Panorama archive {} is not usable", preset.archive(), exception);
			return false;
		}
	}

	/**
	 * Checks the six face files of a built-in preset the same way
	 * {@code CubeMapTexture.loadContents} does: every face has to exist, be a PNG, be square,
	 * and share one size. Only the PNG header is read, so this stays cheap enough to run on
	 * every click.
	 */
	public static boolean hasValidCubeMap(PanoramaPreset preset) {
		Identifier texture = preset.texture();

		if (PanoramaPresets.VANILLA_TEXTURE.equals(texture)) {
			return true;
		}

		ResourceManager resourceManager = Minecraft.getInstance().getResourceManager();
		int size = -1;

		for (int face = 0; face < 6; face++) {
			Identifier id = texture.withSuffix("_" + face + ".png");
			int[] dimensions = readPngSize(resourceManager, id);

			if (dimensions == null) {
				LOGGER.warn("Panorama face {} is missing or not a PNG", id);
				return false;
			}

			int width = dimensions[0];
			int height = dimensions[1];

			if (width != height) {
				LOGGER.warn("Panorama face {} is not square: {}x{}", id, width, height);
				return false;
			}

			if (size == -1) {
				size = width;
			} else if (size != width) {
				LOGGER.warn("Panorama face {} is {}x{} but the first face is {}", id, width, height, size);
				return false;
			}
		}

		return true;
	}

	/** @return the PNG width and height, or null when the file is missing or not a PNG. */
	public static int[] readPngSize(ResourceManager resourceManager, Identifier id) {
		Resource resource = resourceManager.getResource(id).orElse(null);

		if (resource == null) {
			return null;
		}

		byte[] header = new byte[24];

		try (InputStream stream = resource.open()) {
			if (stream.readNBytes(header, 0, header.length) != header.length) {
				return null;
			}
		} catch (IOException exception) {
			LOGGER.error("Cannot read panorama face {}", id, exception);
			return null;
		}

		if (header[12] != 'I' || header[13] != 'H' || header[14] != 'D' || header[15] != 'R') {
			return null;
		}

		int width = ((header[16] & 0xFF) << 24) | ((header[17] & 0xFF) << 16) | ((header[18] & 0xFF) << 8) | (header[19] & 0xFF);
		int height = ((header[20] & 0xFF) << 24) | ((header[21] & 0xFF) << 16) | ((header[22] & 0xFF) << 8) | (header[23] & 0xFF);
		return new int[] { width, height };
	}
}
