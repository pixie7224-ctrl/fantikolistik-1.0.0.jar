package com.fantikolistik.feature.impl;

import com.fantikolistik.feature.Feature;
import com.fantikolistik.feature.Setting;
import com.fantikolistik.util.InvUtil;
import net.minecraft.block.BlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;

public class AutoTool extends Feature {
	private final Setting swapBack = bool("Swap back", true);
	private final Setting minGain = num("Min gain", 1.5, 1.0, 5.0, 0.5);
	private int prev = -1;

	public AutoTool() {
		super("Auto Tool", "Когда ломаешь блок, сам берёт самый быстрый инструмент из хотбара.", Category.UTILITY, false);
	}

	@Override
	public void onDisable() {
		if (prev != -1 && mc.player != null) InvUtil.select(prev);
		prev = -1;
	}

	@Override
	public void onTick() {
		if (!mc.options.attackKey.isPressed()) {
			if (prev != -1 && swapBack.on()) InvUtil.select(prev);
			prev = -1;
			return;
		}
		HitResult hr = mc.crosshairTarget;
		if (!(hr instanceof BlockHitResult bhr) || hr.getType() != HitResult.Type.BLOCK) return;
		BlockState st = mc.world.getBlockState(bhr.getBlockPos());

		int cur = InvUtil.selected();
		float curSpeed = mc.player.getInventory().getStack(cur).getMiningSpeedMultiplier(st);
		float best = curSpeed;
		int bestSlot = -1;
		for (int i = 0; i < 9; i++) {
			ItemStack stack = mc.player.getInventory().getStack(i);
			float sp = stack.getMiningSpeedMultiplier(st);
			if (sp > best && sp >= curSpeed * minGain.get()) {
				best = sp;
				bestSlot = i;
			}
		}
		if (bestSlot != -1) {
			if (prev == -1) prev = cur;
			InvUtil.select(bestSlot);
		}
	}
}
