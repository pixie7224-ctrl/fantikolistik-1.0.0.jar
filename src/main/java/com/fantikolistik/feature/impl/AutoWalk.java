package com.fantikolistik.feature.impl;

import com.fantikolistik.feature.Feature;
import com.fantikolistik.feature.Setting;

public class AutoWalk extends Feature {
	private final Setting sprint = bool("Sprint", false);

	public AutoWalk() {
		super("Auto Walk", "Сам идёт вперёд (можно с бегом), пока включено.", Category.MOVEMENT, false);
	}

	@Override
	public void onDisable() {
		mc.options.forwardKey.setPressed(false);
		mc.options.sprintKey.setPressed(false);
	}

	@Override
	public void onTick() {
		mc.options.forwardKey.setPressed(true);
		if (sprint.on()) mc.options.sprintKey.setPressed(true);
	}
}
