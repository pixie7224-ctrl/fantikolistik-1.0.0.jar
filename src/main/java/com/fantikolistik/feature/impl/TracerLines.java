package com.fantikolistik.feature.impl;

import com.fantikolistik.feature.Feature;
import com.fantikolistik.feature.Setting;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;

/** Линии от низа экрана к игрокам. Проекция считается вручную, поэтому положение приблизительное. */
public class TracerLines extends Feature {
	private final Setting range = num("Range", 64, 8, 128, 8);
	private final Setting mobs = bool("Mobs", false);
	private final Setting fromCenter = bool("From center", false);

	public TracerLines() {
		super("Tracer Lines", "Рисует линии от низа экрана (или центра) к игрокам поблизости.", Category.VISUALS, false);
	}

	private static void line(DrawContext ctx, int x0, int y0, int x1, int y1, int color) {
		int dx = x1 - x0, dy = y1 - y0;
		int steps = Math.min(2000, Math.max(Math.abs(dx), Math.abs(dy)));
		if (steps == 0) return;
		for (int i = 0; i <= steps; i++) {
			int x = x0 + dx * i / steps;
			int y = y0 + dy * i / steps;
			ctx.fill(x, y, x + 1, y + 1, color);
		}
	}

	@Override
	public void onHud(DrawContext ctx) {
		int W = mc.getWindow().getScaledWidth(), H = mc.getWindow().getScaledHeight();
		double yaw = Math.toRadians(mc.player.getYaw());
		double pitch = Math.toRadians(mc.player.getPitch());
		Vec3d f = new Vec3d(-Math.sin(yaw) * Math.cos(pitch), -Math.sin(pitch), Math.cos(yaw) * Math.cos(pitch));
		Vec3d r = new Vec3d(-Math.cos(yaw), 0, -Math.sin(yaw));
		Vec3d u = r.crossProduct(f);
		double focal = (H / 2.0) / Math.tan(Math.toRadians(mc.options.getFov().getValue()) / 2.0);
		Vec3d eye = mc.player.getEyePos();
		int ox = W / 2, oy = fromCenter.on() ? H / 2 : H;

		for (Entity e : mc.world.getEntities()) {
			if (e == mc.player || !(e instanceof LivingEntity) || e instanceof ArmorStandEntity) continue;
			if (!(e instanceof PlayerEntity) && !mobs.on()) continue;
			if (mc.player.distanceTo(e) > range.get()) continue;
			Vec3d d = new Vec3d(e.getX(), e.getY() + e.getHeight() / 2.0, e.getZ()).subtract(eye);
			double fz = d.dotProduct(f);
			if (fz < 0.1) continue;
			double sx = W / 2.0 + d.dotProduct(r) / fz * focal;
			double sy = H / 2.0 - d.dotProduct(u) / fz * focal;
			if (Math.abs(sx) > 20000 || Math.abs(sy) > 20000) continue;
			int col = e instanceof PlayerEntity ? 0xFFB44CFF : 0xFF55FF77;
			line(ctx, ox, oy, (int) sx, (int) sy, col);
		}
	}
}
