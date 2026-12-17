package com.fantikolistik.feature;

public class Setting {
	public final String name;
	public double value;
	public final double min, max, step;
	public final boolean bool;
	/** Если задано, настройка - переключатель режимов с этими названиями. */
	public String[] labels;

	public Setting(String name, double value, double min, double max, double step, boolean bool) {
		this.name = name;
		this.value = value;
		this.min = min;
		this.max = max;
		this.step = step;
		this.bool = bool;
	}

	public double get() { return value; }
	public int asInt() { return (int) Math.round(value); }
	public boolean on() { return value > 0.5; }

	/** dir = +1 / -1. Для булевых просто переключает. */
	public void adjust(int dir) {
		if (bool) {
			value = on() ? 0 : 1;
			return;
		}
		if (labels != null) {
			int n = labels.length;
			value = ((asInt() + dir) % n + n) % n;
			return;
		}
		double v = value + dir * step;
		v = Math.round(v * 100.0) / 100.0;
		value = Math.max(min, Math.min(max, v));
	}

	public String display() {
		if (labels != null) return labels[Math.max(0, Math.min(labels.length - 1, asInt()))];
		if (bool) return on() ? "ON" : "OFF";
		if (step >= 1) return String.valueOf(asInt());
		if (step < 0.1) return String.format(java.util.Locale.ROOT, "%.2f", value);
		return String.format(java.util.Locale.ROOT, "%.1f", value);
	}
}
