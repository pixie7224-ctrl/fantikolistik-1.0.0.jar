package com.fantikolistik.feature.impl;

import com.fantikolistik.feature.Feature;
import com.fantikolistik.feature.Setting;
import com.fantikolistik.update.Updater;

public class AutoUpdate extends Feature {
	private final Setting install = bool("Install", true);
	private boolean checked;

	public AutoUpdate() {
		super("Auto Update", "Проверяет новую версию мода на GitHub при заходе в мир, скачивает её и ставит при выходе из игры.", Category.UTILITY, false);
		this.enabled = true;
	}

	@Override
	public void onEnable() {
		Updater.check(install.on(), true);
	}

	@Override
	public void onTick() {
		if (checked) return;
		checked = true;
		Updater.check(install.on(), false);
	}
}
