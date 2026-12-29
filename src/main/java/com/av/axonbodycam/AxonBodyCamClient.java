package com.av.axonbodycam;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.UUID;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public final class AxonBodyCamClient implements ClientModInitializer {
    public static KeyMapping toggleOverlayKey;

    private static final Identifier LOGO =
            Identifier.fromNamespaceAndPath("axonbodycam", "textures/axonlogo.png");
    private static final Style FONT = Style.EMPTY.withFont(
            new FontDescription.Resource(Identifier.fromNamespaceAndPath("axonbodycam", "axon"))
    );
    private static final DateTimeFormatter CLOCK =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss xx", Locale.ROOT);

    private UUID playerId;
    private Component device;
    private long second = Long.MIN_VALUE;
    private Component timestamp;

    @Override
    public void onInitializeClient() {
        OverlayConfig.load();

        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("axonbodycam", "main")
        );
        toggleOverlayKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.axonbodycam.toggle_overlay",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_UNKNOWN,
                category
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleOverlayKey.consumeClick()) {
                OverlayConfig.toggleOverlay();
            }
        });

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("axonbodycam", "overlay"), graphics -> {
            Minecraft client = Minecraft.getInstance();
            if (client.player == null || client.gui.hud.isHidden() || !OverlayConfig.isOverlayEnabled()) {
                return;
            }

            UUID id = client.player.getUUID();
            if (!id.equals(playerId)) {
                playerId = id;
                UUID digest = UUID.nameUUIDFromBytes(
                        id.toString().getBytes(java.nio.charset.StandardCharsets.US_ASCII)
                );
                String digits = "00000000" + Long.toUnsignedString(digest.getLeastSignificantBits(), 36);
                String serial = "X" + digits.substring(digits.length() - 8).toUpperCase(Locale.ROOT);
                device = Component.literal("AXON BODY 4 " + serial).withStyle(FONT);
            }

            long now = System.currentTimeMillis() / 1000;
            if (now != second) {
                second = now;
                timestamp = Component.literal(CLOCK.format(ZonedDateTime.now())).withStyle(FONT);
            }

            int logoX = client.getWindow().getGuiScaledWidth() - 38;
            graphics.blit(LOGO, logoX, 6, logoX + 32, 38, 0f, 1f, 0f, 1f);

            int x = logoX - Math.max(client.font.width(timestamp), client.font.width(device)) + 3;
            graphics.text(client.font, timestamp, x, 13, 0xFFFFFFFF, false);
            graphics.text(client.font, device, x, 23, 0xFFFFFFFF, false);
        });
    }
}
