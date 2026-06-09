package co.autek.minesight.client.hud;

import co.autek.minesight.MineSight;
import co.autek.minesight.client.config.ClientConfig;
import co.autek.minesight.client.target.TargetInfo;
import co.autek.minesight.client.target.TargetInfoProvider;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.List;

public final class TargetInfoHud {
	private static final int LINE_SPACING = 2;
	private static final int SCREEN_MARGIN = 4;

	private TargetInfoHud() {
	}

	public static void initialize() {
		HudElementRegistry.attachElementAfter(
				VanillaHudElements.CROSSHAIR,
				MineSight.id("target_info_hud"),
				TargetInfoHud::render
		);
	}

	private static void render(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
		ClientConfig config = ClientConfig.get();
		if (!config.enabled || !config.targetInfoHudEnabled) {
			return;
		}

		Minecraft client = Minecraft.getInstance();
		if (client == null || client.player == null || client.level == null || client.screen != null) {
			return;
		}

		TargetInfo targetInfo = TargetInfoProvider.currentTarget();
		List<String> lines = targetInfo.hudLines(
				config.detailedOutput,
				config.targetInfoHudCompactMode,
				config.targetInfoHudShowDistance,
				config.targetInfoHudShowRegistryId
		);
		if (lines.isEmpty()) {
			return;
		}

		drawTextBox(graphics, client.font, lines, config);
	}

	private static void drawTextBox(GuiGraphicsExtractor graphics, Font font, List<String> lines, ClientConfig config) {
		int contentWidth = 0;
		for (String line : lines) {
			contentWidth = Math.max(contentWidth, font.width(line));
		}

		int padding = Math.clamp(config.targetInfoHudPadding, 2, 16);
		int boxWidth = contentWidth + padding * 2;
		int boxHeight = lines.size() * font.lineHeight + (lines.size() - 1) * LINE_SPACING + padding * 2;
		float scale = Math.clamp(config.targetInfoHudScale, 0.5F, 2.0F);
		int scaledBoxWidth = Math.round(boxWidth * scale);
		int scaledBoxHeight = Math.round(boxHeight * scale);
		int x = config.targetInfoHudAnchor.x(graphics.guiWidth(), scaledBoxWidth) + config.targetInfoHudXOffset;
		int y = config.targetInfoHudAnchor.y(graphics.guiHeight(), scaledBoxHeight) + config.targetInfoHudYOffset;
		x = clampToScreen(x, scaledBoxWidth, graphics.guiWidth());
		y = clampToScreen(y, scaledBoxHeight, graphics.guiHeight());

		int backgroundColor = argb(0.0F, 0.0F, 0.0F, config.targetInfoHudBackgroundAlpha);
		int borderColor = argb(
				config.targetInfoHudBorderRed,
				config.targetInfoHudBorderGreen,
				config.targetInfoHudBorderBlue,
				config.targetInfoHudBorderAlpha
		);
		int textColor = argb(
				config.targetInfoHudTextRed,
				config.targetInfoHudTextGreen,
				config.targetInfoHudTextBlue,
				1.0D
		);

		graphics.pose().pushMatrix();
		graphics.pose().translate(x, y);
		graphics.pose().scale(scale);
		graphics.fill(0, 0, boxWidth, boxHeight, backgroundColor);
		graphics.outline(0, 0, boxWidth, boxHeight, borderColor);

		int textY = padding;
		for (String line : lines) {
			graphics.text(font, line, padding, textY, textColor, true);
			textY += font.lineHeight + LINE_SPACING;
		}
		graphics.pose().popMatrix();
	}

	private static int clampToScreen(int value, int size, int screenSize) {
		int max = Math.max(SCREEN_MARGIN, screenSize - size - SCREEN_MARGIN);
		return Math.clamp(value, SCREEN_MARGIN, max);
	}

	private static int argb(float red, float green, float blue, double alpha) {
		int a = (int) Math.round(Math.clamp(alpha, 0.0D, 1.0D) * 255.0D);
		int r = (int) Math.round(Math.clamp(red, 0.0F, 1.0F) * 255.0F);
		int g = (int) Math.round(Math.clamp(green, 0.0F, 1.0F) * 255.0F);
		int b = (int) Math.round(Math.clamp(blue, 0.0F, 1.0F) * 255.0F);
		return a << 24 | r << 16 | g << 8 | b;
	}
}
