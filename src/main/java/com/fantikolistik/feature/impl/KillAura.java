package com.fantikolistik.feature.impl;

import com.fantikolistik.feature.Feature;
import com.fantikolistik.feature.Setting;
import com.fantikolistik.util.Targets;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Hand;

public class KillAura extends Feature {
	private final Setting range = num("Range", 3.0, 1.0, 6.0, 0.1);
	private final Setting charge = num("Charge", 0.95, 0.5, 1.0, 0.05);
	private final Setting players = bool("Players", true);
	private final Setting mobs = bool("Mobs", true);
	private final Setting walls = bool("Through walls", true);

	public KillAura() {
		super("Aura", "Бьёт ближайшего игрока/моба в зоне досягаемости, когда кулдаун удара заряжен (каждый удар полный).", Category.COMBAT, false);
	}

	@Override
	public void onTick() {
		ClientPlayerEntity p = mc.player;
		if (mc.currentScreen != null || !p.isAlive()) return;
		if (p.getAttackCooldownProgress(0.5f) < charge.get()) return;

		LivingEntity target = Targets.nearest(range.get(), players.on(), mobs.on(), walls.on());
		if (target == null) return;

		mc.interactionManager.attackEntity(p, target);
		p.swingHand(Hand.MAIN_HAND);
	}
}
