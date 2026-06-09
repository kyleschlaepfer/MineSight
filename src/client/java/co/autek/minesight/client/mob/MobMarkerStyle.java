package co.autek.minesight.client.mob;

public enum MobMarkerStyle {
	CIRCLE("minesight.setting.mob_awareness_marker_style.circle"),
	SQUARE("minesight.setting.mob_awareness_marker_style.square"),
	DIAMOND("minesight.setting.mob_awareness_marker_style.diamond");

	private final String translationKey;

	MobMarkerStyle(String translationKey) {
		this.translationKey = translationKey;
	}

	public String translationKey() {
		return translationKey;
	}

	public MobMarkerStyle next() {
		MobMarkerStyle[] values = values();
		return values[(ordinal() + 1) % values.length];
	}
}
