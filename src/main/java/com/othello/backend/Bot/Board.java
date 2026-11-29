package com.othello.backend.Bot;

import java.util.ArrayList;
import java.util.List;

public final class Board {

    public static final int EMPTY = 0;
    public static final int BLACK = 1;
    public static final int WHITE = 2;
    public static final int SIZE = 8;

    private static final int[][] DIRS = {
            {-1, -1}, {-1, 0}, {-1, 1},
            { 0, -1},          { 0, 1},
            { 1, -1}, { 1, 0}, { 1, 1}
    };

    private final int[][] cells;

    /** Posizione iniziale standard */
    public Board() {
        cells = new int[SIZE][SIZE];
        cells[3][3] = WHITE;
        cells[4][4] = WHITE;
        cells[3][4] = BLACK;
        cells[4][3] = BLACK;
    }

    /** Copia profonda, usata dal motore per simulare le mosse */
    public Board(Board other) {
        cells = new int[SIZE][SIZE];
        for (int r = 0; r < SIZE; r++) {
            System.arraycopy(other.cells[r], 0, cells[r], 0, SIZE);
        }
    }

    /** Crea una copia del tabellone da una matrice 8x8 (0 vuoto, 1 nero, 2 bianco). */
    public Board(int[][] initialCells) {
        if (initialCells == null || initialCells.length != SIZE) {
            throw new IllegalArgumentException("Il tabellone deve avere 8 righe.");
        }
        cells = new int[SIZE][SIZE];
        for (int row = 0; row < SIZE; row++) {
            if (initialCells[row] == null || initialCells[row].length != SIZE) {
                throw new IllegalArgumentException("Ogni riga deve avere 8 caselle.");
            }
            for (int col = 0; col < SIZE; col++) {
                int value = initialCells[row][col];
                if (value < EMPTY || value > WHITE) {
                    throw new IllegalArgumentException("Valore casella non valido: " + value);
                }
                cells[row][col] = value;
            }
        }
    }

    public int get(int row, int col) {
        return cells[row][col];
    }

    public static int opponent(int player) {
        return player == BLACK ? WHITE : BLACK;
    }

    public static boolean inside(int r, int c) {
        return r >= 0 && r < SIZE && c >= 0 && c < SIZE;
    }

    public int count(int player) {
        int n = 0;
        for (int r = 0; r < SIZE; r++)
            for (int c = 0; c < SIZE; c++)
                if (cells[r][c] == player) n++;
        return n;
    }

    public List<Move> getValidMoves(int player) {
        List<Move> moves = new ArrayList<>();
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                if (!getFlips(r, c, player).isEmpty()) {
                    moves.add(new Move(r, c));
                }
            }
        }
        return moves;
    }

    /** Applica la mossa e capovolge i pezzi. Non fa controlli di turno. */
    public void applyMove(Move move, int player) {
        List<int[]> flips = getFlips(move.getRow(), move.getCol(), player);
        if (flips.isEmpty()) {
            throw new IllegalArgumentException("Mossa non valida: " + move);
        }
        cells[move.getRow()][move.getCol()] = player;
        for (int[] p : flips) {
            cells[p[0]][p[1]] = player;
        }
    }

    /** Il gioco finisce se la scacchiera è piena o nessuno dei due può muovere */
    public boolean isGameOver() {
        return count(EMPTY) == 0
                || (getValidMoves(BLACK).isEmpty() && getValidMoves(WHITE).isEmpty());
    }

    private List<int[]> getFlips(int row, int col, int player) {
        List<int[]> flips = new ArrayList<>();
        if (cells[row][col] != EMPTY) return flips;

        int opp = opponent(player);
        for (int[] d : DIRS) {
            List<int[]> line = new ArrayList<>();
            int r = row + d[0];
            int c = col + d[1];
            while (inside(r, c) && cells[r][c] == opp) {
                line.add(new int[]{r, c});
                r += d[0];
                c += d[1];
            }
            if (!line.isEmpty() && inside(r, c) && cells[r][c] == player) {
                flips.addAll(line);
            }
        }
        return flips;
    }
}
