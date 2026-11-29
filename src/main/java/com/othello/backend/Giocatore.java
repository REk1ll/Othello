package com.othello.backend;

import java.util.List;

/**
 * Contratto per chi sceglie le mosse: umano da console, da GUI o bot.
 */
public interface Giocatore {

    String getNome();

    /**
     * Sceglie una mossa tra quelle valide.
     * @return la posizione scelta, oppure null per abbandonare la partita.
     */
    Posizione sceglieMossa(Othello gioco, List<Mossa> mosseValide);
}
