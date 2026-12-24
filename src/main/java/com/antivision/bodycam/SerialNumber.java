package com.antivision.bodycam;

import java.nio.ByteBuffer;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.UUID;

/**
 * Creates a stable device identifier from a Minecraft account UUID.
 * Usernames are deliberately not used because they can change.
 */
public final class SerialNumber {
    private static final char[] ALPHABET = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ".toCharArray();

    private SerialNumber() {
    }

    public static String fromUuid(UUID uuid) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(ByteBuffer.allocate(16)
                    .putLong(uuid.getMostSignificantBits())
                    .putLong(uuid.getLeastSignificantBits())
                    .array());

            long value = 0;
            for (int i = 0; i < 6; i++) {
                value = (value << 8) | (hash[i] & 0xffL);
            }
            value &= (1L << 45) - 1;

            char[] serial = new char[9];
            for (int i = serial.length - 1; i >= 0; i--) {
                serial[i] = ALPHABET[(int) (value % ALPHABET.length)];
                value /= ALPHABET.length;
            }
            return new String(serial);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable", exception);
        }
    }
}
