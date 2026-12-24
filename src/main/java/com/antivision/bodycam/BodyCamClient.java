package com.antivision.bodycam;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public final class BodyCamClient implements ClientModInitializer {
    private static final Identifier HUD_ID =
            Identifier.fromNamespaceAndPath("bodycammod", "bodycam_overlay");
    private static final DateTimeFormatter DATE_TIME =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss xx");

    @Override
    public void onInitializeClient() {
        HudElementRegistry.addLast(HUD_ID, BodyCamClient::render);
    }

    private static void render(GuiGraphics graphics, net.minecraft.client.DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.options.hideGui) {
            return;
        }

        String timestamp = ZonedDateTime.ofInstant(Instant.now(), ZoneId.systemDefault())
                .format(DATE_TIME);
        String serial = SerialNumber.fromUuid(minecraft.player.getUUID());
        String deviceLine = "AXON BODY 4 " + serial;

        int screenWidth = minecraft.getWindow().getGuiScaledWidth();
        int right = screenWidth - 8;
        int textWidth = Math.max(minecraft.font.width(timestamp), minecraft.font.width(deviceLine));
        int left = right - textWidth - 12;

        // Subtle translucent bodycam status panel.
        graphics.fill(left - 5, 5, right + 3, 35, 0x66000000);
        graphics.fill(right - 2, 9, right + 1, 12, 0xFFFF3030);

        graphics.drawString(minecraft.font, Component.literal(timestamp),
                left, 10, 0xFFFFFFFF, false);
        graphics.drawString(minecraft.font, Component.literal(deviceLine),
                left, 22, 0xFFFFFFFF, false);
    }
}
