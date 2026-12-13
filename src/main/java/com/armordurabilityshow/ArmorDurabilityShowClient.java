package com.armordurabilityshow;

import com.armordurabilityshow.compat.Compat;
import com.armordurabilityshow.config.ModConfig;
import com.armordurabilityshow.gui.HudEditorScreen;
import com.armordurabilityshow.render.HudOverlayRenderer;
import com.armordurabilityshow.tracker.OpponentTracker;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;

public final class ArmorDurabilityShowClient implements ClientModInitializer {
    private static KeyMapping openSettingsKey;

    @Override
    public void onInitializeClient() {
        ModConfig.get();

        openSettingsKey = Compat.registerKeyMapping(
                "key.armordurabilityshow.open_settings",
                InputConstants.KEY_K
        );

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            OpponentTracker.get().tick(client);
            while (openSettingsKey.consumeClick()) {
                if (Compat.getScreen(client) == null) {
                    Compat.setScreen(client, new HudEditorScreen());
                } else if (Compat.getScreen(client) instanceof HudEditorScreen) {
                    Compat.setScreen(client, null);
                }
            }
        });

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClientSide() && entity instanceof Player target) {
                OpponentTracker.get().onAttackPlayer(target);
            }
            return InteractionResult.PASS;
        });

        Compat.registerHud((ctx, partialTick) -> {
            Minecraft client = Minecraft.getInstance();
            if (Compat.isHudHidden(client) || Compat.getScreen(client) instanceof HudEditorScreen) {
                return;
            }
            HudOverlayRenderer.render(ctx, client);
        });
    }
}
