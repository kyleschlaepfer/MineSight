package co.autek.minesight.client;

import co.autek.minesight.MineSight;
import co.autek.minesight.client.config.ClientConfig;
import co.autek.minesight.client.hud.TargetInfoHud;
import co.autek.minesight.client.keybinds.MineSightKeybinds;
import co.autek.minesight.client.mob.MobAwarenessHud;
import co.autek.minesight.client.mob.MobAwarenessManager;
import co.autek.minesight.client.render.TargetHighlightRenderer;
import co.autek.minesight.client.target.TargetAutoIdentifier;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.api.ClientModInitializer;

public class MineSightClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ClientConfig.load();
		MineSightKeybinds.register();
		ClientTickEvents.END_CLIENT_TICK.register(MineSightKeybinds::handleClientTick);
		ClientTickEvents.END_CLIENT_TICK.register(TargetAutoIdentifier::handleClientTick);
		ClientTickEvents.END_CLIENT_TICK.register(MobAwarenessManager::handleClientTick);
		TargetInfoHud.initialize();
		MobAwarenessHud.initialize();
		TargetHighlightRenderer.initialize();

		MineSight.LOGGER.info("MineSight client initialized");
	}
}
