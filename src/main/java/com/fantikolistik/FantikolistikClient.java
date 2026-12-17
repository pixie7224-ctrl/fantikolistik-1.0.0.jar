package com.fantikolistik;

import com.fantikolistik.feature.Feature;
import com.fantikolistik.feature.FeatureManager;
import com.fantikolistik.gui.ClickGuiScreen;
import com.fantikolistik.update.Updater;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class FantikolistikClient implements ClientModInitializer {
	public static final String MOD_ID = "fantikolistik";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitializeClient() {
		FeatureManager.init();
		ClientTickEvents.END_CLIENT_TICK.register(FantikolistikClient::tick);
		HudRenderCallback.EVENT.register((ctx, tickCounter) -> {
			MinecraftClient mc = MinecraftClient.getInstance();
			if (mc.player == null || mc.world == null || mc.options.hudHidden) return;
			for (Feature f : FeatureManager.ALL) {
				if (f.enabled) f.onHud(ctx);
			}
		});
		ClientLifecycleEvents.CLIENT_STOPPING.register(client -> {
			for (Feature f : FeatureManager.ALL) {
				if (f.enabled) f.onShutdown();
			}
			FeatureManager.save();
			Updater.applyPending();
		});
		LOGGER.info("Fantikolistik загружен. Меню: {}", FeatureManager.MENU.display());
	}

	private static void tick(MinecraftClient mc) {
		long window = mc.getWindow().getHandle();
		Screen screen = mc.currentScreen;

		// Кнопка меню (по умолчанию Shift+X)
		if (FeatureManager.MENU.pressedEdge(window)) {
			if (screen == null && mc.player != null) {
				mc.setScreen(new ClickGuiScreen(null));
			} else if (screen instanceof ClickGuiScreen gui && !gui.isListening()) {
				gui.close();
			}
		}

		// Бинды функций работают только когда нет открытых экранов
		for (Feature f : FeatureManager.ALL) {
			boolean edge = f.bind.pressedEdge(window);
			if (edge && screen == null && mc.player != null && mc.world != null) {
				f.onPress();
			}
		}

		if (mc.player == null || mc.world == null || mc.interactionManager == null) return;
		for (Feature f : FeatureManager.ALL) {
			if (f.enabled || f.action) f.onTick();
		}
	}
}
