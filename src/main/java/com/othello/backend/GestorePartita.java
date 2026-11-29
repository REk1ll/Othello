package com.othello.backend;

import java.util.List;
import java.util.Map;

/**
 * Coordina il ciclo di gioco. Non sa se i giocatori sono umani o bot:
 * usa solo l'interfaccia Giocatore.
 */
public class GestorePartita {

    private final Othello gioco = new Othello();
    private final Map<Pedina, Giocatore> giocatori;
    private final VistaConsole vista;

    public GestorePartita(Giocatore nero, Giocatore bianco, VistaConsole vista) {
        this.giocatori = Map.of(Pedina.NERA, nero, Pedina.BIANCA, bianco);
        this.vista = vista;
    }

    public void avvia() {
        System.out.println("=== OTHELLO ===");

        while (!gioco.isTerminata()) {
            Pedina colore = gioco.getGiocatoreCorrente();
            Giocatore giocatore = giocatori.get(colore);
            List<Mossa> mosse = gioco.getMosseValide();

            vista.mostraStato(gioco, giocatore.getNome(), mosse);

            Posizione scelta = giocatore.sceglieMossa(gioco, mosse);
            if (scelta == null) {
                System.out.println("Partita interrotta.");
                return;
            }

            if (!gioco.esegui(scelta)) {
                throw new IllegalStateException("Mossa scelta non valida: " + scelta);
            }

            // Se il giocatore è ancora di turno, l'avversario non aveva mosse.
            if (!gioco.isTerminata() && gioco.getGiocatoreCorrente() == colore) {
                System.out.println("L'avversario non può muovere: turno passato.");
            }
        }

        vista.mostraFinale(gioco,
                giocatori.get(Pedina.NERA).getNome(),
                giocatori.get(Pedina.BIANCA).getNome());
    }
}
