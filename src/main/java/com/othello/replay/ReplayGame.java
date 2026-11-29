package com.othello.replay;

import com.othello.view.BoardSkinManager;
import java.util.List;

public record ReplayGame(long playedAt, String mode, String difficulty,
                        BoardSkinManager.Skin skin, String result,
                        int blackScore, int whiteScore, List<ReplayMove> moves) {
    public ReplayGame {
        moves = List.copyOf(moves);
    }

    public String summary() {
        String level = difficulty.isBlank() ? "" : " · " + difficulty;
        return mode + level + " · " + result + " · " + blackScore + "–" + whiteScore;
    }
}
