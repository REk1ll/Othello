package com.othello.replay;

import com.othello.backend.Bot.Board;
import com.othello.backend.Bot.Move;
import com.othello.view.BoardSkinManager;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/** Raccoglie mosse, valutazioni e risultato di una partita. */
public final class ReplayRecorder {
    private final String mode;
    private final String difficulty;
    private final BoardSkinManager.Skin skin;
    private final List<ReplayMove> moves = new ArrayList<>();
    private final MoveAnalyzer analyzer = new MoveAnalyzer();
    private boolean saved;

    public ReplayRecorder(String mode, String difficulty, BoardSkinManager.Skin skin) {
        this.mode = mode;
        this.difficulty = difficulty == null ? "" : difficulty;
        this.skin = skin;
    }

    public void record(Board beforeMove, Move move, int player) {
        moves.add(analyzer.analyze(beforeMove, move, player));
    }

    public void finish(Board finalPosition, String result) throws IOException {
        if (saved) return;
        ReplayStore.save(new ReplayGame(ReplayStore.now(), mode, difficulty, skin, result,
                finalPosition.count(Board.BLACK), finalPosition.count(Board.WHITE), moves));
        saved = true;
    }
}
