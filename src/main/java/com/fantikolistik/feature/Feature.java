package com.fantikolistik.feature;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

public abstract class Feature {
	public enum Category {
		COMBAT("Combat"), UTILITY("Utility"), MOVEMENT("Movement"), RENDER("Render"), VISUALS("Visuals");
		public final String label;
		Category(String label) { this.label = label; }
	}

	protected static final MinecraftClient mc = MinecraftClient.getInstance();

	public final String name;
	public final String description;
	public final Category category;
	/** true = по бинду выполняется действие (а не включается/выключается) */
	public final boolean action;

	public boolean enabled;
	public final Bind bind = new Bind(-1, false);
	public final List<Setting> settings = new ArrayList<>();

	protected Feature(String name, String description, Category category, boolean action) {
		this.name = name;
		this.description = description;
		this.category = category;
		this.action = action;
	}

	protected Setting num(String n, double v, double min, double max, double step) {
		Setting s = new Setting(n, v, min, max, step, false);
		settings.add(s);
		return s;
	}

	protected Setting mode(String n, int def, String... labels) {
		Setting s = new Setting(n, def, 0, labels.length - 1, 1, false);
		s.labels = labels;
		settings.add(s);
		return s;
	}

	protected Setting bool(String n, boolean v) {
		Setting s = new Setting(n, v ? 1 : 0, 0, 1, 1, true);
		settings.add(s);
		return s;
	}

	public void setEnabled(boolean v) {
		if (v == enabled) return;
		enabled = v;
		if (v) onEnable(); else onDisable();
	}

	/** Вызывается по бинду или кликом по карточке в меню. */
	public void onPress() {
		if (action) {
			trigger();
		} else {
			setEnabled(!enabled);
			info("§dFantikolistik §f" + name + ": " + (enabled ? "§aON" : "§cOFF"));
		}
	}

	protected void trigger() {}
	public void onEnable() {}
	public void onDisable() {}
	public void onTick() {}
	/** Рисование на HUD (вызывается, пока функция включена). */
	public void onHud(DrawContext ctx) {}
	/** Вызывается при закрытии игры (чтобы вернуть изменённые настройки). */
	public void onShutdown() {}

	protected void info(String msg) {
		if (mc.player != null) mc.player.sendMessage(Text.literal(msg), true);
	}
}
