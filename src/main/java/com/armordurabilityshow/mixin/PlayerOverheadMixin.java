package com.armordurabilityshow.mixin;

import com.armordurabilityshow.config.ModConfig;
import com.armordurabilityshow.render.OverheadRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if <1.21.11 {
/*import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.entity.state.PlayerRenderState;

@Mixin(PlayerRenderer.class)
public abstract class PlayerOverheadMixin extends LivingEntityRenderer<AbstractClientPlayer, PlayerRenderState, PlayerModel> {
    protected PlayerOverheadMixin(EntityRendererProvider.Context context, PlayerModel model, float shadowRadius) {
        super(context, model, shadowRadius);
    }

    @Inject(
            method = "renderNameTag(Lnet/minecraft/client/renderer/entity/state/PlayerRenderState;Lnet/minecraft/network/chat/Component;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At("TAIL")
    )
    private void armordurabilityshow$renderOverhead(
            PlayerRenderState state,
            Component nameTag,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            CallbackInfo ci
    ) {
        Component text = OverheadRenderer.buildOverheadComponent(state.id);
        if (text == null) {
            return;
        }
        ModConfig cfg = ModConfig.get();
        Vec3 attach = state.nameTagAttachment != null
                ? state.nameTagAttachment
                : new Vec3(0.0, state.boundingBoxHeight, 0.0);
        Font font = this.getFont();
        float x = -font.width(text) / 2.0f;
        float y = (state.nameTag != null ? -12.0f : 0.0f);

        poseStack.pushPose();
        double extraY = 0.5 + (cfg.overheadYOffset - 0.55) * 0.5;
        poseStack.translate(attach.x, attach.y + extraY, attach.z);
        poseStack.mulPose(this.entityRenderDispatcher.cameraOrientation());
        float s = 0.025f * cfg.overheadScale;
        poseStack.scale(s, -s, s);
        font.drawInBatch(text, x, y, 0xFFFFFFFF, true, poseStack.last().pose(), bufferSource, Font.DisplayMode.NORMAL, 0, packedLight);
        poseStack.popPose();
    }
}
*///?} else if <26.2 {
/*import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;

@Mixin(AvatarRenderer.class)
public abstract class PlayerOverheadMixin {
    @Inject(
            method = "submitNameTag(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/CameraRenderState;)V",
            at = @At("TAIL")
    )
    private void armordurabilityshow$submitOverhead(
            AvatarRenderState state,
            PoseStack poseStack,
            SubmitNodeCollector collector,
            CameraRenderState cameraState,
            CallbackInfo ci
    ) {
        Component text = OverheadRenderer.buildOverheadComponent(state.id);
        if (text == null) {
            return;
        }
        ModConfig cfg = ModConfig.get();
        Vec3 attach = state.nameTagAttachment != null
                ? state.nameTagAttachment
                : new Vec3(0.0, state.boundingBoxHeight, 0.0);
        Font font = Minecraft.getInstance().font;
        float x = -font.width(text) / 2.0f;
        float y = (state.showExtraEars ? -10.0f : 0.0f)
                + (state.scoreText != null ? -10.0f : 0.0f)
                + (state.nameTag != null ? -12.0f : 0.0f);

        poseStack.pushPose();
        double extraY = 0.5 + (cfg.overheadYOffset - 0.55) * 0.5;
        poseStack.translate(attach.x, attach.y + extraY, attach.z);
        poseStack.mulPose(cameraState.orientation);
        float s = 0.025f * cfg.overheadScale;
        poseStack.scale(s, -s, s);
        collector.submitText(poseStack, x, y, text.getVisualOrderText(), true, Font.DisplayMode.NORMAL, state.lightCoords, 0xFFFFFFFF, 0, 0);
        poseStack.popPose();
    }
}
*///?} else {
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;

@Mixin(AvatarRenderer.class)
public abstract class PlayerOverheadMixin {
    @Inject(
            method = "submitNameDisplay(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
            at = @At("TAIL")
    )
    private void armordurabilityshow$submitOverhead(
            AvatarRenderState state,
            PoseStack poseStack,
            SubmitNodeCollector collector,
            CameraRenderState cameraState,
            CallbackInfo ci
    ) {
        Component text = OverheadRenderer.buildOverheadComponent(state.id);
        if (text == null) {
            return;
        }
        ModConfig cfg = ModConfig.get();
        Vec3 attach = state.nameTagAttachment != null
                ? state.nameTagAttachment
                : new Vec3(0.0, state.boundingBoxHeight, 0.0);
        Font font = Minecraft.getInstance().font;
        float x = -font.width(text) / 2.0f;
        float y = (state.showExtraEars ? -10.0f : 0.0f)
                + (state.scoreText != null ? -10.0f : 0.0f)
                + (state.nameTag != null ? -12.0f : 0.0f);

        poseStack.pushPose();
        double extraY = 0.5 + (cfg.overheadYOffset - 0.55) * 0.5;
        poseStack.translate(attach.x, attach.y + extraY, attach.z);
        //? if <26.3 {
        /*poseStack.mulPose(cameraState.orientation);
        *///?} else {
        poseStack.rotate(cameraState.orientation);
        //?}
        float s = 0.025f * cfg.overheadScale;
        poseStack.scale(s, -s, s);
        collector.submitText(poseStack, x, y, text.getVisualOrderText(), true, Font.DisplayMode.NORMAL, state.lightCoords, 0xFFFFFFFF, 0, 0);
        poseStack.popPose();
    }
}
//?}
