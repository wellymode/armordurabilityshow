package com.armordurabilityshow.render;

import com.armordurabilityshow.compat.Compat;
import com.armordurabilityshow.config.ModConfig;
import com.armordurabilityshow.tracker.OpponentTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;

import java.util.List;

public final class HudOverlayRenderer {
    public static final int ROW_HEIGHT = 18;
    public static final int ICON_SIZE = 16;
    public static final int MAX_ROWS = 5;
    public static final int GROUP_HEIGHT = MAX_ROWS * ROW_HEIGHT;

    private HudOverlayRenderer() {}

    public static void render(Compat.DrawContext ctx, Minecraft client) {
        ModConfig cfg = ModConfig.get();
        if (!cfg.enabled || !cfg.showHud) {
            return;
        }
        List<OpponentTracker.HudRowData> rows = OpponentTracker.get().buildHudRows(client);
        if (rows.isEmpty()) {
            return;
        }
        renderRows(ctx, client.font, cfg, rows, false, null, null);
    }

    public static void renderRows(
            Compat.DrawContext ctx,
            Font font,
            ModConfig cfg,
            List<OpponentTracker.HudRowData> rows,
            boolean editorOverlay,
            String hoveredKey,
            String draggingKey
    ) {
        if (rows.isEmpty()) {
            return;
        }

        if (!cfg.individualElements) {
            int maxWidth = computeGroupWidth(font, cfg, rows);
            int startRowY = Math.max(0, MAX_ROWS - rows.size()) * ROW_HEIGHT;
            int scaledW = Math.round(maxWidth * cfg.hudScale);
            int scaledStartY = Math.round(startRowY * cfg.hudScale);
            int scaledGroupH = Math.round(GROUP_HEIGHT * cfg.hudScale);

            if (cfg.showHudBackground) {
                ctx.fill(cfg.hudX - 3, cfg.hudY + scaledStartY - 3, cfg.hudX + scaledW + 3, cfg.hudY + scaledGroupH + 3, 0x70000000);
            }

            ctx.pushScale(cfg.hudX, cfg.hudY, cfg.hudScale);
            int y = startRowY;
            for (OpponentTracker.HudRowData row : rows) {
                drawRowAtZero(ctx, font, cfg, row, y);
                y += ROW_HEIGHT;
            }
            ctx.popScale();

            if (editorOverlay) {
                boolean active = "group".equals(hoveredKey) || "group".equals(draggingKey);
                drawOutline(ctx, cfg.hudX - 2, cfg.hudY - 2, cfg.hudX + scaledW + 2, cfg.hudY + scaledGroupH + 2,
                        active ? 0xFF55FF55 : 0xAAFFFFFF);
            }
        } else {
            for (OpponentTracker.HudRowData row : rows) {
                ModConfig.ElementPos pos = cfg.getElementPos(row.key());
                int w = computeRowWidth(font, cfg, row);
                int scaledW = Math.round(w * cfg.hudScale);
                int scaledH = Math.round(ROW_HEIGHT * cfg.hudScale);

                if (cfg.showHudBackground) {
                    ctx.fill(pos.x - 2, pos.y - 2, pos.x + scaledW + 2, pos.y + scaledH + 2, 0x70000000);
                }

                ctx.pushScale(pos.x, pos.y, cfg.hudScale);
                drawRowAtZero(ctx, font, cfg, row, 0);
                ctx.popScale();

                if (editorOverlay) {
                    boolean active = row.key().equals(hoveredKey) || row.key().equals(draggingKey);
                    drawOutline(ctx, pos.x - 2, pos.y - 2, pos.x + scaledW + 2, pos.y + scaledH + 2,
                            active ? 0xFF55FF55 : 0xAAFFFFFF);
                }
            }
        }
    }

    private static void drawRowAtZero(Compat.DrawContext ctx, Font font, ModConfig cfg, OpponentTracker.HudRowData row, int y) {
        ctx.drawItem(row.icon(), 0, y);
        int textX = ICON_SIZE + 4;
        int textY = y + 4;

        if (cfg.showOpponentValueInHud) {
            ctx.drawTextWithShadow(font, row.opponentText(), textX, textY, row.opponentValueColor());
            textX += font.width(row.opponentText()) + 4;
        }
        ctx.drawTextWithShadow(font, row.diffText(), textX, textY, row.diffColor());
    }

    public static int computeGroupWidth(Font font, ModConfig cfg, List<OpponentTracker.HudRowData> rows) {
        int maxW = 40;
        for (OpponentTracker.HudRowData row : rows) {
            maxW = Math.max(maxW, computeRowWidth(font, cfg, row));
        }
        return maxW;
    }

    public static int computeRowWidth(Font font, ModConfig cfg, OpponentTracker.HudRowData row) {
        int w = ICON_SIZE + 4;
        if (cfg.showOpponentValueInHud) {
            w += font.width(row.opponentText()) + 4;
        }
        w += font.width(row.diffText());
        return w;
    }

    public static void drawOutline(Compat.DrawContext ctx, int x1, int y1, int x2, int y2, int color) {
        ctx.fill(x1, y1, x2, y1 + 1, color);
        ctx.fill(x1, y2 - 1, x2, y2, color);
        ctx.fill(x1, y1, x1 + 1, y2, color);
        ctx.fill(x2 - 1, y1, x2, y2, color);
    }
}
