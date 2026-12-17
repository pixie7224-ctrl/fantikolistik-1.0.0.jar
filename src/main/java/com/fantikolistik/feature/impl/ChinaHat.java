package com.fantikolistik.feature.impl;

import com.fantikolistik.feature.Feature;
import com.fantikolistik.feature.Setting;
import com.fantikolistik.util.Fx;

/** "Китайская шляпа" над головой из частиц (конус из колец). */
public class ChinaHat extends Feature {
	private final Setting style = mode("Style", 4, Fx.NAMES);
	private final Setting size = num("Size", 0.5, 0.3, 1.0, 0.05);
	private final Setting interval = num("Interval", 3, 1, 10, 1);
	private final Setting firstPerson = bool("First person", false);
	private int timer;

	public ChinaHat() {
		super("China Hat", "Над головой появляется конус-шляпа из частиц (в 3-м лице).", Category.VISUALS, false);
	}

	@Override
	public void onTick() {
		if (!firstPerson.on() && mc.options.getPerspective().isFirstPerson()) return;
		if (timer-- > 0) return;
		timer = interval.asInt() - 1;
		double top = mc.player.getY() + mc.player.getHeight() + 0.1;
		int[] counts = {14, 9, 4};
		for (int ring = 0; ring < counts.length; ring++) {
			double r = size.get() * (1.0 - ring * 0.35);
			double y = top + ring * 0.12;
			for (int i = 0; i < counts[ring]; i++) {
				double a = 2 * Math.PI * i / counts[ring];
				Fx.spawn(style.asInt(), mc.player.getX() + Math.cos(a) * r, y, mc.player.getZ() + Math.sin(a) * r, 0, 0, 0);
			}
		}
		Fx.spawn(style.asInt(), mc.player.getX(), top + 0.4, mc.player.getZ(), 0, 0, 0);
	}
}
