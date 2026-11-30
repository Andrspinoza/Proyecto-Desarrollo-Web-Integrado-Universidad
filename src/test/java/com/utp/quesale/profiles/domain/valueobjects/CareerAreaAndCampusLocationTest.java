package com.utp.quesale.profiles.domain.valueobjects;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CareerAreaAndCampusLocationTest {

    @ParameterizedTest
    @CsvSource({
            "Medicina, HEALTH", "Enfermería, HEALTH", "Psicología, HEALTH",
            "Ingeniería de Sistemas, TECHNOLOGY", "Ingeniería de Software, TECHNOLOGY", "Ciencias de la Computación, TECHNOLOGY",
            "Ingeniería Civil, ENGINEERING", "Ingeniería Industrial, ENGINEERING",
            "Administración, BUSINESS", "Contabilidad, BUSINESS", "Economía, BUSINESS", "Marketing, BUSINESS", "Turismo, BUSINESS",
            "Derecho, LAW_AND_SOCIAL", "Educación, LAW_AND_SOCIAL",
            "Comunicaciones, DESIGN_AND_COMMUNICATION", "Diseño Gráfico, DESIGN_AND_COMMUNICATION", "Arquitectura, DESIGN_AND_COMMUNICATION"
    })
    void everyCareerOfTheCatalogHasAnArea(String career, CareerArea expected) {
        assertEquals(expected, CareerArea.of(career).orElseThrow());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"Carrera inventada"})
    void unknownCareersHaveNoArea(String career) {
        assertTrue(CareerArea.of(career).isEmpty());
    }

    @Test
    void campusesAreGroupedByZoneAndCity() {
        assertEquals(new CampusLocation("Lima Norte", "Lima"), CampusLocation.of("los olivos").orElseThrow());
        assertEquals(new CampusLocation("Lima Moderna", "Lima"), CampusLocation.of("Santiago de Surco").orElseThrow());
        assertEquals(new CampusLocation("Trujillo", "Trujillo"), CampusLocation.of("Trujillo").orElseThrow());
        assertTrue(CampusLocation.of("Ciudad Universitaria").isEmpty());
        assertTrue(CampusLocation.isAmbiguous("Ciudad Universitaria"));
        assertFalse(CampusLocation.isAmbiguous("Lima Centro"));
    }
}
