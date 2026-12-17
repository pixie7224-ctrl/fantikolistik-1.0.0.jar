package com.fantikolistik.feature.impl;

import com.fantikolistik.feature.Feature;
import com.fantikolistik.feature.Setting;
import com.fantikolistik.util.InvUtil;
import com.fantikolistik.util.UseHold;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.Items;

public class AutoGap extends Feature {
	private final Setting health = num("Health", 10, 1, 20, 1);
	private final Setting cooldown = num("Cooldown", 100, 20, 400, 20);
	private final Setting enchanted = bool("Enchanted", false);
	private final UseHold hold = new UseHold();
	private int cd;

	public AutoGap() {
		super("Auto Gap", "Когда здоровье упало до порога, сам берёт золотое яблоко из хотбара, съедает его и возвращает слот.", Category.COMBAT, false);
	}

	@Override
	public void onDisable() {
		hold.stop();
	}

	@Override
	public void onTick() {
		ClientPlayerEntity p = mc.player;
		if (hold.active()) { hold.tick(); return; }
		if (cd > 0) { cd--; return; }
		if (mc.currentScreen != null || p.isUsingItem()) return;
		if (p.getHealth() + p.getAbsorptionAmount() > health.get()) return;
		int slot = InvUtil.findHotbar(s -> s.isOf(Items.GOLDEN_APPLE) || (enchanted.on() && s.isOf(Items.ENCHANTED_GOLDEN_APPLE)));
		if (slot == -1) return;
		hold.start(slot);
		cd = cooldown.asInt();
	}
}
