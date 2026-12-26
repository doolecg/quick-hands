package dev.quickhands.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.quickhands.client.MouseMode;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    /** The bobbing is not part of the camera, so outlines and the cursor would be off while walking. */
    @Inject(method = "bobView", at = @At("HEAD"), cancellable = true)
    private void quickhands$steadyView(CameraRenderState cameraState, PoseStack poseStack, CallbackInfo ci) {
        if (MouseMode.get().active()) {
            ci.cancel();
        }
    }

    /** The game outlines the block in the middle of the screen, which means nothing with a free cursor. */
    @Inject(method = "shouldRenderBlockOutline", at = @At("HEAD"), cancellable = true)
    private void quickhands$hideCenterOutline(CallbackInfoReturnable<Boolean> cir) {
        if (MouseMode.get().active()) {
            cir.setReturnValue(false);
        }
    }
}
