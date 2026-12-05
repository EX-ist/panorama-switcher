package panorama.switcher.client;

import java.awt.FileDialog;
import java.awt.Frame;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Locale;

import dev.isxander.yacl3.api.ButtonOption;
import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.LabelOption;
import dev.isxander.yacl3.api.OptionDescription;
import dev.isxander.yacl3.api.YetAnotherConfigLib;
import dev.isxander.yacl3.gui.OptionListWidget;
import dev.isxander.yacl3.gui.YACLScreen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import panorama.switcher.PanoramaSwitcher;

/**
 * YACL-based panorama picker. Each preset is a button option; hovering a row shows its
 * preview image in YACL's description panel. Selecting a preset applies it immediately and
 * reopens the same category so the selected state and thumbnails stay in sync.
 */
public class PanoramaSelectScreen extends YACLScreen {
	private final PanoramaCategory initialCategory;
	private boolean selectedInitialTab;
	private double pendingScroll = -1.0;

	private PanoramaSelectScreen(YetAnotherConfigLib config, Screen parent, PanoramaCategory initialCategory) {
		super(config, parent);
		this.initialCategory = initialCategory;
	}

	/** Opens the picker on the tab of the currently selected preset. */
	public static Screen create(Screen parent) {
		return create(parent, PanoramaManager.selected().category(), -1.0);
	}

	private static Screen create(Screen parent, PanoramaCategory initialCategory) {
		return create(parent, initialCategory, -1.0);
	}

	private static Screen create(Screen parent, PanoramaCategory initialCategory, double scroll) {
		YetAnotherConfigLib config = YetAnotherConfigLib.createBuilder()
				.title(Component.translatable("panorama-switcher.screen.title"))
				.category(buildCategory(PanoramaCategory.VANILLA, parent))
				.category(buildCategory(PanoramaCategory.SPECIAL, parent))
				.category(buildCategory(PanoramaCategory.CUSTOM, parent))
				.save(() -> {})
				.build();
		PanoramaSelectScreen screen = new PanoramaSelectScreen(config, parent, initialCategory);
		screen.pendingScroll = scroll;
		return screen;
	}

	@Override
	protected void init() {
		super.init();

		if (!this.selectedInitialTab) {
			this.selectedInitialTab = true;
			int index = this.initialCategory.ordinal();

			if (this.tabNavigationBar != null && index > 0 && index < this.tabNavigationBar.getTabs().size()) {
				this.tabNavigationBar.selectTab(index, false);
			}
		}

		if (this.pendingScroll >= 0.0) {
			OptionListWidget list = currentOptionList();

			if (list != null) {
				list.setScrollAmount(this.pendingScroll);
			}

			this.pendingScroll = -1.0;
		}
	}

	private OptionListWidget currentOptionList() {
		if (!(this.tabManager.getCurrentTab() instanceof YACLScreen.CategoryTab tab)) {
			return null;
		}

		OptionListWidget[] result = new OptionListWidget[1];
		tab.visitChildren(widget -> {
			if (widget instanceof OptionListWidget list) {
				result[0] = list;
			}
		});
		return result[0];
	}

	private double currentScroll() {
		OptionListWidget list = currentOptionList();
		return list != null ? list.scrollAmount() : 0.0;
	}

	private static ConfigCategory buildCategory(PanoramaCategory category, Screen parent) {
		ConfigCategory.Builder builder = ConfigCategory.createBuilder().name(category.label());
		List<PanoramaPreset> presets = PanoramaPresets.forCategory(category);

		if (category == PanoramaCategory.CUSTOM) {
			builder.option(uploadOption(parent));

			if (presets.isEmpty()) {
				builder.option(LabelOption.create(Component.translatable("panorama-switcher.screen.custom_empty")));
			}
		}

		for (PanoramaPreset preset : presets) {
			builder.option(presetOption(preset, parent));
		}

		return builder.build();
	}

	private static ButtonOption presetOption(PanoramaPreset preset, Screen parent) {
		boolean selected = preset.equals(PanoramaManager.selected());
		OptionDescription description = descriptionFor(preset);

		return ButtonOption.createBuilder()
				.name(preset.name())
				.text(selected
						? Component.translatable("panorama-switcher.screen.current")
						: Component.translatable("panorama-switcher.screen.switch"))
				.description(description)
				.action((screen, option) -> select(preset, parent, screen))
				.available(!selected)
				.build();
	}

	private static OptionDescription descriptionFor(PanoramaPreset preset) {
		OptionDescription.Builder description = OptionDescription.createBuilder()
				.text(Component.translatable("panorama-switcher.screen.preview"));

		if (preset.isCustom()) {
			Path thumbnail = PanoramaThumbnails.customPath(preset);

			if (thumbnail != null) {
				description.image(thumbnail, preset.texture().withSuffix("_preview"));
			}
		} else {
			Path thumbnail = PanoramaThumbnails.builtinPath(preset);

			if (thumbnail != null) {
				description.image(thumbnail, preset.texture().withSuffix("_preview"));
			}
		}

		return description.build();
	}

	private static void select(PanoramaPreset preset, Screen parent, YACLScreen screen) {
		if (!PanoramaManager.select(preset)) {
			PanoramaSwitcher.LOGGER.warn("Could not select the panorama preset {}", preset.id());
			return;
		}

		double savedScroll = screen instanceof PanoramaSelectScreen picker ? picker.currentScroll() : 0.0;
		PanoramaCategory category = preset.category();
		Minecraft.getInstance().execute(() -> Minecraft.getInstance().gui.setScreen(create(parent, category, savedScroll)));
	}

	private static ButtonOption uploadOption(Screen parent) {
		return ButtonOption.createBuilder()
				.name(Component.translatable("panorama-switcher.screen.upload"))
				.text(Component.translatable("panorama-switcher.screen.upload"))
				.description(OptionDescription.of(Component.translatable("panorama-switcher.screen.upload_hint")))
				.action((screen, option) -> openUploadDialog(parent))
				.build();
	}

	private static void openUploadDialog(Screen parent) {
		Component title = Component.translatable("panorama-switcher.screen.upload_title");
		Thread thread = new Thread(() -> {
			try {
				FileDialog dialog = new FileDialog((Frame) null, title.getString(), FileDialog.LOAD);
				dialog.setFile("*.zip");
				dialog.setFilenameFilter((directory, name) -> name.toLowerCase(Locale.ROOT).endsWith(".zip"));
				dialog.setVisible(true);
				String fileName = dialog.getFile();
				String directory = dialog.getDirectory();
				dialog.dispose();

				if (fileName != null && directory != null) {
					Path source = Paths.get(directory, fileName);
					Minecraft.getInstance().execute(() -> importArchive(source, parent));
				}
			} catch (Throwable throwable) {
				PanoramaSwitcher.LOGGER.error("Could not open the file dialog", throwable);
			}
		}, "panorama-switcher-upload");
		thread.setDaemon(true);
		thread.start();
	}

	private static void importArchive(Path source, Screen parent) {
		Path target;

		try {
			target = CustomPanoramas.importArchive(source);
		} catch (IOException exception) {
			PanoramaSwitcher.LOGGER.error("Could not import the panorama archive {}", source, exception);
			return;
		}

		for (PanoramaPreset preset : PanoramaPresets.forCategory(PanoramaCategory.CUSTOM)) {
			if (!target.equals(preset.archive())) {
				continue;
			}

			if (!PanoramaManager.select(preset)) {
				try {
					Files.deleteIfExists(target);
				} catch (IOException exception) {
					PanoramaSwitcher.LOGGER.warn("Could not delete the rejected panorama archive {}", target, exception);
				}

				PanoramaSwitcher.LOGGER.warn("Rejected panorama archive {}", source);
				return;
			}

			Minecraft.getInstance().gui.setScreen(create(parent, PanoramaCategory.CUSTOM));
			return;
		}

		PanoramaSwitcher.LOGGER.warn("Imported archive {} was not found in the custom panorama list", source);
	}
}