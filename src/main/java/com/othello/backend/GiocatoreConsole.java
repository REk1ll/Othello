
package com.othello.backend;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/** Giocatore umano che inserisce le mosse da tastiera (es. "D3"). */
public class GiocatoreConsole implements Giocatore {

    private final String nome;
    private final Scanner scanner;

    // Costruttore: assegna il nome al giocatore e riceve lo Scanner per leggere gli input.
    public GiocatoreConsole(String nome, Scanner scanner) {
        this.nome = nome;
        this.scanner = scanner;
    }

    // Restituisce il nome del giocatore.
    @Override
    public String getNome() {
        return nome;
    }

    // Gestisce l'inserimento della mossa da parte del giocatore umano.
    @Override
    public Posizione sceglieMossa(Othello gioco, List<Mossa> mosseValide) {
        while (true) {
            System.out.print(nome + ", inserisci la mossa (es. D3, oppure Q per uscire): ");

            // Controlla se ci sono ancora dati da leggere.
            if (!scanner.hasNextLine()) return null;

            /* Legge l'inserimento, elimina gli spazi iniziali e finali
            */ e converte le lettere in maiuscolo.
            String input = scanner.nextLine().trim().toUpperCase();

            // Se il giocatore inserisce Q, termina la scelta della mossa.
            if (input.equals("Q")) return null;

            // Converte la stringa inserita in una posizione della scacchiera.
            Optional<Posizione> parsed = parse(input);

            // Controlla se il formato delle coordinate è corretto.
            if (parsed.isEmpty()) {
                System.out.println("Formato non valido. Usa una lettera A-H seguita da un numero 1-8.");
                continue;
            }

            Posizione p = parsed.get();

            /* Verifica che la posizione scelta sia presente
            */ nell'elenco delle mosse legali disponibili.
            boolean valida = mosseValide.stream().anyMatch(m -> m.posizione().equals(p));

            if (!valida) {
                System.out.println("Mossa non valida in questa posizione.");
                continue;
            }

            // Se la posizione è valida, la restituisce al programma.
            return p;
        }
    }

    /** Converte "D3" in Posizione(riga=2, colonna=3). */
    static Optional<Posizione> parse(String s) {

        // Controlla che la stringa contenga esattamente due caratteri.
        if (s.length() != 2) return Optional.empty();

        // Separa la lettera della colonna dal numero della riga.
        char col = s.charAt(0);
        char row = s.charAt(1);

        // Controlla che la colonna sia compresa tra A e H.
        if (col < 'A' || col >= 'A' + Othello.DIMENSIONE) return Optional.empty();

        // Controlla che la riga sia compresa tra 1 e 8.
        if (row < '1' || row >= '1' + Othello.DIMENSIONE) return Optional.empty();

        /* Converte le coordinate inserite in indici numerici
        */ e crea un nuovo oggetto Posizione.
        return Optional.of(new Posizione(row - '1', col - 'A'));
    }
}
