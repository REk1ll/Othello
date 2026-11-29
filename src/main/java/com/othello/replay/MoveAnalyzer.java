package com.othello.replay;

import com.othello.backend.Bot.Board;
import com.othello.backend.Bot.Move;
import com.othello.backend.Bot.OthelloEvaluator;

/** Valuta una mossa confrontandola con la migliore alternativa legale locale. */
public final class MoveAnalyzer {
    private final OthelloEvaluator evaluator = new OthelloEvaluator();

    public ReplayMove analyze(Board position, Move played, int player) {
        int bestScore = Integer.MIN_VALUE;
        for (Move candidate : position.getValidMoves(player)) {
            Board next = new Board(position);
            next.applyMove(candidate, player);
            bestScore = Math.max(bestScore, evaluator.evaluate(next, player));
        }

        Board afterPlayedMove = new Board(position);
        afterPlayedMove.applyMove(played, player);
        int playedScore = evaluator.evaluate(afterPlayedMove, player);
        int loss = Math.max(0, bestScore - playedScore);
        return new ReplayMove(played.getRow(), played.getCol(), player,
                MoveGrade.fromLoss(loss), loss);
    }
}
