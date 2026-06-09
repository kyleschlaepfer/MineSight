package co.autek.minesight.client.mob;

import co.autek.minesight.MineSight;
import co.autek.minesight.client.config.ClientConfig;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.List;

public final class MobAwarenessHud {
	private static final int CROSSHAIR_CLEARANCE = 18;
	private static final int RING_GUIDE_SEGMENTS = 72;
	private static final double DANGER_SIZE_BOOST = 1.18D;
	private static final double PASSIVE_SIZE_SCALE = 0.82D;
	private static final double CAUTION_SIZE_SCALE = 0.98D;

	private MobAwarenessHud() {
	}

	public static void initialize() {
		HudElementRegistry.attachElementAfter(
				VanillaHudElements.CROSSHAIR,
				MineSight.id("mob_awareness_ring"),
				MobAwarenessHud::render
		);
	}

	private static void render(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
		ClientConfig config = ClientConfig.get();
		if (!config.enabled || !config.mobAwarenessEnabled) {
			return;
		}

		Minecraft client = Minecraft.getInstance();
		if (client == null || client.player == null || client.level == null || client.screen != null) {
			return;
		}

		List<MobAwarenessEntry> entries = MobAwarenessManager.entries();
		if (entries.isEmpty()) {
			return;
		}

		int centerX = graphics.guiWidth() / 2;
		int centerY = graphics.guiHeight() / 2;
		int ringRadius = Math.max(CROSSHAIR_CLEARANCE, config.mobAwarenessRingRadius);

		if (config.mobAwarenessShowRingGuide) {
			drawSubtleRing(graphics, centerX, centerY, ringRadius, config);
		}

		for (MobAwarenessEntry entry : entries) {
			drawMarker(graphics, centerX, centerY, ringRadius, entry, config);
		}
	}

	private static void drawSubtleRing(GuiGraphicsExtractor graphics, int centerX, int centerY, int radius, ClientConfig config) {
		int color = argb(
				config.mobAwarenessRingGuideRed,
				config.mobAwarenessRingGuideGreen,
				config.mobAwarenessRingGuideBlue,
				config.mobAwarenessRingGuideAlpha
		);

		for (int i = 0; i < RING_GUIDE_SEGMENTS; i++) {
			double angle = Math.PI * 2.0D * i / RING_GUIDE_SEGMENTS;
			int x = centerX + (int) Math.round(Math.sin(angle) * radius);
			int y = centerY - (int) Math.round(Math.cos(angle) * radius);
			graphics.fill(x, y, x + 1, y + 1, color);
		}
	}

	private static void drawMarker(GuiGraphicsExtractor graphics, int centerX, int centerY, int radius, MobAwarenessEntry entry, ClientConfig config) {
		double angle = entry.relativeAngleRadians();
		int x = centerX + (int) Math.round(Math.sin(angle) * radius);
		int y = centerY - (int) Math.round(Math.cos(angle) * radius);
		int size = Math.max(2, (int) Math.round(markerSize(entry, config)));
		int color = applyAlpha(entry.threatLevel().color(), markerAlpha(entry, config));
		int borderColor = applyAlpha(0xFF000000, config.mobAwarenessMarkerBorderAlpha);

		if (config.mobAwarenessMarkerBorderEnabled) {
			drawShape(graphics, x, y, size + borderThickness(entry), config.mobAwarenessMarkerStyle, borderColor);
		}

		drawShape(graphics, x, y, size, config.mobAwarenessMarkerStyle, color);

		if (entry.threatLevel() == MobThreatLevel.DANGER) {
			int accentColor = applyAlpha(entry.threatLevel().color(), markerAlpha(entry, config) * 0.7D);
			drawShapeOutline(graphics, x, y, size + 3, config.mobAwarenessMarkerStyle, accentColor);
		}
	}

	private static double markerSize(MobAwarenessEntry entry, ClientConfig config) {
		double baseSize = Math.max(2.0D, config.mobAwarenessMarkerBaseSize);
		double maxSize = Math.max(baseSize, config.mobAwarenessMarkerMaxSize);
		double size;

		if (config.mobAwarenessScaleByDistance) {
			double radius = Math.max(1.0D, config.mobAwarenessRadius);
			double closeness = 1.0D - Math.min(entry.distance() / radius, 1.0D);
			size = baseSize + (maxSize - baseSize) * closeness;
		} else {
			size = baseSize;
		}

		size *= switch (entry.threatLevel()) {
			case PASSIVE -> PASSIVE_SIZE_SCALE;
			case CAUTION -> CAUTION_SIZE_SCALE;
			case DANGER -> DANGER_SIZE_BOOST;
		};

		return Math.clamp(size, baseSize, maxSize);
	}

	private static double markerAlpha(MobAwarenessEntry entry, ClientConfig config) {
		double radius = Math.max(1.0D, config.mobAwarenessRadius);
		double distanceAlpha = 0.45D + 0.55D * (1.0D - Math.min(entry.distance() / radius, 1.0D));
		double alpha = Math.clamp(config.mobAwarenessAlpha, 0.1D, 1.0D) * distanceAlpha;
		if (entry.threatLevel() == MobThreatLevel.DANGER && config.mobAwarenessPulseRedThreats) {
			double pulse = 0.75D + 0.25D * Math.sin(System.currentTimeMillis() / 120.0D);
			alpha *= pulse;
		}
		return alpha;
	}

	private static int borderThickness(MobAwarenessEntry entry) {
		return entry.threatLevel() == MobThreatLevel.DANGER ? 2 : 1;
	}

	private static void drawShape(GuiGraphicsExtractor graphics, int centerX, int centerY, int size, MobMarkerStyle style, int color) {
		switch (style) {
			case CIRCLE -> drawCircle(graphics, centerX, centerY, size, color);
			case SQUARE -> graphics.fill(centerX - size, centerY - size, centerX + size + 1, centerY + size + 1, color);
			case DIAMOND -> drawDiamond(graphics, centerX, centerY, size, color);
		}
	}

	private static void drawShapeOutline(GuiGraphicsExtractor graphics, int centerX, int centerY, int size, MobMarkerStyle style, int color) {
		switch (style) {
			case CIRCLE -> drawCircleOutline(graphics, centerX, centerY, size, color);
			case SQUARE -> graphics.outline(centerX - size, centerY - size, size * 2 + 1, size * 2 + 1, color);
			case DIAMOND -> drawDiamondOutline(graphics, centerX, centerY, size, color);
		}
	}

	private static void drawCircle(GuiGraphicsExtractor graphics, int centerX, int centerY, int radius, int color) {
		int radiusSqr = radius * radius;
		for (int y = -radius; y <= radius; y++) {
			int halfWidth = (int) Math.floor(Math.sqrt(radiusSqr - y * y));
			graphics.fill(centerX - halfWidth, centerY + y, centerX + halfWidth + 1, centerY + y + 1, color);
		}
	}

	private static void drawCircleOutline(GuiGraphicsExtractor graphics, int centerX, int centerY, int radius, int color) {
		int innerRadius = Math.max(1, radius - 1);
		int radiusSqr = radius * radius;
		int innerRadiusSqr = innerRadius * innerRadius;
		for (int y = -radius; y <= radius; y++) {
			for (int x = -radius; x <= radius; x++) {
				int distanceSqr = x * x + y * y;
				if (distanceSqr <= radiusSqr && distanceSqr >= innerRadiusSqr) {
					graphics.fill(centerX + x, centerY + y, centerX + x + 1, centerY + y + 1, color);
				}
			}
		}
	}

	private static void drawDiamond(GuiGraphicsExtractor graphics, int centerX, int centerY, int radius, int color) {
		for (int y = -radius; y <= radius; y++) {
			int halfWidth = radius - Math.abs(y);
			graphics.fill(centerX - halfWidth, centerY + y, centerX + halfWidth + 1, centerY + y + 1, color);
		}
	}

	private static void drawDiamondOutline(GuiGraphicsExtractor graphics, int centerX, int centerY, int radius, int color) {
		for (int y = -radius; y <= radius; y++) {
			int halfWidth = radius - Math.abs(y);
			graphics.fill(centerX - halfWidth, centerY + y, centerX - halfWidth + 1, centerY + y + 1, color);
			graphics.fill(centerX + halfWidth, centerY + y, centerX + halfWidth + 1, centerY + y + 1, color);
		}
	}

	private static int argb(float red, float green, float blue, double alpha) {
		int a = (int) Math.round(Math.clamp(alpha, 0.0D, 1.0D) * 255.0D);
		int r = (int) Math.round(Math.clamp(red, 0.0F, 1.0F) * 255.0F);
		int g = (int) Math.round(Math.clamp(green, 0.0F, 1.0F) * 255.0F);
		int b = (int) Math.round(Math.clamp(blue, 0.0F, 1.0F) * 255.0F);
		return a << 24 | r << 16 | g << 8 | b;
	}

	private static int applyAlpha(int argb, double alpha) {
		int clampedAlpha = (int) Math.round(Math.clamp(alpha, 0.0D, 1.0D) * 255.0D);
		return clampedAlpha << 24 | argb & 0x00FFFFFF;
	}
}
