package com.fantikolistik.feature.impl;

import com.fantikolistik.feature.Feature;
import com.fantikolistik.feature.Setting;

public class AutoSneak extends Feature {
	private final Setting movingOnly = bool("Moving only", false);

	public AutoSneak() {
		super("Auto Sneak", "Держит присед за тебя (можно только во время движения).", Category.MOVEMENT, false);
	}

	@Override
	public void onDisable() {
		mc.options.sneakKey.setPressed(false);
	}

	@Override
	public void onTick() {
		boolean moving = mc.options.forwardKey.isPressed() || mc.options.backKey.isPressed()
				|| mc.options.leftKey.isPressed() || mc.options.rightKey.isPressed();
		mc.options.sneakKey.setPressed(!movingOnly.on() || moving);
	}
}
