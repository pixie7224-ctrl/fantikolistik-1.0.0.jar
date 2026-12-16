package com.fantikolistik.util;

import java.util.function.Predicate;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.registry.Registries;

public final class InvUtil {
	private static final MinecraftClient mc = MinecraftClient.getInstance();

	private InvUtil() {}

	/** Слот хотбара 0..8 или -1. */
	public static int findHotbar(Predicate<ItemStack> test) {
		for (int i = 0; i < 9; i++) {
			if (test.test(mc.player.getInventory().getStack(i))) return i;
		}
		return -1;
	}

	/** Номер слота в экране инвентаря игрока (9..35 основной, 36..44 хотбар) или -1. */
	public static int findScreenSlot(Predicate<ItemStack> test) {
		for (int i = 0; i < 36; i++) {
			if (test.test(mc.player.getInventory().getStack(i))) return i < 9 ? 36 + i : i;
		}
		return -1;
	}

	public static int selected() {
		return mc.player.getInventory().getSelectedSlot();
	}

	/** Меняет слот хотбара и сразу сообщает серверу. */
	public static void select(int slot) {
		if (slot < 0 || slot > 8 || slot == selected()) return;
		mc.player.getInventory().setSelectedSlot(slot);
		mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(slot));
	}

	public static boolean isSpear(ItemStack stack) {
		return !stack.isEmpty() && idPath(stack).endsWith("_spear");
	}

	public static String idPath(ItemStack stack) {
		return Registries.ITEM.getId(stack.getItem()).getPath();
	}
}
