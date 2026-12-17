package com.fantikolistik.feature.impl;

import com.fantikolistik.feature.Feature;
import com.fantikolistik.feature.Setting;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;

public class ItemEsp extends Feature {
	private final Setting range = num("Range", 64, 8, 128, 8);
	private final Set<Integer> lit = new HashSet<>();

	public ItemEsp() {
		super("Item ESP", "Подсвечивает выброшенные предметы контуром сквозь стены.", Category.RENDER, false);
	}

	@Override
	public void onTick() {
		for (Entity e : mc.world.getEntities()) {
			if (!(e instanceof ItemEntity)) continue;
			if (mc.player.distanceTo(e) <= range.get()) {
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
