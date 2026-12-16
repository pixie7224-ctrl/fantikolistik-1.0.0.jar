package com.fantikolistik.feature.impl;

import com.fantikolistik.feature.Feature;
import com.fantikolistik.feature.Setting;
import com.fantikolistik.util.InvUtil;
import com.fantikolistik.util.Targets;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;

/**
 * Режимы (как в BVXMaceSwap):
 *  Hit      - навёл на цель: мод сам выбирает слот булавы, бьёт и возвращает слот обратно.
 *  Hit+Swap - если в хотбаре есть копьё: удар копьём, затем свап на булаву и удар, возврат слота.
 *             Если копья нет, работает как Hit.
 */
public class AutoMace extends Feature {
	private final Setting mode = mode("Mode", 0, "Hit", "Hit+Swap");
	private final Setting allEntities = bool("All entities", true);
	private final Setting crosshair = bool("Crosshair", true);
	private final Setting charge = num("Charge", 0.9, 0.0, 1.0, 0.05);
	private final Setting onlyFalling = bool("Only falling", false);
	private final Setting minFall = num("Min fall", 1.5, 1.0, 10.0, 0.5);
	private final Setting spearReach = num("Spear reach", 4.5, 2.0, 6.0, 0.1);
	private final Setting maceReach = num("Mace reach", 3.0, 2.0, 4.5, 0.1);
	private final Setting swapDelay = num("Swap delay", 1, 0, 5, 1);

	private int stage;   // 0 = ждём цель, 1 = после удара копьём ждём свап на булаву
	private int timer;
	private int cd;
	private int prevSlot;
	private int maceSlot;

	public AutoMace() {
		super("Auto Mace", "Навёл на цель: сам берёт булаву, бьёт и возвращает слот. Режим Hit+Swap: сначала копьё, потом булава.", Category.COMBAT, false);
	}

	@Override
	public void onDisable() {
		stage = 0;
	}

	private boolean valid(LivingEntity le) {
		if (le == mc.player || !le.isAlive() || le instanceof ArmorStandEntity) return false;
		if (le instanceof PlayerEntity pl) return !pl.isSpectator();
		return allEntities.on();
	}

	/** Цель под прицелом (или ближайшая, если Crosshair выключен). */
	private LivingEntity pick(double reach) {
		if (crosshair.on()) {
			HitResult hr = mc.crosshairTarget;
			if (hr instanceof EntityHitResult ehr && ehr.getEntity() instanceof LivingEntity le
					&& valid(le) && Targets.reachDist(le) <= reach) {
				return le;
			}
			return null;
		}
		return Targets.nearest(reach, true, allEntities.on());
	}

	@Override
	public void onTick() {
		ClientPlayerEntity p = mc.player;

		if (stage == 1) {
			if (timer > 0) { timer--; return; }
			finishCombo(p);
			return;
		}

		if (mc.currentScreen != null) return;
		if (cd > 0) { cd--; return; }
		if (p.getAttackCooldownProgress(0.5f) < charge.get()) return;

		if (onlyFalling.on()) {
			boolean falling = p.fallDistance >= minFall.get() && !p.isOnGround() && !p.isClimbing() && !p.isTouchingWater();
			if (!falling) return;
		}

		maceSlot = InvUtil.findHotbar(s -> s.isOf(Items.MACE));
		if (maceSlot == -1) return;

		int spear = mode.asInt() == 1 ? InvUtil.findHotbar(InvUtil::isSpear) : -1;

		if (spear != -1) {
			LivingEntity t = pick(spearReach.get());
			if (t == null) return;
			prevSlot = InvUtil.selected();
			InvUtil.select(spear);
			mc.interactionManager.attackEntity(p, t);
			p.swingHand(Hand.MAIN_HAND);
			if (swapDelay.asInt() == 0) {
				finishCombo(p);
			} else {
				stage = 1;
				timer = swapDelay.asInt() - 1;
			}
		} else {
			LivingEntity t = pick(maceReach.get());
			if (t == null) return;
			prevSlot = InvUtil.selected();
			InvUtil.select(maceSlot);
			mc.interactionManager.attackEntity(p, t);
			p.swingHand(Hand.MAIN_HAND);
			InvUtil.select(prevSlot);
			cd = 10;
		}
	}

	/** Свап на булаву, удар (если цель в зоне), возврат слота. */
	private void finishCombo(ClientPlayerEntity p) {
		stage = 0;
		cd = 10;
		InvUtil.select(maceSlot);
		LivingEntity t = Targets.nearest(maceReach.get(), true, allEntities.on());
		if (t != null) {
			mc.interactionManager.attackEntity(p, t);
			p.swingHand(Hand.MAIN_HAND);
		}
		InvUtil.select(prevSlot);
	}
}
