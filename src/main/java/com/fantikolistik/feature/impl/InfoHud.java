package com.fantikolistik.feature.impl;

import com.fantikolistik.feature.Feature;
import com.fantikolistik.feature.Setting;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public class InfoHud extends Feature {
	private final Setting x = num("X", 4, 0, 800, 4);
	private final Setting y = num("Y", 28, 0, 600, 4);
	private final Setting fps = bool("FPS", true);
	private final Setting ping = bool("Ping", true);
	private final Setting totems = bool("Totems", true);

	public InfoHud() {
		super("Info HUD", "Показывает FPS, пинг и количество тотемов в инвентаре.", Category.RENDER, false);
	}

	@Override
	public void onHud(DrawContext ctx) {
		int line = 0;
		if (fps.on()) {
			ctx.drawTextWithShadow(mc.textRenderer, "FPS: " + mc.getCurrentFps(), x.asInt(), y.asInt() + line * 10, 0xFFFFFFFF);
			line++;
		}
		if (ping.on()) {
			ClientPlayNetworkHandler nh = mc.getNetworkHandler();
			PlayerListEntry pe = nh == null ? null : nh.getPlayerListEntry(mc.player.getUuid());
			int ms = pe == null ? 0 : pe.getLatency();
			ctx.drawTextWithShadow(mc.textRenderer, "Ping: " + ms + " ms", x.asInt(), y.asInt() + line * 10, 0xFFFFFFFF);
			line++;
		}
		if (totems.on()) {
			int count = 0;
			for (int i = 0; i < 36; i++) {
				ItemStack st = mc.player.getInventory().getStack(i);
				if (st.isOf(Items.TOTEM_OF_UNDYING)) count += st.getCount();
			}
			if (mc.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) count += mc.player.getOffHandStack().getCount();
			ctx.drawTextWithShadow(mc.textRenderer, "Totems: " + count, x.asInt(), y.asInt() + line * 10, count == 0 ? 0xFFFF5566 : 0xFFFFD866);
		}
	}
}
