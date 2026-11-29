package com.othello.backend;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/** Giocatore umano che inserisce le mosse da tastiera (es. "D3"). */
public class GiocatoreConsole implements Giocatore {

    private final String nome;
    private final Scanner scanner;

    public GiocatoreConsole(String nome, Scanner scanner) {
        this.nome = nome;
        this.scanner = scanner;
    }

    @Override
    public String getNome() {
        return nome;
    }

    @Override
    public Posizione sceglieMossa(Othello gioco, List<Mossa> mosseValide) {
        while (true) {
            System.out.print(nome + ", inserisci la mossa (es. D3, oppure Q per uscire): ");
            if (!scanner.hasNextLine()) return null;

            String input = scanner.nextLine().trim().toUpperCase();
            if (input.equals("Q")) return null;

            Optional<Posizione> parsed = parse(input);
            if (parsed.isEmpty()) {
                System.out.println("Formato non valido. Usa una lettera A-H seguita da un numero 1-8.");
                continue;
            }

            Posizione p = parsed.get();
            boolean valida = mosseValide.stream().anyMatch(m -> m.posizione().equals(p));
            if (!valida) {
                System.out.println("Mossa non valida in questa posizione.");
                continue;
            }
            return p;
        }
    }

    /** Converte "D3" in Posizione(riga=2, colonna=3). */
    static Optional<Posizione> parse(String s) {
        if (s.length() != 2) return Optional.empty();
        char col = s.charAt(0);
        char row = s.charAt(1);
        if (col < 'A' || col >= 'A' + Othello.DIMENSIONE) return Optional.empty();
        if (row < '1' || row >= '1' + Othello.DIMENSIONE) return Optional.empty();
        return Optional.of(new Posizione(row - '1', col - 'A'));
    }
}
