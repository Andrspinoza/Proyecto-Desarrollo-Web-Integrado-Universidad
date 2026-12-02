package com.utp.quesale.profiles.application;

import com.utp.quesale.profiles.application.acl.ProfilesContextFacadeImpl;
import com.utp.quesale.profiles.domain.repositories.StudentPhotoRepository;
import com.utp.quesale.profiles.domain.repositories.StudentRepository;
import com.utp.quesale.profiles.interfaces.acl.ProfilesContextFacade;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProfilesFacadePhotoKeyTest {
    private final StudentPhotoRepository photos = mock(StudentPhotoRepository.class);
    private final ProfilesContextFacade facade = new ProfilesContextFacadeImpl(mock(StudentRepository.class), photos);

    @Test
    @DisplayName("Devuelve la clave de la foto de perfil si el estudiante la tiene")
    void returnsPhotoKey() {
        when(photos.findKeysByStudentIds(List.of(7L))).thenReturn(Map.of(7L, "clave-aleatoria"));

        assertEquals(Optional.of("clave-aleatoria"), facade.photoKeyOfStudent(7L));
    }

    @Test
    @DisplayName("Sin foto o con id inválido no hay clave")
    void noPhotoNoKey() {
        when(photos.findKeysByStudentIds(List.of(8L))).thenReturn(Map.of());

        assertTrue(facade.photoKeyOfStudent(8L).isEmpty());
        assertTrue(facade.photoKeyOfStudent(0L).isEmpty());
        assertTrue(facade.photoKeyOfStudent(null).isEmpty());
    }
}
