package com.fantikolistik.feature.impl;

import com.fantikolistik.feature.Feature;
import com.fantikolistik.feature.Setting;
import net.minecraft.util.math.Vec3d;

public class HighJump extends Feature {
	private final Setting height = num("Power", 0.6, 0.42, 1.0, 0.02);

	public HighJump() {
		super("High Jump", "Прыжок выше обычного (сила настраивается). Обычный прыжок = 0.42.", Category.MOVEMENT, false);
	}

	@Override
	public void onTick() {
		if (mc.player.isOnGround() && mc.options.jumpKey.isPressed()) {
			Vec3d v = mc.player.getVelocity();
			if (v.y < height.get()) mc.player.setVelocity(v.x, height.get(), v.z);
		}
	}
}
