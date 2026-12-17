package com.fantikolistik.feature.impl;

import com.fantikolistik.feature.Feature;
import com.fantikolistik.feature.Setting;
import com.fantikolistik.util.Fx;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.util.math.Vec3d;

public class Trail extends Feature {
	private final Setting style = mode("Style", 3, Fx.NAMES);
	private final Setting amount = num("Amount", 2, 1, 6, 1);
	private final Setting firstPerson = bool("First person", false);

	public Trail() {
		super("Trail", "Шлейф из частиц за тобой при движении.", Category.VISUALS, false);
	}

	@Override
	public void onTick() {
		if (!firstPerson.on() && mc.options.getPerspective().isFirstPerson()) return;
		Vec3d v = mc.player.getVelocity();
		if (Math.hypot(v.x, v.z) < 0.05) return;
		ThreadLocalRandom rnd = ThreadLocalRandom.current();
		for (int i = 0; i < amount.asInt(); i++) {
			Fx.spawn(style.asInt(),
					mc.player.getX() + (rnd.nextDouble() - 0.5) * 0.4,
					mc.player.getY() + 0.1 + rnd.nextDouble() * 0.2,
					mc.player.getZ() + (rnd.nextDouble() - 0.5) * 0.4,
					0, 0.01, 0);
		}
	}
}
