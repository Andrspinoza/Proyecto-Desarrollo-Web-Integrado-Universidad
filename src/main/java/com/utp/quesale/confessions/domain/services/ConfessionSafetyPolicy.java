package com.utp.quesale.confessions.domain.services;

import com.utp.quesale.confessions.domain.exceptions.UnsafeConfessionException;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public final class ConfessionSafetyPolicy {
    private static final List<String> BANNED_WORDS = List.of(
            "puta", "puto", "putas", "putos", "zorra", "perra", "maricon", "maricones", "marica", "violar", "violacion",
            "violador", "retrasado", "retrasada", "mongolo", "mongola", "cholo", "chola", "serrano", "serrana", "negro",
            "negra", "gordo", "gorda", "subnormal");
    private static final Pattern LONG_NUMBER = Pattern.compile("\\d[\\d\\s.-]{6,}\\d");
    private static final Pattern CONTACT = Pattern.compile("@|https?|www\\.|\\.com|\\.pe|\\.edu|wa\\.me|t\\.me", Pattern.CASE_INSENSITIVE);

    private ConfessionSafetyPolicy() {
    }

    public static void check(String text) {
        if (CONTACT.matcher(text).find()) throw new UnsafeConfessionException("Do not share links, emails or accounts");
        if (LONG_NUMBER.matcher(text).find()) throw new UnsafeConfessionException("Do not share phone numbers or document numbers");
        Set<String> tokens = Arrays.stream(normalize(text).split(" ")).collect(Collectors.toSet());
        for (String word : BANNED_WORDS) {
            if (tokens.contains(word)) throw new UnsafeConfessionException("This text has words that are not allowed");
        }
    }

    static String normalize(String text) {
        String plain = Normalizer.normalize(text.toLowerCase(), Normalizer.Form.NFD).replaceAll("\\p{M}+", "");
        return plain.replaceAll("[^a-z0-9]+", " ").trim();
    }
}
