package com.fantikolistik.feature.impl;

import com.fantikolistik.feature.Feature;
import com.fantikolistik.feature.Setting;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public class ItemCounter extends Feature {
	private final Setting x = num("X", 4, 0, 800, 4);
	private final Setting y = num("Y", 100, 0, 600, 4);
	private final Setting gapples = bool("Gapples", true);
	private final Setting pearls = bool("Pearls", true);
	private final Setting crystals = bool("Crystals", true);
	private final Setting totems = bool("Totems", false);

	public ItemCounter() {
		super("Item Counter", "Сколько у тебя яблок, жемчуга, кристаллов и тотемов в инвентаре.", Category.VISUALS, false);
	}

	private int count(Item... items) {
		int total = 0;
		for (int i = 0; i < 36; i++) total += of(mc.player.getInventory().getStack(i), items);
		total += of(mc.player.getOffHandStack(), items);
		return total;
	}

	private static int of(ItemStack st, Item... items) {
		for (Item it : items) if (st.isOf(it)) return st.getCount();
		return 0;
	}

	@Override
	public void onHud(DrawContext ctx) {
		int line = 0;
		if (gapples.on()) line = draw(ctx, "Gapples", count(Items.GOLDEN_APPLE, Items.ENCHANTED_GOLDEN_APPLE), line);
		if (pearls.on()) line = draw(ctx, "Pearls", count(Items.ENDER_PEARL), line);
		if (crystals.on()) line = draw(ctx, "Crystals", count(Items.END_CRYSTAL), line);
		if (totems.on()) line = draw(ctx, "Totems", count(Items.TOTEM_OF_UNDYING), line);
	}

	private int draw(DrawContext ctx, String name, int n, int line) {
		ctx.drawTextWithShadow(mc.textRenderer, name + ": " + n, x.asInt(), y.asInt() + line * 10, n == 0 ? 0xFFFF5566 : 0xFFFFD866);
		return line + 1;
	}
}
