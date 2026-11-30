package com.utp.quesale.profiles.domain.valueobjects;

import java.util.Map;
import java.util.Optional;
import java.util.Set;

public record CampusLocation(String zone, String city) {

    private static final String LIMA = "Lima";

    private static final Set<String> AMBIGUOUS = Set.of("ciudad universitaria");

    private static final Map<String, CampusLocation> KNOWN = Map.ofEntries(
            Map.entry("lima centro", lima("Lima Centro")),
            Map.entry("brena", lima("Lima Centro")),
            Map.entry("casona de san marcos", lima("Lima Centro")),
            Map.entry("san fernando", lima("Lima Centro")),
            Map.entry("lima norte", lima("Lima Norte")),
            Map.entry("los olivos", lima("Lima Norte")),
            Map.entry("independencia", lima("Lima Norte")),
            Map.entry("comas", lima("Lima Norte")),
            Map.entry("ate", lima("Lima Este")),
            Map.entry("san juan de lurigancho", lima("Lima Este")),
            Map.entry("la molina", lima("Lima Este")),
            Map.entry("lima sur", lima("Lima Sur")),
            Map.entry("chorrillos", lima("Lima Sur")),
            Map.entry("villa", lima("Lima Sur")),
            Map.entry("villa el salvador", lima("Lima Sur")),
            Map.entry("monterrico", lima("Lima Moderna")),
            Map.entry("santiago de surco", lima("Lima Moderna")),
            Map.entry("barranco", lima("Lima Moderna")),
            Map.entry("san isidro", lima("Lima Moderna")),
            Map.entry("miraflores", lima("Lima Moderna")),
            Map.entry("san miguel", lima("Lima Oeste y Callao")),
            Map.entry("callao", lima("Lima Oeste y Callao")),
            Map.entry("trujillo", city("Trujillo")),
            Map.entry("valle jequetepeque", city("Trujillo")),
            Map.entry("huamachuco", city("Huamachuco")),
            Map.entry("santiago de chuco", city("Santiago de Chuco")),
            Map.entry("arequipa", city("Arequipa")),
            Map.entry("chiclayo", city("Chiclayo")),
            Map.entry("piura", city("Piura")),
            Map.entry("huancayo", city("Huancayo")),
            Map.entry("ica", city("Ica")),
            Map.entry("cusco", city("Cusco")),
            Map.entry("chimbote", city("Chimbote")),
            Map.entry("cajamarca", city("Cajamarca")),
            Map.entry("tarapoto", city("Tarapoto")),
            Map.entry("huaraz", city("Huaraz")));

    public static Optional<CampusLocation> of(String campus) {
        if (campus == null || campus.isBlank()) return Optional.empty();
        return Optional.ofNullable(KNOWN.get(CareerArea.normalize(campus)));
    }

    public static boolean isAmbiguous(String campus) {
        return campus != null && AMBIGUOUS.contains(CareerArea.normalize(campus));
    }

    private static CampusLocation lima(String zone) {
        return new CampusLocation(zone, LIMA);
    }

    private static CampusLocation city(String name) {
        return new CampusLocation(name, name);
    }
}
