package co.autek.minesight.client.output;

import co.autek.minesight.client.config.ClientConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public final class MineSightOutput {
	private MineSightOutput() {
	}

	public static void sendMessage(String message) {
		Minecraft client = Minecraft.getInstance();
		if (client == null || client.gui == null || client.player == null) {
			return;
		}

		Component component = Component.literal(message);

		// Future narrator or text-to-speech output should be added here so callers stay output-agnostic.
		if (ClientConfig.get().outputToActionBar) {
			client.gui.setOverlayMessage(component, false);
		} else {
			client.gui.getChat().addClientSystemMessage(component);
		}
	}
}
