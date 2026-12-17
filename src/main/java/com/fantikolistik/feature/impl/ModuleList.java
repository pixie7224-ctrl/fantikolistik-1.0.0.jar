package com.fantikolistik.feature.impl;

import com.fantikolistik.feature.Feature;
import com.fantikolistik.feature.FeatureManager;
import com.fantikolistik.feature.Setting;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.DrawContext;

public class ModuleList extends Feature {
	private final Setting y = num("Y", 4, 0, 600, 4);
	private final Setting right = bool("Right side", true);

	public ModuleList() {
		super("Module List", "Список включённых функций на экране.", Category.RENDER, false);
	}

	@Override
	public void onHud(DrawContext ctx) {
		List<String> names = new ArrayList<>();
		for (Feature f : FeatureManager.ALL) {
			if (f.enabled && f != this) names.add(f.name);
		}
		names.sort((a, b) -> mc.textRenderer.getWidth(b) - mc.textRenderer.getWidth(a));
		int w = mc.getWindow().getScaledWidth();
		int line = 0;
		for (String n : names) {
			int tx = right.on() ? w - 4 - mc.textRenderer.getWidth(n) : 4;
			ctx.drawTextWithShadow(mc.textRenderer, n, tx, y.asInt() + line * 10, 0xFFB44CFF);
			line++;
		}
	}
}
