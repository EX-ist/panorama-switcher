package panorama.switcher.client.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import panorama.switcher.client.PanoramaSelectScreen;

/** Adds the small panorama button next to the vanilla Options button. */
@Mixin(TitleScreen.class)
public class TitleScreenMixin {
	@Inject(method = "init", at = @At("TAIL"))
	private void panoramaSwitcher$addPanoramaButton(CallbackInfo info) {
		Screen screen = (Screen) (Object) this;
		Component optionsLabel = Component.translatable("menu.options");
		AbstractWidget options = null;

		for (GuiEventListener child : screen.children()) {
			if (child instanceof AbstractWidget widget
					&& widget.getWidth() == 98
					&& widget.getMessage().getString().equals(optionsLabel.getString())) {
				options = widget;
				break;
			}
		}

		if (options == null) {
			return;
		}

		Button button = Button.builder(
						Component.literal("\u21C6"),
						pressed -> Minecraft.getInstance().gui.setScreen(PanoramaSelectScreen.create(screen)))
				.size(20, 20)
				.tooltip(Tooltip.create(Component.translatable("panorama-switcher.button.tooltip")))
				.build();
		button.setPosition(options.getX() - 24, options.getY());

		((ScreenAccess) screen).panoramaSwitcher$addRenderableWidget(button);
	}
}
