package com.fantikolistik.feature.impl;

import com.fantikolistik.feature.Feature;
import com.fantikolistik.feature.Setting;
import com.fantikolistik.util.InvUtil;
import com.fantikolistik.util.Targets;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Hand;

public class AutoSpear extends Feature {
	private final Setting reach = num("Reach", 4.5, 2.0, 6.0, 0.1);
	private final Setting hitDelay = num("Hit delay", 1, 0, 5, 1);
	private final Setting backDelay = num("Back delay", 3, 1, 10, 1);
	private final Setting swapBack = bool("Swap back", true);
	private final Setting players = bool("Players", true);
	private final Setting mobs = bool("Mobs", true);

	private int stage; // 0 = ждём, 1 = копьё в руке, ждём удар, 2 = ждём возврат
	private int timer;
	private int prevSlot;

	public AutoSpear() {
		super("Auto Spear", "По бинду берёт копьё из хотбара, бьёт цель (рывок) и возвращает прошлый предмет.", Category.COMBAT, true);
	}

	@Override
	protected void trigger() {
		if (stage != 0) return;
		int slot = InvUtil.findHotbar(InvUtil::isSpear);
		if (slot == -1) {
			info("§dFantikolistik §cКопьё не найдено в хотбаре");
			return;
		}
		prevSlot = InvUtil.selected();
		InvUtil.select(slot);
		timer = hitDelay.asInt();
		stage = 1;
	}

	@Override
	public void onTick() {
		if (stage == 0) return;
		ClientPlayerEntity p = mc.player;
		if (stage == 1) {
			if (timer-- > 0) return;
			LivingEntity target = Targets.nearest(reach.get(), players.on(), mobs.on());
			if (target != null) {
				mc.interactionManager.attackEntity(p, target);
			}
			p.swingHand(Hand.MAIN_HAND);
			if (!swapBack.on()) { stage = 0; return; }
			timer = backDelay.asInt();
			stage = 2;
		} else {
			if (timer-- > 0) return;
			InvUtil.select(prevSlot);
			stage = 0;
		}
	}
}
