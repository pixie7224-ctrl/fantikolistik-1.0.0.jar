package com.fantikolistik.feature.impl;

import com.fantikolistik.feature.Feature;
import com.fantikolistik.feature.Setting;
import com.fantikolistik.util.InvUtil;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;

public class AutoWeapon extends Feature {
	private final Setting prefer = mode("Prefer", 0, "Sword", "Axe", "Mace");
	private final Setting swapBack = bool("Swap back", true);
	private int prev = -1;

	public AutoWeapon() {
		super("Auto Weapon", "Когда бьёшь цель под прицелом, сам берёт лучшее оружие из хотбара (меч, топор или булава).", Category.COMBAT, false);
	}

	@Override
	public void onDisable() {
		if (prev != -1 && mc.player != null) InvUtil.select(prev);
		prev = -1;
	}

	private int rank(ItemStack s) {
		if (s.isEmpty()) return 0;
		String id = InvUtil.idPath(s);
		int pref = prefer.asInt();
		int base;
		if (id.endsWith("_sword")) base = pref == 0 ? 300 : 200;
		else if (id.endsWith("_axe")) base = pref == 1 ? 300 : 150;
		else if (id.equals("mace")) base = pref == 2 ? 300 : 100;
		else return 0;
		int mat = 0;
		if (id.contains("netherite")) mat = 5;
		else if (id.contains("diamond")) mat = 4;
		else if (id.contains("iron")) mat = 3;
		else if (id.contains("stone")) mat = 2;
		else if (id.contains("golden") || id.contains("wooden")) mat = 1;
		return base + mat * 5;
	}

	@Override
	public void onTick() {
		if (!mc.options.attackKey.isPressed()) {
			if (prev != -1 && swapBack.on()) InvUtil.select(prev);
			prev = -1;
			return;
		}
		HitResult hr = mc.crosshairTarget;
		if (!(hr instanceof EntityHitResult ehr) || !(ehr.getEntity() instanceof LivingEntity)) return;

		int cur = InvUtil.selected();
		int best = rank(mc.player.getInventory().getStack(cur));
		int bestSlot = -1;
		for (int i = 0; i < 9; i++) {
			int r = rank(mc.player.getInventory().getStack(i));
			if (r > best) {
				best = r;
				bestSlot = i;
			}
		}
		if (bestSlot != -1) {
			if (prev == -1) prev = cur;
			InvUtil.select(bestSlot);
		}
	}
}
