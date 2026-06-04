package co.autek.minesight.client.target;

import co.autek.minesight.client.config.ClientConfig;
import co.autek.minesight.client.output.MineSightOutput;
import net.minecraft.client.Minecraft;

public final class TargetAutoIdentifier {
	private static int cooldownTicks;
	private static String lastAnnouncedTargetKey = "";
	private static double lastAnnouncedDistance = Double.NaN;

	private TargetAutoIdentifier() {
	}

	public static void handleClientTick(Minecraft client) {
		if (client == null || client.player == null || client.level == null || client.screen != null) {
			return;
		}

		if (!ClientConfig.get().enabled || !ClientConfig.get().autoIdentifyEnabled) {
			return;
		}

		if (cooldownTicks > 0) {
			cooldownTicks--;
		}

		TargetInfo targetInfo = TargetInfoProvider.currentTarget();
		if (!shouldAnnounceTargetType(targetInfo)) {
			return;
		}

		boolean newTarget = !targetInfo.stableKey().equals(lastAnnouncedTargetKey);
		boolean distanceChanged = !newTarget
				&& Math.abs(targetInfo.distance() - lastAnnouncedDistance) >= ClientConfig.get().autoIdentifyMinDistanceChange;

		if ((newTarget || distanceChanged) && cooldownTicks <= 0) {
			MineSightOutput.sendMessage(ClientConfig.get().detailedOutput
					? targetInfo.detailedMessage()
					: targetInfo.simpleMessage());
			lastAnnouncedTargetKey = targetInfo.stableKey();
			lastAnnouncedDistance = targetInfo.distance();
			cooldownTicks = Math.max(1, ClientConfig.get().autoIdentifyCooldownTicks);
		}
	}

	private static boolean shouldAnnounceTargetType(TargetInfo targetInfo) {
		return switch (targetInfo.type()) {
			case BLOCK -> ClientConfig.get().autoIdentifyIncludeBlocks;
			case ENTITY -> ClientConfig.get().autoIdentifyIncludeEntities;
			case NONE -> false;
		};
	}
}
