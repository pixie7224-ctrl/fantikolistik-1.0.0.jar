package com.fantikolistik.feature.impl;

import com.fantikolistik.feature.Feature;
import com.fantikolistik.feature.Setting;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;

public class Keystrokes extends Feature {
	private final Setting x = num("X", 4, 0, 800, 4);
	private final Setting y = num("Y", 150, 0, 600, 4);
	private final Setting mouse = bool("Mouse", true);
	private final Setting space = bool("Space", true);

	public Keystrokes() {
		super("Keystrokes", "Показывает нажатые клавиши WASD, мышь и пробел на экране.", Category.VISUALS, false);
	}

	private void key(DrawContext ctx, String label, KeyBinding kb, int bx, int by, int w, int h) {
		boolean down = kb.isPressed();
		ctx.fill(bx, by, bx + w, by + h, down ? 0xB0B44CFF : 0x80000000);
		int tw = mc.textRenderer.getWidth(label);
		ctx.drawTextWithShadow(mc.textRenderer, label, bx + (w - tw) / 2, by + (h - 8) / 2, 0xFFFFFFFF);
	}

	@Override
	public void onHud(DrawContext ctx) {
		int bx = x.asInt(), by = y.asInt();
		key(ctx, "W", mc.options.forwardKey, bx + 20, by, 18, 18);
		key(ctx, "A", mc.options.leftKey, bx, by + 20, 18, 18);
		key(ctx, "S", mc.options.backKey, bx + 20, by + 20, 18, 18);
		key(ctx, "D", mc.options.rightKey, bx + 40, by + 20, 18, 18);
		int next = by + 40;
		if (mouse.on()) {
			key(ctx, "LMB", mc.options.attackKey, bx, next, 29, 18);
			key(ctx, "RMB", mc.options.useKey, bx + 31, next, 27, 18);
			next += 20;
		}
		if (space.on()) {
			key(ctx, "SPACE", mc.options.jumpKey, bx, next, 58, 12);
		}
	}
}
