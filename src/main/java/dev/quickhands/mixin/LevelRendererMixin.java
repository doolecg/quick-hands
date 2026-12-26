package dev.quickhands.mixin;

import dev.quickhands.client.WorldView;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {
    @Inject(method = "renderLevel", at = @At("HEAD"))
    private void quickhands$rememberView(DeltaTracker delta, boolean blockOutline, Camera camera, GameRenderer gameRenderer,
            LightTexture lightTexture, Matrix4f rotation, Matrix4f projection, CallbackInfo ci) {
        WorldView.set(projection, rotation);
    }
}
