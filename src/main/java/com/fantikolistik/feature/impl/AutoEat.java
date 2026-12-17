package com.fantikolistik.feature.impl;

import com.fantikolistik.feature.Feature;
import com.fantikolistik.feature.Setting;
import com.fantikolistik.util.InvUtil;
import com.fantikolistik.util.UseHold;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.ItemStack;

public class AutoEat extends Feature {
	private final Setting hunger = num("Hunger", 14, 1, 19, 1);
	private final Setting gapples = bool("Gapples", false);
	private final Setting bad = bool("Bad food", false);
	private final UseHold hold = new UseHold();

	public AutoEat() {
		super("Auto Eat", "Когда голод упал до порога, сам берёт еду из хотбара, съедает и возвращает слот.", Category.UTILITY, false);
	}

	@Override
	public void onDisable() {
		hold.stop();
	}

	private boolean isFood(ItemStack s) {
		if (s.isEmpty() || s.get(DataComponentTypes.FOOD) == null) return false;
		String id = InvUtil.idPath(s);
		if (!gapples.on() && id.contains("golden_apple")) return false;
		if (!bad.on() && (id.equals("rotten_flesh") || id.equals("spider_eye") || id.equals("poisonous_potato")
				|| id.equals("pufferfish") || id.equals("chorus_fruit"))) return false;
		return true;
	}

	@Override
	public void onTick() {
		if (hold.active()) { hold.tick(); return; }
		if (mc.currentScreen != null || mc.player.isUsingItem()) return;
		if (mc.player.getHungerManager().getFoodLevel() > hunger.get()) return;
		int slot = InvUtil.findHotbar(this::isFood);
		if (slot == -1) return;
		hold.start(slot);
	}
}
