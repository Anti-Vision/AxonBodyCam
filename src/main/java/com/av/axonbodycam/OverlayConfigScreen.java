package com.av.axonbodycam;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.option.KeybindsScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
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
        int buttonWidth = 220;
        int top = 70;

        addDrawableChild(ButtonWidget.builder(overlayLabel(), button -> {
            OverlayConfig.toggleOverlay();
            button.setMessage(overlayLabel());
        }).dimensions(center - buttonWidth / 2, top, buttonWidth, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Overlay Keybind: " +
                AxonBodyCamClient.toggleOverlayKey.getBoundKeyLocalizedText().getString()), button -> {
            if (client != null) client.setScreen(new KeybindsScreen(this, client.options));
        }).dimensions(center - buttonWidth / 2, top + 30, buttonWidth, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.translatable("gui.done"), button -> close())
                .dimensions(center - 77, height - 38, 154, 20).build());
    }

    private static Text overlayLabel() {
        return Text.literal("Toggle Overlay: " + (OverlayConfig.isOverlayEnabled() ? "Yes" : "No"));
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
