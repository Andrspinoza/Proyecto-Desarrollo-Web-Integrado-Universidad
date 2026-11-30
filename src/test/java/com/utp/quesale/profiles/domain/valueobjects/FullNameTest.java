package com.utp.quesale.profiles.domain.valueobjects;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FullNameTest {
    @Test
    void trimsNamesAndPreservesCompoundNames() {
        FullName name = new FullName("  Bruno Fernando  ", "  Escobedo  ");

        assertEquals("Bruno Fernando", name.firstName());
        assertEquals("Escobedo", name.lastName());
    }

    @Test
    void acceptsSixtyCharactersInEachPart() {
        String value = "a".repeat(60);

        FullName name = new FullName(value, value);

        assertEquals(value, name.firstName());
        assertEquals(value, name.lastName());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void rejectsMissingFirstName(String value) {
        assertThrows(IllegalArgumentException.class, () -> new FullName(value, "Escobedo"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void rejectsMissingLastName(String value) {
        assertThrows(IllegalArgumentException.class, () -> new FullName("Fernando", value));
    }

    @Test
    void rejectsFirstNameLongerThanSixtyCharacters() {
        assertThrows(IllegalArgumentException.class,
                () -> new FullName("a".repeat(61), "Escobedo"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"Ana", "María José", "Ñique", "Ángela De La Cruz", "O'Brien", "D'Angelo", "Mc'Coy"})
    void newStudentAcceptsCapitalizedWords(String value) {
        FullName name = FullName.forNewStudent(value, value);

        assertEquals(value, name.firstName());
        assertEquals(value, name.lastName());
    }

    @ParameterizedTest
    @ValueSource(strings = {"ana", "ANA", "aNa", "AnA", "María josé", "Ana2", "Ana-María", "A", "Ana  Lucía", "Ana.", "O'brien", "O'", "'Brien", "O''Brien"})
    void newStudentRejectsNamesThatAreNotCapitalizedWords(String value) {
        assertThrows(IllegalArgumentException.class, () -> FullName.forNewStudent(value, "Escobedo"));
        assertThrows(IllegalArgumentException.class, () -> FullName.forNewStudent("Fernando", value));
    }

    @Test
    void newStudentTrimsBeforeChecking() {
        FullName name = FullName.forNewStudent("  Fernando ", " Escobedo  ");

        assertEquals("Fernando", name.firstName());
        assertEquals("Escobedo", name.lastName());
    }

    @Test
    void rejectsLastNameLongerThanSixtyCharacters() {
        assertThrows(IllegalArgumentException.class,
                () -> new FullName("Fernando", "a".repeat(61)));
    }
}
