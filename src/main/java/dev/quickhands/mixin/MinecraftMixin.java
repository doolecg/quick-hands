package dev.quickhands.mixin;

import dev.quickhands.client.MouseMode;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Inject(method = "pauseGame", at = @At("HEAD"), cancellable = true)
    private void quickhands$leaveInstead(boolean suppressPauseMenu, CallbackInfo ci) {
        if (MouseMode.get().onPause()) {
            ci.cancel();
        }
    }
}
