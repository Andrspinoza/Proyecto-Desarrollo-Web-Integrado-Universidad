package com.utp.quesale.academics.domain.services;

import com.utp.quesale.academics.domain.exceptions.UnsafeAcademicTextException;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public final class AcademicTextPolicy {
    private static final List<String> BANNED_WORDS = List.of(
            "puta", "puto", "putas", "putos", "zorra", "perra", "maricon", "marica", "mierda", "conchatumadre",
            "ctm", "csm", "huevon", "cojudo", "cojuda", "idiota", "imbecil", "estupido", "estupida", "retrasado",
            "retrasada", "subnormal", "violador", "acosador", "acosadora");
    private static final List<String> BANNED_PHRASES = List.of("examen resuelto", "examenes resueltos", "hago tu tarea",
            "hago tu tesis", "vendo respuestas");
    private static final Pattern LONG_NUMBER = Pattern.compile("\\d[\\d\\s.-]{6,}\\d");
    private static final Pattern CONTACT = Pattern.compile("@|https?|www\\.|wa\\.me|t\\.me", Pattern.CASE_INSENSITIVE);

    private AcademicTextPolicy() {
    }

    public static void check(String... texts) {
        String joined = String.join(" ", Arrays.stream(texts).map(t -> t == null ? "" : t).toList());
        if (CONTACT.matcher(joined).find()) throw new UnsafeAcademicTextException("Do not share links, emails or accounts");
        if (LONG_NUMBER.matcher(joined).find()) throw new UnsafeAcademicTextException("Do not share phone or document numbers");
        String normalized = normalize(joined);
        Set<String> tokens = Arrays.stream(normalized.split(" ")).collect(Collectors.toSet());
        for (String word : BANNED_WORDS)
            if (tokens.contains(word)) throw new UnsafeAcademicTextException("This text has words that are not allowed");
        for (String phrase : BANNED_PHRASES)
            if ((" " + normalized + " ").contains(" " + phrase + " ")) throw new UnsafeAcademicTextException("Selling solved work is not allowed");
    }

    public static String normalize(String text) {
        String plain = Normalizer.normalize(text.toLowerCase(), Normalizer.Form.NFD).replaceAll("\\p{M}+", "");
        return plain.replaceAll("[^a-z0-9]+", " ").trim();
    }
}
