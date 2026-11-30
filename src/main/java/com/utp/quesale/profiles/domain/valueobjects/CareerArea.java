package com.utp.quesale.profiles.domain.valueobjects;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public enum CareerArea {
    HEALTH("Salud", List.of("medicina", "enfermeria", "psicologia", "nutricion", "obstetricia", "odontologia",
            "estomatologia", "farmacia", "tecnologia medica", "terapia", "biologia")),
    TECHNOLOGY("Tecnología", List.of("sistemas", "software", "computacion", "informatica", "computadoras",
            "ciencia de datos", "ciberseguridad", "inteligencia artificial", "telecomunicaciones", "electronica")),
    ENGINEERING("Ingeniería", List.of("ingenieria civil", "ingenieria industrial", "mecanica", "electrica",
            "mecatronica", "minas", "ambiental", "quimica", "agroindustrial", "ingenieria")),
    BUSINESS("Negocios", List.of("administracion", "contabilidad", "economia", "marketing", "finanzas",
            "negocios", "turismo", "hoteleria", "gastronomia", "recursos humanos")),
    LAW_AND_SOCIAL("Derecho y sociales", List.of("derecho", "ciencia politica", "relaciones internacionales",
            "educacion", "trabajo social", "sociologia", "antropologia", "historia", "filosofia")),
    DESIGN_AND_COMMUNICATION("Diseño y comunicación", List.of("comunicacion", "periodismo", "publicidad", "diseno",
            "arquitectura", "arte", "musica", "cine"));

    private final String label;
    private final List<String> keywords;

    CareerArea(String label, List<String> keywords) {
        this.label = label;
        this.keywords = keywords;
    }

    public String label() {
        return label;
    }

    public static Optional<CareerArea> of(String career) {
        if (career == null || career.isBlank()) return Optional.empty();
        String normalized = normalize(career);
        for (CareerArea area : values())
            for (String keyword : area.keywords)
                if (normalized.contains(keyword)) return Optional.of(area);
        return Optional.empty();
    }

    static String normalize(String value) {
        return Normalizer.normalize(value, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("\\s+", " ")
                .strip();
    }
}
