package com.othello.view;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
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
    /** Mantiene vivi i player degli effetti finché il suono non è terminato. */
    private static final Set<MediaPlayer> EFFECT_PLAYERS = ConcurrentHashMap.newKeySet();
    /** File MP3 già rifiutati dal decoder JavaFX nella sessione corrente. */
    private static final Set<String> BROKEN_MEDIA = ConcurrentHashMap.newKeySet();
    /** URL utilizzabili da JavaFX, anche quando le risorse sono dentro un JAR. */
    private static final Map<String, String> MEDIA_LOCATIONS = new ConcurrentHashMap<>();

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
            musicPlayer = new MediaPlayer(new Media(mediaLocation(resource)));
            musicPlayer.setCycleCount(MediaPlayer.INDEFINITE);
            musicPlayer.setVolume(getMusicVolume());
            musicPlayer.setOnError(() -> stopMusic());
            currentTrack = track;
            musicPlayer.play();
        } catch (IOException | MediaException e) {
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
        playCue(skin, cue, true);
    }

    private static void playCue(BoardSkinManager.Skin skin, Cue cue, boolean allowClassicFallback) {
        if (getEffectsVolume() <= 0) return;
        String folder = switch (skin) {
            case CLASSIC -> "Default";
            case EVA01 -> "Eva";
            case HEAVEN_HELL -> "Hell";
        };
        String file = fileFor(skin, cue);
        String path = "/com/othello/view/audio/pieces/" + folder + "/" + file;
        URL resource = AudioManager.class.getResource(path);
        if (!isMp3(resource)) {
            playClassicFallback(skin, cue, allowClassicFallback);
            return;
        }
        String resourceKey = resource.toExternalForm();
        if (BROKEN_MEDIA.contains(resourceKey)) {
            playClassicFallback(skin, cue, allowClassicFallback);
            return;
        }
        try {
            Media media = new Media(mediaLocation(resource));
            MediaPlayer player = new MediaPlayer(media);
            EFFECT_PLAYERS.add(player);
            AtomicBoolean failed = new AtomicBoolean();
            player.setVolume(getEffectsVolume());
            player.setOnEndOfMedia(() -> disposeEffect(player));
            player.setOnError(() -> {
                if (failed.compareAndSet(false, true)) {
                    BROKEN_MEDIA.add(resourceKey);
                    System.err.println("File audio non supportato " + path + "; uso il cue classico.");
                    disposeEffect(player);
                    playClassicFallback(skin, cue, allowClassicFallback);
                }
            });
            player.setOnReady(player::play);
        } catch (IOException | MediaException e) {
            BROKEN_MEDIA.add(resourceKey);
            System.err.println("File audio non supportato " + path + "; uso il cue classico.");
            playClassicFallback(skin, cue, allowClassicFallback);
        }
    }

    private static void playClassicFallback(BoardSkinManager.Skin skin, Cue cue, boolean allowed) {
        if (allowed && skin != BoardSkinManager.Skin.CLASSIC) {
            playCue(BoardSkinManager.Skin.CLASSIC, cue, false);
        }
    }

    private static String fileFor(BoardSkinManager.Skin skin, Cue cue) {
        if (skin == BoardSkinManager.Skin.CLASSIC) {
            return cue == Cue.MOVE ? "Move.mp3" : "game-end.mp3";
        }
        return switch (cue) {
            case MOVE -> "Move.mp3";
            case VICTORY -> "Victory.mp3";
            case DEFEAT -> "Defeat.mp3";
            case DRAW -> "Draw.mp3";
        };
    }

    private static String mediaLocation(URL resource) throws IOException {
        if ("file".equalsIgnoreCase(resource.getProtocol())) return resource.toExternalForm();
        String key = resource.toExternalForm();
        String cached = MEDIA_LOCATIONS.get(key);
        if (cached != null) return cached;

        Path extracted = Files.createTempFile("othello-audio-", ".mp3");
        try (InputStream input = resource.openStream()) {
            Files.copy(input, extracted, StandardCopyOption.REPLACE_EXISTING);
        }
        extracted.toFile().deleteOnExit();
        String location = extracted.toUri().toString();
        MEDIA_LOCATIONS.put(key, location);
        return location;
    }

    private static void disposeEffect(MediaPlayer player) {
        EFFECT_PLAYERS.remove(player);
        player.dispose();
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
