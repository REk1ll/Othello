package com.othello.backend.Bot;

public class OthelloEvaluator {

    private static final int[][] WEIGHTS = {
            {100, -20, 10,  5,  5, 10, -20, 100},
            {-20, -50, -2, -2, -2, -2, -50, -20},
            { 10,  -2, -1, -1, -1, -1,  -2,  10},
            {  5,  -2, -1, -1, -1, -1,  -2,   5},
            {  5,  -2, -1, -1, -1, -1,  -2,   5},
            { 10,  -2, -1, -1, -1, -1,  -2,  10},
            {-20, -50, -2, -2, -2, -2, -50, -20},
            {100, -20, 10,  5,  5, 10, -20, 100}
    };

    /** Valuta la scacchiera dal punto di vista di {@code me} */
    public int evaluate(Board board, int me) {
        int opp = Board.opponent(me);

        int myCount = board.count(me);
        int oppCount = board.count(opp);
        int myMoves = board.getValidMoves(me).size();
        int oppMoves = board.getValidMoves(opp).size();

        // Fine partita senza mosse: vince chi ha più pezzi
        if (myMoves == 0 && oppMoves == 0) {
            return (myCount - oppCount) * 1000;
        }

        int positional = 0;
        for (int r = 0; r < Board.SIZE; r++) {
            for (int c = 0; c < Board.SIZE; c++) {
                int v = board.get(r, c);
                if (v == me) positional += WEIGHTS[r][c];
                else if (v == opp) positional -= WEIGHTS[r][c];
            }
        }

        int mobility = myMoves - oppMoves;

        // Nel finale (oltre 54 caselle occupate) i pezzi contano di più
        int filled = myCount + oppCount;
        int pieceWeight = filled > 54 ? 10 : 1;
        int pieces = (myCount - oppCount) * pieceWeight;

        return positional * 10 + mobility * 8 + pieces;
    }
}
