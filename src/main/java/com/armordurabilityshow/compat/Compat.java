package com.armordurabilityshow.compat;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

//? if <=1.21.4 {
/*import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
*///?} else {
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
//?}

//? if <1.21.11 {
/*import net.minecraft.resources.ResourceLocation;
*///?} else {
import net.minecraft.resources.Identifier;
//?}

//? if <26.2 {
/*import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.gui.GuiGraphics;
*///?} else {
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?}

public final class Compat {
    private Compat() {}

    @FunctionalInterface
    public interface HudDrawer {
        void draw(DrawContext ctx, float partialTick);
    }

    public static void registerHud(HudDrawer drawer) {
        //? if <=1.21.4 {
        /*HudRenderCallback.EVENT.register((guiGraphics, deltaTracker) ->
                drawer.draw(new DrawContext(guiGraphics), getPartialTick(deltaTracker)));
        *///?} else if <1.21.11 {
        /*HudElementRegistry.attachElementBefore(
                VanillaHudElements.CHAT,
                ResourceLocation.fromNamespaceAndPath("armordurabilityshow", "hud"),
                (guiGraphics, deltaTracker) ->
                        drawer.draw(new DrawContext(guiGraphics), getPartialTick(deltaTracker))
        );
        *///?} else {
        HudElementRegistry.attachElementBefore(
                VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath("armordurabilityshow", "hud"),
                (guiGraphics, deltaTracker) ->
                        drawer.draw(new DrawContext(guiGraphics), getPartialTick(deltaTracker))
        );
        //?}
    }

    public static KeyMapping registerKeyMapping(String translationKey, int keyCode) {
        //? if <1.21.11 {
        /*return KeyBindingHelper.registerKeyBinding(new KeyMapping(
                translationKey,
                InputConstants.Type.KEYSYM,
                keyCode,
                "key.category.armordurabilityshow.main"
        ));
        *///?} else if <26.2 {
        /*KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("armordurabilityshow", "main")
        );
        return KeyBindingHelper.registerKeyBinding(new KeyMapping(
                translationKey,
                InputConstants.Type.KEYSYM,
                keyCode,
                category
        ));
        *///?} else if <26.3 {
        /*KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("armordurabilityshow", "main")
        );
        return KeyMappingHelper.registerKeyMapping(new KeyMapping(
                translationKey,
                InputConstants.Type.KEYSYM,
                keyCode,
                category
        ));
        *///?} else {
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("armordurabilityshow", "main")
        );
        return KeyMappingHelper.registerKeyMapping(new KeyMapping(
                translationKey,
                InputConstants.Type.KEYBOARD,
                keyCode,
                category
        ));
        //?}
    }

    public static Screen getScreen(Minecraft client) {
        //? if <26.2 {
        /*return client.screen;
        *///?} else {
        return client.gui.screen();
        //?}
    }

    public static void setScreen(Minecraft client, Screen screen) {
        //? if <26.2 {
        /*client.setScreen(screen);
        *///?} else {
        client.gui.setScreen(screen);
        //?}
    }

    public static boolean isHudHidden(Minecraft client) {
        //? if <26.2 {
        /*return client.options.hideGui;
        *///?} else {
        return client.gui.hud.isHidden();
        //?}
    }

    public static float getPartialTick(DeltaTracker deltaTracker) {
        return deltaTracker.getGameTimeDeltaPartialTick(true);
    }

    public static final class DrawContext {
        //? if <26.2 {
        /*private final GuiGraphics g;

        public DrawContext(GuiGraphics g) {
            this.g = g;
        }
        *///?} else {
        private final GuiGraphicsExtractor g;

        public DrawContext(GuiGraphicsExtractor g) {
            this.g = g;
        }
        //?}

        public int guiWidth() {
            return g.guiWidth();
        }

        public int guiHeight() {
            return g.guiHeight();
        }

        public void fill(int x1, int y1, int x2, int y2, int color) {
            g.fill(x1, y1, x2, y2, color);
        }

        public void drawItem(ItemStack stack, int x, int y) {
            //? if <26.2 {
            /*g.renderItem(stack, x, y);
            *///?} else {
            g.item(stack, x, y);
            //?}
        }

        public void drawTextWithShadow(Font font, String text, int x, int y, int color) {
            //? if <26.2 {
            /*g.drawString(font, text, x, y, color, true);
            *///?} else {
            g.text(font, text, x, y, color, true);
            //?}
        }

        public void drawTextWithShadow(Font font, Component text, int x, int y, int color) {
            //? if <26.2 {
            /*g.drawString(font, text, x, y, color, true);
            *///?} else {
            g.text(font, text, x, y, color, true);
            //?}
        }

        public void pushScale(float x, float y, float scale) {
            //? if <1.21.8 {
            /*g.pose().pushPose();
            g.pose().translate(x, y, 0.0f);
            g.pose().scale(scale, scale, 1.0f);
            *///?} else {
            g.pose().pushMatrix();
            g.pose().translate(x, y);
            g.pose().scale(scale, scale);
            //?}
        }

        public void popScale() {
            //? if <1.21.8 {
            /*g.pose().popPose();
            *///?} else {
            g.pose().popMatrix();
            //?}
        }
    }
}
