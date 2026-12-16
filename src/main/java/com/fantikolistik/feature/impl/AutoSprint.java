package com.fantikolistik.feature.impl;

import com.fantikolistik.feature.Feature;
import com.fantikolistik.feature.Setting;
import net.minecraft.client.network.ClientPlayerEntity;

public class AutoSprint extends Feature {
	private final Setting minFood = num("Min food", 7, 0, 20, 1);
	private final Setting whileUsing = bool("While using", false);

	public AutoSprint() {
		super("Auto Sprint", "Автоматический бег при движении вперёд.", Category.UTILITY, false);
	}

	@Override
	public void onTick() {
		ClientPlayerEntity p = mc.player;
		if (p.isSneaking() || p.horizontalCollision) return;
		if (p.isUsingItem() && !whileUsing.on()) return;
		if (p.getHungerManager().getFoodLevel() < minFood.get()) return;
		if (mc.options.forwardKey.isPressed()) p.setSprinting(true);
	}
}
