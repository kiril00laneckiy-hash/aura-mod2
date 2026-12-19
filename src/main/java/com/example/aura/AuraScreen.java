package com.example.aura;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class AuraScreen extends Screen {

	private Button killAuraBtn;
	private Button strafeBtn;
	private Button rangeBtn;

	public AuraScreen() {
		super(Component.literal("Aura Mod"));
	}

	@Override
	protected void init() {
		int w = 160;
		int h = 20;
		int x = this.width / 2 - w / 2;
		int y = this.height / 2 - 45;

		killAuraBtn = Button.builder(label("KillAura", AuraClient.killAura), b -> {
			AuraClient.killAura = !AuraClient.killAura;
			b.setMessage(label("KillAura", AuraClient.killAura));
		}).bounds(x, y, w, h).build();

		strafeBtn = Button.builder(label("TargetStrafe (W)", AuraClient.targetStrafe), b -> {
			AuraClient.targetStrafe = !AuraClient.targetStrafe;
			b.setMessage(label("TargetStrafe (W)", AuraClient.targetStrafe));
		}).bounds(x, y + 25, w, h).build();

		rangeBtn = Button.builder(rangeLabel(), b -> {
			AuraClient.range += 0.5;
			if (AuraClient.range > 6.0) AuraClient.range = 3.0;
			b.setMessage(rangeLabel());
		}).bounds(x, y + 50, w, h).build();

		this.addRenderableWidget(killAuraBtn);
		this.addRenderableWidget(strafeBtn);
		this.addRenderableWidget(rangeBtn);
		this.addRenderableWidget(Button.builder(Component.literal("Close"), b -> this.onClose())
				.bounds(x, y + 80, w, h).build());
	}

	private static Component label(String name, boolean on) {
		return Component.literal(name + ": " + (on ? "ON" : "OFF"));
	}

	private static Component rangeLabel() {
		return Component.literal("Range: " + AuraClient.range);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
