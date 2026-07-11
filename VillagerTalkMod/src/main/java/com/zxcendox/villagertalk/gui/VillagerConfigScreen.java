package com.zxcendox.villagertalk.gui;

import com.zxcendox.villagertalk.config.ModConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class VillagerConfigScreen extends Screen {
    private static final int WIDTH = 320;
    private static final int HEIGHT = 240;
    private int dialogRadius;
    private int textDisplaySeconds;
    private boolean enableTrust;
    private boolean enableFollowing;
    private boolean enableTrading;
    private boolean enableStories;
    
    public VillagerConfigScreen() {
        super(Component.literal("Настройки VillagerTalk"));
        this.dialogRadius = ModConfig.DIALOG_RADIUS.get();
        this.textDisplaySeconds = ModConfig.TEXT_DISPLAY_SECONDS.get();
        this.enableTrust = ModConfig.ENABLE_TRUST.get();
        this.enableFollowing = ModConfig.ENABLE_FOLLOWING.get();
        this.enableTrading = ModConfig.ENABLE_TRADING.get();
        this.enableStories = ModConfig.ENABLE_STORIES.get();
    }
    
    @Override
    protected void init() {
        int cx = width / 2;
        int cy = height / 2;
        int y = cy - 70;
        
        addRenderableWidget(Button.builder(Component.literal("Настройки VillagerTalk"), btn -> {})
            .bounds(cx - 80, cy - 95, 160, 20).build());
        
        addRenderableWidget(Button.builder(Component.literal("Радиус: " + dialogRadius), btn -> {})
            .bounds(cx - 120, y, 100, 18).build());
        addRenderableWidget(Button.builder(Component.literal("➖"), btn -> {
            if (dialogRadius > 1) { dialogRadius--; ModConfig.DIALOG_RADIUS.set(dialogRadius); ModConfig.SPEC.save(); rebuildWidgets(); }
        }).bounds(cx - 130, y, 12, 18).build());
        addRenderableWidget(Button.builder(Component.literal("➕"), btn -> {
            if (dialogRadius < 20) { dialogRadius++; ModConfig.DIALOG_RADIUS.set(dialogRadius); ModConfig.SPEC.save(); rebuildWidgets(); }
        }).bounds(cx + 20, y, 12, 18).build());
        y += 24;
        
        addRenderableWidget(Button.builder(Component.literal("Время: " + textDisplaySeconds + "с"), btn -> {})
            .bounds(cx - 120, y, 100, 18).build());
        addRenderableWidget(Button.builder(Component.literal("➖"), btn -> {
            if (textDisplaySeconds > 1) { textDisplaySeconds--; ModConfig.TEXT_DISPLAY_SECONDS.set(textDisplaySeconds); ModConfig.SPEC.save(); rebuildWidgets(); }
        }).bounds(cx - 130, y, 12, 18).build());
        addRenderableWidget(Button.builder(Component.literal("➕"), btn -> {
            if (textDisplaySeconds < 30) { textDisplaySeconds++; ModConfig.TEXT_DISPLAY_SECONDS.set(textDisplaySeconds); ModConfig.SPEC.save(); rebuildWidgets(); }
        }).bounds(cx + 20, y, 12, 18).build());
        y += 24;
        
        addRenderableWidget(CycleButton.onOffBuilder(enableTrust).displayOnlyValue()
            .create(cx - 120, y, 100, 18, Component.literal("Доверие: " + (enableTrust ? "Вкл" : "Выкл")),
                (btn, val) -> { enableTrust = val; ModConfig.ENABLE_TRUST.set(val); ModConfig.SPEC.save(); }));
        y += 24;
        addRenderableWidget(CycleButton.onOffBuilder(enableFollowing).displayOnlyValue()
            .create(cx - 120, y, 100, 18, Component.literal("Следование: " + (enableFollowing ? "Вкл" : "Выкл")),
                (btn, val) -> { enableFollowing = val; ModConfig.ENABLE_FOLLOWING.set(val); ModConfig.SPEC.save(); }));
        y += 24;
        addRenderableWidget(CycleButton.onOffBuilder(enableTrading).displayOnlyValue()
            .create(cx - 120, y, 100, 18, Component.literal("Торговля: " + (enableTrading ? "Вкл" : "Выкл")),
                (btn, val) -> { enableTrading = val; ModConfig.ENABLE_TRADING.set(val); ModConfig.SPEC.save(); }));
        y += 24;
        addRenderableWidget(CycleButton.onOffBuilder(enableStories).displayOnlyValue()
            .create(cx - 120, y, 100, 18, Component.literal("Истории: " + (enableStories ? "Вкл" : "Выкл")),
                (btn, val) -> { enableStories = val; ModConfig.ENABLE_STORIES.set(val); ModConfig.SPEC.save(); }));
        y += 30;
        
        addRenderableWidget(Button.builder(Component.literal("Закрыть"), btn -> onClose())
            .bounds(cx - 30, y, 60, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Сброс"), btn -> {
            dialogRadius = 5; textDisplaySeconds = 4; enableTrust = true; enableFollowing = true; enableTrading = true; enableStories = true;
            ModConfig.DIALOG_RADIUS.set(dialogRadius); ModConfig.TEXT_DISPLAY_SECONDS.set(textDisplaySeconds);
            ModConfig.ENABLE_TRUST.set(enableTrust); ModConfig.ENABLE_FOLLOWING.set(enableFollowing);
            ModConfig.ENABLE_TRADING.set(enableTrading); ModConfig.ENABLE_STORIES.set(enableStories);
            ModConfig.SPEC.save(); rebuildWidgets();
        }).bounds(cx - 100, y, 60, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Применить"), btn -> {
            ModConfig.DIALOG_RADIUS.set(dialogRadius); ModConfig.TEXT_DISPLAY_SECONDS.set(textDisplaySeconds);
            ModConfig.ENABLE_TRUST.set(enableTrust); ModConfig.ENABLE_FOLLOWING.set(enableFollowing);
            ModConfig.ENABLE_TRADING.set(enableTrading); ModConfig.ENABLE_STORIES.set(enableStories);
            ModConfig.SPEC.save();
        }).bounds(cx + 40, y, 60, 20).build());
    }
    
    private void rebuildWidgets() { clearWidgets(); init(); }
    @Override
    public boolean isPauseScreen() { return false; }
    @Override
    public void onClose() { applySettings(); Minecraft.getInstance().setScreen(null); }
    private void applySettings() { ModConfig.DIALOG_RADIUS.set(dialogRadius); ModConfig.TEXT_DISPLAY_SECONDS.set(textDisplaySeconds); ModConfig.ENABLE_TRUST.set(enableTrust); ModConfig.ENABLE_FOLLOWING.set(enableFollowing); ModConfig.ENABLE_TRADING.set(enableTrading); ModConfig.ENABLE_STORIES.set(enableStories); ModConfig.SPEC.save(); }
    
    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        int cx = width/2, cy = height/2;
        renderBackground(g);
        g.fill(cx - WIDTH/2, cy - HEIGHT/2, cx + WIDTH/2, cy + HEIGHT/2, 0xCC000000);
        g.fill(cx - WIDTH/2 + 1, cy - HEIGHT/2 + 1, cx + WIDTH/2 - 1, cy + HEIGHT/2 - 1, 0xCC444444);
        g.drawCenteredString(font, "Настройки VillagerTalk", cx, cy - 105, 0xFFFF55);
        g.drawCenteredString(font, "ALT + O", cx, cy - 90, 0xAAAAAA);
        super.render(g, mx, my, pt);
    }
}