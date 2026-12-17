package com.fantikolistik.feature.impl;

import com.fantikolistik.feature.Feature;
import com.fantikolistik.feature.Setting;
import java.util.Locale;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.effect.StatusEffectInstance;

public class PotionsHud extends Feature {
	private final Setting x = num("X", 4, 0, 800, 4);
	private final Setting y = num("Y", 220, 0, 600, 4);

	public PotionsHud() {
		super("Potions HUD", "Список активных эффектов с уровнем и оставшимся временем.", Category.VISUALS, false);
	}

	@Override
	public void onHud(DrawContext ctx) {
		int line = 0;
		for (StatusEffectInstance e : mc.player.getStatusEffects()) {
			String name = e.getEffectType().value().getName().getString();
			int lvl = e.getAmplifier() + 1;
			String time;
			if (e.isInfinite()) {
				time = "inf";
			} else {
				int sec = e.getDuration() / 20;
				time = String.format(Locale.ROOT, "%d:%02d", sec / 60, sec % 60);
			}
			String text = name + (lvl > 1 ? " " + lvl : "") + "  " + time;
			int col = e.getEffectType().value().isBeneficial() ? 0xFF55FF77 : 0xFFFF5566;
			ctx.drawTextWithShadow(mc.textRenderer, text, x.asInt(), y.asInt() + line * 10, col);
			line++;
		}
	}
}
