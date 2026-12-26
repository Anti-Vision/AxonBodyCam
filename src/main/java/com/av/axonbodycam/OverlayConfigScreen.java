package com.av.axonbodycam;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.option.KeybindsScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;

public final class OverlayConfigScreen extends Screen {
    private final Screen parent;

    public OverlayConfigScreen(Screen parent) {
        super(Text.literal("Axon BodyCam Options"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int center = width / 2;
        int buttonWidth = Math.min(330, width - 32);
        int left = center - buttonWidth / 2;
        int top = 62;

        addDrawableChild(ButtonWidget.builder(overlayLabel(), button -> {
            OverlayConfig.toggleOverlay();
            button.setMessage(overlayLabel());
        }).dimensions(left, top, buttonWidth, 20).build());

        addDrawableChild(ButtonWidget.builder(keybindLabel(), button -> {
            if (client != null) {
                client.setScreen(new KeybindsScreen(this, client.options));
            }
        }).dimensions(left, top + 28, buttonWidth, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.translatable("gui.done"), button -> close())
                .dimensions(center - 77, height - 38, 154, 20).build());
    }

    private static Text overlayLabel() {
        return Text.literal("Overlay: " + (OverlayConfig.isOverlayEnabled() ? "ON" : "OFF"));
    }

    private static Text keybindLabel() {
        String boundKey = AxonBodyCamClient.toggleOverlayKey.getBoundKeyLocalizedText().getString();
        String unknownKey = InputUtil.UNKNOWN_KEY.getLocalizedText().getString();
        String key = boundKey.equals(unknownKey) ? "Not Bound" : boundKey;
        return Text.literal("Toggle Overlay Keybind: " + key);
    }

    @Override
    public void close() {
        if (client != null) client.setScreen(parent);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, 52, 0x66000000);
        context.fill(0, 52, width, 53, 0xFF202020);
        context.fill(0, height - 48, width, height, 0x66000000);
        context.fill(0, height - 49, width, height - 48, 0xFF202020);
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("Axon BodyCam Options"), width / 2, 20, 0xFFFFFF);
    }
}