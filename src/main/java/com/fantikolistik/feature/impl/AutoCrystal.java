package com.fantikolistik.feature.impl;

import com.fantikolistik.feature.Feature;
import com.fantikolistik.feature.Setting;
import com.fantikolistik.util.InvUtil;
import com.fantikolistik.util.Targets;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public class AutoCrystal extends Feature {
	private final Setting placeRange = num("Place range", 4.5, 2.0, 6.0, 0.1);
	private final Setting breakRange = num("Break range", 4.5, 2.0, 6.0, 0.1);
	private final Setting minDmg = num("Min dmg", 4, 1, 20, 1);
	private final Setting maxSelf = num("Max self", 6, 1, 20, 1);
	private final Setting delay = num("Delay", 2, 0, 10, 1);
	private final Setting targetRange = num("Target range", 12, 4, 20, 1);
	private final Setting autoSwap = bool("Auto swap", true);
	private int cd;

	public AutoCrystal() {
		super("Auto Crystal", "Сам ставит кристалл на обсидиан/бедрок рядом с ближайшим игроком и взрывает его (с проверкой урона по тебе).", Category.COMBAT, false);
	}

	/** Грубая оценка урона от кристалла (без брони и укрытий). */
	private static double damage(Vec3d crystal, Entity e) {
		double d = new Vec3d(e.getX(), e.getY(), e.getZ()).distanceTo(crystal) / 12.0;
		if (d > 1.0) return 0;
		double impact = 1.0 - d;
		return (impact * impact + impact) / 2.0 * 7.0 * 12.0 + 1.0;
	}

	@Override
	public void onTick() {
		ClientPlayerEntity p = mc.player;
		if (mc.currentScreen != null) return;
		if (cd > 0) { cd--; return; }

		PlayerEntity target = Targets.nearestPlayer(targetRange.get());
		if (target == null) return;
		double hp = p.getHealth() + p.getAbsorptionAmount();

		// 1) Взрываем подходящий кристалл
		EndCrystalEntity bestCrystal = null;
		double bestScore = -1;
		Box area = p.getBoundingBox().expand(breakRange.get() + 1);
		for (EndCrystalEntity c : mc.world.getEntitiesByClass(EndCrystalEntity.class, area, e -> true)) {
			if (Targets.reachDist(c) > breakRange.get()) continue;
						Vec3d pos = new Vec3d(c.getX(), c.getY(), c.getZ());
			double self = damage(pos, p);
			if (self > maxSelf.get() || self >= hp - 1) continue;
			double dmg = damage(pos, target);
			if (dmg < minDmg.get()) continue;
			if (dmg > bestScore) {
				bestScore = dmg;
				bestCrystal = c;
			}
		}
		if (bestCrystal != null) {
			mc.interactionManager.attackEntity(p, bestCrystal);
			p.swingHand(Hand.MAIN_HAND);
			cd = delay.asInt();
			return;
		}

		// 2) Ищем лучшее место для нового кристалла
		BlockPos origin = p.getBlockPos();
		int r = (int) Math.ceil(placeRange.get());
		Vec3d eye = p.getEyePos();
		BlockPos bestBase = null;
		double bestPlace = -1000;
		for (int dx = -r; dx <= r; dx++) {
			for (int dy = -r; dy <= r; dy++) {
				for (int dz = -r; dz <= r; dz++) {
					BlockPos base = origin.add(dx, dy, dz);
					BlockState st = mc.world.getBlockState(base);
					if (!st.isOf(Blocks.OBSIDIAN) && !st.isOf(Blocks.BEDROCK)) continue;
					Vec3d top = new Vec3d(base.getX() + 0.5, base.getY() + 1.0, base.getZ() + 0.5);
					if (eye.distanceTo(top) > placeRange.get()) continue;
					BlockPos a1 = base.up();
					BlockPos a2 = base.up(2);
					if (!mc.world.getBlockState(a1).isAir() || !mc.world.getBlockState(a2).isAir()) continue;
					Box box = new Box(a1.getX(), a1.getY(), a1.getZ(), a1.getX() + 1, a1.getY() + 2, a1.getZ() + 1);
					if (!mc.world.getOtherEntities(null, box).isEmpty()) continue;
					double self = damage(top, p);
					if (self > maxSelf.get() || self >= hp - 1) continue;
					double dmg = damage(top, target);
					if (dmg < minDmg.get()) continue;
					double score = dmg - self * 0.5;
					if (score > bestPlace) {
						bestPlace = score;
						bestBase = base.toImmutable();
					}
				}
			}
		}
		if (bestBase == null) return;

		// Кристалл в руку
		Hand hand;
		if (p.getOffHandStack().isOf(Items.END_CRYSTAL)) {
			hand = Hand.OFF_HAND;
		} else {
			if (!p.getMainHandStack().isOf(Items.END_CRYSTAL)) {
				if (!autoSwap.on()) return;
				int slot = InvUtil.findHotbar(s -> s.isOf(Items.END_CRYSTAL));
				if (slot == -1) return;
				InvUtil.select(slot);
			}
			hand = Hand.MAIN_HAND;
		}

		Vec3d hit = new Vec3d(bestBase.getX() + 0.5, bestBase.getY() + 1.0, bestBase.getZ() + 0.5);
		mc.interactionManager.interactBlock(p, hand, new BlockHitResult(hit, Direction.UP, bestBase, false));
		p.swingHand(hand);
		cd = delay.asInt();
	}
}
