package com.fantikolistik.feature.impl;

import com.fantikolistik.feature.Feature;
import com.fantikolistik.feature.Setting;
import java.util.Locale;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.EntityHitResult;

public class TargetHud extends Feature {
	private final Setting offX = num("Offset X", 12, -200, 200, 4);
	private final Setting offY = num("Offset Y", 12, -200, 200, 4);

	public TargetHud() {
		super("Target HUD", "Показывает имя и здоровье цели, на которую ты навёл прицел.", Category.RENDER, false);
	}

	@Override
	public void onHud(DrawContext ctx) {
		if (mc.crosshairTarget instanceof EntityHitResult ehr && ehr.getEntity() instanceof LivingEntity le) {
			int cx = mc.getWindow().getScaledWidth() / 2 + offX.asInt();
			int cy = mc.getWindow().getScaledHeight() / 2 + offY.asInt();
			ctx.drawTextWithShadow(mc.textRenderer, le.getName().getString(), cx, cy, 0xFFFFFFFF);
			String hp = String.format(Locale.ROOT, "HP: %.1f / %.1f", le.getHealth(), le.getMaxHealth());
			float ratio = le.getHealth() / Math.max(1f, le.getMaxHealth());
			ctx.drawTextWithShadow(mc.textRenderer, hp, cx, cy + 10, ratio < 0.3f ? 0xFFFF5566 : 0xFF55FF77);
		}
	}
}
