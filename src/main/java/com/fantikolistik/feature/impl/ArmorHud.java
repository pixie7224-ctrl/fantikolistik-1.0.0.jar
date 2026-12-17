package com.fantikolistik.feature.impl;

import com.fantikolistik.feature.Feature;
import com.fantikolistik.feature.Setting;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;

public class ArmorHud extends Feature {
	private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
	private static final String[] NAMES = {"Head", "Chest", "Legs", "Feet"};
	private final Setting x = num("X", 4, 0, 800, 4);
	private final Setting y = num("Y", 64, 0, 600, 4);
	private final Setting percent = bool("Percent", true);

	public ArmorHud() {
		super("Armor HUD", "Показывает прочность надетой брони на экране.", Category.RENDER, false);
	}

	@Override
	public void onHud(DrawContext ctx) {
		for (int i = 0; i < 4; i++) {
			ItemStack st = mc.player.getEquippedStack(SLOTS[i]);
			String text;
			int color = 0xFFFFFFFF;
			if (st.isEmpty()) {
				text = NAMES[i] + ": -";
				color = 0xFF9A9AB0;
			} else if (!st.isDamageable()) {
				text = NAMES[i] + ": OK";
			} else {
				int max = st.getMaxDamage();
				int left = max - st.getDamage();
				int pct = left * 100 / Math.max(1, max);
				text = NAMES[i] + ": " + (percent.on() ? pct + "%" : left + "/" + max);
				color = pct < 25 ? 0xFFFF5566 : (pct < 60 ? 0xFFFFD866 : 0xFF55FF77);
			}
			ctx.drawTextWithShadow(mc.textRenderer, text, x.asInt(), y.asInt() + i * 10, color);
		}
	}
}
