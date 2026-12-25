package com.av.axonbodycam;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class OverlayConfigScreen extends Screen {
    private final Screen parent;

    public OverlayConfigScreen(Screen parent) {
        super(Text.literal("Axon BodyCam Settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int center = width / 2;
        int buttonWidth = Math.min(220, (width - 48) / 2);
        int gap = 12;
        int left = center - buttonWidth - gap / 2;
        int right = center + gap / 2;
        int top = Math.max(90, height / 2 - 35);

        addDrawableChild(ButtonWidget.builder(overlayLabel(), button -> {
            OverlayConfig.toggleOverlay();
            button.setMessage(overlayLabel());
        }).dimensions(left, top, buttonWidth, 24).build());

        addDrawableChild(ButtonWidget.builder(cameraModeLabel(), button -> {
            OverlayConfig.toggleCameraMode();
            button.setMessage(cameraModeLabel());
        }).dimensions(right, top, buttonWidth, 24).build());

        addDrawableChild(ButtonWidget.builder(Text.translatable("gui.done"), button -> close())
                .dimensions(center - 110, height - 58, 220, 24).build());
    }

    private static Text overlayLabel() {
        return Text.literal("Overlay: " + (OverlayConfig.isOverlayEnabled() ? "ON" : "OFF"));
    }

    private static Text cameraModeLabel() {
        return Text.literal("Camera Mode: " + OverlayConfig.getCameraMode());
    }

    @Override
    public void close() {
        if (client != null) client.setScreen(parent);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.fill(0, 0, width, 54, 0x66000000);
        context.fill(0, 53, width, 55, 0xFF202020);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 20, 0xFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer,
                Text.literal("Axon BodyCam Settings"), width / 2, 69, 0xAAAAAA);
    }
}