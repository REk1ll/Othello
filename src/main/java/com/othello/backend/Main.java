package com.othello.backend;

import java.util.Scanner;

public class Main {

    public static final int VUOTA = 0;
    public static final int NERO = 1;
    public static final int BIANCO = 2;

    // Tavolo 8x8: 0 = vuota, 1 = pedina nera, 2 = pedina bianca
    private int[][] tavolo;

    // Turno corrente (il Nero muove per primo)
    private int turno;

    // Costruttore: prepara la partita
    public Main() {
        tavolo = new int[8][8];
        turno = NERO;

        tavolo[3][3] = BIANCO;
        tavolo[3][4] = NERO;
        tavolo[4][3] = NERO;
        tavolo[4][4] = BIANCO;
    }

    public int getTurno() {
        return turno;
    }

    public void cambiaTurno() {
        if (turno == NERO) {
            turno = BIANCO;
        } else {
            turno = NERO;
        }
    }

    // Controlla che la posizione sia dentro al tavolo
    private boolean dentro(int riga, int colonna) {
        if (riga >= 0 && riga < 8 && colonna >= 0 && colonna < 8) {
            return true;
        } else {
            return false;
        }
    }

    // Conta quante pedine avversarie si catturano in una direzione.
    //dr e dc sono lo spostamento di riga e colonna (valori -1, 0, 1).
    // Restituisce 0 se in quella direzione non si cattura nulla.
    private int contaCatture(int riga, int colonna, int dr, int dc, int giocatore) {
        int avversario;
        if (giocatore == NERO) {
            avversario = BIANCO;
        } else {
            avversario = NERO;
        }

        int r = riga + dr;
        int c = colonna + dc;
        int contate = 0;

        // Finché trovo pedine avversarie, vado avanti
        while (dentro(r, c) && tavolo[r][c] == avversario) {
            contate++;
            r = r + dr;
            c = c + dc;
        }

        // La sequenza vale solo se finisce con una pedina del giocatore
        if (contate > 0 && dentro(r, c) && tavolo[r][c] == giocatore) {
            return contate;
        } else {
            return 0;
        }
    }

    // Una mossa è valida se la casella è vuota e cattura almeno una pedina
    public boolean mossaValida(int riga, int colonna, int giocatore) {
        if (!dentro(riga, colonna) || tavolo[riga][colonna] != VUOTA) {
            return false;
        }

        for (int dr = -1; dr <= 1; dr++) {
            for (int dc = -1; dc <= 1; dc++) {
                if (dr != 0 || dc != 0) {
                    if (contaCatture(riga, colonna, dr, dc, giocatore) > 0) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    // Controlla se il giocatore ha almeno una mossa possibile
    public boolean haMosse(int giocatore) {
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                if (mossaValida(r, c, giocatore)) {
                    return true;
                }
            }
        }
        return false;
    }

    // Gioca la mossa del giocatore di turno. Restituisce false se non è valida.
    public boolean giocaMossa(int riga, int colonna) {
        if (!mossaValida(riga, colonna, turno)) {
            return false;
        }

        // Metto la pedina nella casella scelta
        tavolo[riga][colonna] = turno;

        // Per ogni direzione, capovolgo le pedine catturate
        for (int dr = -1; dr <= 1; dr++) {
            for (int dc = -1; dc <= 1; dc++) {
                if (dr != 0 || dc != 0) {
                    int n = contaCatture(riga, colonna, dr, dc, turno);
                    for (int i = 1; i <= n; i++) {
                        tavolo[riga + dr * i][colonna + dc * i] = turno;
                    }
                }
            }
        }
        return true;
    }

    // La partita finisce quando nessuno dei due può muovere
    public boolean partitaFinita() {
        if (!haMosse(NERO) && !haMosse(BIANCO)) {
            return true;
        } else {
            return false;
        }
    }

    public int contaPedine(int giocatore) {
        int totale = 0;
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                if (tavolo[r][c] == giocatore) {
                    totale++;
                }
            }
        }
        return totale;
    }

    // Stampa il tavolo: X = Nero, O = Bianco, * = mossa possibile, . = vuota
    public void stampaTavolo() {
        System.out.println();
        System.out.println("    1 2 3 4 5 6 7 8   (colonne)");
        System.out.println("  +-----------------+");
        for (int r = 0; r < 8; r++) {
            System.out.print((r + 1) + " | ");
            for (int c = 0; c < 8; c++) {
                char simbolo;
                if (tavolo[r][c] == NERO) {
                    simbolo = 'X';
                } else if (tavolo[r][c] == BIANCO) {
                    simbolo = 'O';
                } else if (mossaValida(r, c, turno)) {
                    simbolo = '*';
                } else {
                    simbolo = '.';
                }
                System.out.print(simbolo + " ");
            }
            System.out.println("|");
        }
        System.out.println("  +-----------------+");
        System.out.println("(righe)");
        System.out.println("Nero (X): " + contaPedine(NERO) + "   Bianco (O): " + contaPedine(BIANCO));
    }

    private static String nomeGiocatore(int giocatore) {
        if (giocatore == NERO) {
            return "Nero (X)";
        } else {
            return "Bianco (O)";
        }
    }
}
