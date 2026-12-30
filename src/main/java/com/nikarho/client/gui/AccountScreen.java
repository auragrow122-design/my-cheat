package com.nikarho.client.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

public class AccountScreen extends Screen {
    private final Screen parent;
    private TextFieldWidget nameField;
    private static final List<String> SAVED_ACCOUNTS = new ArrayList<>(List.of("NIKARHO_Main", "WinterPvP"));
    private static final String[] SERVERS = {"mc.funtime.su", "mc.reallyworld.ru", "mc.holyworld.ru"};
    private static int serverIndex = 0;
    private static String activeName = "NIKARHO_Main";

    public AccountScreen(Screen parent) {
        super(Text.literal("Akkaunt"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        this.nameField = new TextFieldWidget(this.textRenderer, cx - 100, 68, 200, 20, Text.literal("Ism"));
        this.nameField.setMaxLength(16);
        this.nameField.setText(activeName);
        this.addDrawableChild(this.nameField);

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Tanlash"), b -> {
            String n = this.nameField.getText().trim();
            if (n.length() >= 3) {
                activeName = n;
                if (!SAVED_ACCOUNTS.contains(n)) SAVED_ACCOUNTS.add(n);
            }
        }).dimensions(cx - 100, 96, 96, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("IP almashtirish"), b -> {
            serverIndex = (serverIndex + 1) % SERVERS.length;
        }).dimensions(cx + 4, 96, 96, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Orqaga"), b -> {
            if (this.client != null) this.client.setScreen(this.parent);
        }).dimensions(cx - 100, this.height - 34, 200, 20).build());
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        // Silky white pearl overlay
        ctx.fillGradient(0, 0, this.width, this.height, 0xF0F8FAFC, 0xF0E2E8F0);
        ctx.drawCenteredTextWithShadow(this.textRenderer, Text.literal("NIKARHO — Akkaunt & IP"), this.width / 2, 24, 0xFF0F172A);
        ctx.drawCenteredTextWithShadow(this.textRenderer, Text.literal("Faol: " + activeName + "  |  Server: " + SERVERS[serverIndex]), this.width / 2, 42, 0xFF334155);

        int y = 132;
        for (String acc : SAVED_ACCOUNTS) {
            ctx.fill(this.width / 2 - 100, y, this.width / 2 + 100, y + 20, acc.equals(activeName) ? 0xFF0F172A : 0xFFFFFFFF);
            ctx.drawTextWithShadow(this.textRenderer, Text.literal(acc), this.width / 2 - 92, y + 6, acc.equals(activeName) ? 0xFFFFFFFF : 0xFF0F172A);
            y += 24;
        }
        super.render(ctx, mouseX, mouseY, delta);
    }
}
