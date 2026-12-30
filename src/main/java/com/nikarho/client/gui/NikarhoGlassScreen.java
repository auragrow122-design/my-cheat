package com.nikarho.client.gui;

import com.nikarho.client.NikarhoClient;
import com.nikarho.client.config.NikarhoConfig;
import com.nikarho.client.modules.OptimizationEngine;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class NikarhoGlassScreen extends Screen {
    private int activeTab = 0; // 0 Home, 1 Combat, 2 Visuals, 3 Optimization, 4 Одежды, 5 РП
    private static final String[] TABS = {"Home", "Combat", "Visuals", "Optimization", "Одежды", "РП"};
    private static final String[] OUTFITS = {"Санта Клаус", "Снеговик", "Оленёнок", "Новогодняя Ёлка", "Зимнее Худи"};
    private static final String[] SWORDS = {"Неоновый Аметист", "Ледяной Кристалл", "Новогодний Карамель"};
    private static final String[] ARMORS = {"Кристалл Зимы", "Рубиновый Праздник", "Обсидиановый Неон"};
    private static final String[] TOTEMS = {"Тотем Санты", "Тотем Снежинки", "Тотем Аметиста"};

    public NikarhoGlassScreen() {
        super(Text.literal("NIKARHO-Client"));
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        // Glass dark backdrop scrim
        ctx.fill(0, 0, this.width, this.height, 0x70090616);

        int pw = Math.min(480, this.width - 40);
        int ph = Math.min(300, this.height - 40);
        int px = (this.width - pw) / 2;
        int py = (this.height - ph) / 2;

        // Main frosted panel
        ctx.fillGradient(px, py, px + pw, py + ph, 0xD81B1436, 0xE60F0B22);
        // Glowing violet border
        drawBorder(ctx, px, py, pw, ph, 0xFFA855F7);

        // Sidebar
        int sw = 112;
        ctx.fill(px + 6, py + 6, px + sw, py + ph - 6, 0x450C081C);
        ctx.drawTextWithShadow(this.textRenderer, Text.literal("§d§lNIKARHO"), px + 14, py + 14, 0xFFFFFFFF);
        ctx.drawTextWithShadow(this.textRenderer, Text.literal("§71.21.1 Fabric"), px + 14, py + 26, 0xFFCBD5E1);

        for (int i = 0; i < TABS.length; i++) {
            int ty = py + 48 + i * 28;
            boolean active = i == activeTab;
            ctx.fill(px + 10, ty, px + sw - 6, ty + 22, active ? 0xCC7C3AED : 0x22FFFFFF);
            ctx.drawTextWithShadow(this.textRenderer, Text.literal(TABS[i]), px + 18, ty + 7, active ? 0xFFFFFFFF : 0xFFCBD5E1);
        }

        // Content area
        int cx = px + sw + 16;
        int cy = py + 18;
        NikarhoConfig cfg = NikarhoClient.CONFIG;

        ctx.drawTextWithShadow(this.textRenderer, Text.literal("§f§l" + TABS[activeTab]), cx, cy, 0xFFFFFFFF);
        cy += 22;

        if (activeTab == 0 || activeTab == 1) {
            drawToggle(ctx, cx, cy, pw - sw - 34, "Trigger Bot (Легит)", cfg.triggerBotEnabled);
            cy += 30;
            drawToggle(ctx, cx, cy, pw - sw - 34, "Только с оружием", cfg.triggerOnlyWeapons);
            cy += 30;
            drawToggle(ctx, cx, cy, pw - sw - 34, "Только криты", cfg.triggerOnlyCrits);
        } else if (activeTab == 2) {
            drawToggle(ctx, cx, cy, pw - sw - 34, "ESP (Обводка игроков)", cfg.espEnabled);
            cy += 30;
            drawToggle(ctx, cx, cy, pw - sw - 34, "Client Info HUD", cfg.showClientInfo);
        } else if (activeTab == 3) {
            drawToggle(ctx, cx, cy, pw - sw - 34, "Optimization (реальный конфиг)", cfg.optimizationEnabled);
            cy += 34;
            ctx.drawTextWithShadow(this.textRenderer, Text.literal("§7Применяет options.txt для 1.21.1:"), cx, cy, 0xFFFFFFFF);
            ctx.drawTextWithShadow(this.textRenderer, Text.literal("§fFast Graphics, Cloud Off, AO Off, Low Particles"), cx, cy + 14, 0xFFCBD5E1);
        } else if (activeTab == 4) {
            for (String outfit : OUTFITS) {
                boolean sel = outfit.equals(cfg.selectedOutfit);
                ctx.fill(cx, cy, cx + pw - sw - 34, cy + 22, sel ? 0xAA7C3AED : 0x33FFFFFF);
                ctx.drawTextWithShadow(this.textRenderer, Text.literal((sel ? "§a✔ " : "§7  ") + outfit), cx + 8, cy + 7, 0xFFFFFFFF);
                cy += 26;
            }
        } else if (activeTab == 5) {
            drawInfoRow(ctx, cx, cy, "Мечи (RP):", cfg.selectedSwordRp);
            cy += 34;
            drawInfoRow(ctx, cx, cy, "Броня (RP):", cfg.selectedArmorRp);
            cy += 34;
            drawInfoRow(ctx, cx, cy, "Тотемы (RP):", cfg.selectedTotemRp);
            cy += 34;
            ctx.drawTextWithShadow(this.textRenderer, Text.literal("§7Нажмите на категорию для переключения"), cx, cy, 0xFFCBD5E1);
        }

        super.render(ctx, mouseX, mouseY, delta);
    }

    private void drawToggle(DrawContext ctx, int x, int y, int w, String label, boolean on) {
        ctx.fill(x, y, x + w, y + 24, 0x33FFFFFF);
        ctx.drawTextWithShadow(this.textRenderer, Text.literal(label), x + 8, y + 8, 0xFFFFFFFF);
        ctx.drawTextWithShadow(this.textRenderer, Text.literal(on ? "§aON" : "§cOFF"), x + w - 28, y + 8, 0xFFFFFFFF);
    }

    private void drawInfoRow(DrawContext ctx, int x, int y, String title, String value) {
        ctx.fill(x, y, x + 310, y + 26, 0x33FFFFFF);
        ctx.drawTextWithShadow(this.textRenderer, Text.literal("§d" + title + " §f" + value), x + 8, y + 9, 0xFFFFFFFF);
    }

    private void drawBorder(DrawContext ctx, int x, int y, int w, int h, int color) {
        ctx.fill(x, y, x + w, y + 1, color);
        ctx.fill(x, y + h - 1, x + w, y + h, color);
        ctx.fill(x, y, x + 1, y + h, color);
        ctx.fill(x + w - 1, y, x + w, y + h, color);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int pw = Math.min(480, this.width - 40);
        int ph = Math.min(300, this.height - 40);
        int px = (this.width - pw) / 2;
        int py = (this.height - ph) / 2;
        int sw = 112;

        // Sidebar clicks
        for (int i = 0; i < TABS.length; i++) {
            int ty = py + 48 + i * 28;
            if (mouseX >= px + 10 && mouseX <= px + sw - 6 && mouseY >= ty && mouseY <= ty + 22) {
                activeTab = i;
                return true;
            }
        }

        int cx = px + sw + 16;
        int cy = py + 40;
        NikarhoConfig cfg = NikarhoClient.CONFIG;
        MinecraftClient mc = MinecraftClient.getInstance();

        if (activeTab == 0 || activeTab == 1) {
            if (hit(mouseX, mouseY, cx, cy, pw - sw - 34, 24)) { cfg.triggerBotEnabled = !cfg.triggerBotEnabled; cfg.save(); return true; }
            if (hit(mouseX, mouseY, cx, cy + 30, pw - sw - 34, 24)) { cfg.triggerOnlyWeapons = !cfg.triggerOnlyWeapons; cfg.save(); return true; }
            if (hit(mouseX, mouseY, cx, cy + 60, pw - sw - 34, 24)) { cfg.triggerOnlyCrits = !cfg.triggerOnlyCrits; cfg.save(); return true; }
        } else if (activeTab == 2) {
            if (hit(mouseX, mouseY, cx, cy, pw - sw - 34, 24)) { cfg.espEnabled = !cfg.espEnabled; cfg.save(); return true; }
            if (hit(mouseX, mouseY, cx, cy + 30, pw - sw - 34, 24)) { cfg.showClientInfo = !cfg.showClientInfo; cfg.save(); return true; }
        } else if (activeTab == 3) {
            if (hit(mouseX, mouseY, cx, cy, pw - sw - 34, 24)) {
                cfg.optimizationEnabled = !cfg.optimizationEnabled;
                OptimizationEngine.apply(mc, cfg);
                cfg.save();
                return true;
            }
        } else if (activeTab == 4) {
            for (int i = 0; i < OUTFITS.length; i++) {
                if (hit(mouseX, mouseY, cx, cy + i * 26, pw - sw - 34, 22)) {
                    cfg.selectedOutfit = OUTFITS[i];
                    cfg.save();
                    return true;
                }
            }
        } else if (activeTab == 5) {
            if (hit(mouseX, mouseY, cx, cy, 310, 26)) { cfg.selectedSwordRp = nextOf(SWORDS, cfg.selectedSwordRp); cfg.save(); return true; }
            if (hit(mouseX, mouseY, cx, cy + 34, 310, 26)) { cfg.selectedArmorRp = nextOf(ARMORS, cfg.selectedArmorRp); cfg.save(); return true; }
            if (hit(mouseX, mouseY, cx, cy + 68, 310, 26)) { cfg.selectedTotemRp = nextOf(TOTEMS, cfg.selectedTotemRp); cfg.save(); return true; }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    private boolean hit(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    private String nextOf(String[] arr, String current) {
        for (int i = 0; i < arr.length; i++) {
            if (arr[i].equals(current)) return arr[(i + 1) % arr.length];
        }
        return arr[0];
    }
}
