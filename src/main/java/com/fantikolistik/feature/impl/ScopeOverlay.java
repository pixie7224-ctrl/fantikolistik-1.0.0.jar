package com.fantikolistik.feature.impl;

import com.fantikolistik.feature.Feature;
import com.fantikolistik.feature.FeatureManager;
import com.fantikolistik.feature.Setting;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.Items;

public class ScopeOverlay extends Feature {
	private final Setting strength = num("Strength", 0.6, 0.1, 1.0, 0.1);
	private final Setting size = num("Size", 20, 5, 40, 5);
	private final Setting always = bool("Always", false);

	public ScopeOverlay() {
		super("Scope Overlay", "Тёмная виньетка по краям экрана при зуме или подзорной трубе (или всегда).", Category.VISUALS, false);
	}

	@Override
	public void onHud(DrawContext ctx) {
		boolean zoom = false;
		for (Feature f : FeatureManager.ALL) {
			if (f instanceof Zoom && f.enabled) zoom = true;
		}
		boolean scope = mc.player.isUsingItem() && mc.player.getActiveItem().isOf(Items.SPYGLASS);
		if (!always.on() && !zoom && !scope) return;

		int W = mc.getWindow().getScaledWidth(), H = mc.getWindow().getScaledHeight();
		int steps = 16;
		int w = Math.max(1, size.asInt() / steps + 1);
		for (int i = 0; i < steps; i++) {
			int a = (int) (strength.get() * 255 * (1.0 - (double) i / steps));
			int col = (a << 24);
			ctx.fill(i * w, 0, (i + 1) * w, H, col);
			ctx.fill(W - (i + 1) * w, 0, W - i * w, H, col);
			ctx.fill(0, i * w, W, (i + 1) * w, col);
			ctx.fill(0, H - (i + 1) * w, W, H - i * w, col);
		}
	}
}
