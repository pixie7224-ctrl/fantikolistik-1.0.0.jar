package com.fantikolistik.feature.impl;

import com.fantikolistik.feature.Feature;
import com.fantikolistik.feature.Setting;

public class Zoom extends Feature {
	private final Setting fov = num("FOV", 30, 30, 90, 5);
	private int old = -1;

	public Zoom() {
		super("Zoom", "Приближение камеры (меняет угол обзора). Выключи, чтобы вернуть обычный.", Category.RENDER, false);
	}

	@Override
	public void onTick() {
		int cur = mc.options.getFov().getValue();
		if (old == -1) old = cur;
		if (cur != fov.asInt()) mc.options.getFov().setValue(fov.asInt());
	}

	@Override
	public void onDisable() {
		if (old != -1) mc.options.getFov().setValue(old);
		old = -1;
	}

	@Override
	public void onShutdown() {
		onDisable();
	}
}
