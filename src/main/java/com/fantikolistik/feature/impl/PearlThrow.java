package com.fantikolistik.feature.impl;

import com.fantikolistik.feature.Feature;
import com.fantikolistik.feature.Setting;
import com.fantikolistik.util.InvUtil;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;

public class PearlThrow extends Feature {
	private final Setting swapBack = bool("Swap back", true);
	private final Setting offhandFirst = bool("Offhand first", true);

	public PearlThrow() {
		super("Pearl Throw", "По бинду мгновенно бросает эндер-жемчуг из хотбара и возвращает прошлый слот.", Category.UTILITY, true);
	}

	@Override
	protected void trigger() {
		ClientPlayerEntity p = mc.player;
		if (offhandFirst.on() && p.getOffHandStack().isOf(Items.ENDER_PEARL)) {
			mc.interactionManager.interactItem(p, Hand.OFF_HAND);
			return;
		}
		int slot = InvUtil.findHotbar(s -> s.isOf(Items.ENDER_PEARL));
		if (slot == -1) {
			info("§dFantikolistik §cЖемчуг не найден в хотбаре");
			return;
		}
		int prev = InvUtil.selected();
		InvUtil.select(slot);
		mc.interactionManager.interactItem(p, Hand.MAIN_HAND);
		if (swapBack.on()) InvUtil.select(prev);
	}
}
