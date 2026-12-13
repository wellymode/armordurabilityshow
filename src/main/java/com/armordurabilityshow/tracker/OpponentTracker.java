package com.armordurabilityshow.tracker;

import com.armordurabilityshow.config.ModConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class OpponentTracker {
    public static final EquipmentSlot[] ARMOR_SLOTS = {
            EquipmentSlot.HEAD,
            EquipmentSlot.CHEST,
            EquipmentSlot.LEGS,
            EquipmentSlot.FEET
    };

    public static final String[] ARMOR_KEYS = {
            "helmet",
            "chestplate",
            "leggings",
            "boots"
    };

    public static final class PlayerTrackData {
        public int knownGapples = -1;
        public boolean wasHoldingGapple = false;
        public boolean wasEatingGapple = false;
        public long lastSeenTick = 0;
    }

    public record ArmorSlotInfo(
            EquipmentSlot slot,
            String key,
            ItemStack stack,
            int remaining,
            int maxDamage,
            int percent
    ) {}

    public record HudRowData(
            String key,
            ItemStack icon,
            String opponentText,
            String diffText,
            int opponentValueColor,
            int diffColor
    ) {}

    private static final OpponentTracker INSTANCE = new OpponentTracker();

    private final Map<UUID, PlayerTrackData> playerData = new HashMap<>();
    private UUID lockedTargetId = null;
    private long lastCombatTick = 0;
    private long tickCounter = 0;

    private OpponentTracker() {}

    public static OpponentTracker get() {
        return INSTANCE;
    }

    public void onAttackPlayer(Player target) {
        if (target == null) {
            return;
        }
        lockedTargetId = target.getUUID();
        lastCombatTick = tickCounter;
    }

    public void tick(Minecraft client) {
        ModConfig cfg = ModConfig.get();
        if (!cfg.enabled || client.level == null || client.player == null) {
            return;
        }

        tickCounter++;
        LocalPlayer local = client.player;

        for (AbstractClientPlayer player : client.level.players()) {
            if (player == local) {
                continue;
            }
            PlayerTrackData data = playerData.computeIfAbsent(player.getUUID(), id -> new PlayerTrackData());
            data.lastSeenTick = tickCounter;

            if (!player.isAlive() || player.getHealth() <= 0.0f) {
                data.knownGapples = -1;
                data.wasHoldingGapple = false;
                data.wasEatingGapple = false;
                if (player.getUUID().equals(lockedTargetId)) {
                    lockedTargetId = null;
                }
                continue;
            }

            if (player.isInvisible() || player.isInvisibleTo(local) || !local.hasLineOfSight(player)) {
                data.wasHoldingGapple = false;
                data.wasEatingGapple = false;
                continue;
            }

            int handGapples = countHeldGapples(player, cfg.countEnchantedGapples);
            boolean holdingNow = handGapples > 0;
            boolean eatingNow = isEatingGapple(player, cfg.countEnchantedGapples);

            if (holdingNow) {
                data.knownGapples = handGapples;
                data.wasHoldingGapple = true;
                data.wasEatingGapple = eatingNow;
            } else {
                // Only drop knownGapples to 0 when the opponent actually finished eating their last gapple
                if (data.wasHoldingGapple && data.wasEatingGapple && data.knownGapples == 1) {
                    data.knownGapples = 0;
                }
                data.wasHoldingGapple = false;
                data.wasEatingGapple = false;
            }
        }

        // Prune stale entries after 60 seconds unseen
        Iterator<Map.Entry<UUID, PlayerTrackData>> it = playerData.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, PlayerTrackData> entry = it.next();
            if (tickCounter - entry.getValue().lastSeenTick > 1200L) {
                it.remove();
            }
        }

        // Clear expired combat lock
        long timeoutTicks = (long) cfg.combatTimeoutSeconds * 20L;
        if (lockedTargetId != null && (tickCounter - lastCombatTick > timeoutTicks)) {
            lockedTargetId = null;
        }
    }

    /**
     * HUD strictly tracks only the last-hit opponent (no nearest-player fallback).
     */
    public AbstractClientPlayer getActiveTarget(Minecraft client) {
        ModConfig cfg = ModConfig.get();
        if (client.level == null || client.player == null || lockedTargetId == null) {
            return null;
        }

        for (AbstractClientPlayer player : client.level.players()) {
            if (player.getUUID().equals(lockedTargetId)) {
                if (isValidTarget(client.player, player, cfg.maxRange)) {
                    return player;
                }
                return null;
            }
        }
        return null;
    }

    public static boolean isValidTarget(LocalPlayer local, AbstractClientPlayer player, float maxRange) {
        if (player == local || !player.isAlive() || player.isSpectator()) {
            return false;
        }
        if (player.isInvisible() || player.isInvisibleTo(local)) {
            return false;
        }
        if (!local.hasLineOfSight(player)) {
            return false;
        }
        return local.distanceToSqr(player) <= (double) maxRange * (double) maxRange;
    }

    public int getKnownGapples(UUID playerId) {
        PlayerTrackData data = playerData.get(playerId);
        return data == null ? -1 : data.knownGapples;
    }

    public static boolean isGapple(ItemStack stack, boolean includeEnchanted) {
        if (stack.isEmpty()) {
            return false;
        }
        if (stack.is(Items.GOLDEN_APPLE)) {
            return true;
        }
        return includeEnchanted && stack.is(Items.ENCHANTED_GOLDEN_APPLE);
    }

    public static int countHeldGapples(Player player, boolean includeEnchanted) {
        ItemStack main = player.getMainHandItem();
        ItemStack off = player.getOffhandItem();
        int total = 0;
        if (isGapple(main, includeEnchanted)) {
            total += main.getCount();
        }
        if (isGapple(off, includeEnchanted)) {
            total += off.getCount();
        }
        return total;
    }

    private static boolean isEatingGapple(Player player, boolean includeEnchanted) {
        return player.isUsingItem() && isGapple(player.getUseItem(), includeEnchanted);
    }

    public static int countLocalGapples(LocalPlayer player, boolean includeEnchanted) {
        Inventory inv = player.getInventory();
        int total = 0;
        int size = inv.getContainerSize();
        for (int i = 0; i < size; i++) {
            ItemStack stack = inv.getItem(i);
            if (isGapple(stack, includeEnchanted)) {
                total += stack.getCount();
            }
        }
        return total;
    }

    public static List<ArmorSlotInfo> readArmorInfo(Player player) {
        List<ArmorSlotInfo> list = new ArrayList<>(4);
        for (int i = 0; i < ARMOR_SLOTS.length; i++) {
            EquipmentSlot slot = ARMOR_SLOTS[i];
            ItemStack stack = player.getItemBySlot(slot);
            if (stack.isEmpty() || !stack.isDamageableItem()) {
                continue;
            }
            int max = stack.getMaxDamage();
            int rem = Math.max(0, max - stack.getDamageValue());
            int pct = max > 0 ? Math.round((rem * 100.0f) / max) : 0;
            list.add(new ArmorSlotInfo(slot, ARMOR_KEYS[i], stack, rem, max, pct));
        }
        return list;
    }

    public List<HudRowData> buildHudRows(Minecraft client) {
        ModConfig cfg = ModConfig.get();
        LocalPlayer local = client.player;
        AbstractClientPlayer target = getActiveTarget(client);
        if (local == null || target == null) {
            return List.of();
        }

        List<HudRowData> rows = new ArrayList<>(5);

        boolean percentMode = cfg.durabilityMode == ModConfig.DurabilityMode.PERCENT;
        for (int i = 0; i < ARMOR_SLOTS.length; i++) {
            EquipmentSlot slot = ARMOR_SLOTS[i];
            ItemStack oppStack = target.getItemBySlot(slot);
            ItemStack myStack = local.getItemBySlot(slot);

            if ((oppStack.isEmpty() || !oppStack.isDamageableItem())
                    && (myStack.isEmpty() || !myStack.isDamageableItem())) {
                continue;
            }

            int oppVal = getDurabilityValue(oppStack, percentMode);
            int oppPct = getDurabilityPercent(oppStack);
            int myVal = getDurabilityValue(myStack, percentMode);
            int diff = myVal - oppVal;

            ItemStack icon = !oppStack.isEmpty() ? oppStack : myStack;
            String oppText = percentMode ? (oppVal + "%") : String.valueOf(oppVal);
            String diffText = formatSigned(diff, percentMode);

            rows.add(new HudRowData(
                    ARMOR_KEYS[i],
                    icon,
                    oppText,
                    diffText,
                    oppStack.isEmpty() ? 0xFFAAAAAA : colorForPercent(oppPct),
                    colorForDiff(diff)
            ));
        }

        if (cfg.showGapples) {
            int oppGapples = getKnownGapples(target.getUUID());
            if (oppGapples >= 0) {
                int myGapples = countLocalGapples(local, cfg.countEnchantedGapples);
                int diff = myGapples - oppGapples;
                rows.add(new HudRowData(
                        "gapples",
                        new ItemStack(Items.GOLDEN_APPLE),
                        String.valueOf(oppGapples),
                        formatSigned(diff, false),
                        0xFFFFFFFF,
                        colorForDiff(diff)
                ));
            }
        }

        return rows;
    }

    public static List<HudRowData> buildMockRows(ModConfig cfg) {
        boolean percentMode = cfg.durabilityMode == ModConfig.DurabilityMode.PERCENT;
        List<HudRowData> rows = new ArrayList<>(5);
        rows.add(new HudRowData(
                "helmet",
                new ItemStack(Items.NETHERITE_HELMET),
                percentMode ? "69%" : "280",
                percentMode ? "+30%" : "+120",
                colorForPercent(69),
                colorForDiff(120)
        ));
        rows.add(new HudRowData(
                "chestplate",
                new ItemStack(Items.NETHERITE_CHESTPLATE),
                percentMode ? "17%" : "100",
                percentMode ? "+17%" : "+100",
                colorForPercent(17),
                colorForDiff(100)
        ));
        rows.add(new HudRowData(
                "leggings",
                new ItemStack(Items.NETHERITE_LEGGINGS),
                percentMode ? "1%" : "4",
                percentMode ? "+20%" : "+111",
                colorForPercent(1),
                colorForDiff(111)
        ));
        rows.add(new HudRowData(
                "boots",
                new ItemStack(Items.NETHERITE_BOOTS),
                percentMode ? "72%" : "310",
                percentMode ? "-10%" : "-45",
                colorForPercent(72),
                colorForDiff(-45)
        ));
        if (cfg.showGapples) {
            rows.add(new HudRowData(
                    "gapples",
                    new ItemStack(Items.GOLDEN_APPLE),
                    "1",
                    "+18",
                    0xFFFFFFFF,
                    colorForDiff(18)
            ));
        }
        return rows;
    }

    public static int getDurabilityValue(ItemStack stack, boolean percentMode) {
        if (stack.isEmpty() || !stack.isDamageableItem()) {
            return 0;
        }
        int max = stack.getMaxDamage();
        int rem = Math.max(0, max - stack.getDamageValue());
        if (percentMode) {
            return max > 0 ? Math.round((rem * 100.0f) / max) : 0;
        }
        return rem;
    }

    public static int getDurabilityPercent(ItemStack stack) {
        if (stack.isEmpty() || !stack.isDamageableItem()) {
            return 0;
        }
        int max = stack.getMaxDamage();
        int rem = Math.max(0, max - stack.getDamageValue());
        return max > 0 ? Math.round((rem * 100.0f) / max) : 0;
    }

    public static String formatSigned(int value, boolean percent) {
        String suffix = percent ? "%" : "";
        if (value > 0) {
            return "+" + value + suffix;
        }
        return value + suffix;
    }

    public static int colorForDiff(int diff) {
        if (diff > 0) {
            return 0xFF55FF55;
        }
        if (diff < 0) {
            return 0xFFFF5555;
        }
        return 0xFFAAAAAA;
    }

    public static int colorForPercent(int pct) {
        if (pct >= 75) {
            return 0xFF55FF55;
        }
        if (pct >= 50) {
            return 0xFFFFFF55;
        }
        if (pct >= 25) {
            return 0xFFFFAA00;
        }
        return 0xFFFF3333;
    }
}
