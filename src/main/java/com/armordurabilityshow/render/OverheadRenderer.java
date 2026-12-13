package com.armordurabilityshow.render;

import com.armordurabilityshow.config.ModConfig;
import com.armordurabilityshow.tracker.OpponentTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;
import java.util.Map;

public final class OverheadRenderer {
    private static final Map<Item, Character> ITEM_GLYPHS = Map.ofEntries(
            Map.entry(Items.LEATHER_HELMET, '\uE601'),
            Map.entry(Items.LEATHER_CHESTPLATE, '\uE602'),
            Map.entry(Items.LEATHER_LEGGINGS, '\uE603'),
            Map.entry(Items.LEATHER_BOOTS, '\uE604'),

            Map.entry(Items.CHAINMAIL_HELMET, '\uE605'),
            Map.entry(Items.CHAINMAIL_CHESTPLATE, '\uE606'),
            Map.entry(Items.CHAINMAIL_LEGGINGS, '\uE607'),
            Map.entry(Items.CHAINMAIL_BOOTS, '\uE608'),

            Map.entry(Items.IRON_HELMET, '\uE609'),
            Map.entry(Items.IRON_CHESTPLATE, '\uE60A'),
            Map.entry(Items.IRON_LEGGINGS, '\uE60B'),
            Map.entry(Items.IRON_BOOTS, '\uE60C'),

            Map.entry(Items.GOLDEN_HELMET, '\uE60D'),
            Map.entry(Items.GOLDEN_CHESTPLATE, '\uE60E'),
            Map.entry(Items.GOLDEN_LEGGINGS, '\uE60F'),
            Map.entry(Items.GOLDEN_BOOTS, '\uE610'),

            Map.entry(Items.DIAMOND_HELMET, '\uE611'),
            Map.entry(Items.DIAMOND_CHESTPLATE, '\uE612'),
            Map.entry(Items.DIAMOND_LEGGINGS, '\uE613'),
            Map.entry(Items.DIAMOND_BOOTS, '\uE614'),

            Map.entry(Items.NETHERITE_HELMET, '\uE615'),
            Map.entry(Items.NETHERITE_CHESTPLATE, '\uE616'),
            Map.entry(Items.NETHERITE_LEGGINGS, '\uE617'),
            Map.entry(Items.NETHERITE_BOOTS, '\uE618'),

            Map.entry(Items.TURTLE_HELMET, '\uE619'),
            Map.entry(Items.ELYTRA, '\uE61A'),
            Map.entry(Items.GOLDEN_APPLE, '\uE620'),
            Map.entry(Items.ENCHANTED_GOLDEN_APPLE, '\uE620')
    );

    private OverheadRenderer() {}

    public static char getItemIconChar(ItemStack stack) {
        if (stack.isEmpty()) {
            return '\0';
        }
        return ITEM_GLYPHS.getOrDefault(stack.getItem(), '\0');
    }

    public static Component buildOverheadComponent(int entityId) {
        ModConfig cfg = ModConfig.get();
        if (!cfg.enabled || !cfg.showOverhead) {
            return null;
        }

        Minecraft client = Minecraft.getInstance();
        if (client.level == null || client.player == null) {
            return null;
        }

        Entity entity = client.level.getEntity(entityId);
        if (!(entity instanceof AbstractClientPlayer target)) {
            return null;
        }

        LocalPlayer local = client.player;
        if (!OpponentTracker.isValidTarget(local, target, cfg.maxRange)) {
            return null;
        }

        List<OpponentTracker.ArmorSlotInfo> armor = OpponentTracker.readArmorInfo(target);
        int gapples = cfg.showGapples ? OpponentTracker.get().getKnownGapples(target.getUUID()) : -1;

        if (armor.isEmpty() && gapples < 0) {
            return null;
        }

        boolean percentMode = cfg.durabilityMode == ModConfig.DurabilityMode.PERCENT;
        MutableComponent line = Component.empty();
        boolean first = true;

        for (OpponentTracker.ArmorSlotInfo info : armor) {
            if (!first) {
                line.append(Component.literal(" "));
            }
            first = false;

            char glyph = getItemIconChar(info.stack());
            if (glyph != '\0') {
                line.append(Component.literal(String.valueOf(glyph))
                        .withStyle(s -> s.withColor(0xFFFFFF)));
            }

            String valText = percentMode ? (info.percent() + "%") : String.valueOf(info.remaining());
            int color = OpponentTracker.colorForPercent(info.percent()) & 0x00FFFFFF;
            line.append(Component.literal(valText).withStyle(s -> s.withColor(color)));
        }

        if (gapples >= 0) {
            if (!first) {
                line.append(Component.literal(" "));
            }
            line.append(Component.literal("\uE620").withStyle(s -> s.withColor(0xFFFFFF)));
            line.append(Component.literal(String.valueOf(gapples)).withStyle(s -> s.withColor(0xFFFFFF)));
        }

        return line;
    }
}
