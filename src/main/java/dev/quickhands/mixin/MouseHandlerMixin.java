package dev.quickhands.mixin;

import dev.quickhands.client.MouseMode;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Gives mouse mode the buttons. Without a screen the game would take the cursor back on the first click. */
@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {
    @Shadow
    @Final
    private Minecraft minecraft;

    @Inject(method = "onButton", at = @At("HEAD"), cancellable = true)
    private void quickhands$onButton(long handle, MouseButtonInfo button, int action, CallbackInfo ci) {
        if (handle == minecraft.getWindow().handle() && minecraft.gui.screen() == null && minecraft.gui.overlay() == null
                && MouseMode.get().onButton(button.button(), action == 1)) {
            ci.cancel();
        }
    }

    @Inject(method = "onMove", at = @At("RETURN"))
    private void quickhands$onMove(long handle, double x, double y, double relativeX, double relativeY, CallbackInfo ci) {
        MouseMode.get().onMove();
    }
}
