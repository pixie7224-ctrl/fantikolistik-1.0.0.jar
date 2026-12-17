package com.fantikolistik.feature.impl;

import com.fantikolistik.feature.Feature;
import com.fantikolistik.feature.Setting;
import com.fantikolistik.util.InvUtil;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.util.math.Vec3d;

public class Glide extends Feature {
	private final Setting fallSpeed = num("Fall speed", 0.1, 0.03, 0.5, 0.01);

	public Glide() {
		super("Glide", "Замедляет падение (плавное планирование вниз). С надетыми элитрами не работает.", Category.MOVEMENT, false);
	}

	@Override
	public void onTick() {
		if (mc.player.isOnGround() || mc.player.isTouchingWater()) return;
		if (InvUtil.idPath(mc.player.getEquippedStack(EquipmentSlot.CHEST)).contains("elytra")) return;
		Vec3d v = mc.player.getVelocity();
		if (v.y < -fallSpeed.get()) {
			mc.player.setVelocity(v.x, -fallSpeed.get(), v.z);
		}
	}
}
