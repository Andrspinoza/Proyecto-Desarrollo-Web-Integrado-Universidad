package com.utp.quesale.marketplace.domain.services;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public final class ProhibitedContentPolicy {
    private static final List<String> TERMS = List.of(
            "droga", "drogas", "marihuana", "cocaina", "pistola", "arma de fuego", "armas de fuego", "vape", "vapes",
            "porno", "sexo", "escort", "casino", "apuesta", "apuestas", "plagio", "examen resuelto",
            "examenes resueltos", "hago tu tesis", "hago tu tarea", "hago tus tareas", "tesis hecha", "tesis hechas");

    private ProhibitedContentPolicy() {
    }

    public static boolean isProhibited(String... texts) {
        String joined = normalize(String.join(" ", Arrays.stream(texts).map(t -> t == null ? "" : t).toList()));
        Set<String> tokens = Arrays.stream(joined.split(" ")).collect(Collectors.toSet());
        for (String term : TERMS) {
            if (term.contains(" ") ? (" " + joined + " ").contains(" " + term + " ") : tokens.contains(term)) return true;
        }
        return false;
    }

    public static String normalize(String text) {
        String plain = Normalizer.normalize(text.toLowerCase(), Normalizer.Form.NFD).replaceAll("\\p{M}+", "");
        return plain.replaceAll("[^a-z0-9]+", " ").trim();
    }
}
