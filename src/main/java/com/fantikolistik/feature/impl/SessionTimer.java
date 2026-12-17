package com.fantikolistik.feature.impl;

import com.fantikolistik.feature.Feature;
import com.fantikolistik.feature.Setting;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import net.minecraft.client.gui.DrawContext;

public class SessionTimer extends Feature {
	private final Setting x = num("X", 4, 0, 800, 4);
	private final Setting y = num("Y", 80, 0, 600, 4);
	private final Setting clock = bool("Real time", true);
	private long start;

	public SessionTimer() {
		super("Session Timer", "Сколько времени ты играешь (и реальное время).", Category.VISUALS, false);
	}

	@Override
	public void onEnable() {
		start = System.currentTimeMillis();
	}

	@Override
	public void onHud(DrawContext ctx) {
		if (start == 0) start = System.currentTimeMillis();
		long sec = (System.currentTimeMillis() - start) / 1000;
		String t = String.format(Locale.ROOT, "Session: %02d:%02d:%02d", sec / 3600, (sec / 60) % 60, sec % 60);
		ctx.drawTextWithShadow(mc.textRenderer, t, x.asInt(), y.asInt(), 0xFFFFFFFF);
		if (clock.on()) {
			String now = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
			ctx.drawTextWithShadow(mc.textRenderer, "Time: " + now, x.asInt(), y.asInt() + 10, 0xFF9A9AB0);
		}
	}
}
