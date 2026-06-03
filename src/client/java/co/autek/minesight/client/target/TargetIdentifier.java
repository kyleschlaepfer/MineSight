package co.autek.minesight.client.target;

import co.autek.minesight.client.config.ClientConfig;
import co.autek.minesight.client.output.MineSightOutput;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Locale;

public final class TargetIdentifier {
	private TargetIdentifier() {
	}

	public static void identifyCurrentTarget() {
		Minecraft client = Minecraft.getInstance();
		if (client == null || client.player == null || client.level == null) {
			return;
		}

		LocalPlayer player = client.player;
		double maxDistance = ClientConfig.maxTargetDistance;
		Vec3 start = player.getEyePosition(1.0F);
		Vec3 look = player.getLookAngle();
		Vec3 end = start.add(look.scale(maxDistance));

		BlockHitResult blockHit = client.level.clip(new ClipContext(
				start,
				end,
				ClipContext.Block.OUTLINE,
				ClipContext.Fluid.NONE,
				player
		));
		EntityHitResult entityHit = findEntityTarget(player, start, end, look, maxDistance);

		if (entityHit != null && isEntityCloserThanBlock(start, entityHit, blockHit)) {
			outputEntityTarget(start, entityHit);
			return;
		}

		if (blockHit.getType() == HitResult.Type.BLOCK) {
			outputBlockTarget(client, start, blockHit);
			return;
		}

		MineSightOutput.sendMessage("No target detected.");
	}

	private static EntityHitResult findEntityTarget(LocalPlayer player, Vec3 start, Vec3 end, Vec3 look, double maxDistance) {
		AABB searchBox = player.getBoundingBox()
				.expandTowards(look.scale(maxDistance))
				.inflate(1.0D);

		return ProjectileUtil.getEntityHitResult(
				player.level(),
				player,
				start,
				end,
				searchBox,
				entity -> !entity.isSpectator() && entity.isPickable(),
				0.1F
		);
	}

	private static boolean isEntityCloserThanBlock(Vec3 start, EntityHitResult entityHit, BlockHitResult blockHit) {
		if (blockHit.getType() != HitResult.Type.BLOCK) {
			return true;
		}

		double entityDistance = start.distanceToSqr(entityHit.getLocation());
		double blockDistance = start.distanceToSqr(blockHit.getLocation());
		return entityDistance <= blockDistance;
	}

	private static void outputBlockTarget(Minecraft client, Vec3 start, BlockHitResult hit) {
		BlockPos pos = hit.getBlockPos();
		BlockState state = client.level.getBlockState(pos);
		Block block = state.getBlock();
		String name = block.getName().getString();
		double distance = start.distanceTo(hit.getLocation());

		if (!ClientConfig.detailedOutput) {
			MineSightOutput.sendMessage("Target block: " + name + ", " + formatDistance(distance) + " blocks away.");
			return;
		}

		Identifier id = BuiltInRegistries.BLOCK.getKey(block);
		MineSightOutput.sendMessage("Target block: " + name
				+ ", id " + id
				+ ", position " + pos.getX() + " " + pos.getY() + " " + pos.getZ()
				+ ", " + formatDistance(distance) + " blocks away.");
	}

	private static void outputEntityTarget(Vec3 start, EntityHitResult hit) {
		Entity entity = hit.getEntity();
		String name = entity.getName().getString();
		double distance = start.distanceTo(hit.getLocation());

		if (!ClientConfig.detailedOutput) {
			MineSightOutput.sendMessage("Target entity: " + name + ", " + formatDistance(distance) + " blocks away.");
			return;
		}

		Identifier id = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
		MineSightOutput.sendMessage("Target entity: " + name
				+ ", id " + id
				+ ", " + formatDistance(distance) + " blocks away.");
	}

	private static String formatDistance(double distance) {
		return String.format(Locale.ROOT, "%.1f", distance);
	}
}
