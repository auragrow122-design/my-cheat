package com.nikarho.client.modules;

import com.nikarho.client.config.NikarhoConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.GraphicsMode;
import net.minecraft.client.option.ParticlesMode;
import net.minecraft.text.Text;

public final class OptimizationEngine {
    private OptimizationEngine() {}

    public static void apply(MinecraftClient client, NikarhoConfig config) {
        GameOptions o = client.options;
        if (o == null) return;

        if (config.optimizationEnabled) {
            o.getGraphicsMode().setValue(GraphicsMode.FAST);
            o.getViewDistance().setValue(12);
            o.getSimulationDistance().setValue(8);
            o.getEntityDistanceScaling().setValue(1.00);
            o.getCloudRenderMode().setValue(CloudRenderMode.FAST);
            o.getParticles().setValue(ParticlesMode.DECREASED);
            o.getAo().setValue(false);
            o.getEntityShadows().setValue(false);
            o.getBiomeBlendRadius().setValue(2);
            o.getMipmapLevels().setValue(2);
            o.getMaxFps().setValue(144);
            o.getEnableVsync().setValue(false);
            o.getFovEffectScale().setValue(0.00);
            o.getDistortionEffectScale().setValue(0.00);
            o.write();

            if (client.player != null) {
                client.player.sendMessage(Text.literal("§d[NIKARHO] §aOptimization включён! Конфиг options.txt применён."), false);
            }
        } else {
            o.getGraphicsMode().setValue(GraphicsMode.FANCY);
            o.getCloudRenderMode().setValue(CloudRenderMode.FANCY);
            o.getParticles().setValue(ParticlesMode.ALL);
            o.getAo().setValue(true);
            o.getEntityShadows().setValue(true);
            o.getBiomeBlendRadius().setValue(2);
            o.getMipmapLevels().setValue(4);
            o.write();

            if (client.player != null) {
                client.player.sendMessage(Text.literal("§d[NIKARHO] §7Optimization выключен — возвращена стандартная графика."), false);
            }
        }
    }
}
