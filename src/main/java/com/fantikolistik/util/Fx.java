package com.fantikolistik.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;

/** Набор частиц для визуальных эффектов. */
public final class Fx {
	public static final String[] NAMES = {"Crit", "Magic", "Heart", "Flame", "Star", "Totem", "Soul"};

	private Fx() {}

	private static ParticleEffect effect(int i) {
		return switch (Math.max(0, Math.min(NAMES.length - 1, i))) {
			case 0 -> ParticleTypes.CRIT;
			case 1 -> ParticleTypes.ENCHANTED_HIT;
			case 2 -> ParticleTypes.HEART;
			case 3 -> ParticleTypes.FLAME;
			case 4 -> ParticleTypes.END_ROD;
			case 5 -> ParticleTypes.TOTEM_OF_UNDYING;
			default -> ParticleTypes.SOUL_FIRE_FLAME;
		};
	}

	public static void spawn(int style, double x, double y, double z, double vx, double vy, double vz) {
		MinecraftClient mc = MinecraftClient.getInstance();
		if (mc.world == null) return;
		mc.world.addParticleClient(effect(style), x, y, z, vx, vy, vz);
	}
}
