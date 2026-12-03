package com.utp.quesale.academics.domain.services;

import com.utp.quesale.academics.domain.aggregates.ProfessorReview;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public final class ProfessorRanking {
    public static final double PRIOR_RATING = 3.0;
    public static final int PRIOR_WEIGHT = 2;
    public static final double RECOMMENDED_RATING = 4.0;
    public static final int RECOMMENDED_REVIEWS = 2;

    public enum Order { BEST, EASIEST }

    public record Score(Long professorId, double averageRating, double averageDifficulty, int reviewCount, double score,
                        boolean recommended) {
    }

    private ProfessorRanking() {
    }

    public static List<Score> rank(List<ProfessorReview> reviews, Order order) {
        Map<Long, List<ProfessorReview>> byProfessor = reviews.stream()
                .collect(Collectors.groupingBy(ProfessorReview::getProfessorId));
        Comparator<Score> best = Comparator.comparingDouble(Score::score).reversed()
                .thenComparing(Comparator.comparingInt(Score::reviewCount).reversed())
                .thenComparing(Score::professorId);
        Comparator<Score> comparator = order == Order.EASIEST
                ? Comparator.comparingDouble(Score::averageDifficulty).thenComparing(best)
                : best;
        return byProfessor.entrySet().stream().map(e -> scoreOf(e.getKey(), e.getValue())).sorted(comparator).toList();
    }

    private static Score scoreOf(Long professorId, List<ProfessorReview> reviews) {
        int count = reviews.size();
        int ratingSum = reviews.stream().mapToInt(ProfessorReview::getRating).sum();
        double rating = (double) ratingSum / count;
        double difficulty = reviews.stream().mapToInt(ProfessorReview::getDifficulty).average().orElse(0);
        double score = (PRIOR_RATING * PRIOR_WEIGHT + ratingSum) / (PRIOR_WEIGHT + count);
        return new Score(professorId, round(rating), round(difficulty), count, round(score),
                count >= RECOMMENDED_REVIEWS && rating >= RECOMMENDED_RATING);
    }

    private static double round(double value) {
        return Math.round(value * 10) / 10.0;
    }
}
