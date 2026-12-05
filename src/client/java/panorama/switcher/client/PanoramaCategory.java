package panorama.switcher.client;

import java.util.Locale;

import net.minecraft.network.chat.Component;

/** Groups presets in the selection screen. */
public enum PanoramaCategory {
	/** Panoramas shipped by the Java Edition title screen, 1.8 through the current release. */
	VANILLA,
	/** April Fools snapshots and Bedrock/Dungeons panoramas. */
	SPECIAL,
	/** User supplied panoramas, read from the panorama folder in the game directory. */
	CUSTOM;

	public Component label() {
		return Component.translatable("panorama-switcher.category." + this.name().toLowerCase(Locale.ROOT));
	}
}
