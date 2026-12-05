package panorama.switcher.client;

import java.nio.file.Path;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/**
 * One selectable title-screen panorama.
 *
 * @param id        stable id used in the config file
 * @param texture   base texture id; the six cube-map faces are expected at
 *                  {@code <texture>_0.png} ... {@code <texture>_5.png}
 * @param category  tab the preset is listed under
 * @param label     literal name for user-supplied panoramas; {@code null} for built-in ones
 * @param archive   the .zip the faces are read from, or {@code null} for built-in presets
 */
public record PanoramaPreset(String id, Identifier texture, PanoramaCategory category, String label, Path archive) {
	/** A panorama whose faces ship inside the mod. */
	public static PanoramaPreset builtin(String id, Identifier texture, PanoramaCategory category) {
		return new PanoramaPreset(id, texture, category, null, null);
	}

	/** A panorama read from a user-supplied .zip in the panorama folder. */
	public static PanoramaPreset custom(String id, Identifier texture, String label, Path archive) {
		return new PanoramaPreset(id, texture, PanoramaCategory.CUSTOM, label, archive);
	}

	public boolean isCustom() {
		return this.archive != null;
	}

	public Component name() {
		return this.label != null ? Component.literal(this.label) : Component.translatable("panorama-switcher.preset." + this.id);
	}
}
