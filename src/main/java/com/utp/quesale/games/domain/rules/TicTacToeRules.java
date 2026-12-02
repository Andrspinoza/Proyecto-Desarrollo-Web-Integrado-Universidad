package com.utp.quesale.games.domain.rules;

import java.util.ArrayList;
import java.util.List;

public class TicTacToeRules implements GameRules {
    private static final int[][] LINES = {
            {0, 1, 2}, {3, 4, 5}, {6, 7, 8}, {0, 3, 6}, {1, 4, 7}, {2, 5, 8}, {0, 4, 8}, {2, 4, 6}};
    private static final char EMPTY = '.';

    @Override
    public String initialState() {
        return ".".repeat(9);
    }

    @Override
    public MoveResult apply(String state, int playerIndex, String move) {
        char[] board = state.toCharArray();
        int cell = parseCell(move);
        if (board[cell] != EMPTY) throw new IllegalArgumentException("That cell is already taken");
        char mark = playerIndex == 0 ? 'X' : 'O';
        board[cell] = mark;
        String next = new String(board);
        for (int[] line : LINES) {
            if (board[line[0]] == mark && board[line[1]] == mark && board[line[2]] == mark)
                return MoveResult.won(next, playerIndex);
        }
        return next.indexOf(EMPTY) < 0 ? MoveResult.drawn(next) : MoveResult.going(next);
    }

    @Override
    public List<String> legalMoves(String state, int playerIndex) {
        List<String> moves = new ArrayList<>();
        for (int i = 0; i < state.length(); i++) if (state.charAt(i) == EMPTY) moves.add(String.valueOf(i));
        return moves;
    }

    private static int parseCell(String move) {
        try {
            int cell = Integer.parseInt(move.trim());
            if (cell < 0 || cell > 8) throw new NumberFormatException();
            return cell;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("The move must be a cell from 0 to 8");
        }
    }
}
