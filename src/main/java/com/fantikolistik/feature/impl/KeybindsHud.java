package com.fantikolistik.feature.impl;

import com.fantikolistik.feature.Feature;
import com.fantikolistik.feature.FeatureManager;
import com.fantikolistik.feature.Setting;
import net.minecraft.client.gui.DrawContext;

public class KeybindsHud extends Feature {
	private final Setting x = num("X", 4, 0, 800, 4);
	private final Setting y = num("Y", 300, 0, 600, 4);
	private final Setting onlyOn = bool("Only enabled", false);

	public KeybindsHud() {
		super("Keybinds HUD", "Список функций с назначенными клавишами (включённые подсвечены).", Category.VISUALS, false);
	}

	@Override
	public void onHud(DrawContext ctx) {
		int line = 0;
		for (Feature f : FeatureManager.ALL) {
			if (f == this || f.bind.code < 0) continue;
			if (onlyOn.on() && !f.enabled && !f.action) continue;
			int col = f.action ? 0xFFB44CFF : (f.enabled ? 0xFF55FF77 : 0xFF9A9AB0);
			ctx.drawTextWithShadow(mc.textRenderer, f.name + " [" + f.bind.display() + "]", x.asInt(), y.asInt() + line * 10, col);
			line++;
		}
	}
}
