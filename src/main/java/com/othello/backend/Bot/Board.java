
package com.othello.backend.Bot;

import java.util.ArrayList;
import java.util.List;

// Rappresenta la scacchiera e gestisce le operazioni sulle pedine.
public final class Board {

    // Valori utilizzati per rappresentare le caselle della scacchiera.
    public static final int EMPTY = 0;
    public static final int BLACK = 1;
    public static final int WHITE = 2;
    public static final int SIZE = 8;

    // Le 8 direzioni possibili in cui controllare le pedine avversarie.
    private static final int[][] DIRS = {
            {-1, -1}, {-1, 0}, {-1, 1},
            { 0, -1},          { 0, 1},
            { 1, -1}, { 1, 0}, { 1, 1}
    };

    // Matrice che contiene lo stato di ogni casella della scacchiera.
    private final int[][] cells;

    // Costruttore che crea la scacchiera con la posizione iniziale standard.
    public Board() {
        cells = new int[SIZE][SIZE];

        // Posiziona le quattro pedine iniziali al centro della scacchiera.
        cells[3][3] = WHITE;
        cells[4][4] = WHITE;
        cells[3][4] = BLACK;
        cells[4][3] = BLACK;
    }

    // Costruttore che crea una copia della scacchiera esistente.
    // La copia profonda permette di modificare la nuova scacchiera
    // senza modificare quella originale.
    public Board(Board other) {
        cells = new int[SIZE][SIZE];
        for (int r = 0; r < SIZE; r++) {
            System.arraycopy(other.cells[r], 0, cells[r], 0, SIZE);
        }
    }

    // Crea una scacchiera copiando i valori di una matrice già esistente.
    public Board(int[][] initialCells) {

        // Controlla che la matrice ricevuta abbia esattamente 8 righe.
        if (initialCells == null || initialCells.length != SIZE) {
            throw new IllegalArgumentException("Il tabellone deve avere 8 righe.");
        }

        cells = new int[SIZE][SIZE];

        // Controlla e copia ogni casella della matrice.
        for (int row = 0; row < SIZE; row++) {

            // Verifica che ogni riga contenga esattamente 8 caselle.
            if (initialCells[row] == null || initialCells[row].length != SIZE) {
                throw new IllegalArgumentException("Ogni riga deve avere 8 caselle.");
            }

            for (int col = 0; col < SIZE; col++) {
                int value = initialCells[row][col];

                // Controlla che il valore della casella sia valido.
                if (value < EMPTY || value > WHITE) {
                    throw new IllegalArgumentException("Valore casella non valido: " + value);
                }

                // Copia il valore nella nuova scacchiera.
                cells[row][col] = value;
            }
        }
    }

    // Restituisce il valore presente nella casella indicata.
    public int get(int row, int col) {
        return cells[row][col];
    }

    // Restituisce il colore della pedina avversaria.
    public static int opponent(int player) {
        return player == BLACK ? WHITE : BLACK;
    }

    // Controlla se una posizione si trova all'interno della scacchiera.
    public static boolean inside(int r, int c) {
        return r >= 0 && r < SIZE && c >= 0 && c < SIZE;
    }

    // Conta quante pedine di un determinato colore sono presenti.
    public int count(int player) {
        int n = 0;
        for (int r = 0; r < SIZE; r++)
            for (int c = 0; c < SIZE; c++)
                if (cells[r][c] == player) n++;
        return n;
    }

    // Cerca e restituisce tutte le mosse valide per il giocatore indicato.
    public List<Move> getValidMoves(int player) {
        List<Move> moves = new ArrayList<>();

        // Controlla tutte le caselle della scacchiera.
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {

                // Se la posizione permette di catturare almeno una pedina,
                // viene aggiunta all'elenco delle mosse disponibili.
                if (!getFlips(r, c, player).isEmpty()) {
                    moves.add(new Move(r, c));
                }
            }
        }
        return moves;
    }

    // Applica la mossa e capovolge i pezzi. Non fa controlli di turno.
    public void applyMove(Move move, int player) {

        // Recupera tutte le posizioni delle pedine da girare.
        List<int[]> flips = getFlips(move.getRow(), move.getCol(), player);

        // Se non ci sono pedine da catturare, la mossa non è valida.
        if (flips.isEmpty()) {
            throw new IllegalArgumentException("Mossa non valida: " + move);
        }

        // Inserisce la nuova pedina nella posizione scelta.
        cells[move.getRow()][move.getCol()] = player;

        // Cambia il colore di tutte le pedine catturate.
        for (int[] p : flips) {
            cells[p[0]][p[1]] = player;
        }
    }

    // Il gioco finisce se la scacchiera è piena o nessuno dei due può muovere.
    public boolean isGameOver() {

        // Controlla se non ci sono più caselle vuote oppure
        // se entrambi i giocatori non hanno mosse disponibili.
        return count(EMPTY) == 0
                || (getValidMoves(BLACK).isEmpty() && getValidMoves(WHITE).isEmpty());
    }

    // Controlla le otto direzioni e restituisce le posizioni
    // delle pedine avversarie che possono essere catturate.
    private List<int[]> getFlips(int row, int col, int player) {
        List<int[]> flips = new ArrayList<>();

        // Una mossa può essere effettuata solamente in una casella vuota.
        if (cells[row][col] != EMPTY) return flips;

        // Individua il colore dell'avversario.
        int opp = opponent(player);

        // Controlla tutte le direzioni possibili.
        for (int[] d : DIRS) {
            List<int[]> line = new ArrayList<>();

            int r = row + d[0];
            int c = col + d[1];

            // Continua a scorrere finché incontra pedine avversarie.
            while (inside(r, c) && cells[r][c] == opp) {
                line.add(new int[]{r, c});
                r += d[0];
                c += d[1];
            }

            // Se la sequenza di pedine avversarie termina con una pedina
            // del giocatore corrente, le posizioni vengono aggiunte alle catture.
            if (!line.isEmpty() && inside(r, c) && cells[r][c] == player) {
                flips.addAll(line);
            }
        }

        // Restituisce tutte le pedine che possono essere girate.
        return flips;
    }
}
