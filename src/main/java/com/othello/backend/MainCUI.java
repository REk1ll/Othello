package com.othello.backend;

import java.util.Scanner;

public class MainCUI {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // Modalità single player: due umani sulla stessa console.
        // In futuro la scelta "vs bot" andrà in una classe dedicata
        // che creerà un GiocatoreBot al posto di uno dei due GiocatoreConsole.
        Giocatore nero = new GiocatoreConsole("Giocatore 1", scanner);
        Giocatore bianco = new GiocatoreConsole("Giocatore 2", scanner);

        new GestorePartita(nero, bianco, new VistaConsole()).avvia();

        scanner.close();
    }
}
