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
	private static final int RING_DOT_COLOR = 0x44FFFFFF;
	private static final int CROSSHAIR_CLEARANCE = 18;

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

		drawSubtleRing(graphics, centerX, centerY, ringRadius);
		for (MobAwarenessEntry entry : entries) {
			drawMarker(graphics, centerX, centerY, ringRadius, entry, config);
		}
	}

	private static void drawSubtleRing(GuiGraphicsExtractor graphics, int centerX, int centerY, int radius) {
		for (int i = 0; i < 16; i++) {
			double angle = Math.PI * 2.0D * i / 16.0D;
			int x = centerX + (int) Math.round(Math.sin(angle) * radius);
			int y = centerY - (int) Math.round(Math.cos(angle) * radius);
			graphics.fill(x - 1, y - 1, x + 1, y + 1, RING_DOT_COLOR);
		}
	}

	private static void drawMarker(GuiGraphicsExtractor graphics, int centerX, int centerY, int radius, MobAwarenessEntry entry, ClientConfig config) {
		double angle = entry.relativeAngleRadians();
		int x = centerX + (int) Math.round(Math.sin(angle) * radius);
		int y = centerY - (int) Math.round(Math.cos(angle) * radius);
		int size = markerSize(entry, config);
		int color = applyAlpha(entry.threatLevel().color(), markerAlpha(entry, config));

		graphics.fill(x - size, y - size, x + size + 1, y + size + 1, color);
		graphics.outline(x - size - 1, y - size - 1, size * 2 + 3, size * 2 + 3, 0xCC000000);

		if (entry.threatLevel() == MobThreatLevel.DANGER) {
			graphics.outline(x - size - 3, y - size - 3, size * 2 + 7, size * 2 + 7, applyAlpha(color, 0.75D));
		}
	}

	private static int markerSize(MobAwarenessEntry entry, ClientConfig config) {
		double radius = Math.max(1.0D, config.mobAwarenessRadius);
		double closeness = 1.0D - Math.min(entry.distance() / radius, 1.0D);
		int baseSize = entry.threatLevel() == MobThreatLevel.DANGER ? 4 : 3;
		return baseSize + (int) Math.round(closeness * 2.0D);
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

	private static int applyAlpha(int argb, double alpha) {
		int clampedAlpha = (int) Math.round(Math.clamp(alpha, 0.0D, 1.0D) * 255.0D);
		return clampedAlpha << 24 | argb & 0x00FFFFFF;
	}
}
