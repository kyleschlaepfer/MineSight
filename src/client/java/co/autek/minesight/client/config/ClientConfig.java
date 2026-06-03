package co.autek.minesight.client.config;

/**
 * In-memory client settings for MineSight's first accessibility MVP.
 */
public final class ClientConfig {
	public static boolean enabled = true;
	public static boolean outputToActionBar = false;
	public static boolean detailedOutput = true;
	public static double maxTargetDistance = 32.0D;
	public static boolean targetHighlightEnabled = true;
	public static float targetHighlightRed = 0.0F;
	public static float targetHighlightGreen = 1.0F;
	public static float targetHighlightBlue = 1.0F;
	public static float targetHighlightAlpha = 1.0F;
	public static boolean targetHighlightThroughWalls = false;
	public static float targetHighlightLineWidth = 2.0F;

	private ClientConfig() {
	}
}
