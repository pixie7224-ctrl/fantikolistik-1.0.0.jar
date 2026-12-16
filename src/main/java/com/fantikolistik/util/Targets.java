package com.fantikolistik.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public final class Targets {
	private static final MinecraftClient mc = MinecraftClient.getInstance();

	private Targets() {}

	/** Расстояние от глаз до ближайшей точки хитбокса (так считается досягаемость). */
	public static double reachDist(Entity e) {
		Vec3d eye = mc.player.getEyePos();
		Box b = e.getBoundingBox();
		double x = MathHelper.clamp(eye.x, b.minX, b.maxX);
		double y = MathHelper.clamp(eye.y, b.minY, b.maxY);
		double z = MathHelper.clamp(eye.z, b.minZ, b.maxZ);
		return eye.distanceTo(new Vec3d(x, y, z));
	}

	public static LivingEntity nearest(double reach, boolean players, boolean mobs) {
		return nearest(reach, players, mobs, true);
	}

	public static LivingEntity nearest(double reach, boolean players, boolean mobs, boolean walls) {
		LivingEntity best = null;
		double bestDist = Double.MAX_VALUE;
		for (Entity e : mc.world.getEntities()) {
			if (!(e instanceof LivingEntity le)) continue;
			if (le == mc.player || !le.isAlive() || le instanceof ArmorStandEntity) continue;
			if (le instanceof PlayerEntity pl) {
				if (!players || pl.isSpectator()) continue;
			} else if (!mobs) {
				continue;
			}
			if (!walls && !mc.player.canSee(le)) continue;
			double d = reachDist(le);
			if (d <= reach && d < bestDist) {
				bestDist = d;
				best = le;
			}
		}
		return best;
	}

	public static PlayerEntity nearestPlayer(double range) {
		PlayerEntity best = null;
		double bestDist = Double.MAX_VALUE;
		for (PlayerEntity p : mc.world.getPlayers()) {
			if (p == mc.player || !p.isAlive() || p.isSpectator()) continue;
			double d = mc.player.distanceTo(p);
			if (d <= range && d < bestDist) {
				bestDist = d;
				best = p;
			}
		}
		return best;
	}
}
