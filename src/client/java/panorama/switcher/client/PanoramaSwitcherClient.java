package panorama.switcher.client;

import java.awt.GraphicsEnvironment;

import net.fabricmc.api.ClientModInitializer;

import panorama.switcher.PanoramaSwitcher;

public class PanoramaSwitcherClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		// Minecraft marks the JVM as headless on the client; the upload dialog needs a real
		// AWT toolkit, so clear that flag before AWT is initialised.
		String before = System.getProperty("java.awt.headless");
		System.setProperty("java.awt.headless", "false");
		PanoramaSwitcher.LOGGER.info("AWT headless flag: before={}, isHeadless={}", before, GraphicsEnvironment.isHeadless());

		CustomPanoramas.ensureDirectory();
		PanoramaSwitcher.LOGGER.info("Custom panoramas are read from {}", CustomPanoramas.directory());
	}
}
