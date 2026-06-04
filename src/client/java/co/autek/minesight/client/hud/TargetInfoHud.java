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
	private static final int PADDING = 5;
	private static final int LINE_SPACING = 2;
	private static final int BACKGROUND_COLOR = 0xCC000000;
	private static final int BORDER_COLOR = 0xFF00FFFF;
	private static final int TEXT_COLOR = 0xFFFFFFFF;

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
		List<String> lines = targetInfo.hudLines(config.detailedOutput, config.targetInfoHudShowRegistryId);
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

		int boxWidth = contentWidth + PADDING * 2;
		int boxHeight = lines.size() * font.lineHeight + (lines.size() - 1) * LINE_SPACING + PADDING * 2;
		float scale = Math.max(0.5F, config.targetInfoHudScale);
		int x = Math.round((graphics.guiWidth() - boxWidth * scale) / 2.0F + config.targetInfoHudXOffset);
		int y = Math.round(graphics.guiHeight() / 2.0F + config.targetInfoHudYOffset);

		graphics.pose().pushMatrix();
		graphics.pose().translate(x, y);
		graphics.pose().scale(scale);
		graphics.fill(0, 0, boxWidth, boxHeight, BACKGROUND_COLOR);
		graphics.outline(0, 0, boxWidth, boxHeight, BORDER_COLOR);

		int textY = y + PADDING;
		for (String line : lines) {
			graphics.text(font, line, PADDING, textY - y, TEXT_COLOR, true);
			textY += font.lineHeight + LINE_SPACING;
		}
		graphics.pose().popMatrix();
	}
}
