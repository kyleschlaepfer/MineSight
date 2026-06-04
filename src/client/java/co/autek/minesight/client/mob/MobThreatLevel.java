package co.autek.minesight.client.mob;

public enum MobThreatLevel {
	PASSIVE(0xFF42E66B, 0),
	CAUTION(0xFFFFD84A, 1),
	DANGER(0xFFFF4A4A, 2);

	private final int color;
	private final int priority;

	MobThreatLevel(int color, int priority) {
		this.color = color;
		this.priority = priority;
	}

	public int color() {
		return color;
	}

	public int priority() {
		return priority;
	}
}
