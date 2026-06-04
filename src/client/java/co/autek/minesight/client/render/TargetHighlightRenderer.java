package co.autek.minesight.client.render;

import co.autek.minesight.client.config.ClientConfig;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShapeRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.BlockOutlineRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class TargetHighlightRenderer {
	private TargetHighlightRenderer() {
	}

	public static void initialize() {
		LevelRenderEvents.BEFORE_BLOCK_OUTLINE.register(TargetHighlightRenderer::beforeBlockOutline);
	}

	private static boolean beforeBlockOutline(LevelRenderContext context, BlockOutlineRenderState outlineRenderState) {
		if (!shouldRender(context, outlineRenderState)) {
			return true;
		}

		renderHighlight(context, outlineRenderState);
		return true;
	}

	private static boolean shouldRender(LevelRenderContext context, BlockOutlineRenderState outlineRenderState) {
		if (!ClientConfig.get().enabled || !ClientConfig.get().targetHighlightEnabled || outlineRenderState == null) {
			return false;
		}

		Minecraft client = Minecraft.getInstance();
		if (client == null || client.player == null || client.level == null) {
			return false;
		}

		BlockHitResult blockHit = currentMatchingBlockHit(client, outlineRenderState.pos());
		if (blockHit == null) {
			return false;
		}

		CameraRenderState cameraState = context.levelState().cameraRenderState;
		return cameraState != null
				&& cameraState.pos != null
				&& isWithinMaxTargetDistance(cameraState.pos, blockHit.getLocation());
	}

	private static BlockHitResult currentMatchingBlockHit(Minecraft client, BlockPos outlinePos) {
		if (!(client.hitResult instanceof BlockHitResult blockHit) || blockHit.getType() != HitResult.Type.BLOCK) {
			return null;
		}

		return blockHit.getBlockPos().equals(outlinePos) ? blockHit : null;
	}

	private static boolean isWithinMaxTargetDistance(Vec3 cameraPos, Vec3 hitPos) {
		double maxDistance = ClientConfig.get().maxTargetDistance;
		return maxDistance <= 0.0D || cameraPos.distanceToSqr(hitPos) <= maxDistance * maxDistance;
	}

	private static void renderHighlight(LevelRenderContext context, BlockOutlineRenderState outlineRenderState) {
		Vec3 cameraPos = context.levelState().cameraRenderState.pos;
		BlockPos blockPos = outlineRenderState.pos();
		double x = blockPos.getX() - cameraPos.x;
		double y = blockPos.getY() - cameraPos.y;
		double z = blockPos.getZ() - cameraPos.z;

		// Layer MineSight's high-contrast outline over vanilla instead of replacing vanilla selection behavior.
		ShapeRenderer.renderShape(
				context.poseStack(),
				context.bufferSource().getBuffer(RenderTypes.lines()),
				outlineRenderState.shape(),
				x,
				y,
				z,
				configuredColor(),
				configuredLineWidth()
		);
	}

	private static float configuredLineWidth() {
		float baseLineWidth = Math.max(1.0F, ClientConfig.get().targetHighlightLineWidth);
		if (!ClientConfig.get().targetHighlightPulseEnabled || ClientConfig.get().targetHighlightPulseSpeed <= 0.0F) {
			return baseLineWidth;
		}

		double seconds = System.nanoTime() / 1_000_000_000.0D;
		double wave = Math.sin(seconds * ClientConfig.get().targetHighlightPulseSpeed * Math.PI * 2.0D);
		return Math.max(1.0F, baseLineWidth + (float) wave * 0.35F);
	}

	private static int configuredColor() {
		int alpha = colorComponent(ClientConfig.get().targetHighlightAlpha);
		int red = colorComponent(ClientConfig.get().targetHighlightRed);
		int green = colorComponent(ClientConfig.get().targetHighlightGreen);
		int blue = colorComponent(ClientConfig.get().targetHighlightBlue);
		return alpha << 24 | red << 16 | green << 8 | blue;
	}

	private static int colorComponent(float value) {
		int scaled = Math.round(value * 255.0F);
		return Math.clamp(scaled, 0, 255);
	}
}
