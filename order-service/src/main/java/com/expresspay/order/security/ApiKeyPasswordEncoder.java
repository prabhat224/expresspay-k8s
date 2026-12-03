package com.expresspay.order.security;

import org.springframework.security.crypto.password.PasswordEncoder;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

// Compares the SHA-256 of the secret the merchant sent with the stored hash.
public class ApiKeyPasswordEncoder implements PasswordEncoder {

    @Override
    public String encode(CharSequence rawPassword) {
        return HexFormat.of().formatHex(sha256(rawPassword.toString()));
    }

    @Override
    public boolean matches(CharSequence rawPassword, String storedHashHex) {
        if (storedHashHex == null || storedHashHex.length() != 64) {
            return false;
        }
        byte[] stored = HexFormat.of().parseHex(storedHashHex);
        // Constant-time comparison.
        return MessageDigest.isEqual(sha256(rawPassword.toString()), stored);
    }

    private static byte[] sha256(String value) {
        try {
            return MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable", exception);
        }
    }
}
