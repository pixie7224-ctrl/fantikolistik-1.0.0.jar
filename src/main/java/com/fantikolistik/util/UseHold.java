package com.fantikolistik.util;

import net.minecraft.client.MinecraftClient;

/** Берёт предмет из хотбара, держит кнопку "использовать" пока предмет не будет съеден, и возвращает слот. */
public class UseHold {
	private static final MinecraftClient mc = MinecraftClient.getInstance();
	private int stage;
	private int timer;
	private int prev;

	public boolean active() {
		return stage != 0;
	}

	public void start(int slot) {
		prev = InvUtil.selected();
		InvUtil.select(slot);
		mc.options.useKey.setPressed(true);
		stage = 1;
		timer = 0;
	}

	public void tick() {
		if (stage == 0) return;
		timer++;
		boolean using = mc.player.isUsingItem();
		if (stage == 1) {
			if (using) stage = 2;
			else if (timer > 10) stop();
		} else if (!using || timer > 90) {
			stop();
		}
	}

	public void stop() {
		if (stage == 0) return;
		mc.options.useKey.setPressed(false);
		if (mc.player != null) InvUtil.select(prev);
		stage = 0;
	}
}
