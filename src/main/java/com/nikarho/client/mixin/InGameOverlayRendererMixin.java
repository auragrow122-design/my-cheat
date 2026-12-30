package com.nikarho.client.mixin;

import com.nikarho.client.NikarhoClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.InGameOverlayRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameOverlayRenderer.class)
public class InGameOverlayRendererMixin {
    @Inject(method = "renderFireOverlay", at = @At("HEAD"))
    private static void nikarho$lowFireStart(MinecraftClient client, MatrixStack matrices, CallbackInfo ci) {
        matrices.push();
        if (NikarhoClient.CONFIG.lowFireEnabled) {
            matrices.translate(0.0f, -NikarhoClient.CONFIG.lowFireOffset, 0.0f);
            matrices.scale(1.0f, NikarhoClient.CONFIG.lowFireScale, 1.0f);
        }
    }

    @Inject(method = "renderFireOverlay", at = @At("RETURN"))
    private static void nikarho$lowFireEnd(MinecraftClient client, MatrixStack matrices, CallbackInfo ci) {
        matrices.pop();
    }
}
