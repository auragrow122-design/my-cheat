package com.nikarho.client.modules;

import com.nikarho.client.config.NikarhoConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.item.Item;
import net.minecraft.item.SwordItem;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;

import java.util.concurrent.ThreadLocalRandom;

/**
 * TriggerBot logic ported from Haruka Client (1.16.5) style to Fabric 1.21.1:
 * - Smart Combo (Aqlli Kombo): clean ground hits synced to cooldown + optional W-Tap sprint reset
 * - Smart Crits (Aqlli Krit): holds hits during jump rise and strikes ONLY at the falling crit window
 */
public final class TriggerBotModule {
    private static long nextAttackTimeMs = 0L;
    private static long wTapRestoreTimeMs = 0L;
    private static boolean wTapActive = false;

    private TriggerBotModule() {}

    public static void tick(MinecraftClient client, NikarhoConfig config) {
        if (client.player == null || client.interactionManager == null) return;

        // Finish W-Tap sprint reset if active
        long now = System.currentTimeMillis();
        if (wTapActive && now >= wTapRestoreTimeMs) {
            client.options.forwardKey.setPressed(true);
            wTapActive = false;
        }

        if (config.triggerPauseInInventory && client.currentScreen != null) return;
        if (config.triggerIgnoreWhileUsing && client.player.isUsingItem()) return;
        if (!(client.crosshairTarget instanceof EntityHitResult hit)) return;

        Entity target = hit.getEntity();
        if (!(target instanceof LivingEntity living) || !living.isAlive() || living == client.player) return;

        boolean isPlayer = living instanceof PlayerEntity;
        if (isPlayer && !config.triggerPlayers) return;
        if (!isPlayer && !config.triggerMobs) return;

        if (client.player.distanceTo(living) > config.triggerReach) return;

        if (config.triggerOnlyWeapons) {
            Item held = client.player.getMainHandStack().getItem();
            if (!(held instanceof SwordItem) && !(held instanceof AxeItem)) return;
        }

        // Strict cooldown sync (Haruka style: 0.90 - 1.00)
        if (client.player.getAttackCooldownProgress(0.5f) < config.triggerCooldown) return;

        boolean onGround = client.player.isOnGround();
        boolean inWaterOrLadder = client.player.isTouchingWater() || client.player.isClimbing();
        boolean isFallingCritWindow = !onGround
                && !inWaterOrLadder
                && client.player.fallDistance > 0.06f
                && client.player.getVelocity().y < -0.02;

        boolean jumpPressed = client.options.jumpKey.isPressed();

        // Only Crits (hard mode)
        if (config.triggerOnlyCrits && !isFallingCritWindow) return;

        // Combined Smart Combo + Smart Crits behavior
        if (config.triggerSmartCrits && !inWaterOrLadder) {
            if (!onGround && !isFallingCritWindow) {
                // Rising from jump — WAIT patiently for falling crit window (no dumb early hits)
                return;
            }
            if (onGround && jumpPressed) {
                // Player just pressed Space to jump — hold attack for the upcoming crit!
                return;
            }
        }

        if (onGround && !config.triggerSmartCombo && config.triggerSmartCrits) {
            return;
        }

        if (now < nextAttackTimeMs) return;

        client.interactionManager.attackEntity(client.player, living);
        client.player.swingHand(Hand.MAIN_HAND);

        // Optional Haruka W-Tap sprint reset for ground combos
        if (onGround && config.triggerWTapEnabled && client.options.forwardKey.isPressed()) {
            client.options.forwardKey.setPressed(false);
            client.player.setSprinting(false);
            wTapActive = true;
            wTapRestoreTimeMs = now + Math.max(40L, config.triggerWTapDelayMs);
        }

        int jitter = config.triggerRandomDelayMs > 0
                ? ThreadLocalRandom.current().nextInt(config.triggerRandomDelayMs + 1)
                : 0;
        nextAttackTimeMs = now + 45L + jitter;
    }
}
