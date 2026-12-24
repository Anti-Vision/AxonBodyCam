package com.antivision.bodycam;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;

import java.nio.ByteBuffer;
import java.security.MessageDigest;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public final class BodyCamClient implements ClientModInitializer {
    private static final Identifier LOGO = Identifier.fromNamespaceAndPath("bodycammod", "textures/axonlogo.png");
    private static final Identifier BODYCAM_FONT = Identifier.fromNamespaceAndPath("bodycammod", "axon");
    private static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final char[] SERIAL_ALPHABET = "0123456789ABCDEFGHJKMNPQRSTVWXYZ".toCharArray();

    @Override
    public void onInitializeClient() {
        HudRenderCallback.EVENT.register((graphics, tickCounter) -> renderOverlay(graphics));
    }

    private static void renderOverlay(GuiGraphics graphics) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) return;

        int logoX = minecraft.getWindow().getGuiScaledWidth() - 32 - 6;
        int logoY = 6;
        minecraft.getResourceManager().getResource(LOGO).ifPresent(resource -> {
            try {
                graphics.blit(LOGO, logoX, logoY, 0, 0, 32, 32, 32, 32);
            } catch (RuntimeException ignored) {
                // Keep the text overlay available if a resource pack overrides the logo incorrectly.
            }
        });

        String timestamp = LocalDateTime.now().format(DATE_TIME_FORMAT);
        String offset = ZoneId.systemDefault().getRules().getOffset(Instant.now()).toString().replace(":", "");
        String timeLine = timestamp + " " + offset;
        String serialLine = "AXON BODY 4 " + serialFor(minecraft.player.getUUID());

        Style fontStyle = Style.EMPTY.withFont(new FontDescription.Resource(BODYCAM_FONT));
        Component timeText = Component.literal(timeLine).setStyle(fontStyle);
        Component serialText = Component.literal(serialLine).setStyle(fontStyle);
        int timeWidth = minecraft.font.width(timeText);
        int serialWidth = minecraft.font.width(serialText);
        int textX = logoX - Math.max(timeWidth, serialWidth) + 3;
        int textY = logoY + 16 - 9;

        graphics.drawString(minecraft.font, timeText, textX, textY, 0xFFFFFF, false);
        graphics.drawString(minecraft.font, serialText, textX, textY + 10, 0xFFFFFF, false);
    }

    /** Returns a stable nine-character device serial derived from the player's UUID. */
    static String serialFor(UUID uuid) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            ByteBuffer input = ByteBuffer.allocate(16)
                    .putLong(uuid.getMostSignificantBits())
                    .putLong(uuid.getLeastSignificantBits());
            byte[] hash = digest.digest(input.array());

            StringBuilder serial = new StringBuilder("X");
            int buffer = 0;
            int bits = 0;
            for (byte value : hash) {
                buffer = (buffer << 8) | (value & 0xFF);
                bits += 8;
                while (bits >= 5 && serial.length() < 9) {
                    bits -= 5;
                    serial.append(SERIAL_ALPHABET[(buffer >>> bits) & 31]);
                }
                if (serial.length() == 9) break;
            }
            return serial.toString();
        } catch (Exception exception) {
            throw new IllegalStateException("Could not derive the body-camera serial from the player UUID", exception);
        }
    }
}
