package com.othello.backend.Bot;

// Valuta la posizione considerando fase di gioco, angoli, mobilità e pedine esposte.
public class OthelloEvaluator {

    private static final int[][] CORNERS = {{0, 0}, {0, 7}, {7, 0}, {7, 7}};
    // Caselle diagonali e adiacenti agli angoli: spesso sono pericolose se l'angolo è libero.
    private static final int[][] CORNER_NEIGHBORS = {
            {0, 1, 1, 0, 1, 1}, {0, 6, 1, 7, 1, 6},
            {7, 1, 6, 0, 6, 1}, {7, 6, 6, 7, 6, 6}
    };

    public int evaluate(Board board, int me) {
        int opp = Board.opponent(me);
        int myCount = board.count(me), oppCount = board.count(opp);
        int myMoves = board.getValidMoves(me).size();
        int oppMoves = board.getValidMoves(opp).size();
        int filled = myCount + oppCount;

        if (myMoves == 0 && oppMoves == 0) return (myCount - oppCount) * 1000;

        // Nelle prime fasi si premia soprattutto la posizione; nel finale conta il risultato.
        int positional = 0;
        for (int r = 0; r < Board.SIZE; r++) {
            for (int c = 0; c < Board.SIZE; c++) {
                int value = board.get(r, c);
                int weight = positionalWeight(r, c);
                if (value == me) positional += weight;
                else if (value == opp) positional -= weight;
            }
        }

        int corners = 0;
        for (int[] corner : CORNERS) {
            int value = board.get(corner[0], corner[1]);
            if (value == me) corners++;
            else if (value == opp) corners--;
        }

        int danger = 0;
        for (int i = 0; i < CORNERS.length; i++) {
            int[] corner = CORNERS[i];
            if (board.get(corner[0], corner[1]) != Board.EMPTY) continue;
            int[] n = CORNER_NEIGHBORS[i];
            for (int j = 0; j < n.length; j += 2) {
                int value = board.get(n[j], n[j + 1]);
                if (value == me) danger++;
                else if (value == opp) danger--;
            }
        }

        int myFrontier = frontierCount(board, me);
        int oppFrontier = frontierCount(board, opp);
        int phase = filled < 20 ? 0 : filled < 48 ? 1 : 2;
        int mobilityWeight = phase == 0 ? 18 : phase == 1 ? 10 : 4;
        int pieceWeight = phase == 2 ? 12 : 1;

        return positional * 4
                + corners * 280
                - danger * 90
                + (myMoves - oppMoves) * mobilityWeight
                + (oppFrontier - myFrontier) * (phase == 2 ? 2 : 7)
                + (myCount - oppCount) * pieceWeight;
    }

    private int positionalWeight(int r, int c) {
        boolean edge = r == 0 || r == 7 || c == 0 || c == 7;
        if (edge) return 8;
        return 1;
    }

    // In Othello le pedine vicine a caselle vuote sono più facili da girare.
    private int frontierCount(Board board, int player) {
        int count = 0;
        for (int r = 0; r < Board.SIZE; r++) {
            for (int c = 0; c < Board.SIZE; c++) {
                if (board.get(r, c) != player) continue;
                boolean frontier = false;
                for (int dr = -1; dr <= 1 && !frontier; dr++) {
                    for (int dc = -1; dc <= 1; dc++) {
                        int nr = r + dr, nc = c + dc;
                        if ((dr != 0 || dc != 0) && Board.inside(nr, nc)
                                && board.get(nr, nc) == Board.EMPTY) {
                            frontier = true;
                            break;
                        }
                    }
                }
                if (frontier) count++;
            }
        }
        return count;
    }
}
