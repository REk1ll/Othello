package com.othello.view;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.prefs.Preferences;
import javafx.scene.media.Media;
import javafx.scene.media.MediaException;
import javafx.scene.media.MediaPlayer;

/** Riproduzione della musica selezionata e degli effetti legati alla skin. */
public final class AudioManager {
    public enum MusicTrack {
        MOUNTAIN("The Mountain", "the_mountain-relax-relax-music-587598.mp3"),
        OPEN_SKY("The Open Sky", "The-Open-Sky-chosic.com_.mp3");

        private final String title;
        private final String file;

        MusicTrack(String title, String file) {
            this.title = title;
            this.file = file;
        }

        public String title() { return title; }
        private String resource() { return "/com/othello/view/audio/music/" + file; }

        @Override public String toString() { return title; }
    }

    public enum Cue { MOVE, VICTORY, DEFEAT, DRAW }

    private static final Preferences PREFS = Preferences.userNodeForPackage(AudioManager.class);
    private static final String TRACK_KEY = "music.track";
    private static final String MUSIC_VOLUME_KEY = "music.volume";
    private static final String EFFECTS_VOLUME_KEY = "effects.volume";
    private static MediaPlayer musicPlayer;
    private static MusicTrack currentTrack;

    private AudioManager() { }

    public static MusicTrack getSelectedTrack() {
        try {
            return MusicTrack.valueOf(PREFS.get(TRACK_KEY, MusicTrack.MOUNTAIN.name()));
        } catch (IllegalArgumentException e) {
            return MusicTrack.MOUNTAIN;
        }
    }

    public static double getMusicVolume() { return clamp(PREFS.getDouble(MUSIC_VOLUME_KEY, 0.35)); }
    public static double getEffectsVolume() { return clamp(PREFS.getDouble(EFFECTS_VOLUME_KEY, 0.75)); }

    public static void startMusic() {
        startMusic(getSelectedTrack());
    }

    public static void startMusic(MusicTrack track) {
        if (track == currentTrack && musicPlayer != null) {
            musicPlayer.setVolume(getMusicVolume());
            return;
        }
        stopMusic();
        URL resource = AudioManager.class.getResource(track.resource());
        if (resource == null) return;
        try {
            musicPlayer = new MediaPlayer(new Media(resource.toExternalForm()));
            musicPlayer.setCycleCount(MediaPlayer.INDEFINITE);
            musicPlayer.setVolume(getMusicVolume());
            musicPlayer.setOnError(() -> stopMusic());
            currentTrack = track;
            musicPlayer.play();
        } catch (MediaException e) {
            currentTrack = null;
        }
    }

    public static void saveSettings(MusicTrack track, double musicVolume, double effectsVolume) {
        PREFS.put(TRACK_KEY, track.name());
        PREFS.putDouble(MUSIC_VOLUME_KEY, clamp(musicVolume));
        PREFS.putDouble(EFFECTS_VOLUME_KEY, clamp(effectsVolume));
        startMusic(track);
        if (musicPlayer != null) musicPlayer.setVolume(getMusicVolume());
    }

    public static void playCue(BoardSkinManager.Skin skin, Cue cue) {
        if (getEffectsVolume() <= 0) return;
        String folder = switch (skin) {
            case CLASSIC -> "Default";
            case EVA01 -> "Eva";
            case HEAVEN_HELL -> "Hell";
        };
        String file = switch (cue) {
            case MOVE -> "Move.mp3";
            case VICTORY -> "Victory.mp3";
            case DEFEAT -> "Defeat.mp3";
            case DRAW -> "Draw.mp3";
        };
        String path = "/com/othello/view/audio/pieces/" + folder + "/" + file;
        URL resource = AudioManager.class.getResource(path);
        if (!isMp3(resource)) return;
        try {
            MediaPlayer player = new MediaPlayer(new Media(resource.toExternalForm()));
            player.setVolume(getEffectsVolume());
            player.setOnEndOfMedia(player::dispose);
            player.setOnError(player::dispose);
            player.play();
        } catch (MediaException ignored) {
            // File MP3 non supportato o non valido: non interrompe la partita.
        }
    }

    private static boolean isMp3(URL resource) {
        if (resource == null) return false;
        try (InputStream input = resource.openStream()) {
            byte[] header = input.readNBytes(3);
            return header.length == 3 && ((header[0] == 'I' && header[1] == 'D' && header[2] == '3')
                    || ((header[0] & 0xFF) == 0xFF && (header[1] & 0xE0) == 0xE0));
        } catch (IOException e) {
            return false;
        }
    }

    private static void stopMusic() {
        if (musicPlayer != null) {
            musicPlayer.stop();
            musicPlayer.dispose();
            musicPlayer = null;
        }
        currentTrack = null;
    }

    private static double clamp(double value) { return Math.max(0, Math.min(1, value)); }
}
