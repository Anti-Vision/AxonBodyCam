package com.av.axonbodycam;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Stores the player's overlay visibility preference. */
public final class OverlayConfig {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("axonbodycam.properties");
    private static boolean overlayEnabled = true;

    private OverlayConfig() {}

    public static void load() {
        Properties properties = new Properties();
        if (Files.isRegularFile(FILE)) {
            try (Reader reader = Files.newBufferedReader(FILE)) {
                properties.load(reader);
                overlayEnabled = Boolean.parseBoolean(properties.getProperty("overlayEnabled", "true"));
            } catch (IOException exception) {
                System.err.println("[Axon BodyCam] Could not load config: " + exception.getMessage());
            }
        }
    }

    public static boolean isOverlayEnabled() {
        return overlayEnabled;
    }

    public static void setOverlayEnabled(boolean enabled) {
        overlayEnabled = enabled;
        save();
    }

    public static void toggleOverlay() {
        setOverlayEnabled(!overlayEnabled);
    }

    private static void save() {
        Properties properties = new Properties();
        properties.setProperty("overlayEnabled", Boolean.toString(overlayEnabled));
        try {
            Files.createDirectories(FILE.getParent());
            try (Writer writer = Files.newBufferedWriter(FILE)) {
                properties.store(writer, "Axon BodyCam settings");
            }
        } catch (IOException exception) {
            System.err.println("[Axon BodyCam] Could not save config: " + exception.getMessage());
        }
    }
}
