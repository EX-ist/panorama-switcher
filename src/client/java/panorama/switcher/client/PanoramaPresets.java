package panorama.switcher.client;

import java.util.List;

import net.minecraft.resources.Identifier;

import panorama.switcher.PanoramaSwitcher;

public final class PanoramaPresets {
	/** The version the mod is built for; its panorama is the one the vanilla title screen ships. */
	public static final String DEFAULT_ID = "v26_3";

	/** The texture slot the vanilla title screen renders. */
	public static final Identifier VANILLA_TEXTURE = Identifier.withDefaultNamespace("textures/gui/title/background/panorama");

	/** Current-release panorama: renders the vanilla title-screen texture, so no placeholder assets are needed. */
	public static final PanoramaPreset CURRENT = PanoramaPreset.builtin(DEFAULT_ID, VANILLA_TEXTURE, PanoramaCategory.VANILLA);

	/** Id written by older versions of this mod; treated as the current release. */
	private static final String LEGACY_ID = "vanilla";

	/** Newest first. The current release is the default selection. */
	public static final List<PanoramaPreset> ALL = List.of(
			CURRENT,
			create("v26_2"),
			create("v26_1"),
			create("v1_21_11"),
			create("v1_21_9"),
			create("v1_21_6"),
			create("v1_21_5"),
			create("v1_21_4"),
			create("v1_21"),
			create("v1_20"),
			create("v1_19"),
			create("v1_18"),
			create("v1_17"),
			create("v1_16"),
			create("v1_15"),
			create("v1_14"),
			create("v1_13"),
			create("v1_8"),
			special("24w14potato"),
			special("25w14craftmine"),
			special("26w14a"),
			special("dungeons_ii"),
			special("be_halloween_2022"),
			special("be_preview"),
			special("be_halloween_2021"),
			special("be_1_8_0"),
			special("be_christmas_2017"),
			special("be_1_2_0")
	);

	private PanoramaPresets() {
	}

	private static PanoramaPreset create(String id) {
		return PanoramaPreset.builtin(id, PanoramaSwitcher.id("textures/panorama/" + id), PanoramaCategory.VANILLA);
	}

	private static PanoramaPreset special(String id) {
		return PanoramaPreset.builtin(id, PanoramaSwitcher.id("textures/panorama/" + id), PanoramaCategory.SPECIAL);
	}

	/** Returns the presets of one tab; the custom tab is rescanned from the panorama folder. */
	public static List<PanoramaPreset> forCategory(PanoramaCategory category) {
		if (category == PanoramaCategory.CUSTOM) {
			return CustomPanoramas.scan();
		}

		return ALL.stream().filter(preset -> preset.category() == category).toList();
	}

	public static PanoramaPreset byId(String id) {
		if (LEGACY_ID.equals(id)) {
			return CURRENT;
		}

		for (PanoramaPreset preset : ALL) {
			if (preset.id().equals(id)) {
				return preset;
			}
		}

		return CustomPanoramas.byId(id);
	}
}
