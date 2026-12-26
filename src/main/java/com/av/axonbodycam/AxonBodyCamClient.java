package com.av.axonbodycam;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.UUID;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

public final class AxonBodyCamClient implements ClientModInitializer {
    public static KeyBinding toggleOverlayKey;
    private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss xx", Locale.ROOT);
    private UUID playerId;
    private Text device;
    private long second = Long.MIN_VALUE;
    private Text timestamp;

    @Override
    public void onInitializeClient() {
        OverlayConfig.load();
        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of("axonbodycam", "main"));
        toggleOverlayKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.axonbodycam.toggle_overlay", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN, category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleOverlayKey.wasPressed()) OverlayConfig.toggleOverlay();
        });

        HudElementRegistry.addLast(Identifier.of("axonbodycam", "overlay"), (context, tickCounter) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null || client.options.hudHidden || !OverlayConfig.isOverlayEnabled()) return;
            UUID id = client.player.getUuid();
            if (!id.equals(playerId)) {
                playerId = id;
                UUID digest = UUID.nameUUIDFromBytes(id.toString().getBytes(java.nio.charset.StandardCharsets.US_ASCII));
                String digits = "00000000" + Long.toUnsignedString(digest.getLeastSignificantBits(), 36);
                String serial = "X" + digits.substring(digits.length() - 8).toUpperCase(Locale.ROOT);
                device = Text.literal("AXON BODY 4 " + serial);
            }
            long now = System.currentTimeMillis() / 1000;
            if (now != second) {
                second = now;
                timestamp = Text.literal(CLOCK.format(ZonedDateTime.now()));
            }

            int logoX = context.getScaledWindowWidth() - 38;
            // Draw the bodycam mark directly so it never depends on missing texture/font assets.
            context.fill(logoX + 8, 5, logoX + 25, 34, 0xFFE7EAED);
            context.fill(logoX + 5, 9, logoX + 28, 27, 0xFFE7EAED);
            context.fill(logoX + 10, 11, logoX + 23, 24, 0xFF202A35);
            context.fill(logoX + 13, 14, logoX + 20, 21, 0xFF75B9D8);
            context.fill(logoX + 23, 5, logoX + 28, 10, 0xFFE53935);

            var renderer = client.textRenderer;
            int x = logoX - Math.max(renderer.getWidth(timestamp), renderer.getWidth(device)) + 1;
            context.drawTextWithShadow(renderer, timestamp, x, 12, 0xFFFFFFFF);
            context.drawTextWithShadow(renderer, device, x, 23, 0xFFFFFFFF);
        });
    }
}
