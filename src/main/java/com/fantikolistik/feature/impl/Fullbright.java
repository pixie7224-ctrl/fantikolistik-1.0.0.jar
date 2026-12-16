package com.fantikolistik.feature.impl;

import com.fantikolistik.feature.Feature;
import com.fantikolistik.feature.Setting;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;

public class Fullbright extends Feature {
	private final Setting duration = num("Duration", 1200, 400, 6000, 200);
	private final Setting removeOnOff = bool("Remove on off", true);

	public Fullbright() {
		super("Fullbright", "Полная яркость (клиентский ночной взор), видно в темноте.", Category.UTILITY, false);
	}

	@Override
	public void onTick() {
		StatusEffectInstance cur = mc.player.getStatusEffect(StatusEffects.NIGHT_VISION);
		if (cur == null || cur.getDuration() < 300) {
			mc.player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, duration.asInt(), 0, false, false, false));
		}
	}

	@Override
	public void onDisable() {
		if (mc.player != null && removeOnOff.on()) mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
	}
}
