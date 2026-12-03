package com.utp.quesale.academics.application.dtos;

import com.utp.quesale.academics.domain.valueobjects.MaterialKind;

import java.time.Instant;
import java.util.List;

public final class AcademicDtos {
    private AcademicDtos() {
    }

    public record CatalogDto(Long id, String name) {
    }

    public record MaterialDto(Long id, Long courseId, String courseName, Long professorId, String professorName, MaterialKind kind,
                              String title, String description, String contentType, boolean mine, Instant createdAt) {
    }

    public record ReviewDto(Long id, int rating, int difficulty, String text, String courseName, boolean mine, Instant createdAt) {
    }

    public record ProfessorDetailDto(Long id, String name, double averageRating, double averageDifficulty, int reviewCount,
                                     List<ReviewDto> reviews) {
    }

    public record ProfessorRankingDto(Long id, String name, double averageRating, double averageDifficulty, int reviewCount,
                                      boolean recommended) {
    }

    public record MaterialFileDto(byte[] data, String contentType, String title) {
    }
}
