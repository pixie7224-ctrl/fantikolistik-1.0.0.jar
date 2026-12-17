package com.fantikolistik.feature.impl;

import com.fantikolistik.feature.Feature;
import com.fantikolistik.feature.Setting;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;

public class Step extends Feature {
	private final Setting height = num("Height", 1.0, 0.6, 2.5, 0.1);

	public Step() {
		super("Step", "Позволяет заходить на блоки выше обычного без прыжка.", Category.MOVEMENT, false);
	}

	private void apply(double value) {
		if (mc.player == null) return;
		EntityAttributeInstance inst = mc.player.getAttributeInstance(EntityAttributes.STEP_HEIGHT);
		if (inst != null) inst.setBaseValue(value);
	}

	@Override
	public void onTick() {
		apply(height.get());
	}

	@Override
	public void onDisable() {
		apply(0.6);
	}

	@Override
	public void onShutdown() {
		apply(0.6);
	}
}
