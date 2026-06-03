package co.autek.minesight.client;

import co.autek.minesight.MineSight;
import net.fabricmc.api.ClientModInitializer;

public class MineSightClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		MineSight.LOGGER.info("MineSight client initialized");
	}
}
