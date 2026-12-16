package com.fantikolistik.feature.impl;

import com.fantikolistik.feature.Feature;
import com.fantikolistik.feature.Setting;
import com.fantikolistik.util.InvUtil;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.EquippableComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.SlotActionType;

public class AutoArmor extends Feature {
	private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
	private static final int[] ARMOR_SCREEN_SLOT = {5, 6, 7, 8};
	private final Setting delay = num("Delay", 5, 1, 20, 1);
	private final Setting upgrade = bool("Upgrade", true);
	private int timer;

	public AutoArmor() {
		super("Auto Armor", "Сам надевает лучшую броню из инвентаря (незерит > алмаз > железо > ...).", Category.UTILITY, false);
	}

	private static int rank(ItemStack s) {
		if (s.isEmpty()) return 0;
		String id = InvUtil.idPath(s);
		if (id.contains("netherite")) return 6;
		if (id.contains("diamond")) return 5;
		if (id.contains("iron")) return 4;
		if (id.contains("chainmail")) return 3;
		if (id.contains("golden") || id.contains("turtle")) return 2;
		return 1;
	}

	@Override
	public void onTick() {
		if (timer-- > 0) return;
		timer = delay.asInt();
		ClientPlayerEntity p = mc.player;
		if (mc.currentScreen != null) return;
		if (!p.playerScreenHandler.getCursorStack().isEmpty()) return;

		for (int i = 0; i < 4; i++) {
			ItemStack worn = p.getEquippedStack(SLOTS[i]);
			if (!worn.isEmpty() && !upgrade.on()) continue;
			int wornRank = InvUtil.idPath(worn).contains("elytra") ? 99 : rank(worn);

			int bestInv = -1;
			int bestRank = wornRank;
			for (int inv = 0; inv < 36; inv++) {
				ItemStack st = p.getInventory().getStack(inv);
				if (st.isEmpty()) continue;
				EquippableComponent eq = st.get(DataComponentTypes.EQUIPPABLE);
				if (eq == null || eq.slot() != SLOTS[i]) continue;
				if (InvUtil.idPath(st).contains("elytra")) continue;
				int r = rank(st);
				if (r > bestRank) {
					bestRank = r;
					bestInv = inv;
				}
			}
			if (bestInv == -1) continue;

			int from = bestInv < 9 ? 36 + bestInv : bestInv;
			int armorSlot = ARMOR_SCREEN_SLOT[i];
			if (worn.isEmpty()) {
				mc.interactionManager.clickSlot(0, from, 0, SlotActionType.QUICK_MOVE, p);
			} else {
				mc.interactionManager.clickSlot(0, from, 0, SlotActionType.PICKUP, p);
				mc.interactionManager.clickSlot(0, armorSlot, 0, SlotActionType.PICKUP, p);
				mc.interactionManager.clickSlot(0, from, 0, SlotActionType.PICKUP, p);
			}
			return; // одно действие за цикл
		}
	}
}
