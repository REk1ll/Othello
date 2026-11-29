package com.othello.backend;

import java.util.List;
import java.util.Map;

// Coordina il ciclo di gioco. Non distingue tra giocatore umano e Bot,
// ma utilizza l'interfaccia Giocatore per gestire entrambi.
public class GestorePartita {

    // Crea una nuova partita di Othello.
    private final Othello gioco = new Othello();

    // Associa a ogni colore il rispettivo giocatore.
    private final Map<Pedina, Giocatore> giocatori;

    // Gestisce la visualizzazione delle informazioni nella console.
    private final VistaConsole vista;

    // Costruttore: riceve i due giocatori e la vista della partita.
    public GestorePartita(Giocatore nero, Giocatore bianco, VistaConsole vista) {
        this.giocatori = Map.of(Pedina.NERA, nero, Pedina.BIANCA, bianco);
        this.vista = vista;
    }

    // Avvia e gestisce il ciclo principale della partita.
    public void avvia() {
        System.out.println("=== OTHELLO ===");

        // Continua la partita finché non viene raggiunta la condizione di fine.
        while (!gioco.isTerminata()) {

            // Recupera il colore del giocatore che deve effettuare la mossa.
            Pedina colore = gioco.getGiocatoreCorrente();

            // Individua il giocatore associato al colore corrente.
            Giocatore giocatore = giocatori.get(colore);

            // Recupera tutte le mosse legali disponibili.
            List<Mossa> mosse = gioco.getMosseValide();

            // Mostra la scacchiera, il punteggio e le mosse disponibili.
            vista.mostraStato(gioco, giocatore.getNome(), mosse);

            // Chiede al giocatore di scegliere una posizione.
            Posizione scelta = giocatore.sceglieMossa(gioco, mosse);

            // Se la scelta è null, la partita viene interrotta.
            if (scelta == null) {
                System.out.println("Partita interrotta.");
                return;
            }

            // Esegue la mossa scelta sulla scacchiera.
            if (!gioco.esegui(scelta)) {
                throw new IllegalStateException("Mossa scelta non valida: " + scelta);
            }

            // Se il giocatore è ancora di turno, l'avversario non aveva mosse.
            if (!gioco.isTerminata() && gioco.getGiocatoreCorrente() == colore) {
                System.out.println("L'avversario non può muovere: turno passato.");
            }
        }

        // Quando la partita termina, mostra il risultato finale
        // con i nomi dei giocatori e i rispettivi punteggi.
        vista.mostraFinale(gioco,
                giocatori.get(Pedina.NERA).getNome(),
                giocatori.get(Pedina.BIANCA).getNome());
    }
}
