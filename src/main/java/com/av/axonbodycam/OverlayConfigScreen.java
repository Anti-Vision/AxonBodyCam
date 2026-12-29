package com.av.axonbodycam;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class OverlayConfigScreen extends Screen {
    private final Screen parent;

    public OverlayConfigScreen(Screen parent) {
        super(Component.literal("Axon BodyCam Settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        addRenderableWidget(Button.builder(toggleLabel(), button -> {
            OverlayConfig.toggleOverlay();
            button.setMessage(toggleLabel());
        }).bounds(width / 2 - 100, height / 2 - 10, 200, 20).build());

        addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> onClose())
                .bounds(width / 2 - 100, height / 2 + 20, 200, 20).build());
    }

    private static Component toggleLabel() {
        return Component.literal("Overlay: " + (OverlayConfig.isOverlayEnabled() ? "ON" : "OFF"));
    }

    @Override
    public void onClose() {
        if (minecraft != null) {
            minecraft.setScreen(parent);
        }
    }
}
