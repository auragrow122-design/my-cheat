package com.nikarho.client.modules;

import com.mojang.blaze3d.systems.RenderSystem;
import com.nikarho.client.config.NikarhoConfig;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public final class EspRenderer {
    private EspRenderer() {}

    public static void render(WorldRenderContext context, NikarhoConfig config) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null || client.player == null) return;

        MatrixStack matrices = context.matrixStack();
        VertexConsumerProvider consumers = context.consumers();
        if (matrices == null || consumers == null) return;

        Vec3d cam = context.camera().getPos();
        VertexConsumerProvider.Immediate immediate = (consumers instanceof VertexConsumerProvider.Immediate imm)
                ? imm
                : client.getBufferBuilders().getEntityVertexConsumers();

        // Disable depth test so player ESP outlines glow THROUGH walls!
        if (config.espThroughWalls) {
            RenderSystem.disableDepthTest();
            RenderSystem.depthMask(false);
        }

        VertexConsumer lineBuffer = immediate.getBuffer(RenderLayer.getLines());

        matrices.push();
        matrices.translate(-cam.x, -cam.y, -cam.z);

        for (PlayerEntity player : client.world.getPlayers()) {
            if (player == client.player || !player.isAlive()) continue;
            if (client.player.distanceTo(player) > config.espMaxDistance) continue;

            Box box = player.getBoundingBox().expand(0.06);
            WorldRenderer.drawBox(
                    matrices,
                    lineBuffer,
                    box,
                    config.espRed,
                    config.espGreen,
                    config.espBlue,
                    1.0f
            );
        }

        matrices.pop();
        immediate.draw(RenderLayer.getLines());

        if (config.espThroughWalls) {
            RenderSystem.depthMask(true);
            RenderSystem.enableDepthTest();
        }
    }
}
