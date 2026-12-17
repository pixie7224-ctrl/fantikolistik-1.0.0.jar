package com.fantikolistik.feature.impl;

import com.fantikolistik.feature.Feature;
import com.fantikolistik.feature.Setting;
import com.fantikolistik.util.Fx;

public class JumpCircles extends Feature {
	private final Setting style = mode("Style", 4, Fx.NAMES);
	private final Setting radius = num("Radius", 1.0, 0.5, 3.0, 0.1);
	private final Setting points = num("Points", 24, 8, 48, 4);
	private boolean wasGround = true;

	public JumpCircles() {
		super("Jump Circles", "При прыжке вокруг ног расходится кольцо из частиц.", Category.VISUALS, false);
	}

	@Override
	public void onTick() {
		boolean g = mc.player.isOnGround();
		if (wasGround && !g && mc.player.getVelocity().y > 0.1) {
			int n = points.asInt();
			for (int i = 0; i < n; i++) {
				double a = 2 * Math.PI * i / n;
				double c = Math.cos(a), s = Math.sin(a);
				Fx.spawn(style.asInt(), mc.player.getX() + c * 0.3, mc.player.getY() + 0.05, mc.player.getZ() + s * 0.3,
						c * radius.get() * 0.12, 0.0, s * radius.get() * 0.12);
			}
		}
		wasGround = g;
	}
}
