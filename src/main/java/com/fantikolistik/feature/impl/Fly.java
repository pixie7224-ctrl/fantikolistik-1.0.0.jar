package com.fantikolistik.feature.impl;

import com.fantikolistik.feature.Feature;
import com.fantikolistik.feature.Setting;
import net.minecraft.client.network.ClientPlayerEntity;

/** Полёт в выживании без креатива: скорость игрока задаётся напрямую. */
public class Fly extends Feature {
	private final Setting speed = num("Speed", 0.6, 0.1, 3.0, 0.1);
	private final Setting vertical = num("Vertical", 0.4, 0.1, 2.0, 0.1);
	private final Setting hover = bool("Hover", true);

	public Fly() {
		super("Fly", "Полёт без креатива: WASD, пробел вверх, Shift вниз. На серверах без allow-flight кикает.", Category.MOVEMENT, false);
	}

	@Override
	public void onTick() {
		ClientPlayerEntity p = mc.player;

		// Пока открыт экран (инвентарь, чат), просто висим на месте
		if (mc.currentScreen != null) {
			if (hover.on()) p.setVelocity(0, 0, 0);
			return;
		}

		double yaw = Math.toRadians(p.getYaw());
		double sin = Math.sin(yaw), cos = Math.cos(yaw);
		double x = 0, z = 0;
		if (mc.options.forwardKey.isPressed()) { x += -sin; z += cos; }
		if (mc.options.backKey.isPressed())    { x += sin;  z += -cos; }
		if (mc.options.leftKey.isPressed())    { x += cos;  z += sin; }
		if (mc.options.rightKey.isPressed())   { x += -cos; z += -sin; }

		double len = Math.sqrt(x * x + z * z);
		if (len > 0) {
			x = x / len * speed.get();
			z = z / len * speed.get();
		}

		double y;
		if (mc.options.jumpKey.isPressed()) y = vertical.get();
		else if (mc.options.sneakKey.isPressed()) y = -vertical.get();
		else y = hover.on() ? 0 : p.getVelocity().y;

		p.setVelocity(x, y, z);
		p.fallDistance = 0;
	}
}
