package co.autek.minesight.client;

import co.autek.minesight.MineSight;
import co.autek.minesight.client.keybinds.MineSightKeybinds;
import co.autek.minesight.client.render.TargetHighlightRenderer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.api.ClientModInitializer;

public class MineSightClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		MineSightKeybinds.register();
		ClientTickEvents.END_CLIENT_TICK.register(MineSightKeybinds::handleClientTick);
		TargetHighlightRenderer.initialize();

		MineSight.LOGGER.info("MineSight client initialized");
	}
}
