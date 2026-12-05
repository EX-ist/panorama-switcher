package panorama.switcher.client;

import java.util.List;

import net.minecraft.resources.Identifier;

import panorama.switcher.PanoramaSwitcher;

public final class PanoramaPresets {
	/** The version the mod is built for: this branch targets 1.21.11. */
	public static final String DEFAULT_ID = "v1_21_11";

	/** The texture slot the vanilla title screen renders. */
	public static final Identifier VANILLA_TEXTURE = Identifier.withDefaultNamespace("textures/gui/title/background/panorama");

	/** Current-release panorama: the 1.21.11 faces that ship with this branch. */
	public static final PanoramaPreset CURRENT = create(DEFAULT_ID);

	/** Id written by older versions of this mod; treated as the current release. */
	private static final String LEGACY_ID = "vanilla";

	/** Newest first. The current release is the default selection. */
	public static final List<PanoramaPreset> ALL = List.of(
			CURRENT,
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
