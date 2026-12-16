package com.fantikolistik.feature;

import com.fantikolistik.FantikolistikClient;
import com.fantikolistik.feature.impl.*;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.loader.api.FabricLoader;
import org.lwjgl.glfw.GLFW;

public final class FeatureManager {
	public static final List<Feature> ALL = new ArrayList<>();
	/** Кнопка меню по умолчанию: Shift + X */
	public static final Bind MENU = new Bind(GLFW.GLFW_KEY_X, true);

	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("fantikolistik.json");

	private FeatureManager() {}

	public static void init() {
		ALL.add(new AutoTotem());
		ALL.add(new KillAura());
		ALL.add(new AutoSpear());
		ALL.add(new AutoCrystal());
		ALL.add(new AutoMace());

		ALL.add(new AutoSprint());
		ALL.add(new Fullbright());
		ALL.add(new PlayerEsp());
		ALL.add(new AutoArmor());
		ALL.add(new PearlThrow());
		load();
	}

	public static List<Feature> in(Feature.Category c) {
		List<Feature> out = new ArrayList<>();
		for (Feature f : ALL) if (f.category == c) out.add(f);
		return out;
	}

	public static void save() {
		try {
			JsonObject root = new JsonObject();
			JsonObject menu = new JsonObject();
			menu.addProperty("code", MENU.code);
			menu.addProperty("shift", MENU.shift);
			root.add("menu", menu);
			for (Feature f : ALL) {
				JsonObject o = new JsonObject();
				o.addProperty("enabled", f.enabled);
				o.addProperty("code", f.bind.code);
				o.addProperty("shift", f.bind.shift);
				JsonObject s = new JsonObject();
				for (Setting st : f.settings) s.addProperty(st.name, st.value);
				o.add("settings", s);
				root.add(f.name, o);
			}
			Files.writeString(FILE, new GsonBuilder().setPrettyPrinting().create().toJson(root));
		} catch (Exception e) {
			FantikolistikClient.LOGGER.warn("Не удалось сохранить конфиг", e);
		}
	}

	private static void load() {
		if (!Files.exists(FILE)) return;
		try {
			JsonObject root = JsonParser.parseString(Files.readString(FILE)).getAsJsonObject();
			JsonObject menu = root.getAsJsonObject("menu");
			if (menu != null) {
				MENU.code = menu.get("code").getAsInt();
				MENU.shift = menu.get("shift").getAsBoolean();
			}
			for (Feature f : ALL) {
				JsonElement el = root.get(f.name);
				if (el == null || !el.isJsonObject()) continue;
				JsonObject o = el.getAsJsonObject();
				if (o.has("enabled")) f.enabled = o.get("enabled").getAsBoolean();
				if (o.has("code")) f.bind.code = o.get("code").getAsInt();
				if (o.has("shift")) f.bind.shift = o.get("shift").getAsBoolean();
				JsonObject s = o.getAsJsonObject("settings");
				if (s != null) {
					for (Setting st : f.settings) {
						if (s.has(st.name)) st.value = s.get(st.name).getAsDouble();
					}
				}
			}
		} catch (Exception e) {
			FantikolistikClient.LOGGER.warn("Не удалось прочитать конфиг, используются значения по умолчанию", e);
		}
	}
}
