package com.fantikolistik.feature.impl;

import com.fantikolistik.feature.Feature;
import com.fantikolistik.feature.Setting;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.hit.EntityHitResult;

public class CrosshairHud extends Feature {
	private final Setting style = mode("Style", 0, "Cross", "Dot", "Square");
	private final Setting color = mode("Color", 0, "Purple", "White", "Green", "Red");
	private final Setting size = num("Size", 4, 1, 12, 1);
	private final Setting gap = num("Gap", 2, 0, 8, 1);
	private final Setting thick = num("Thickness", 1, 1, 3, 1);
	private final Setting react = bool("Red on target", true);

	public CrosshairHud() {
		super("Crosshair", "Свой прицел в центре экрана (крест, точка, квадрат), краснеет при наведении на цель.", Category.VISUALS, false);
	}

	@Override
	public void onHud(DrawContext ctx) {
		int cx = mc.getWindow().getScaledWidth() / 2;
		int cy = mc.getWindow().getScaledHeight() / 2;
		int col = switch (color.asInt()) {
			case 1 -> 0xFFFFFFFF;
			case 2 -> 0xFF55FF77;
			case 3 -> 0xFFFF5566;
			default -> 0xFFB44CFF;
		};
		if (react.on() && mc.crosshairTarget instanceof EntityHitResult) col = 0xFFFF5566;

		int s = size.asInt(), g = gap.asInt(), t = thick.asInt(), h = t / 2;
		switch (style.asInt()) {
			case 1 -> ctx.fill(cx - t, cy - t, cx + t + 1, cy + t + 1, col);
			case 2 -> {
				int r = s + g;
				ctx.fill(cx - r, cy - r, cx + r + 1, cy - r + t, col);
				ctx.fill(cx - r, cy + r + 1 - t, cx + r + 1, cy + r + 1, col);
				ctx.fill(cx - r, cy - r, cx - r + t, cy + r + 1, col);
				ctx.fill(cx + r + 1 - t, cy - r, cx + r + 1, cy + r + 1, col);
			}
			default -> {
				ctx.fill(cx - g - s, cy - h, cx - g, cy - h + t, col);
				ctx.fill(cx + g + 1, cy - h, cx + g + 1 + s, cy - h + t, col);
				ctx.fill(cx - h, cy - g - s, cx - h + t, cy - g, col);
				ctx.fill(cx - h, cy + g + 1, cx - h + t, cy + g + 1 + s, col);
			}
		}
	}
}
