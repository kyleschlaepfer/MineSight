package co.autek.minesight.client.mob;

public record MobAwarenessEntry(
		MobThreatLevel threatLevel,
		double distance,
		double relativeAngleRadians
) {
}
