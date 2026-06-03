package co.autek.minesight.client.config;

/**
 * In-memory client settings for MineSight's first accessibility MVP.
 */
public final class ClientConfig {
	public static boolean enabled = true;
	public static boolean outputToActionBar = false;
	public static boolean detailedOutput = true;
	public static double maxTargetDistance = 32.0D;

	// Target highlight settings. Persist these later when a real client config file exists.
	public static boolean targetHighlightEnabled = true;
	public static float targetHighlightRed = 0.0F;
	public static float targetHighlightGreen = 1.0F;
	public static float targetHighlightBlue = 1.0F;
	public static float targetHighlightAlpha = 1.0F;
	public static float targetHighlightLineWidth = 2.0F;
	public static boolean targetHighlightPulseEnabled = true;
	public static float targetHighlightPulseSpeed = 1.5F;

	public static boolean targetInfoHudEnabled = true;

	public static boolean autoIdentifyEnabled = false;
	public static int autoIdentifyCooldownTicks = 40;
	public static double autoIdentifyMinDistanceChange = 0.5D;
	public static boolean autoIdentifyIncludeBlocks = true;
	public static boolean autoIdentifyIncludeEntities = true;

	private ClientConfig() {
	}
}
