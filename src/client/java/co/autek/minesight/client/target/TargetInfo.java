package co.autek.minesight.client.target;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;

import java.util.List;
import java.util.Locale;

public record TargetInfo(
		Type type,
		String displayName,
		Identifier registryId,
		double distance,
		BlockPos blockPos,
		String stableKey
) {
	public static final TargetInfo NONE = new TargetInfo(Type.NONE, "", null, 0.0D, null, "none");

	public enum Type {
		BLOCK,
		ENTITY,
		NONE
	}

	public boolean isPresent() {
		return type != Type.NONE;
	}

	public String simpleMessage() {
		if (!isPresent()) {
			return "No target detected.";
		}

		return displayName + ", " + formattedDistance() + " blocks away.";
	}

	public String detailedMessage() {
		return switch (type) {
			case BLOCK -> "Target block: " + displayName
					+ ", id " + registryId
					+ ", position " + blockPos.getX() + " " + blockPos.getY() + " " + blockPos.getZ()
					+ ", " + formattedDistance() + " blocks away.";
			case ENTITY -> "Target entity: " + displayName
					+ ", id " + registryId
					+ ", " + formattedDistance() + " blocks away.";
			case NONE -> "No target detected.";
		};
	}

	public List<String> hudLines(boolean detailedOutput, boolean showRegistryId) {
		return hudLines(detailedOutput, false, true, showRegistryId);
	}

	public List<String> hudLines(boolean detailedOutput, boolean compactMode, boolean showDistance, boolean showRegistryId) {
		if (!isPresent()) {
			return List.of();
		}

		String firstLine = displayName;
		if (showDistance) {
			firstLine += " - " + formattedDistance() + " blocks";
		}

		boolean includeRegistryId = detailedOutput && showRegistryId && registryId != null;
		if (!includeRegistryId) {
			return List.of(firstLine);
		}

		if (compactMode) {
			return List.of(firstLine + " - " + registryId);
		}

		return List.of(firstLine, registryId.toString());
	}

	private String formattedDistance() {
		return String.format(Locale.ROOT, "%.1f", distance);
	}
}
