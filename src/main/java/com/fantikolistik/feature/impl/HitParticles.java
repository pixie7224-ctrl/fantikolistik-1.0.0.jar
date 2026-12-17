package com.fantikolistik.feature.impl;

import com.fantikolistik.feature.Feature;
import com.fantikolistik.feature.Setting;
import com.fantikolistik.util.Fx;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;

public class HitParticles extends Feature {
	private final Setting style = mode("Style", 0, Fx.NAMES);
	private final Setting amount = num("Amount", 10, 2, 30, 2);
	private final Setting playersOnly = bool("Players only", false);
	private final Set<Integer> hit = new HashSet<>();

	public HitParticles() {
		super("Hit Particles", "Эффект частиц, когда по кому-то попадают ударом.", Category.VISUALS, false);
	}

	@Override
	public void onTick() {
		if (hit.size() > 256) hit.clear();
		ThreadLocalRandom rnd = ThreadLocalRandom.current();
		for (Entity e : mc.world.getEntities()) {
			if (!(e instanceof LivingEntity le) || le == mc.player) continue;
			if (playersOnly.on() && !(le instanceof PlayerEntity)) continue;
			if (le.hurtTime >= 9) {
				if (hit.add(le.getId())) {
					for (int i = 0; i < amount.asInt(); i++) {
						Fx.spawn(style.asInt(),
								le.getX() + (rnd.nextDouble() - 0.5) * le.getWidth(),
								le.getY() + rnd.nextDouble() * le.getHeight(),
								le.getZ() + (rnd.nextDouble() - 0.5) * le.getWidth(),
								(rnd.nextDouble() - 0.5) * 0.2, rnd.nextDouble() * 0.2, (rnd.nextDouble() - 0.5) * 0.2);
					}
				}
			} else if (le.hurtTime == 0) {
				hit.remove(le.getId());
			}
		}
	}
}
