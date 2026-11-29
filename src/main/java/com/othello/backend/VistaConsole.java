package com.othello.backend;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** Si occupa solo di mostrare lo stato in console. */
public class VistaConsole {

    private static final char SIMBOLO_NERA = 'X';
    private static final char SIMBOLO_BIANCA = 'O';
    private static final char SIMBOLO_VUOTA = '.';
    private static final char SIMBOLO_SUGGERITA = '*';

    public void mostraStato(Othello gioco, String nomeGiocatore, List<Mossa> mosseValide) {
        stampaTabellone(gioco.getGriglia(), mosseValide);
        System.out.printf("Punteggio  X (nere): %d   O (bianche): %d%n",
                gioco.conta(Pedina.NERA), gioco.conta(Pedina.BIANCA));
        System.out.println("Turno di: " + nomeGiocatore + " (" + simbolo(gioco.getGiocatoreCorrente()) + ")");
        System.out.println("Mosse disponibili: " + mosseValide.size());
    }

    public void mostraFinale(Othello gioco, String nomeNero, String nomeBianco) {
        int nere = gioco.conta(Pedina.NERA);
        int bianche = gioco.conta(Pedina.BIANCA);

        stampaTabellone(gioco.getGriglia(), List.of());
        System.out.println("=== FINE PARTITA ===");
        System.out.printf("%s (X): %d   -   %s (O): %d%n", nomeNero, nere, nomeBianco, bianche);

        if (nere > bianche) {
            System.out.println("Vince " + nomeNero + "!");
        } else if (bianche > nere) {
            System.out.println("Vince " + nomeBianco + "!");
        } else {
            System.out.println("Pareggio!");
        }
    }

    public void stampaTabellone(Pedina[][] griglia, List<Mossa> suggerite) {
        Set<Posizione> daEvidenziare = suggerite.stream()
                .map(Mossa::posizione)
                .collect(Collectors.toSet());

        StringBuilder sb = new StringBuilder("   ");
        for (int c = 0; c < Othello.DIMENSIONE; c++) {
            sb.append((char) ('A' + c)).append(' ');
        }
        sb.append('\n');

        for (int r = 0; r < Othello.DIMENSIONE; r++) {
            sb.append(r + 1).append("  ");
            for (int c = 0; c < Othello.DIMENSIONE; c++) {
                Pedina p = griglia[r][c];
                char ch;
                if (p == Pedina.VUOTA && daEvidenziare.contains(new Posizione(r, c))) {
                    ch = SIMBOLO_SUGGERITA;
                } else {
                    ch = simbolo(p);
                }
                sb.append(ch).append(' ');
            }
            sb.append('\n');
        }
        System.out.print(sb);
    }

    private char simbolo(Pedina p) {
        return switch (p) {
            case NERA -> SIMBOLO_NERA;
            case BIANCA -> SIMBOLO_BIANCA;
            case VUOTA -> SIMBOLO_VUOTA;
        };
    }
}
