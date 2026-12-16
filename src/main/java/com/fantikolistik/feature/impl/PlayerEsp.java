package com.fantikolistik.feature.impl;

import com.fantikolistik.feature.Feature;
import com.fantikolistik.feature.Setting;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.player.PlayerEntity;

public class PlayerEsp extends Feature {
	private final Setting range = num("Range", 128, 16, 256, 16);
	private final Setting mobs = bool("Mobs", false);
	private final Set<Integer> lit = new HashSet<>();

	public PlayerEsp() {
		super("Player ESP", "Подсвечивает игроков (и мобов, если включено) контуром сквозь стены.", Category.UTILITY, false);
	}

	@Override
	public void onTick() {
		for (Entity e : mc.world.getEntities()) {
			if (e == mc.player || !(e instanceof LivingEntity) || e instanceof ArmorStandEntity) continue;
			boolean wanted = (e instanceof PlayerEntity || mobs.on()) && mc.player.distanceTo(e) <= range.get();
			if (wanted) {
				e.setGlowing(true);
				lit.add(e.getId());
			} else if (lit.remove(e.getId())) {
				e.setGlowing(false);
			}
		}
	}

	@Override
	public void onDisable() {
		if (mc.world != null) {
			for (Entity e : mc.world.getEntities()) {
				if (lit.contains(e.getId())) e.setGlowing(false);
			}
		}
		lit.clear();
	}
}
