package com.fantikolistik.feature.impl;

import com.fantikolistik.feature.Feature;
import com.fantikolistik.feature.Setting;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.Vec3d;

public class Speed extends Feature {
	private final Setting mult = num("Multiplier", 1.1, 1.0, 1.5, 0.05);
	private final Setting inAir = bool("In air", false);

	public Speed() {
		super("Speed", "Ускоряет движение. На серверах с античитом может откидывать назад.", Category.MOVEMENT, false);
	}

	@Override
	public void onTick() {
		ClientPlayerEntity p = mc.player;
		boolean moving = mc.options.forwardKey.isPressed() || mc.options.backKey.isPressed()
				|| mc.options.leftKey.isPressed() || mc.options.rightKey.isPressed();
		if (!moving || p.isSneaking()) return;
		if (!p.isOnGround() && !inAir.on()) return;
		Vec3d v = p.getVelocity();
		p.setVelocity(v.x * mult.get(), v.y, v.z * mult.get());
	}
}
