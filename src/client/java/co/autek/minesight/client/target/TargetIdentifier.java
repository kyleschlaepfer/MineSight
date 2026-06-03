package co.autek.minesight.client.target;

import co.autek.minesight.client.config.ClientConfig;
import co.autek.minesight.client.output.MineSightOutput;

public final class TargetIdentifier {
	private TargetIdentifier() {
	}

	public static void identifyCurrentTarget() {
		TargetInfo targetInfo = TargetInfoProvider.currentTarget();
		MineSightOutput.sendMessage(ClientConfig.detailedOutput
				? targetInfo.detailedMessage()
				: targetInfo.simpleMessage());
	}
}
