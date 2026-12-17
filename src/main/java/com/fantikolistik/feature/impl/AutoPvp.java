package com.fantikolistik.feature.impl;

import com.fantikolistik.feature.Feature;
import com.fantikolistik.feature.Setting;
import com.fantikolistik.util.Targets;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/** Авто-прицел для PvP: плавно доводит камеру до ближайшей к прицелу цели. */
public class AutoPvp extends Feature {
	private final Setting range = num("Range", 5.0, 1.0, 12.0, 0.5);
	private final Setting fov = num("FOV", 90, 10, 360, 10);
	private final Setting smooth = num("Smooth", 0.35, 0.05, 1.0, 0.05);
	private final Setting maxStep = num("Max step", 15, 1, 60, 1);
	private final Setting aimAt = mode("Aim at", 1, "Head", "Body");
	private final Setting players = bool("Players", true);
	private final Setting mobs = bool("Mobs", false);
	private final Setting onlyAttack = bool("Only on attack", true);
	private final Setting walls = bool("Through walls", false);
	private final Setting autoHit = bool("Auto hit", false);
	private final Setting hitRange = num("Hit range", 3.0, 2.0, 4.5, 0.1);

	public AutoPvp() {
		super("Auto PvP", "Авто-прицел: плавно наводит камеру на ближайшую к прицелу цель (опционально сам бьёт).", Category.COMBAT, false);
	}

	private Vec3d aimPoint(Entity e) {
		double y = aimAt.asInt() == 0 ? e.getEyeY() : e.getY() + e.getHeight() * 0.6;
		return new Vec3d(e.getX(), y, e.getZ());
	}

	private static float[] rotationTo(Vec3d from, Vec3d to) {
		double dx = to.x - from.x, dy = to.y - from.y, dz = to.z - from.z;
		float yaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
		float pitch = (float) -Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)));
		return new float[]{yaw, pitch};
	}

	@Override
	public void onTick() {
		ClientPlayerEntity p = mc.player;
		if (mc.currentScreen != null || !p.isAlive()) return;
		if (onlyAttack.on() && !mc.options.attackKey.isPressed()) return;

		Vec3d eye = p.getEyePos();
		LivingEntity best = null;
		double bestAngle = Double.MAX_VALUE;
		float bestDYaw = 0, bestDPitch = 0;

		for (Entity e : mc.world.getEntities()) {
			if (!(e instanceof LivingEntity le) || le == p || !le.isAlive() || le instanceof ArmorStandEntity) continue;
			if (le instanceof PlayerEntity pl) {
				if (!players.on() || pl.isSpectator()) continue;
			} else if (!mobs.on()) {
				continue;
			}
			if (Targets.reachDist(le) > range.get()) continue;
			if (!walls.on() && !p.canSee(le)) continue;

			float[] rot = rotationTo(eye, aimPoint(le));
			float dYaw = MathHelper.wrapDegrees(rot[0] - p.getYaw());
			float dPitch = rot[1] - p.getPitch();
			double angle = Math.sqrt(dYaw * dYaw + dPitch * dPitch);
			if (angle > fov.get() / 2.0) continue;
			if (angle < bestAngle) {
				bestAngle = angle;
				best = le;
				bestDYaw = dYaw;
				bestDPitch = dPitch;
			}
		}
		if (best == null) return;

		float step = maxStep.asInt();
		float sm = (float) smooth.get();
		float addYaw = MathHelper.clamp(bestDYaw * sm, -step, step);
		float addPitch = MathHelper.clamp(bestDPitch * sm, -step, step);
		p.setYaw(p.getYaw() + addYaw);
		p.setPitch(MathHelper.clamp(p.getPitch() + addPitch, -90.0f, 90.0f));

		if (autoHit.on() && bestAngle < 6.0
				&& Targets.reachDist(best) <= hitRange.get()
				&& p.getAttackCooldownProgress(0.5f) >= 0.95f) {
			mc.interactionManager.attackEntity(p, best);
			p.swingHand(Hand.MAIN_HAND);
		}
	}
}
