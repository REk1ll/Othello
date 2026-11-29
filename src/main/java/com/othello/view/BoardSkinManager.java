package com.othello.view;

import com.othello.backend.Bot.Difficulty;
import java.util.prefs.Preferences;

/** Conserva skin scelta e progressi di sblocco tra un avvio e l'altro. */
public final class BoardSkinManager {
    public enum Skin {
        CLASSIC("classic", "othello_board_default.png", "othello_piece_black_top_1024.png", "othello_piece_white_top_1024.png"),
        EVA01("eva01", "othello_skin_eva01_board_2048.png", "othello_skin_eva01_piece_dark_1024.png", "othello_skin_eva01_piece_light_1024.png"),
        HEAVEN_HELL("heavenHell", "othello_skin_heavenhell_board_2048.png", "othello_skin_heavenhell_piece_dark_1024.png", "othello_skin_heavenhell_piece_light_1024.png");

        private final String key;
        private final String boardImage;
        private final String blackPiece;
        private final String whitePiece;

        Skin(String key, String boardImage, String blackPiece, String whitePiece) {
            this.key = key;
            this.boardImage = boardImage;
            this.blackPiece = blackPiece;
            this.whitePiece = whitePiece;
        }

        public String boardImage() { return imageUrl(boardImage); }
        public String blackPiece() { return imageUrl(blackPiece); }
        public String whitePiece() { return imageUrl(whitePiece); }

        private static String imageUrl(String file) {
            return BoardSkinManager.class.getResource("/com/othello/view/images/" + file).toExternalForm();
        }
    }

    private static final Preferences PREFS = Preferences.userNodeForPackage(BoardSkinManager.class);
    private static final String SELECTED_KEY = "selectedSkin";

    private BoardSkinManager() { }

    public static boolean isUnlocked(Skin skin) {
        return skin == Skin.CLASSIC || PREFS.getBoolean("unlocked." + skin.key, false);
    }

    public static Skin getSelected() {
        Skin selected;
        try {
            selected = Skin.valueOf(PREFS.get(SELECTED_KEY, Skin.CLASSIC.name()));
        } catch (IllegalArgumentException e) {
            selected = Skin.CLASSIC;
        }
        return isUnlocked(selected) ? selected : Skin.CLASSIC;
    }

    public static boolean select(Skin skin) {
        if (!isUnlocked(skin)) return false;
        PREFS.put(SELECTED_KEY, skin.name());
        return true;
    }

    /** Eva01 richiede una vittoria a medio; Heaven & Hell una a difficile. */
    public static void recordVictory(Difficulty difficulty) {
        if (difficulty == Difficulty.MEDIO) {
            PREFS.putBoolean("unlocked." + Skin.EVA01.key, true);
        } else if (difficulty == Difficulty.DIFFICILE) {
            PREFS.putBoolean("unlocked." + Skin.HEAVEN_HELL.key, true);
        }
    }
}
