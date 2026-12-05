package panorama.switcher.client.mixin;

import net.minecraft.client.renderer.texture.CubeMapTexture;
import net.minecraft.client.renderer.texture.TextureContents;
import net.minecraft.server.packs.resources.ResourceManager;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import panorama.switcher.client.PanoramaManager;
import panorama.switcher.client.PanoramaPreset;
import panorama.switcher.client.PanoramaPresets;
import panorama.switcher.client.ZipCubeMapTexture;

/**
 * Makes the vanilla panorama slot load the selected preset. This keeps the choice
 * applied across resource reloads, because vanilla re-registers that texture on reload.
 */
@Mixin(CubeMapTexture.class)
public class CubeMapTextureMixin {
	@Inject(method = "loadContents", at = @At("HEAD"), cancellable = true)
	private void panoramaSwitcher$loadSelectedPreset(ResourceManager resourceManager, CallbackInfoReturnable<TextureContents> info) {
		CubeMapTexture self = (CubeMapTexture) (Object) this;

		if (!PanoramaPresets.VANILLA_TEXTURE.equals(self.resourceId())) {
			return;
		}

		PanoramaPreset preset = PanoramaManager.selected();

		if (preset.isCustom()) {
			try {
				info.setReturnValue(new ZipCubeMapTexture(PanoramaPresets.VANILLA_TEXTURE, preset.archive()).loadContents(resourceManager));
			} catch (Exception exception) {
				PanoramaManager.logLoadFailure(preset, exception);
			}

			return;
		}

		// The current-release preset renders the vanilla panorama; loading that again would recurse.
		if (PanoramaPresets.VANILLA_TEXTURE.equals(preset.texture())) {
			return;
		}

		try {
			info.setReturnValue(new CubeMapTexture(preset.texture()).loadContents(resourceManager));
		} catch (Exception exception) {
			PanoramaManager.logLoadFailure(preset, exception);
		}
	}
}
