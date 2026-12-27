package com.av.axonbodycam;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class OverlayConfigScreen extends Screen {
    private final Screen parent;
    private ButtonWidget toggleButton;

    public OverlayConfigScreen(Screen parent) {
        super(Text.literal("Axon BodyCam Settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        toggleButton = addDrawableChild(ButtonWidget.builder(toggleLabel(), button -> {
            OverlayConfig.toggleOverlay();
            button.setMessage(toggleLabel());
        }).dimensions(width / 2 - 100, height / 2 - 10, 200, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.translatable("gui.done"), button -> close())
                .dimensions(width / 2 - 100, height / 2 + 20, 200, 20).build());
    }

    private static Text toggleLabel() {
        return Text.literal("Overlay: " + (OverlayConfig.isOverlayEnabled() ? "ON" : "OFF"));
    }

    @Override
    public void close() {
        if (client != null) client.setScreen(parent);
    }
}
