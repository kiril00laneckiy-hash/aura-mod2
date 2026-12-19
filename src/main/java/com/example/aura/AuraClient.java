package com.example.aura;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.Vec3;
import com.mojang.blaze3d.platform.InputConstants;
import org.lwjgl.glfw.GLFW;

public class AuraClient implements ClientModInitializer {

	// ---- settings (toggled in the menu) ----
	public static boolean killAura = false;
	public static boolean targetStrafe = true;
	public static double range = 4.2;
	public static double strafeRadius = 2.6;
	public static double strafeSpeed = 0.27;
	public static int strafeDir = 1; // 1 / -1

	private static KeyMapping menuKey;
	private static KeyMapping toggleKey;
	private static AbstractClientPlayer target;

	@Override
	public void onInitializeClient() {
		KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("auramod", "main"));
		menuKey = KeyBindingHelper.registerKeyBinding(
				new KeyMapping("key.auramod.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));
		toggleKey = KeyBindingHelper.registerKeyBinding(
				new KeyMapping("key.auramod.toggle", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, category));

		ClientTickEvents.END_CLIENT_TICK.register(this::onTick);
	}

	private void onTick(Minecraft mc) {
		while (menuKey.consumeClick()) {
			if (mc.screen == null) {
				mc.setScreen(new AuraScreen());
			}
		}

		// R = toggle KillAura
		while (toggleKey.consumeClick()) {
			killAura = !killAura;
			if (mc.player != null) {
				mc.player.displayClientMessage(
						Component.literal("KillAura: " + (killAura ? "ON" : "OFF")), true);
			}
		}

		if (mc.player == null || mc.level == null || mc.gameMode == null) {
			target = null;
			return;
		}
		if (!killAura || mc.screen != null) {
			target = null;
			return;
		}

		target = findTarget(mc);
		if (target == null) return;

		// NOTE: the camera is NOT rotated anymore, so the screen does not shake.

		// auto attack, no click needed (respects the attack cooldown)
		if (mc.player.getAttackStrengthScale(0.5f) >= 1.0f) {
			mc.gameMode.attack(mc.player, target);
			mc.player.swing(InteractionHand.MAIN_HAND);
		}

		// hold W -> circle around the target
		if (targetStrafe && mc.options.keyUp.isDown()) {
			strafe(mc);
		}
	}

	private AbstractClientPlayer findTarget(Minecraft mc) {
		AbstractClientPlayer best = null;
		double bestDist = Double.MAX_VALUE;
		for (AbstractClientPlayer p : mc.level.players()) {
			if (p == mc.player || !p.isAlive() || p.isSpectator()) continue;
			double d = mc.player.distanceTo(p);
			if (d <= range && d < bestDist) {
				bestDist = d;
				best = p;
			}
		}
		return best;
	}

	private void strafe(Minecraft mc) {
		Vec3 me = mc.player.position();
		Vec3 t = target.position();
		double dx = me.x - t.x;
		double dz = me.z - t.z;
		double dist = Math.sqrt(dx * dx + dz * dz);
		if (dist < 1.0E-4) return;

		// unit vector from target to me, and tangent (perpendicular)
		double rx = dx / dist;
		double rz = dz / dist;
		double tx = -rz * strafeDir;
		double tz = rx * strafeDir;

		// push in/out so we hold the radius
		double radial = Mth.clamp((strafeRadius - dist) * 0.5, -0.15, 0.15);
		double vx = tx * strafeSpeed + rx * radial;
		double vz = tz * strafeSpeed + rz * radial;

		// reverse direction when blocked by a wall
		Vec3 next = mc.player.position().add(vx * 2, 0, vz * 2);
		if (!mc.level.getBlockState(BlockPos.containing(next.x, me.y + 0.5, next.z)).isAir()) {
			strafeDir = -strafeDir;
			return;
		}

		Vec3 old = mc.player.getDeltaMovement();
		mc.player.setDeltaMovement(vx, old.y, vz);
	}
}
