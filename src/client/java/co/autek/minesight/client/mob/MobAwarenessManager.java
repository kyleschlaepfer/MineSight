package co.autek.minesight.client.mob;

import co.autek.minesight.client.config.ClientConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class MobAwarenessManager {
	private static final List<MobAwarenessEntry> ENTRIES = new ArrayList<>();
	private static final List<LivingEntity> SCAN_RESULTS = new ArrayList<>();
	private static final Comparator<MobAwarenessEntry> ENTRY_PRIORITY = Comparator
			.comparingInt((MobAwarenessEntry entry) -> entry.threatLevel().priority()).reversed()
			.thenComparingDouble(MobAwarenessEntry::distance);

	private MobAwarenessManager() {
	}

	public static void handleClientTick(Minecraft client) {
		ClientConfig config = ClientConfig.get();
		if (client == null || client.player == null || client.level == null || client.screen != null) {
			clear();
			return;
		}

		if (!config.enabled || !config.mobAwarenessEnabled) {
			clear();
			return;
		}

		updateEntries(client.player, client.level, config);
	}

	public static List<MobAwarenessEntry> entries() {
		return ENTRIES;
	}

	private static void updateEntries(LocalPlayer player, Level level, ClientConfig config) {
		clear();

		double radius = Math.max(1.0D, config.mobAwarenessRadius);
		int maxIndicators = Math.max(0, config.mobAwarenessMaxIndicators);
		AABB scanBox = player.getBoundingBox().inflate(radius);
		level.getEntities(
				EntityTypeTest.forClass(LivingEntity.class),
				scanBox,
				entity -> isRelevantMob(player, entity),
				SCAN_RESULTS,
				Math.max(maxIndicators * 3, maxIndicators)
		);

		double radiusSqr = radius * radius;
		for (LivingEntity entity : SCAN_RESULTS) {
			double distanceSqr = entity.distanceToSqr(player);
			if (distanceSqr > radiusSqr) {
				continue;
			}

			MobThreatLevel threatLevel = classifyThreat(player, entity, Math.sqrt(distanceSqr), config);
			if (!shouldShowThreat(threatLevel, entity, config)) {
				continue;
			}

			ENTRIES.add(new MobAwarenessEntry(
					threatLevel,
					Math.sqrt(distanceSqr),
					relativeAngleRadians(player, entity)
			));
		}

		ENTRIES.sort(ENTRY_PRIORITY);
		if (ENTRIES.size() > maxIndicators) {
			ENTRIES.subList(maxIndicators, ENTRIES.size()).clear();
		}

		SCAN_RESULTS.clear();
	}

	private static void clear() {
		ENTRIES.clear();
		SCAN_RESULTS.clear();
	}

	private static boolean isRelevantMob(LocalPlayer player, LivingEntity entity) {
		return entity != player
				&& entity.isAlive()
				&& !entity.isRemoved()
				&& !entity.isSpectator()
				&& !(entity instanceof ArmorStand)
				&& (entity instanceof Mob || entity instanceof Animal || entity.getType().getCategory() != MobCategory.MISC);
	}

	private static MobThreatLevel classifyThreat(LocalPlayer player, LivingEntity entity, double distance, ClientConfig config) {
		if (isActivelyTargetingPlayer(player, entity)) {
			return MobThreatLevel.DANGER;
		}

		boolean hostile = entity instanceof Enemy || entity.getType().getCategory() == MobCategory.MONSTER;
		if (hostile) {
			return distance <= config.mobAwarenessDangerRadius ? MobThreatLevel.DANGER : MobThreatLevel.CAUTION;
		}

		if (entity instanceof NeutralMob || (entity instanceof Mob mob && mob.isAggressive())) {
			return distance <= config.mobAwarenessDangerRadius ? MobThreatLevel.DANGER : MobThreatLevel.CAUTION;
		}

		if (isFriendlyCategory(entity)) {
			return MobThreatLevel.PASSIVE;
		}

		// Unknown living mobs are treated as caution so later AI-specific refinements fail safe.
		return MobThreatLevel.CAUTION;
	}

	private static boolean isActivelyTargetingPlayer(LocalPlayer player, LivingEntity entity) {
		if (entity instanceof Mob mob) {
			return mob.getTarget() == player || mob.getTargetUnchecked() == player;
		}

		if (entity instanceof NeutralMob neutralMob) {
			return neutralMob.getTarget() == player || neutralMob.getTargetUnchecked() == player;
		}

		return false;
	}

	private static boolean isFriendlyCategory(LivingEntity entity) {
		MobCategory category = entity.getType().getCategory();
		return entity instanceof Animal
				|| entity instanceof AbstractVillager
				|| category == MobCategory.CREATURE
				|| category == MobCategory.AMBIENT
				|| category == MobCategory.AXOLOTLS
				|| category == MobCategory.WATER_CREATURE
				|| category == MobCategory.WATER_AMBIENT
				|| category == MobCategory.UNDERGROUND_WATER_CREATURE;
	}

	private static boolean shouldShowThreat(MobThreatLevel threatLevel, LivingEntity entity, ClientConfig config) {
		if (config.mobAwarenessThreatsOnly && threatLevel == MobThreatLevel.PASSIVE) {
			return false;
		}

		return switch (threatLevel) {
			case PASSIVE -> config.mobAwarenessShowPassive;
			case CAUTION -> config.mobAwarenessShowNeutral || config.mobAwarenessShowHostile && isHostileLike(entity);
			case DANGER -> config.mobAwarenessShowHostile || config.mobAwarenessShowNeutral && entity instanceof NeutralMob;
		};
	}

	private static boolean isHostileLike(Entity entity) {
		return entity instanceof Enemy || entity.getType().getCategory() == MobCategory.MONSTER;
	}

	private static double relativeAngleRadians(LocalPlayer player, LivingEntity entity) {
		double dx = entity.getX() - player.getX();
		double dz = entity.getZ() - player.getZ();

		// Minecraft yaw is 0 when looking toward +Z, +90 toward -X, and -90 toward +X.
		// atan2(-dx, dz) produces that same bearing convention, so a mob directly in
		// front has the same angle as player yaw and maps to the top of the HUD ring.
		double worldYawDegrees = Math.toDegrees(Math.atan2(-dx, dz));
		double relativeDegrees = worldYawDegrees - player.getYRot();
		return Math.toRadians(wrapDegrees(relativeDegrees));
	}

	private static double wrapDegrees(double degrees) {
		double wrapped = degrees % 360.0D;
		if (wrapped >= 180.0D) {
			wrapped -= 360.0D;
		}
		if (wrapped < -180.0D) {
			wrapped += 360.0D;
		}
		return wrapped;
	}
}
