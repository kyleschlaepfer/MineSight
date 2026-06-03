package co.autek.minesight.client.config;

/**
 * In-memory client settings for MineSight's first accessibility MVP.
 */
public final class ClientConfig {
	public static boolean enabled = true;
	public static boolean outputToActionBar = false;
	public static boolean detailedOutput = true;
	public static double maxTargetDistance = 32.0D;

	private ClientConfig() {
	}
}
