package com.fantikolistik.feature.impl;

import com.fantikolistik.feature.Feature;
import com.fantikolistik.feature.Setting;
import com.fantikolistik.util.InvUtil;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;

public class AutoTotem extends Feature {
	private final Setting health = num("Health", 20, 1, 20, 1);
	private final Setting delaySetting = num("Delay", 2, 0, 10, 1);
	private int delay;

	public AutoTotem() {
		super("Auto Totem", "Кладёт тотем бессмертия в левую руку (когда здоровье <= порога; 20 = всегда).", Category.COMBAT, false);
	}

	@Override
	public void onTick() {
		ClientPlayerEntity p = mc.player;
		if (delay > 0) { delay--; return; }
		if (mc.currentScreen != null && !(mc.currentScreen instanceof InventoryScreen)) return;
		if (p.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) return;
		if (p.getHealth() + p.getAbsorptionAmount() > health.get()) return;
		if (!p.playerScreenHandler.getCursorStack().isEmpty()) return;

		int slot = InvUtil.findScreenSlot(s -> s.isOf(Items.TOTEM_OF_UNDYING));
		if (slot == -1) return;
		// кнопка 40 = обмен с левой рукой (как клавиша F над слотом)
		mc.interactionManager.clickSlot(0, slot, 40, SlotActionType.SWAP, p);
		delay = delaySetting.asInt();
	}
}
