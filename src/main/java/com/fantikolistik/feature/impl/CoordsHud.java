package com.fantikolistik.feature.impl;

import com.fantikolistik.feature.Feature;
import com.fantikolistik.feature.Setting;
import java.util.Locale;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.world.World;

public class CoordsHud extends Feature {
	private final Setting x = num("X", 4, 0, 800, 4);
	private final Setting y = num("Y", 4, 0, 600, 4);
	private final Setting nether = bool("Nether coords", true);

	public CoordsHud() {
		super("Coords HUD", "Показывает координаты и направление на экране (и координаты соседнего мира).", Category.RENDER, false);
	}

	@Override
	public void onHud(DrawContext ctx) {
		ClientPlayerEntity p = mc.player;
		String s = String.format(Locale.ROOT, "XYZ: %.1f / %.1f / %.1f  %s", p.getX(), p.getY(), p.getZ(), p.getHorizontalFacing().name());
		ctx.drawTextWithShadow(mc.textRenderer, s, x.asInt(), y.asInt(), 0xFFFFFFFF);
		if (nether.on()) {
			boolean inNether = mc.world.getRegistryKey() == World.NETHER;
			double f = inNether ? 8.0 : 0.125;
			String o = String.format(Locale.ROOT, "%s: %.1f / %.1f", inNether ? "Overworld" : "Nether", p.getX() * f, p.getZ() * f);
			ctx.drawTextWithShadow(mc.textRenderer, o, x.asInt(), y.asInt() + 10, 0xFFB44CFF);
		}
	}
}
