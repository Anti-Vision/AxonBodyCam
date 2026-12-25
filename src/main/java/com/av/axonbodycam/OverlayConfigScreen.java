package com.av.axonbodycam;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public final class OverlayConfigScreen extends Screen {
    private final Screen parent;
    private boolean listeningForKey;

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

        addDrawableChild(ButtonWidget.builder(keybindLabel(), button -> {
            listeningForKey = true;
            button.setMessage(Text.literal("Overlay Keybind: Press a key..."));
        }).dimensions(center - buttonWidth / 2, top + 30, buttonWidth, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.translatable("gui.done"), button -> close())
                .dimensions(center - 77, height - 38, 154, 20).build());
    }

    private static Text overlayLabel() {
        return Text.literal("Toggle Overlay: " + (OverlayConfig.isOverlayEnabled() ? "Yes" : "No"));
    }

    private static Text keybindLabel() {
        return Text.literal("Overlay Keybind: " + AxonBodyCamClient.toggleOverlayKey.getBoundKeyLocalizedText().getString());
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (listeningForKey) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                AxonBodyCamClient.toggleOverlayKey.setBoundKey(InputUtil.UNKNOWN_KEY);
            } else {
                AxonBodyCamClient.toggleOverlayKey.setBoundKey(InputUtil.fromKeyCode(keyCode, scanCode));
            }
            listeningForKey = false;
            if (client != null) client.options.write();
            clearAndInit();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (listeningForKey) {
            AxonBodyCamClient.toggleOverlayKey.setBoundKey(InputUtil.Type.MOUSE.createFromCode(button));
            listeningForKey = false;
            if (client != null) client.options.write();
            clearAndInit();
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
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
