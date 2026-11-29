package com.othello.backend;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Logica pura del gioco Othello (nessun I/O).
 * Può essere usata identica dalla versione console e da quella JavaFX.
 */
public class Othello {

    public static final int DIMENSIONE = 8;

    /** Le 8 direzioni in cui cercare le catture. */
    private static final int[][] DIREZIONI = {
            {-1, -1}, {-1, 0}, {-1, 1},
            {0, -1},           {0, 1},
            {1, -1},  {1, 0},  {1, 1}
    };

    private final Pedina[][] griglia = new Pedina[DIMENSIONE][DIMENSIONE];
    private Pedina giocatoreCorrente = Pedina.NERA; // il nero inizia
    private boolean terminata = false;

    public Othello() {
        for (Pedina[] riga : griglia) {
            Arrays.fill(riga, Pedina.VUOTA);
        }
        int m = DIMENSIONE / 2;
        griglia[m - 1][m - 1] = Pedina.BIANCA;
        griglia[m - 1][m] = Pedina.NERA;
        griglia[m][m - 1] = Pedina.NERA;
        griglia[m][m] = Pedina.BIANCA;
    }

    // ---------- Lettura dello stato (usata da console e GUI) ----------

    public Pedina getCella(Posizione p) {
        return griglia[p.riga()][p.colonna()];
    }

    /** Copia difensiva della griglia: la GUI può leggerla senza rischi. */
    public Pedina[][] getGriglia() {
        Pedina[][] copia = new Pedina[DIMENSIONE][DIMENSIONE];
        for (int r = 0; r < DIMENSIONE; r++) {
            copia[r] = griglia[r].clone();
        }
        return copia;
    }

    public Pedina getGiocatoreCorrente() {
        return giocatoreCorrente;
    }

    public boolean isTerminata() {
        return terminata;
    }

    public int conta(Pedina colore) {
        int n = 0;
        for (Pedina[] riga : griglia) {
            for (Pedina cella : riga) {
                if (cella == colore) n++;
            }
        }
        return n;
    }

    // ---------- Regole ----------

    /** Mosse valide per il giocatore di turno. */
    public List<Mossa> getMosseValide() {
        return calcolaMosseValide(giocatoreCorrente);
    }

    /** Mosse valide per un colore qualsiasi. */
    public List<Mossa> calcolaMosseValide(Pedina colore) {
        List<Mossa> mosse = new ArrayList<>();
        for (int r = 0; r < DIMENSIONE; r++) {
            for (int c = 0; c < DIMENSIONE; c++) {
                Posizione p = new Posizione(r, c);
                if (getCella(p) != Pedina.VUOTA) continue;
                List<Posizione> catture = catture(p, colore);
                if (!catture.isEmpty()) {
                    mosse.add(new Mossa(p, catture));
                }
            }
        }
        return mosse;
    }

    /** Pedine avversarie che verrebbero catturate giocando 'colore' in 'p'. */
    public List<Posizione> catture(Posizione p, Pedina colore) {
        List<Posizione> tutte = new ArrayList<>();
        Pedina avversario = colore.opposto();

        for (int[] d : DIREZIONI) {
            List<Posizione> linea = new ArrayList<>();
            int r = p.riga() + d[0];
            int c = p.colonna() + d[1];

            while (dentro(r, c) && griglia[r][c] == avversario) {
                linea.add(new Posizione(r, c));
                r += d[0];
                c += d[1];
            }
            // La linea è valida solo se termina con una pedina propria.
            if (!linea.isEmpty() && dentro(r, c) && griglia[r][c] == colore) {
                tutte.addAll(linea);
            }
        }
        return tutte;
    }

    /**
     * Esegue la mossa per il giocatore di turno.
     * @return true se la mossa è stata applicata, false se non valida.
     */
    public boolean esegui(Posizione p) {
        if (terminata) return false;
        for (Mossa m : getMosseValide()) {
            if (m.posizione().equals(p)) {
                applica(m);
                return true;
            }
        }
        return false;
    }

    private void applica(Mossa m) {
        griglia[m.posizione().riga()][m.posizione().colonna()] = giocatoreCorrente;
        for (Posizione c : m.catture()) {
            griglia[c.riga()][c.colonna()] = giocatoreCorrente;
        }
        giocatoreCorrente = giocatoreCorrente.opposto();
        aggiornaTurno();
    }

    /**
     * Se il giocatore di turno non può muovere, il turno passa all'avversario.
     * Se nessuno può muovere, la partita è finita.
     */
    private void aggiornaTurno() {
        if (!calcolaMosseValide(giocatoreCorrente).isEmpty()) return;

        giocatoreCorrente = giocatoreCorrente.opposto();
        if (calcolaMosseValide(giocatoreCorrente).isEmpty()) {
            terminata = true;
        }
    }

    private static boolean dentro(int r, int c) {
        return r >= 0 && r < DIMENSIONE && c >= 0 && c < DIMENSIONE;
    }
}
