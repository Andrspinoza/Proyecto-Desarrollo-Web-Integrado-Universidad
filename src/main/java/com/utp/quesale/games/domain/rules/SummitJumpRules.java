package com.utp.quesale.games.domain.rules;

public class SummitJumpRules implements GameRules {
    public static final int MAX_SCORE = 1_000_000;
    private static final String PENDING = "-";

    @Override
    public String initialState() {
        return PENDING + ":" + PENDING;
    }

    @Override
    public MoveResult apply(String state, int playerIndex, String move) {
        int score = parseScore(move);
        String[] scores = state.split(":");
        scores[playerIndex] = String.valueOf(score);
        String next = scores[0] + ":" + scores[1];
        if (playerIndex == 0) return MoveResult.going(next);
        int first = Integer.parseInt(scores[0]);
        if (first == score) return MoveResult.drawn(next);
        return MoveResult.won(next, first > score ? 0 : 1);
    }

    private static int parseScore(String move) {
        try {
            int score = Integer.parseInt(move.trim());
            if (score < 0 || score > MAX_SCORE) throw new NumberFormatException();
            return score;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("The score must be a number from 0 to " + MAX_SCORE);
        }
    }
}
