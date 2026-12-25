package com.av.axonbodycam;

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
        int top = height / 2 - 65;

        addDrawableChild(ButtonWidget.builder(toggleLabel(), button -> {
            OverlayConfig.toggleOverlay();
            button.setMessage(toggleLabel());
        }).dimensions(center - 100, top, 200, 20).build());

        addDrawableChild(ButtonWidget.builder(
                Text.literal("Website"),
                button -> net.minecraft.util.Util.getOperatingSystem().open("https://modrinth.com/mod/axonbodycam")
        ).dimensions(center - 100, top + 28, 200, 20).build());

        addDrawableChild(ButtonWidget.builder(
                Text.literal("Issues"),
                button -> net.minecraft.util.Util.getOperatingSystem().open("https://github.com/Anti-Vision/AxonBodyCam/issues")
        ).dimensions(center - 100, top + 52, 200, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.translatable("gui.done"), button -> close())
                .dimensions(center - 100, top + 84, 200, 20).build());
    }

    private static Text toggleLabel() {
        return Text.literal("Overlay: " + (OverlayConfig.isOverlayEnabled() ? "ON" : "OFF"));
    }

    @Override
    public void close() {
        if (client != null) client.setScreen(parent);
    }

    @Override
    public void render(net.minecraft.client.gui.DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("Credits"), width / 2, height / 2 + 42, 0xFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("Anti-Vision"), width / 2, height / 2 + 56, 0xFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("L4ZZ1"), width / 2, height / 2 + 70, 0xAAAAAA);
    }
}