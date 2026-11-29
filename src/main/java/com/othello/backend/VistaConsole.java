package com.othello.backend;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

// Si occupa solo di mostrare lo stato del gioco nella console.
public class VistaConsole {

    // Simboli utilizzati per rappresentare le pedine e le caselle.
    private static final char SIMBOLO_NERA = 'X';
    private static final char SIMBOLO_BIANCA = 'O';
    private static final char SIMBOLO_VUOTA = '.';
    private static final char SIMBOLO_SUGGERITA = '*';

    // Mostra la scacchiera, il punteggio e le informazioni sul turno corrente.
    public void mostraStato(Othello gioco, String nomeGiocatore, List<Mossa> mosseValide) {

        // Stampa la scacchiera evidenziando le mosse disponibili.
        stampaTabellone(gioco.getGriglia(), mosseValide);

        // Mostra il numero di pedine nere e bianche presenti sulla scacchiera.
        System.out.printf("Punteggio  X (nere): %d   O (bianche): %d%n",
                gioco.conta(Pedina.NERA), gioco.conta(Pedina.BIANCA));

        // Indica quale giocatore deve effettuare la prossima mossa.
        System.out.println("Turno di: " + nomeGiocatore + " (" + simbolo(gioco.getGiocatoreCorrente()) + ")");

        // Mostra il numero di mosse legali disponibili.
        System.out.println("Mosse disponibili: " + mosseValide.size());
    }

    // Mostra il risultato finale della partita e dichiara il vincitore.
    public void mostraFinale(Othello gioco, String nomeNero, String nomeBianco) {

        // Calcola il numero finale di pedine per ciascun giocatore.
        int nere = gioco.conta(Pedina.NERA);
        int bianche = gioco.conta(Pedina.BIANCA);

        // Stampa la scacchiera senza evidenziare mosse disponibili.
        stampaTabellone(gioco.getGriglia(), List.of());

        System.out.println("=== FINE PARTITA ===");

        // Mostra i nomi dei giocatori e i rispettivi punteggi.
        System.out.printf("%s (X): %d   -   %s (O): %d%n", nomeNero, nere, nomeBianco, bianche);

        // Confronta i punteggi per stabilire il vincitore.
        if (nere > bianche) {
            System.out.println("Vince " + nomeNero + "!");
        } else if (bianche > nere) {
            System.out.println("Vince " + nomeBianco + "!");
        } else {
            System.out.println("Pareggio!");
        }
    }

    // Stampa la scacchiera con le coordinate e le eventuali mosse suggerite.
    public void stampaTabellone(Pedina[][] griglia, List<Mossa> suggerite) {

        // Crea un insieme contenente le posizioni delle mosse suggerite.
        Set<Posizione> daEvidenziare = suggerite.stream()
                .map(Mossa::posizione)
                .collect(Collectors.toSet());

        // Crea una stringa per contenere la rappresentazione della scacchiera.
        StringBuilder sb = new StringBuilder("   ");

        // Stampa le lettere delle colonne (da A a H).
        for (int c = 0; c < Othello.DIMENSIONE; c++) {
            sb.append((char) ('A' + c)).append(' ');
        }
        sb.append('\n');

        // Scorre tutte le righe e le colonne della scacchiera.
        for (int r = 0; r < Othello.DIMENSIONE; r++) {
            sb.append(r + 1).append("  ");

            for (int c = 0; c < Othello.DIMENSIONE; c++) {

                // Recupera la pedina presente nella casella corrente.
                Pedina p = griglia[r][c];
                char ch;

                // Se la casella è vuota e rappresenta una mossa disponibile,
                // viene mostrata con il simbolo '*'.
                if (p == Pedina.VUOTA && daEvidenziare.contains(new Posizione(r, c))) {
                    ch = SIMBOLO_SUGGERITA;
                } else {
                    // Altrimenti utilizza il simbolo corrispondente alla pedina.
                    ch = simbolo(p);
                }

                sb.append(ch).append(' ');
            }

            // Passa alla riga successiva.
            sb.append('\n');
        }

        // Stampa la rappresentazione completa della scacchiera.
        System.out.print(sb);
    }

    // Restituisce il carattere corrispondente al tipo di pedina.
    private char simbolo(Pedina p) {
        return switch (p) {
            case NERA -> SIMBOLO_NERA;
            case BIANCA -> SIMBOLO_BIANCA;
            case VUOTA -> SIMBOLO_VUOTA;
        };
    }
}
