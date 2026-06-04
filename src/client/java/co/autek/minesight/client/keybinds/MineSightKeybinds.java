package co.autek.minesight.client.keybinds;

import co.autek.minesight.MineSight;
import co.autek.minesight.client.config.ClientConfig;
import co.autek.minesight.client.item.ItemDescriber;
import co.autek.minesight.client.output.MineSightOutput;
import co.autek.minesight.client.target.TargetIdentifier;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

public final class MineSightKeybinds {
	private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(MineSight.id("minesight"));

	private static KeyMapping identifyTarget;
	private static KeyMapping identifyHeldItem;
	private static KeyMapping toggleMineSight;
	private static KeyMapping toggleTargetHighlight;
	private static KeyMapping toggleTargetInfoHud;
	private static KeyMapping toggleAutoIdentify;
	private static KeyMapping toggleMobAwareness;
	private static KeyMapping reloadConfig;

	private MineSightKeybinds() {
	}

	public static void register() {
		identifyTarget = registerKey("key.minesight.identify_target", GLFW.GLFW_KEY_B);
		identifyHeldItem = registerKey("key.minesight.identify_held_item", GLFW.GLFW_KEY_N);
		toggleMineSight = registerKey("key.minesight.toggle", GLFW.GLFW_KEY_M);
		toggleTargetHighlight = registerKey("key.minesight.toggle_target_highlight", GLFW.GLFW_KEY_H);
		toggleTargetInfoHud = registerKey("key.minesight.toggle_target_info_hud", GLFW.GLFW_KEY_J);
		toggleAutoIdentify = registerKey("key.minesight.toggle_auto_identify", GLFW.GLFW_KEY_K);
		toggleMobAwareness = registerKey("key.minesight.toggle_mob_awareness", GLFW.GLFW_KEY_L);
		reloadConfig = registerKey("key.minesight.reload_config", GLFW.GLFW_KEY_UNKNOWN);
	}

	public static void handleClientTick(Minecraft client) {
		if (client == null || client.player == null || client.level == null || client.screen != null) {
			return;
		}

		while (identifyTarget.consumeClick()) {
			if (ClientConfig.get().enabled) {
				TargetIdentifier.identifyCurrentTarget();
			}
		}

		while (identifyHeldItem.consumeClick()) {
			if (ClientConfig.get().enabled) {
				ItemDescriber.describeHeldItem();
			}
		}

		while (toggleMineSight.consumeClick()) {
			ClientConfig.get().enabled = !ClientConfig.get().enabled;
			ClientConfig.save();
			MineSightOutput.sendMessage(ClientConfig.get().enabled ? "MineSight enabled." : "MineSight disabled.");
		}

		while (toggleTargetHighlight.consumeClick()) {
			ClientConfig.get().targetHighlightEnabled = !ClientConfig.get().targetHighlightEnabled;
			ClientConfig.save();
			MineSightOutput.sendMessage(ClientConfig.get().targetHighlightEnabled
					? "Target highlight enabled."
					: "Target highlight disabled.");
		}

		while (toggleTargetInfoHud.consumeClick()) {
			ClientConfig.get().targetInfoHudEnabled = !ClientConfig.get().targetInfoHudEnabled;
			ClientConfig.save();
			MineSightOutput.sendMessage(ClientConfig.get().targetInfoHudEnabled
					? "Target info HUD enabled."
					: "Target info HUD disabled.");
		}

		while (toggleAutoIdentify.consumeClick()) {
			ClientConfig.get().autoIdentifyEnabled = !ClientConfig.get().autoIdentifyEnabled;
			ClientConfig.save();
			MineSightOutput.sendMessage(ClientConfig.get().autoIdentifyEnabled
					? "Auto identify enabled."
					: "Auto identify disabled.");
		}

		while (toggleMobAwareness.consumeClick()) {
			ClientConfig.get().mobAwarenessEnabled = !ClientConfig.get().mobAwarenessEnabled;
			ClientConfig.save();
			MineSightOutput.sendMessage(ClientConfig.get().mobAwarenessEnabled
					? "Mob awareness enabled."
					: "Mob awareness disabled.");
		}

		while (reloadConfig.consumeClick()) {
			ClientConfig.reload();
			MineSightOutput.sendMessage("MineSight config reloaded.");
		}
	}

	private static KeyMapping registerKey(String translationKey, int defaultKey) {
		return KeyMappingHelper.registerKeyMapping(new KeyMapping(
				translationKey,
				InputConstants.Type.KEYSYM,
				defaultKey,
				CATEGORY
		));
	}
}
