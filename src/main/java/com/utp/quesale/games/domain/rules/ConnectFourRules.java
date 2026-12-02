package com.utp.quesale.games.domain.rules;

import java.util.ArrayList;
import java.util.List;

public class ConnectFourRules implements GameRules {
    static final int ROWS = 6;
    static final int COLUMNS = 7;
    private static final char EMPTY = '.';
    private static final int[][] DIRECTIONS = {{0, 1}, {1, 0}, {1, 1}, {1, -1}};

    @Override
    public String initialState() {
        return ".".repeat(ROWS * COLUMNS);
    }

    @Override
    public MoveResult apply(String state, int playerIndex, String move) {
        char[] board = state.toCharArray();
        int column = parseColumn(move);
        int row = -1;
        for (int r = ROWS - 1; r >= 0; r--) {
            if (board[r * COLUMNS + column] == EMPTY) {
                row = r;
                break;
            }
        }
        if (row < 0) throw new IllegalArgumentException("That column is full");
        char disc = playerIndex == 0 ? 'R' : 'Y';
        board[row * COLUMNS + column] = disc;
        String next = new String(board);
        if (connects(board, row, column, disc)) return MoveResult.won(next, playerIndex);
        return next.indexOf(EMPTY) < 0 ? MoveResult.drawn(next) : MoveResult.going(next);
    }

    @Override
    public List<String> legalMoves(String state, int playerIndex) {
        List<String> moves = new ArrayList<>();
        for (int c = 0; c < COLUMNS; c++) if (state.charAt(c) == EMPTY) moves.add(String.valueOf(c));
        return moves;
    }

    private static boolean connects(char[] board, int row, int column, char disc) {
        for (int[] direction : DIRECTIONS) {
            int count = 1 + count(board, row, column, direction[0], direction[1], disc)
                    + count(board, row, column, -direction[0], -direction[1], disc);
            if (count >= 4) return true;
        }
        return false;
    }

    private static int count(char[] board, int row, int column, int dr, int dc, char disc) {
        int total = 0;
        int r = row + dr;
        int c = column + dc;
        while (r >= 0 && r < ROWS && c >= 0 && c < COLUMNS && board[r * COLUMNS + c] == disc) {
            total++;
            r += dr;
            c += dc;
        }
        return total;
    }

    private static int parseColumn(String move) {
        try {
            int column = Integer.parseInt(move.trim());
            if (column < 0 || column >= COLUMNS) throw new NumberFormatException();
            return column;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("The move must be a column from 0 to 6");
        }
    }
}
