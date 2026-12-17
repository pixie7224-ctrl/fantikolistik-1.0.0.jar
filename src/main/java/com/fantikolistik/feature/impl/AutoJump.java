package com.fantikolistik.feature.impl;

import com.fantikolistik.feature.Feature;
import com.fantikolistik.feature.Setting;
import net.minecraft.client.network.ClientPlayerEntity;

public class AutoJump extends Feature {
	private final Setting sprintOnly = bool("Sprint only", false);
	private boolean pressed;

	public AutoJump() {
		super("Auto Jump", "Автоматически прыгает, пока ты двигаешься по земле.", Category.MOVEMENT, false);
	}

	@Override
	public void onDisable() {
		if (pressed) mc.options.jumpKey.setPressed(false);
		pressed = false;
	}

	@Override
	public void onTick() {
		ClientPlayerEntity p = mc.player;
		boolean moving = mc.options.forwardKey.isPressed() || mc.options.backKey.isPressed()
				|| mc.options.leftKey.isPressed() || mc.options.rightKey.isPressed();
		boolean want = p.isOnGround() && moving && (!sprintOnly.on() || p.isSprinting());
		if (want) {
			mc.options.jumpKey.setPressed(true);
			pressed = true;
		} else if (pressed) {
			mc.options.jumpKey.setPressed(false);
			pressed = false;
		}
	}
}
