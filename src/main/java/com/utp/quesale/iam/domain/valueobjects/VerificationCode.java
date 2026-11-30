package com.utp.quesale.iam.domain.valueobjects;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.HexFormat;
import java.util.Locale;
import java.util.regex.Pattern;

public final class VerificationCode {

    public static final int DIGITS = 6;
    private static final Pattern FORMAT = Pattern.compile("\\d{" + DIGITS + "}");
    private static final SecureRandom RANDOM = new SecureRandom();

    private final String raw;
    private final String hash;

    private VerificationCode(String email, String raw) {
        this.raw = raw;
        this.hash = hashOf(email, raw);
    }

    public static VerificationCode generate(String email) {
        return new VerificationCode(email, "%06d".formatted(RANDOM.nextInt(1_000_000)));
    }

    public static String hashOf(String email, String code) {
        if (email == null || email.isBlank()) throw new IllegalArgumentException("Email is required");
        if (code == null || !FORMAT.matcher(code.trim()).matches())
            throw new IllegalArgumentException("Verification code must have " + DIGITS + " digits");
        String material = email.trim().toLowerCase(Locale.ROOT) + ":" + code.trim();
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(material.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 is not available", ex);
        }
    }

    public String raw() {
        return raw;
    }

    public String hash() {
        return hash;
    }
}
