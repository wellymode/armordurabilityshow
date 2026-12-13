package com.armordurabilityshow.gui;

import com.armordurabilityshow.compat.Compat;
import com.armordurabilityshow.config.ModConfig;
import com.armordurabilityshow.render.HudOverlayRenderer;
import com.armordurabilityshow.tracker.OpponentTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

//? if <26.2 {
/*import net.minecraft.client.gui.GuiGraphics;
*///?} else {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?}

//? if >=1.21.11 {
import net.minecraft.client.input.MouseButtonEvent;
//?}

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class HudEditorScreen extends Screen {
    private static final int PANEL_WIDTH = 216;

    private final ModConfig cfg = ModConfig.get();
    private boolean settingsOpen = true;
    private String draggingKey = null;
    private String hoveredKey = null;
    private int dragOffsetX = 0;
    private int dragOffsetY = 0;

    private Button toggleSettingsBtn;
    private final List<Button> panelButtons = new ArrayList<>();
    private final List<Runnable> labelUpdaters = new ArrayList<>();

    public HudEditorScreen() {
        super(Component.translatable("armordurabilityshow.screen.title"));
    }

    @Override
    protected void init() {
        clearWidgets();
        panelButtons.clear();
        labelUpdaters.clear();

        toggleSettingsBtn = addRenderableWidget(Button.builder(
                Component.translatable(settingsOpen
                        ? "armordurabilityshow.btn.settings_hide"
                        : "armordurabilityshow.btn.settings_show"),
                btn -> {
                    settingsOpen = !settingsOpen;
                    init();
                }
        ).bounds(this.width - 104, 6, 98, 20).build());

        int panelX = this.width - PANEL_WIDTH - 6;
        int y = 32;
        int halfW = (PANEL_WIDTH - 4) / 2;

        panelButtons.add(addPanelBtn(panelX, y, PANEL_WIDTH, 20,
                () -> optBool("armordurabilityshow.opt.enabled", cfg.enabled),
                () -> cfg.enabled = !cfg.enabled));
        y += 22;

        panelButtons.add(addPanelBtn(panelX, y, halfW, 20,
                () -> optBool("armordurabilityshow.opt.show_hud", cfg.showHud),
                () -> cfg.showHud = !cfg.showHud));
        panelButtons.add(addPanelBtn(panelX + halfW + 4, y, halfW, 20,
                () -> optBool("armordurabilityshow.opt.show_overhead", cfg.showOverhead),
                () -> cfg.showOverhead = !cfg.showOverhead));
        y += 22;

        panelButtons.add(addPanelBtn(panelX, y, PANEL_WIDTH, 20,
                () -> Component.translatable("armordurabilityshow.opt.mode",
                        Component.translatable(cfg.durabilityMode == ModConfig.DurabilityMode.PERCENT
                                ? "armordurabilityshow.opt.mode.percent"
                                : "armordurabilityshow.opt.mode.number")),
                () -> cfg.durabilityMode = cfg.durabilityMode == ModConfig.DurabilityMode.NUMBER
                        ? ModConfig.DurabilityMode.PERCENT
                        : ModConfig.DurabilityMode.NUMBER));
        y += 22;

        panelButtons.add(addPanelBtn(panelX, y, PANEL_WIDTH, 20,
                () -> optBool("armordurabilityshow.opt.show_opp_val", cfg.showOpponentValueInHud),
                () -> cfg.showOpponentValueInHud = !cfg.showOpponentValueInHud));
        y += 22;

        panelButtons.add(addPanelBtn(panelX, y, halfW, 20,
                () -> optBool("armordurabilityshow.opt.show_gapples", cfg.showGapples),
                () -> cfg.showGapples = !cfg.showGapples));
        panelButtons.add(addPanelBtn(panelX + halfW + 4, y, halfW, 20,
                () -> optBool("armordurabilityshow.opt.ench_gapples", cfg.countEnchantedGapples),
                () -> cfg.countEnchantedGapples = !cfg.countEnchantedGapples));
        y += 22;

        panelButtons.add(addPanelBtn(panelX, y, PANEL_WIDTH, 20,
                () -> Component.translatable("armordurabilityshow.opt.layout",
                        Component.translatable(cfg.individualElements
                                ? "armordurabilityshow.opt.layout.individual"
                                : "armordurabilityshow.opt.layout.group")),
                () -> cfg.individualElements = !cfg.individualElements));
        y += 22;

        panelButtons.add(addPanelBtn(panelX, y, halfW, 20,
                () -> optBool("armordurabilityshow.opt.snap", cfg.snapToGrid),
                () -> cfg.snapToGrid = !cfg.snapToGrid));
        panelButtons.add(addPanelBtn(panelX + halfW + 4, y, halfW, 20,
                () -> Component.translatable("armordurabilityshow.opt.grid", cfg.gridSize),
                cfg::cycleGridSize));
        y += 22;

        panelButtons.add(addPanelBtn(panelX, y, PANEL_WIDTH, 20,
                () -> optBool("armordurabilityshow.opt.hud_bg", cfg.showHudBackground),
                () -> cfg.showHudBackground = !cfg.showHudBackground));
        y += 22;

        panelButtons.add(addPanelBtn(panelX, y, 24, 20,
                () -> Component.literal("-"),
                () -> cfg.hudScale = Math.max(0.5f, Math.round((cfg.hudScale - 0.1f) * 10f) / 10f)));
        panelButtons.add(addPanelBtn(panelX + 26, y, PANEL_WIDTH - 52, 20,
                () -> Component.translatable("armordurabilityshow.opt.hud_scale",
                        String.format(Locale.ROOT, "%.1fx", cfg.hudScale)),
                () -> cfg.hudScale = 1.0f));
        panelButtons.add(addPanelBtn(panelX + PANEL_WIDTH - 24, y, 24, 20,
                () -> Component.literal("+"),
                () -> cfg.hudScale = Math.min(2.5f, Math.round((cfg.hudScale + 0.1f) * 10f) / 10f)));
        y += 22;

        panelButtons.add(addPanelBtn(panelX, y, 24, 20,
                () -> Component.literal("-"),
                () -> cfg.overheadScale = Math.max(0.5f, Math.round((cfg.overheadScale - 0.05f) * 100f) / 100f)));
        panelButtons.add(addPanelBtn(panelX + 26, y, PANEL_WIDTH - 52, 20,
                () -> Component.translatable("armordurabilityshow.opt.overhead_scale",
                        String.format(Locale.ROOT, "%.2fx", cfg.overheadScale)),
                () -> cfg.overheadScale = 0.85f));
        panelButtons.add(addPanelBtn(panelX + PANEL_WIDTH - 24, y, 24, 20,
                () -> Component.literal("+"),
                () -> cfg.overheadScale = Math.min(2.0f, Math.round((cfg.overheadScale + 0.05f) * 100f) / 100f)));
        y += 22;

        panelButtons.add(addPanelBtn(panelX, y, 24, 20,
                () -> Component.literal("-"),
                () -> cfg.overheadYOffset = Math.max(-0.5f, Math.round((cfg.overheadYOffset - 0.05f) * 100f) / 100f)));
        panelButtons.add(addPanelBtn(panelX + 26, y, PANEL_WIDTH - 52, 20,
                () -> Component.translatable("armordurabilityshow.opt.overhead_y",
                        String.format(Locale.ROOT, "%.2f", cfg.overheadYOffset)),
                () -> cfg.overheadYOffset = 0.55f));
        panelButtons.add(addPanelBtn(panelX + PANEL_WIDTH - 24, y, 24, 20,
                () -> Component.literal("+"),
                () -> cfg.overheadYOffset = Math.min(2.0f, Math.round((cfg.overheadYOffset + 0.05f) * 100f) / 100f)));
        y += 24;

        panelButtons.add(addPanelBtn(panelX, y, halfW, 20,
                () -> Component.translatable("armordurabilityshow.btn.reset"),
                cfg::resetPositions));
        panelButtons.add(addRenderableWidget(Button.builder(
                Component.translatable("armordurabilityshow.btn.done"),
                btn -> onClose()
        ).bounds(panelX + halfW + 4, y, halfW, 20).build()));

        for (Button b : panelButtons) {
            b.visible = settingsOpen;
        }
    }

    private interface LabelSupplier {
        Component get();
    }

    private Button addPanelBtn(int x, int y, int w, int h, LabelSupplier label, Runnable action) {
        Button btn = Button.builder(label.get(), b -> {
            action.run();
            cfg.save();
            refreshAllLabels();
        }).bounds(x, y, w, h).build();
        labelUpdaters.add(() -> btn.setMessage(label.get()));
        return addRenderableWidget(btn);
    }

    private void refreshAllLabels() {
        for (Runnable updater : labelUpdaters) {
            updater.run();
        }
    }

    private Component optBool(String key, boolean val) {
        return Component.translatable(key,
                Component.translatable(val ? "armordurabilityshow.on" : "armordurabilityshow.off"));
    }

    private List<OpponentTracker.HudRowData> getPreviewRows() {
        Minecraft mc = this.minecraft;
        if (mc != null && mc.player != null && mc.level != null) {
            List<OpponentTracker.HudRowData> live = OpponentTracker.get().buildHudRows(mc);
            if (!live.isEmpty()) {
                return live;
            }
        }
        return OpponentTracker.buildMockRows(cfg);
    }

    private void renderEditorContent(Compat.DrawContext ctx, int mouseX, int mouseY) {
        ctx.fill(0, 0, this.width, this.height, 0x55000000);

        int step = Math.max(4, cfg.gridSize);
        int gridColor = 0x26FFFFFF;
        for (int gx = 0; gx < this.width; gx += step) {
            ctx.fill(gx, 0, gx + 1, this.height, gridColor);
        }
        for (int gy = 0; gy < this.height; gy += step) {
            ctx.fill(0, gy, this.width, gy + 1, gridColor);
        }

        int cx = this.width / 2;
        int cy = this.height / 2;
        ctx.fill(cx, 0, cx + 1, this.height, 0x66FF4444);
        ctx.fill(0, cy, this.width, cy + 1, 0x66FF4444);

        List<OpponentTracker.HudRowData> rows = getPreviewRows();
        hoveredKey = findHitKey(mouseX, mouseY, rows);

        if (settingsOpen) {
            int panelX = this.width - PANEL_WIDTH - 10;
            ctx.fill(panelX, 28, this.width - 2, this.height - 8, 0xA8101018);
            HudOverlayRenderer.drawOutline(ctx, panelX, 28, this.width - 2, this.height - 8, 0x88FFFFFF);
        }

        HudOverlayRenderer.renderRows(ctx, this.font, cfg, rows, true, hoveredKey, draggingKey);

        Component hint = Component.translatable("armordurabilityshow.hint.drag");
        ctx.drawTextWithShadow(this.font, hint, 8, this.height - 14, 0xFFDDDDDD);

        if (draggingKey != null) {
            int x = "group".equals(draggingKey) ? cfg.hudX : cfg.getElementPos(draggingKey).x;
            int y = "group".equals(draggingKey) ? cfg.hudY : cfg.getElementPos(draggingKey).y;
            String coords = draggingKey + ": (" + x + ", " + y + ")";
            ctx.drawTextWithShadow(this.font, coords, 8, this.height - 26, 0xFF55FF55);
        }
    }

    //? if <26.2 {
    /*@Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        Compat.DrawContext ctx = new Compat.DrawContext(guiGraphics);
        renderEditorContent(ctx, mouseX, mouseY);
        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }
    *///?} else {
    @Override
    public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        Compat.DrawContext ctx = new Compat.DrawContext(guiGraphics);
        renderEditorContent(ctx, mouseX, mouseY);
        super.extractRenderState(guiGraphics, mouseX, mouseY, partialTick);
    }
    //?}

    private String findHitKey(double mouseX, double mouseY, List<OpponentTracker.HudRowData> rows) {
        if (settingsOpen && mouseX >= this.width - PANEL_WIDTH - 10 && mouseY >= 28) {
            return null;
        }
        if (!cfg.individualElements) {
            int w = Math.round(HudOverlayRenderer.computeGroupWidth(this.font, cfg, rows) * cfg.hudScale);
            int h = Math.round(HudOverlayRenderer.GROUP_HEIGHT * cfg.hudScale);
            if (mouseX >= cfg.hudX - 4 && mouseX <= cfg.hudX + w + 4
                    && mouseY >= cfg.hudY - 4 && mouseY <= cfg.hudY + h + 4) {
                return "group";
            }
            return null;
        }
        for (int i = rows.size() - 1; i >= 0; i--) {
            OpponentTracker.HudRowData row = rows.get(i);
            ModConfig.ElementPos pos = cfg.getElementPos(row.key());
            int w = Math.round(HudOverlayRenderer.computeRowWidth(this.font, cfg, row) * cfg.hudScale);
            int h = Math.round(HudOverlayRenderer.ROW_HEIGHT * cfg.hudScale);
            if (mouseX >= pos.x - 4 && mouseX <= pos.x + w + 4
                    && mouseY >= pos.y - 4 && mouseY <= pos.y + h + 4) {
                return row.key();
            }
        }
        return null;
    }

    private boolean handleMouseClick(double mouseX, double mouseY, int button) {
        if (button == 0) {
            String hit = findHitKey(mouseX, mouseY, getPreviewRows());
            if (hit != null) {
                draggingKey = hit;
                if ("group".equals(hit)) {
                    dragOffsetX = (int) mouseX - cfg.hudX;
                    dragOffsetY = (int) mouseY - cfg.hudY;
                } else {
                    ModConfig.ElementPos pos = cfg.getElementPos(hit);
                    dragOffsetX = (int) mouseX - pos.x;
                    dragOffsetY = (int) mouseY - pos.y;
                }
                return true;
            }
        }
        return false;
    }

    private boolean handleMouseDrag(double mouseX, double mouseY, int button) {
        if (button == 0 && draggingKey != null) {
            int rawX = (int) mouseX - dragOffsetX;
            int rawY = (int) mouseY - dragOffsetY;

            int x = cfg.snap(rawX);
            int y = cfg.snap(rawY);

            int cx = this.width / 2;
            int cy = this.height / 2;
            if (Math.abs(x - cx) <= 4) x = cx;
            if (Math.abs(y - cy) <= 4) y = cy;

            x = Math.max(0, Math.min(this.width - 16, x));
            y = Math.max(0, Math.min(this.height - 16, y));

            if ("group".equals(draggingKey)) {
                cfg.hudX = x;
                cfg.hudY = y;
            } else {
                ModConfig.ElementPos pos = cfg.getElementPos(draggingKey);
                pos.x = x;
                pos.y = y;
            }
            return true;
        }
        return false;
    }

    private boolean handleMouseRelease(int button) {
        if (button == 0 && draggingKey != null) {
            draggingKey = null;
            cfg.save();
            return true;
        }
        return false;
    }

    //? if <1.21.11 {
    /*@Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (super.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }
        return handleMouseClick(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (handleMouseDrag(mouseX, mouseY, button)) {
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (handleMouseRelease(button)) {
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }
    *///?} else {
    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean isDoubleClick) {
        if (super.mouseClicked(event, isDoubleClick)) {
            return true;
        }
        return handleMouseClick(event.x(), event.y(), event.button());
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (handleMouseDrag(event.x(), event.y(), event.button())) {
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (handleMouseRelease(event.button())) {
            return true;
        }
        return super.mouseReleased(event);
    }
    //?}

    @Override
    public void onClose() {
        cfg.save();
        super.onClose();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
