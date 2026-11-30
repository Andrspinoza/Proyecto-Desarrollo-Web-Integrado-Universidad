package com.utp.quesale.profiles.domain;

import com.utp.quesale.profiles.domain.entities.Profile;
import com.utp.quesale.profiles.domain.valueobjects.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class GenderPreferenceTest {

    private static Profile profile(Gender gender, GenderPreference interestedIn) {
        Profile profile = new Profile(new Career("Sistemas"), new StudyCycle(5), null, Visibility.PUBLIC);
        profile.restoreDetails(gender, LocalDate.of(2004, 1, 1), null);
        profile.changeInterestedIn(interestedIn);
        return profile;
    }

    @Test
    @DisplayName("Por defecto un perfil quiere conocer a todos")
    void defaultsToEveryone() {
        Profile profile = new Profile(new Career("Sistemas"), new StudyCycle(5), null, Visibility.PUBLIC);
        assertEquals(GenderPreference.EVERYONE, profile.getInterestedIn());
        profile.changeInterestedIn(null);
        assertEquals(GenderPreference.EVERYONE, profile.getInterestedIn());
    }

    @Test
    @DisplayName("Cada preferencia acepta solo el género que indica")
    void acceptsOnlyItsGender() {
        assertTrue(GenderPreference.MALE.accepts(Gender.MALE));
        assertFalse(GenderPreference.MALE.accepts(Gender.FEMALE));
        assertTrue(GenderPreference.FEMALE.accepts(Gender.FEMALE));
        assertFalse(GenderPreference.FEMALE.accepts(Gender.UNDISCLOSED));
        assertTrue(GenderPreference.EVERYONE.accepts(Gender.OTHER));
    }

    @Test
    @DisplayName("El filtro es mutuo: los dos tienen que encajar en lo que busca el otro")
    void matchIsMutual() {
        Profile heLikesWomen = profile(Gender.MALE, GenderPreference.FEMALE);
        Profile sheLikesMen = profile(Gender.FEMALE, GenderPreference.MALE);
        Profile sheLikesWomen = profile(Gender.FEMALE, GenderPreference.FEMALE);
        Profile openToAll = profile(Gender.FEMALE, GenderPreference.EVERYONE);

        assertTrue(heLikesWomen.isMutualMatchFor(sheLikesMen));
        assertTrue(sheLikesMen.isMutualMatchFor(heLikesWomen));
        assertFalse(heLikesWomen.isMutualMatchFor(sheLikesWomen));
        assertTrue(heLikesWomen.isMutualMatchFor(openToAll));
        assertFalse(sheLikesWomen.isMutualMatchFor(heLikesWomen));
    }

    @Test
    @DisplayName("La prioridad sube si encaja con lo que busco y más si también encajo con lo que busca")
    void preferenceRankOrdersWithoutExcluding() {
        Profile heLikesWomen = profile(Gender.MALE, GenderPreference.FEMALE);

        assertEquals(2, heLikesWomen.preferenceRankFor(profile(Gender.FEMALE, GenderPreference.MALE)));
        assertEquals(1, heLikesWomen.preferenceRankFor(profile(Gender.FEMALE, GenderPreference.FEMALE)));
        assertEquals(0, heLikesWomen.preferenceRankFor(profile(Gender.MALE, GenderPreference.EVERYONE)));
        assertEquals(2, profile(Gender.OTHER, GenderPreference.EVERYONE)
                .preferenceRankFor(profile(Gender.MALE, GenderPreference.EVERYONE)));
    }
}
