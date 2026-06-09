package co.autek.minesight.client.gui;

import co.autek.minesight.client.config.ClientConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.Locale;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;

public class MineSightSettingsScreen extends Screen {
	private static final Component TITLE = Component.translatable("minesight.screen.settings");
	private static final int TITLE_Y = 12;
	private static final int TAB_Y = 30;
	private static final int TAB_HEIGHT = 20;
	private static final int TAB_GAP = 4;
	private static final int SECTION_LABEL_Y = 58;
	private static final int CONTROLS_START_Y = 76;
	private static final int ROW_HEIGHT = 22;
	private static final int CONTROL_HEIGHT = 20;
	private static final int CONTROL_GAP = 8;
	private static final int LIGHT_TEXT = 0xFFCCCCCC;
	private static final int WHITE_TEXT = 0xFFFFFFFF;
	private final Screen parent;
	private Section section = Section.GENERAL;
	private MobAwarenessPage mobAwarenessPage = MobAwarenessPage.APPEARANCE;

	public MineSightSettingsScreen(Screen parent) {
		super(TITLE);
		this.parent = parent;
	}

	@Override
	protected void init() {
		addSectionButtons();
		addSectionControls();
		addRenderableWidget(Button.builder(Component.translatable("minesight.button.done"), button -> closeAndSave())
				.bounds(this.width / 2 - 100, this.height - 28, 200, 20)
				.build());
	}

	@Override
	public void onClose() {
		closeAndSave();
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		super.extractRenderState(graphics, mouseX, mouseY, partialTick);
		graphics.centeredText(this.font, TITLE, this.width / 2, TITLE_Y, WHITE_TEXT);
		graphics.centeredText(this.font, section.title, this.width / 2, SECTION_LABEL_Y, LIGHT_TEXT);
	}

	private void addSectionButtons() {
		int buttonWidth = tabWidth();
		int totalWidth = buttonWidth * Section.values().length + TAB_GAP * (Section.values().length - 1);
		int startX = this.width / 2 - totalWidth / 2;
		int y = TAB_Y;
		int x = startX;
		for (Section candidate : Section.values()) {
			Component label = candidate == section
					? Component.literal("> " + candidate.buttonLabel.getString())
					: candidate.buttonLabel;
			Button button = Button.builder(label, ignored -> switchSection(candidate))
					.bounds(x, y, buttonWidth, TAB_HEIGHT)
					.build();
			button.active = candidate != section;
			addRenderableWidget(button);
			x += buttonWidth + TAB_GAP;
		}
	}

	private void addSectionControls() {
		switch (section) {
			case GENERAL -> addGeneralControls();
			case TARGET_HIGHLIGHT -> addTargetHighlightControls();
			case TARGET_INFO_HUD -> addTargetInfoHudControls();
			case AUTO_IDENTIFY -> addAutoIdentifyControls();
			case MOB_AWARENESS -> addMobAwarenessControls();
		}
	}

	private void addGeneralControls() {
		int y = CONTROLS_START_Y;
		addToggle(leftX(), y, "minesight.option.enabled", () -> ClientConfig.get().enabled, value -> ClientConfig.get().enabled = value);
		if (!usesTwoColumns()) {
			y += ROW_HEIGHT;
		}
		addToggle(rightX(), y, "minesight.option.output_to_actionbar", () -> ClientConfig.get().outputToActionBar, value -> ClientConfig.get().outputToActionBar = value);
		y += ROW_HEIGHT;
		addToggle(leftX(), y, "minesight.option.detailed_output", () -> ClientConfig.get().detailedOutput, value -> ClientConfig.get().detailedOutput = value);
		if (!usesTwoColumns()) {
			y += ROW_HEIGHT;
		}
		addSlider(rightX(), y, "minesight.option.max_target_distance", 4.0D, 128.0D, 0, () -> ClientConfig.get().maxTargetDistance, value -> ClientConfig.get().maxTargetDistance = value);
	}

	private void addTargetHighlightControls() {
		int y = CONTROLS_START_Y;
		addToggle(leftX(), y, "minesight.option.target_highlight", () -> ClientConfig.get().targetHighlightEnabled, value -> ClientConfig.get().targetHighlightEnabled = value);
		if (!usesTwoColumns()) {
			y += ROW_HEIGHT;
		}
		addToggle(rightX(), y, "minesight.option.target_highlight_pulse", () -> ClientConfig.get().targetHighlightPulseEnabled, value -> ClientConfig.get().targetHighlightPulseEnabled = value);
		y += ROW_HEIGHT;
		addSlider(leftX(), y, "minesight.option.highlight_red", 0.0D, 1.0D, 2, () -> ClientConfig.get().targetHighlightRed, value -> ClientConfig.get().targetHighlightRed = (float) value);
		if (!usesTwoColumns()) {
			y += ROW_HEIGHT;
		}
		addSlider(rightX(), y, "minesight.option.highlight_green", 0.0D, 1.0D, 2, () -> ClientConfig.get().targetHighlightGreen, value -> ClientConfig.get().targetHighlightGreen = (float) value);
		y += ROW_HEIGHT;
		addSlider(leftX(), y, "minesight.option.highlight_blue", 0.0D, 1.0D, 2, () -> ClientConfig.get().targetHighlightBlue, value -> ClientConfig.get().targetHighlightBlue = (float) value);
		if (!usesTwoColumns()) {
			y += ROW_HEIGHT;
		}
		addSlider(rightX(), y, "minesight.option.highlight_alpha", 0.1D, 1.0D, 2, () -> ClientConfig.get().targetHighlightAlpha, value -> ClientConfig.get().targetHighlightAlpha = (float) value);
		y += ROW_HEIGHT;
		addSlider(leftX(), y, "minesight.option.highlight_line_width", 1.0D, 8.0D, 1, () -> ClientConfig.get().targetHighlightLineWidth, value -> ClientConfig.get().targetHighlightLineWidth = (float) value);
		if (!usesTwoColumns()) {
			y += ROW_HEIGHT;
		}
		addSlider(rightX(), y, "minesight.option.target_highlight_pulse_speed", 0.1D, 5.0D, 1, () -> ClientConfig.get().targetHighlightPulseSpeed, value -> ClientConfig.get().targetHighlightPulseSpeed = (float) value);
	}

	private void addTargetInfoHudControls() {
		int y = CONTROLS_START_Y;
		addToggle(leftX(), y, "minesight.option.target_info_hud", () -> ClientConfig.get().targetInfoHudEnabled, value -> ClientConfig.get().targetInfoHudEnabled = value);
		if (!usesTwoColumns()) {
			y += ROW_HEIGHT;
		}
		addCycle(rightX(), y, "minesight.setting.target_info_hud_anchor", () -> Component.translatable(ClientConfig.get().targetInfoHudAnchor.translationKey()), () -> {
			ClientConfig.get().targetInfoHudAnchor = ClientConfig.get().targetInfoHudAnchor.next();
			ClientConfig.save();
			rebuildWidgets();
		});
		y += ROW_HEIGHT;
		addSlider(leftX(), y, "minesight.option.target_info_hud_x_offset", -240.0D, 240.0D, 0, () -> ClientConfig.get().targetInfoHudXOffset, value -> ClientConfig.get().targetInfoHudXOffset = (int) Math.round(value));
		if (!usesTwoColumns()) {
			y += ROW_HEIGHT;
		}
		addSlider(rightX(), y, "minesight.option.target_info_hud_y_offset", -180.0D, 180.0D, 0, () -> ClientConfig.get().targetInfoHudYOffset, value -> ClientConfig.get().targetInfoHudYOffset = (int) Math.round(value));
		y += ROW_HEIGHT;
		addSlider(leftX(), y, "minesight.option.target_info_hud_scale", 0.5D, 2.0D, 2, () -> ClientConfig.get().targetInfoHudScale, value -> ClientConfig.get().targetInfoHudScale = (float) value);
		if (!usesTwoColumns()) {
			y += ROW_HEIGHT;
		}
		addToggle(rightX(), y, "minesight.setting.target_info_hud_compact_mode", () -> ClientConfig.get().targetInfoHudCompactMode, value -> ClientConfig.get().targetInfoHudCompactMode = value);
		y += ROW_HEIGHT;
		addToggle(leftX(), y, "minesight.setting.target_info_hud_show_distance", () -> ClientConfig.get().targetInfoHudShowDistance, value -> ClientConfig.get().targetInfoHudShowDistance = value);
		if (!usesTwoColumns()) {
			y += ROW_HEIGHT;
		}
		addToggle(rightX(), y, "minesight.setting.target_info_hud_show_registry_id", () -> ClientConfig.get().targetInfoHudShowRegistryId, value -> ClientConfig.get().targetInfoHudShowRegistryId = value);
		y += ROW_HEIGHT;
		addSlider(leftX(), y, "minesight.setting.target_info_hud_background_alpha", 0.0D, 1.0D, 2, () -> ClientConfig.get().targetInfoHudBackgroundAlpha, value -> ClientConfig.get().targetInfoHudBackgroundAlpha = value);
		if (!usesTwoColumns()) {
			y += ROW_HEIGHT;
		}
		addSlider(rightX(), y, "minesight.setting.target_info_hud_border_alpha", 0.0D, 1.0D, 2, () -> ClientConfig.get().targetInfoHudBorderAlpha, value -> ClientConfig.get().targetInfoHudBorderAlpha = value);
		y += ROW_HEIGHT;
		addSlider(leftX(), y, "minesight.setting.target_info_hud_padding", 2.0D, 16.0D, 0, () -> ClientConfig.get().targetInfoHudPadding, value -> ClientConfig.get().targetInfoHudPadding = (int) Math.round(value));
	}

	private void addAutoIdentifyControls() {
		int y = CONTROLS_START_Y;
		addToggle(leftX(), y, "minesight.option.auto_identify", () -> ClientConfig.get().autoIdentifyEnabled, value -> ClientConfig.get().autoIdentifyEnabled = value);
		if (!usesTwoColumns()) {
			y += ROW_HEIGHT;
		}
		addToggle(rightX(), y, "minesight.option.auto_identify_include_blocks", () -> ClientConfig.get().autoIdentifyIncludeBlocks, value -> ClientConfig.get().autoIdentifyIncludeBlocks = value);
		y += ROW_HEIGHT;
		addToggle(leftX(), y, "minesight.option.auto_identify_include_entities", () -> ClientConfig.get().autoIdentifyIncludeEntities, value -> ClientConfig.get().autoIdentifyIncludeEntities = value);
		if (!usesTwoColumns()) {
			y += ROW_HEIGHT;
		}
		addSlider(rightX(), y, "minesight.option.auto_identify_cooldown_ticks", 10.0D, 200.0D, 0, () -> ClientConfig.get().autoIdentifyCooldownTicks, value -> ClientConfig.get().autoIdentifyCooldownTicks = (int) Math.round(value));
		y += ROW_HEIGHT;
		addSlider(leftX(), y, "minesight.option.auto_identify_min_distance_change", 0.0D, 5.0D, 1, () -> ClientConfig.get().autoIdentifyMinDistanceChange, value -> ClientConfig.get().autoIdentifyMinDistanceChange = value);
	}

	private void addMobAwarenessControls() {
		int y = CONTROLS_START_Y;
		addCycle(leftX(), y, "minesight.setting.mob_awareness_page", () -> mobAwarenessPage.label, () -> {
			mobAwarenessPage = mobAwarenessPage.next();
			rebuildWidgets();
		});
		if (!usesTwoColumns()) {
			y += ROW_HEIGHT;
		}
		addToggle(rightX(), y, "minesight.setting.mob_awareness_enabled", () -> ClientConfig.get().mobAwarenessEnabled, value -> ClientConfig.get().mobAwarenessEnabled = value);
		y += ROW_HEIGHT;

		switch (mobAwarenessPage) {
			case APPEARANCE -> addMobAwarenessAppearanceControls(y);
			case FILTERING -> addMobAwarenessFilteringControls(y);
		}
	}

	private void addMobAwarenessAppearanceControls(int y) {
		addCycle(leftX(), y, "minesight.setting.mob_awareness_marker_style", () -> Component.translatable(ClientConfig.get().mobAwarenessMarkerStyle.translationKey()), () -> {
			ClientConfig.get().mobAwarenessMarkerStyle = ClientConfig.get().mobAwarenessMarkerStyle.next();
			ClientConfig.save();
			rebuildWidgets();
		});
		if (!usesTwoColumns()) {
			y += ROW_HEIGHT;
		}
		addSlider(rightX(), y, "minesight.setting.mob_awareness_ring_radius", 24.0D, 120.0D, 0, () -> ClientConfig.get().mobAwarenessRingRadius, value -> ClientConfig.get().mobAwarenessRingRadius = (int) Math.round(value));
		y += ROW_HEIGHT;
		addSlider(leftX(), y, "minesight.setting.mob_awareness_marker_base_size", 2.0D, 12.0D, 1, () -> ClientConfig.get().mobAwarenessMarkerBaseSize, value -> {
			ClientConfig.get().mobAwarenessMarkerBaseSize = value;
			ClientConfig.get().mobAwarenessMarkerMaxSize = Math.max(ClientConfig.get().mobAwarenessMarkerMaxSize, value);
		});
		if (!usesTwoColumns()) {
			y += ROW_HEIGHT;
		}
		addSlider(rightX(), y, "minesight.setting.mob_awareness_marker_max_size", 6.0D, 20.0D, 1, () -> ClientConfig.get().mobAwarenessMarkerMaxSize, value -> ClientConfig.get().mobAwarenessMarkerMaxSize = Math.max(value, ClientConfig.get().mobAwarenessMarkerBaseSize));
		y += ROW_HEIGHT;
		addToggle(leftX(), y, "minesight.setting.mob_awareness_scale_by_distance", () -> ClientConfig.get().mobAwarenessScaleByDistance, value -> ClientConfig.get().mobAwarenessScaleByDistance = value);
		if (!usesTwoColumns()) {
			y += ROW_HEIGHT;
		}
		addToggle(rightX(), y, "minesight.setting.mob_awareness_show_ring_guide", () -> ClientConfig.get().mobAwarenessShowRingGuide, value -> ClientConfig.get().mobAwarenessShowRingGuide = value);
		y += ROW_HEIGHT;
		addSlider(leftX(), y, "minesight.setting.mob_awareness_ring_guide_alpha", 0.0D, 1.0D, 2, () -> ClientConfig.get().mobAwarenessRingGuideAlpha, value -> ClientConfig.get().mobAwarenessRingGuideAlpha = value);
		if (!usesTwoColumns()) {
			y += ROW_HEIGHT;
		}
		addToggle(rightX(), y, "minesight.setting.mob_awareness_marker_border_enabled", () -> ClientConfig.get().mobAwarenessMarkerBorderEnabled, value -> ClientConfig.get().mobAwarenessMarkerBorderEnabled = value);
		y += ROW_HEIGHT;
		addSlider(leftX(), y, "minesight.setting.mob_awareness_marker_border_alpha", 0.0D, 1.0D, 2, () -> ClientConfig.get().mobAwarenessMarkerBorderAlpha, value -> ClientConfig.get().mobAwarenessMarkerBorderAlpha = value);
		if (!usesTwoColumns()) {
			y += ROW_HEIGHT;
		}
		addSlider(rightX(), y, "minesight.setting.mob_awareness_alpha", 0.1D, 1.0D, 2, () -> ClientConfig.get().mobAwarenessAlpha, value -> ClientConfig.get().mobAwarenessAlpha = value);
	}

	private void addMobAwarenessFilteringControls(int y) {
		addSlider(leftX(), y, "minesight.setting.mob_awareness_radius", 4.0D, 64.0D, 0, () -> ClientConfig.get().mobAwarenessRadius, value -> ClientConfig.get().mobAwarenessRadius = value);
		if (!usesTwoColumns()) {
			y += ROW_HEIGHT;
		}
		addSlider(rightX(), y, "minesight.setting.mob_awareness_danger_radius", 2.0D, 32.0D, 0, () -> ClientConfig.get().mobAwarenessDangerRadius, value -> ClientConfig.get().mobAwarenessDangerRadius = value);
		y += ROW_HEIGHT;
		addSlider(leftX(), y, "minesight.setting.mob_awareness_max_indicators", 1.0D, 32.0D, 0, () -> ClientConfig.get().mobAwarenessMaxIndicators, value -> ClientConfig.get().mobAwarenessMaxIndicators = (int) Math.round(value));
		if (!usesTwoColumns()) {
			y += ROW_HEIGHT;
		}
		addToggle(rightX(), y, "minesight.setting.mob_awareness_threats_only", () -> ClientConfig.get().mobAwarenessThreatsOnly, value -> ClientConfig.get().mobAwarenessThreatsOnly = value);
		y += ROW_HEIGHT;
		addToggle(leftX(), y, "minesight.setting.mob_awareness_show_passive", () -> ClientConfig.get().mobAwarenessShowPassive, value -> ClientConfig.get().mobAwarenessShowPassive = value);
		if (!usesTwoColumns()) {
			y += ROW_HEIGHT;
		}
		addToggle(rightX(), y, "minesight.setting.mob_awareness_show_neutral", () -> ClientConfig.get().mobAwarenessShowNeutral, value -> ClientConfig.get().mobAwarenessShowNeutral = value);
		y += ROW_HEIGHT;
		addToggle(leftX(), y, "minesight.setting.mob_awareness_show_hostile", () -> ClientConfig.get().mobAwarenessShowHostile, value -> ClientConfig.get().mobAwarenessShowHostile = value);
		if (!usesTwoColumns()) {
			y += ROW_HEIGHT;
		}
		addToggle(rightX(), y, "minesight.setting.mob_awareness_pulse_red_threats", () -> ClientConfig.get().mobAwarenessPulseRedThreats, value -> ClientConfig.get().mobAwarenessPulseRedThreats = value);
	}

	private void addToggle(int x, int y, String translationKey, BooleanSupplier getter, BooleanSetter setter) {
		addRenderableWidget(Button.builder(toggleLabel(translationKey, getter.get()), button -> {
			setter.set(!getter.get());
			ClientConfig.save();
			button.setMessage(toggleLabel(translationKey, getter.get()));
		}).bounds(x, y, controlWidth(), CONTROL_HEIGHT).build());
	}

	private void addSlider(int x, int y, String translationKey, double min, double max, int decimals, DoubleSupplier getter, DoubleConsumer setter) {
		addRenderableWidget(new MineSightSlider(x, y, controlWidth(), CONTROL_HEIGHT, Component.translatable(translationKey), min, max, decimals, getter, setter));
	}

	private void addCycle(int x, int y, String translationKey, ComponentSupplier valueLabel, Runnable action) {
		addRenderableWidget(Button.builder(cycleLabel(translationKey, valueLabel.get()), button -> {
			action.run();
			button.setMessage(cycleLabel(translationKey, valueLabel.get()));
		}).bounds(x, y, controlWidth(), CONTROL_HEIGHT).build());
	}

	private Component toggleLabel(String translationKey, boolean enabled) {
		return Component.literal(Component.translatable(translationKey).getString() + ": " + (enabled ? "On" : "Off"));
	}

	private Component cycleLabel(String translationKey, Component valueLabel) {
		return Component.literal(Component.translatable(translationKey).getString() + ": " + valueLabel.getString());
	}

	private void switchSection(Section nextSection) {
		this.section = nextSection;
		rebuildWidgets();
	}

	private void closeAndSave() {
		ClientConfig.save();
		if (this.minecraft != null) {
			this.minecraft.setScreen(parent);
		}
	}

	private int leftX() {
		if (!usesTwoColumns()) {
			return this.width / 2 - controlWidth() / 2;
		}

		return this.width / 2 - controlWidth() - CONTROL_GAP / 2;
	}

	private int rightX() {
		if (!usesTwoColumns()) {
			return leftX();
		}

		return this.width / 2 + CONTROL_GAP / 2;
	}

	private int tabWidth() {
		int availableWidth = Math.min(this.width - 24, 420);
		return Math.max(56, (availableWidth - TAB_GAP * (Section.values().length - 1)) / Section.values().length);
	}

	private int controlWidth() {
		if (!usesTwoColumns()) {
			return Math.max(160, Math.min(220, this.width - 40));
		}

		return Math.max(150, Math.min(180, (this.width - 48 - CONTROL_GAP) / 2));
	}

	private boolean usesTwoColumns() {
		return this.width >= 360;
	}

	private enum Section {
		GENERAL(Component.translatable("minesight.option.general"), Component.translatable("minesight.option.general")),
		TARGET_HIGHLIGHT(Component.translatable("minesight.tab.target_highlight"), Component.translatable("minesight.tab.target_highlight")),
		TARGET_INFO_HUD(Component.translatable("minesight.tab.target_info_hud"), Component.translatable("minesight.tab.target_info_hud")),
		AUTO_IDENTIFY(Component.translatable("minesight.tab.auto_identify"), Component.translatable("minesight.tab.auto_identify")),
		MOB_AWARENESS(Component.translatable("minesight.setting.mob_awareness"), Component.translatable("minesight.setting.mob_awareness"));

		private final Component title;
		private final Component buttonLabel;

		Section(Component title, Component buttonLabel) {
			this.title = title;
			this.buttonLabel = buttonLabel;
		}
	}

	private enum MobAwarenessPage {
		APPEARANCE(Component.translatable("minesight.setting.mob_awareness_page.appearance")),
		FILTERING(Component.translatable("minesight.setting.mob_awareness_page.filtering"));

		private final Component label;

		MobAwarenessPage(Component label) {
			this.label = label;
		}

		private MobAwarenessPage next() {
			MobAwarenessPage[] values = values();
			return values[(ordinal() + 1) % values.length];
		}
	}

	private static final class MineSightSlider extends AbstractSliderButton {
		private final Component label;
		private final double min;
		private final double max;
		private final int decimals;
		private final DoubleConsumer setter;

		private MineSightSlider(int x, int y, int width, int height, Component label, double min, double max, int decimals, DoubleSupplier getter, DoubleConsumer setter) {
			super(x, y, width, height, Component.empty(), normalize(getter.getAsDouble(), min, max));
			this.label = label;
			this.min = min;
			this.max = max;
			this.decimals = decimals;
			this.setter = setter;
			updateMessage();
		}

		@Override
		protected void updateMessage() {
			double actualValue = actualValue();
			String format = decimals <= 0 ? "%.0f" : "%." + decimals + "f";
			setMessage(Component.literal(label.getString() + ": " + String.format(Locale.ROOT, format, actualValue)));
		}

		@Override
		protected void applyValue() {
			setter.accept(actualValue());
			ClientConfig.save();
		}

		private double actualValue() {
			return min + (max - min) * value;
		}

		private static double normalize(double value, double min, double max) {
			if (max <= min) {
				return 0.0D;
			}

			return Math.clamp((value - min) / (max - min), 0.0D, 1.0D);
		}
	}

	@FunctionalInterface
	private interface BooleanSupplier {
		boolean get();
	}

	@FunctionalInterface
	private interface BooleanSetter {
		void set(boolean value);
	}

	@FunctionalInterface
	private interface ComponentSupplier {
		Component get();
	}
}
