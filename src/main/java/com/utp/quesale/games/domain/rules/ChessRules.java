package com.utp.quesale.games.domain.rules;

import java.util.ArrayList;
import java.util.List;

public class ChessRules implements GameRules {
    public static final String START = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1";
    private static final char EMPTY = '.';
    private static final int[][] KNIGHT = {{1, 2}, {2, 1}, {-1, 2}, {-2, 1}, {1, -2}, {2, -1}, {-1, -2}, {-2, -1}};
    private static final int[][] KING = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {1, -1}, {-1, 1}, {-1, -1}};
    private static final int[][] ROOK = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
    private static final int[][] BISHOP = {{1, 1}, {1, -1}, {-1, 1}, {-1, -1}};
    private static final char[] PROMOTIONS = {'q', 'r', 'b', 'n'};

    @Override
    public String initialState() {
        return START;
    }

    @Override
    public MoveResult apply(String state, int playerIndex, String move) {
        Position position = Position.parse(state);
        if (position.white != (playerIndex == 0)) throw new IllegalArgumentException("It is not your color to move");
        Move chosen = find(position, move);
        Position next = position.play(chosen);
        String fen = next.fen();
        if (next.legalMoves().isEmpty())
            return next.inCheck(next.white) ? MoveResult.won(fen, playerIndex) : MoveResult.drawn(fen);
        if (next.half >= 100 || next.insufficientMaterial()) return MoveResult.drawn(fen);
        return MoveResult.going(fen);
    }

    @Override
    public List<String> legalMoves(String state, int playerIndex) {
        Position position = Position.parse(state);
        if (position.white != (playerIndex == 0)) return List.of();
        return position.legalMoves().stream().map(Move::text).toList();
    }

    private static Move find(Position position, String text) {
        String clean = text == null ? "" : text.trim().toLowerCase();
        if (clean.length() != 4 && clean.length() != 5) throw new IllegalArgumentException("The move must look like e2e4");
        int from = square(clean.substring(0, 2));
        int to = square(clean.substring(2, 4));
        char promotion = clean.length() == 5 ? clean.charAt(4) : 'q';
        for (Move candidate : position.legalMoves()) {
            if (candidate.from != from || candidate.to != to) continue;
            if (candidate.promotion == ' ' || candidate.promotion == promotion) return candidate;
        }
        throw new IllegalArgumentException("Illegal move: " + clean);
    }

    private static int square(String name) {
        char file = name.charAt(0);
        char rank = name.charAt(1);
        if (file < 'a' || file > 'h' || rank < '1' || rank > '8') throw new IllegalArgumentException("Invalid square: " + name);
        return (rank - '1') * 8 + (file - 'a');
    }

    private static String name(int square) {
        return "" + (char) ('a' + square % 8) + (char) ('1' + square / 8);
    }

    record Move(int from, int to, char promotion) {
        String text() {
            return name(from) + name(to) + (promotion == ' ' ? "" : String.valueOf(promotion));
        }
    }

    static final class Position {
        final char[] board = new char[64];
        boolean white;
        boolean whiteKingside;
        boolean whiteQueenside;
        boolean blackKingside;
        boolean blackQueenside;
        int enPassant = -1;
        int half;
        int full = 1;

        static Position parse(String fen) {
            String[] parts = fen.split(" ");
            Position p = new Position();
            String[] ranks = parts[0].split("/");
            for (int r = 0; r < 8; r++) {
                int file = 0;
                for (char c : ranks[7 - r].toCharArray()) {
                    if (Character.isDigit(c)) {
                        for (int i = 0; i < c - '0'; i++) p.board[r * 8 + file++] = EMPTY;
                    } else {
                        p.board[r * 8 + file++] = c;
                    }
                }
            }
            p.white = parts[1].equals("w");
            p.whiteKingside = parts[2].contains("K");
            p.whiteQueenside = parts[2].contains("Q");
            p.blackKingside = parts[2].contains("k");
            p.blackQueenside = parts[2].contains("q");
            p.enPassant = parts[3].equals("-") ? -1 : square(parts[3]);
            p.half = Integer.parseInt(parts[4]);
            p.full = Integer.parseInt(parts[5]);
            return p;
        }

        String fen() {
            StringBuilder out = new StringBuilder();
            for (int r = 7; r >= 0; r--) {
                int empty = 0;
                for (int f = 0; f < 8; f++) {
                    char c = board[r * 8 + f];
                    if (c == EMPTY) {
                        empty++;
                    } else {
                        if (empty > 0) out.append(empty);
                        empty = 0;
                        out.append(c);
                    }
                }
                if (empty > 0) out.append(empty);
                if (r > 0) out.append('/');
            }
            String rights = (whiteKingside ? "K" : "") + (whiteQueenside ? "Q" : "")
                    + (blackKingside ? "k" : "") + (blackQueenside ? "q" : "");
            return out + " " + (white ? "w" : "b") + " " + (rights.isEmpty() ? "-" : rights) + " "
                    + (enPassant < 0 ? "-" : name(enPassant)) + " " + half + " " + full;
        }

        Position copy() {
            Position p = new Position();
            System.arraycopy(board, 0, p.board, 0, 64);
            p.white = white;
            p.whiteKingside = whiteKingside;
            p.whiteQueenside = whiteQueenside;
            p.blackKingside = blackKingside;
            p.blackQueenside = blackQueenside;
            p.enPassant = enPassant;
            p.half = half;
            p.full = full;
            return p;
        }

        List<Move> legalMoves() {
            List<Move> legal = new ArrayList<>();
            for (Move move : pseudoLegal()) {
                if (!play(move).inCheck(white)) legal.add(move);
            }
            return legal;
        }

        boolean inCheck(boolean forWhite) {
            char king = forWhite ? 'K' : 'k';
            for (int sq = 0; sq < 64; sq++) if (board[sq] == king) return attacked(sq, !forWhite);
            return false;
        }

        boolean insufficientMaterial() {
            int minors = 0;
            for (char c : board) {
                char lower = Character.toLowerCase(c);
                if (lower == 'p' || lower == 'r' || lower == 'q') return false;
                if (lower == 'n' || lower == 'b') minors++;
            }
            return minors <= 1;
        }

        Position play(Move move) {
            Position next = copy();
            char piece = board[move.from];
            char captured = board[move.to];
            boolean pawn = Character.toLowerCase(piece) == 'p';
            int direction = white ? 1 : -1;
            next.board[move.to] = move.promotion == ' ' ? piece
                    : (white ? Character.toUpperCase(move.promotion) : move.promotion);
            next.board[move.from] = EMPTY;
            if (pawn && captured == EMPTY && move.to % 8 != move.from % 8) {
                next.board[move.to - 8 * direction] = EMPTY;
                captured = 'p';
            }
            if (Character.toLowerCase(piece) == 'k' && Math.abs(move.to - move.from) == 2) {
                int rookFrom = move.to > move.from ? move.from + 3 : move.from - 4;
                int rookTo = move.to > move.from ? move.from + 1 : move.from - 1;
                next.board[rookTo] = next.board[rookFrom];
                next.board[rookFrom] = EMPTY;
            }
            if (piece == 'K') {
                next.whiteKingside = false;
                next.whiteQueenside = false;
            }
            if (piece == 'k') {
                next.blackKingside = false;
                next.blackQueenside = false;
            }
            if (move.from == 0 || move.to == 0) next.whiteQueenside = false;
            if (move.from == 7 || move.to == 7) next.whiteKingside = false;
            if (move.from == 56 || move.to == 56) next.blackQueenside = false;
            if (move.from == 63 || move.to == 63) next.blackKingside = false;
            next.enPassant = pawn && Math.abs(move.to - move.from) == 16 ? (move.from + move.to) / 2 : -1;
            next.half = pawn || captured != EMPTY ? 0 : half + 1;
            if (!white) next.full = full + 1;
            next.white = !white;
            return next;
        }

        private List<Move> pseudoLegal() {
            List<Move> moves = new ArrayList<>();
            for (int sq = 0; sq < 64; sq++) {
                char piece = board[sq];
                if (piece == EMPTY || Character.isUpperCase(piece) != white) continue;
                switch (Character.toLowerCase(piece)) {
                    case 'p' -> pawnMoves(sq, moves);
                    case 'n' -> stepMoves(sq, KNIGHT, moves);
                    case 'k' -> {
                        stepMoves(sq, KING, moves);
                        castlingMoves(sq, moves);
                    }
                    case 'b' -> slideMoves(sq, BISHOP, moves);
                    case 'r' -> slideMoves(sq, ROOK, moves);
                    default -> {
                        slideMoves(sq, BISHOP, moves);
                        slideMoves(sq, ROOK, moves);
                    }
                }
            }
            return moves;
        }

        private void pawnMoves(int sq, List<Move> moves) {
            int direction = white ? 1 : -1;
            int rank = sq / 8;
            int file = sq % 8;
            int startRank = white ? 1 : 6;
            int one = sq + 8 * direction;
            if (board[one] == EMPTY) {
                addPawnMove(sq, one, moves);
                if (rank == startRank && board[sq + 16 * direction] == EMPTY) moves.add(new Move(sq, sq + 16 * direction, ' '));
            }
            for (int df = -1; df <= 1; df += 2) {
                int f = file + df;
                if (f < 0 || f > 7) continue;
                int target = one + df;
                if (board[target] != EMPTY && Character.isUpperCase(board[target]) != white) addPawnMove(sq, target, moves);
                else if (target == enPassant && board[target] == EMPTY) moves.add(new Move(sq, target, ' '));
            }
        }

        private void addPawnMove(int from, int to, List<Move> moves) {
            if (to / 8 == (white ? 7 : 0)) {
                for (char promotion : PROMOTIONS) moves.add(new Move(from, to, promotion));
            } else {
                moves.add(new Move(from, to, ' '));
            }
        }

        private void stepMoves(int sq, int[][] offsets, List<Move> moves) {
            for (int[] offset : offsets) {
                int rank = sq / 8 + offset[0];
                int file = sq % 8 + offset[1];
                if (rank < 0 || rank > 7 || file < 0 || file > 7) continue;
                int target = rank * 8 + file;
                if (board[target] == EMPTY || Character.isUpperCase(board[target]) != white) moves.add(new Move(sq, target, ' '));
            }
        }

        private void slideMoves(int sq, int[][] directions, List<Move> moves) {
            for (int[] direction : directions) {
                int rank = sq / 8 + direction[0];
                int file = sq % 8 + direction[1];
                while (rank >= 0 && rank <= 7 && file >= 0 && file <= 7) {
                    int target = rank * 8 + file;
                    if (board[target] == EMPTY) {
                        moves.add(new Move(sq, target, ' '));
                    } else {
                        if (Character.isUpperCase(board[target]) != white) moves.add(new Move(sq, target, ' '));
                        break;
                    }
                    rank += direction[0];
                    file += direction[1];
                }
            }
        }

        private void castlingMoves(int sq, List<Move> moves) {
            int base = white ? 0 : 56;
            if (sq != base + 4) return;
            boolean kingside = white ? whiteKingside : blackKingside;
            boolean queenside = white ? whiteQueenside : blackQueenside;
            char rook = white ? 'R' : 'r';
            if (!kingside && !queenside) return;
            if (attacked(sq, !white)) return;
            if (kingside && board[base + 5] == EMPTY && board[base + 6] == EMPTY && board[base + 7] == rook
                    && !attacked(base + 5, !white)) moves.add(new Move(sq, base + 6, ' '));
            if (queenside && board[base + 3] == EMPTY && board[base + 2] == EMPTY && board[base + 1] == EMPTY
                    && board[base] == rook && !attacked(base + 3, !white)) moves.add(new Move(sq, base + 2, ' '));
        }

        boolean attacked(int sq, boolean byWhite) {
            int rank = sq / 8;
            int file = sq % 8;
            int pawnRank = rank - (byWhite ? 1 : -1);
            char pawn = byWhite ? 'P' : 'p';
            if (pawnRank >= 0 && pawnRank <= 7) {
                for (int df = -1; df <= 1; df += 2) {
                    int f = file + df;
                    if (f >= 0 && f <= 7 && board[pawnRank * 8 + f] == pawn) return true;
                }
            }
            if (hits(rank, file, KNIGHT, byWhite ? 'N' : 'n') || hits(rank, file, KING, byWhite ? 'K' : 'k')) return true;
            return slides(rank, file, ROOK, byWhite ? 'R' : 'r', byWhite ? 'Q' : 'q')
                    || slides(rank, file, BISHOP, byWhite ? 'B' : 'b', byWhite ? 'Q' : 'q');
        }

        private boolean hits(int rank, int file, int[][] offsets, char piece) {
            for (int[] offset : offsets) {
                int r = rank + offset[0];
                int f = file + offset[1];
                if (r >= 0 && r <= 7 && f >= 0 && f <= 7 && board[r * 8 + f] == piece) return true;
            }
            return false;
        }

        private boolean slides(int rank, int file, int[][] directions, char piece, char queen) {
            for (int[] direction : directions) {
                int r = rank + direction[0];
                int f = file + direction[1];
                while (r >= 0 && r <= 7 && f >= 0 && f <= 7) {
                    char found = board[r * 8 + f];
                    if (found != EMPTY) {
                        if (found == piece || found == queen) return true;
                        break;
                    }
                    r += direction[0];
                    f += direction[1];
                }
            }
            return false;
        }
    }
}
