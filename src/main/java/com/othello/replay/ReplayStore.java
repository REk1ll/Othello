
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

// Si occupa di salvare e recuperare le partite utilizzando dei file
// memorizzati nella cartella locale dell'utente.
public final class ReplayStore {

    // Valore identificativo utilizzato per verificare che il file
    // letto appartenga effettivamente al programma Othello.
    private static final int MAGIC = 0x4F54484C;

    // Versione del formato utilizzato per salvare i dati della partita.
    // Permette di riconoscere eventuali versioni differenti dei file.
    private static final int FORMAT_VERSION = 1;

    // Numero massimo di mosse che possono essere lette da un file.
    private static final int MAX_MOVES = 64;

    // Percorso della cartella in cui vengono salvate le partite.
    // La cartella si trova nella directory personale dell'utente,
    // all'interno delle sottocartelle .othello/replays.
    private static final Path DIRECTORY = Path.of(
            System.getProperty("user.home"), ".othello", "replays");

    // Costruttore privato per impedire la creazione di oggetti
    // di questa classe, che contiene solamente metodi statici.
    private ReplayStore() { }

    // Salva una partita all'interno di un file.
    public static void save(ReplayGame game) throws IOException {

        // Crea la cartella di destinazione se non esiste già.
        Files.createDirectories(DIRECTORY);

        // Genera il nome del file utilizzando la data della partita
        // e un identificativo casuale per evitare nomi duplicati.
        String fileName = "game-" + game.playedAt() + "-" + UUID.randomUUID() + ".othello";

        // Combina il percorso della cartella con il nome del file.
        Path file = DIRECTORY.resolve(fileName);

        // Apre il file in scrittura utilizzando un flusso di dati.
        // BufferedOutputStream rende più efficiente la scrittura,
        // raccogliendo temporaneamente i dati prima di salvarli.
        // Il try-with-resources chiude automaticamente il file al termine.
        try (DataOutputStream out = new DataOutputStream(new BufferedOutputStream(Files.newOutputStream(file)))) {

            // Scrive nel file il valore identificativo e la versione del formato.
            out.writeInt(MAGIC);
            out.writeInt(FORMAT_VERSION);

            // Salva le informazioni generali della partita.
            out.writeLong(game.playedAt());
            out.writeUTF(game.mode());
            out.writeUTF(game.difficulty());
            out.writeUTF(game.skin().name());
            out.writeUTF(game.result());

            // Salva il punteggio finale dei due giocatori.
            out.writeInt(game.blackScore());
            out.writeInt(game.whiteScore());

            // Salva il numero totale di mosse effettuate.
            out.writeInt(game.moves().size());

            // Scorre tutte le mosse della partita e salva
            // le coordinate, il giocatore, la valutazione e la perdita di punteggio.
            for (ReplayMove move : game.moves()) {
                out.writeByte(move.row());
                out.writeByte(move.column());
                out.writeByte(move.player());
                out.writeUTF(move.grade().name());
                out.writeInt(move.scoreLoss());
            }
        }
    }

    // Recupera tutte le partite salvate nella cartella locale.
    public static List<ReplayGame> loadAll() throws IOException {

        // Se la cartella non esiste, restituisce una lista vuota.
        if (!Files.isDirectory(DIRECTORY)) return List.of();

        // Apre un flusso contenente i file presenti nella cartella.
        // Il try-with-resources chiude automaticamente il flusso al termine.
        try (Stream<Path> files = Files.list(DIRECTORY)) {

            // Filtra i file con estensione .othello.
            // Legge ogni partita, elimina quelle non valide
            // e ordina i risultati dalla partita più recente alla più vecchia.
            return files.filter(path -> path.getFileName().toString().endsWith(".othello"))
                    .map(ReplayStore::readSafely)
                    .filter(java.util.Objects::nonNull)
                    .sorted(Comparator.comparingLong(ReplayGame::playedAt).reversed())
                    .toList();
        }
    }

    // Legge un singolo file e ricostruisce la partita salvata.
    // Se il file contiene dati non validi oppure non può essere letto,
    // restituisce null senza interrompere il caricamento delle altre partite.
    private static ReplayGame readSafely(Path path) {

        // Apre il file in lettura utilizzando un flusso di dati.
        // BufferedInputStream rende più efficiente la lettura dei dati.
        // Il try-with-resources chiude automaticamente il file al termine.
        try (DataInputStream in = new DataInputStream(new BufferedInputStream(Files.newInputStream(path)))) {

            // Controlla che il file appartenga al programma
            // e che utilizzi la versione del formato supportata.
            if (in.readInt() != MAGIC || in.readInt() != FORMAT_VERSION) return null;

            // Legge le informazioni generali della partita.
            long playedAt = in.readLong();
            String mode = in.readUTF();
            String difficulty = in.readUTF();

            // Recupera il tema grafico utilizzato durante la partita
            // convertendo il nome salvato nel relativo valore dell'enum.
            BoardSkinManager.Skin skin = BoardSkinManager.Skin.valueOf(in.readUTF());

            String result = in.readUTF();

            // Legge il punteggio finale dei due giocatori.
            int blackScore = in.readInt();
            int whiteScore = in.readInt();

            // Legge il numero di mosse presenti nel file.
            int count = in.readInt();

            // Controlla che il numero di mosse sia compreso
            // tra zero e il numero massimo consentito.
            if (count < 0 || count > MAX_MOVES) return null;

            // Crea una lista che conterrà tutte le mosse recuperate dal file.
            List<ReplayMove> moves = new java.util.ArrayList<>(count);

            // Legge una alla volta tutte le mosse salvate.
            for (int i = 0; i < count; i++) {

                // Ricostruisce ogni mossa recuperando le coordinate,
                // il giocatore, il giudizio e la perdita di punteggio.
                moves.add(new ReplayMove(in.readUnsignedByte(), in.readUnsignedByte(),
                        in.readUnsignedByte(), MoveGrade.valueOf(in.readUTF()), in.readInt()));
            }

            // Crea e restituisce l'oggetto ReplayGame
            // contenente tutte le informazioni recuperate dal file.
            return new ReplayGame(playedAt, mode, difficulty, skin, result,
                    blackScore, whiteScore, moves);

        // Gestisce gli errori di lettura e i valori non validi,
        // restituendo null se il file non può essere ricostruito.
        } catch (IOException | IllegalArgumentException e) {
            return null;
        }
    }

    // Restituisce la data e l'ora attuali espresse in millisecondi.
    public static long now() {
        return Instant.now().toEpochMilli();
    }
}
