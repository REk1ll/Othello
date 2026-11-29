package com.othello.replay;

import com.othello.view.BoardSkinManager;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

/** Archivia una partita per file nella cartella dati locale dell'utente. */
public final class ReplayStore {
    private static final int MAGIC = 0x4F54484C;
    private static final int FORMAT_VERSION = 1;
    private static final int MAX_MOVES = 64;
    private static final Path DIRECTORY = Path.of(
            System.getProperty("user.home"), ".othello", "replays");

    private ReplayStore() { }

    public static void save(ReplayGame game) throws IOException {
        Files.createDirectories(DIRECTORY);
        String fileName = "game-" + game.playedAt() + "-" + UUID.randomUUID() + ".othello";
        Path file = DIRECTORY.resolve(fileName);
        try (DataOutputStream out = new DataOutputStream(new BufferedOutputStream(Files.newOutputStream(file)))) {
            out.writeInt(MAGIC);
            out.writeInt(FORMAT_VERSION);
            out.writeLong(game.playedAt());
            out.writeUTF(game.mode());
            out.writeUTF(game.difficulty());
            out.writeUTF(game.skin().name());
            out.writeUTF(game.result());
            out.writeInt(game.blackScore());
            out.writeInt(game.whiteScore());
            out.writeInt(game.moves().size());
            for (ReplayMove move : game.moves()) {
                out.writeByte(move.row());
                out.writeByte(move.column());
                out.writeByte(move.player());
                out.writeUTF(move.grade().name());
                out.writeInt(move.scoreLoss());
            }
        }
    }

    public static List<ReplayGame> loadAll() throws IOException {
        if (!Files.isDirectory(DIRECTORY)) return List.of();
        try (Stream<Path> files = Files.list(DIRECTORY)) {
            return files.filter(path -> path.getFileName().toString().endsWith(".othello"))
                    .map(ReplayStore::readSafely)
                    .filter(java.util.Objects::nonNull)
                    .sorted(Comparator.comparingLong(ReplayGame::playedAt).reversed())
                    .toList();
        }
    }

    private static ReplayGame readSafely(Path path) {
        try (DataInputStream in = new DataInputStream(new BufferedInputStream(Files.newInputStream(path)))) {
            if (in.readInt() != MAGIC || in.readInt() != FORMAT_VERSION) return null;
            long playedAt = in.readLong();
            String mode = in.readUTF();
            String difficulty = in.readUTF();
            BoardSkinManager.Skin skin = BoardSkinManager.Skin.valueOf(in.readUTF());
            String result = in.readUTF();
            int blackScore = in.readInt();
            int whiteScore = in.readInt();
            int count = in.readInt();
            if (count < 0 || count > MAX_MOVES) return null;

            List<ReplayMove> moves = new java.util.ArrayList<>(count);
            for (int i = 0; i < count; i++) {
                moves.add(new ReplayMove(in.readUnsignedByte(), in.readUnsignedByte(),
                        in.readUnsignedByte(), MoveGrade.valueOf(in.readUTF()), in.readInt()));
            }
            return new ReplayGame(playedAt, mode, difficulty, skin, result,
                    blackScore, whiteScore, moves);
        } catch (IOException | IllegalArgumentException e) {
            return null;
        }
    }

    public static long now() {
        return Instant.now().toEpochMilli();
    }
}
