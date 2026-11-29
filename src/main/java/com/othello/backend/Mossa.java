package com.othello.backend;

import java.util.List;

// Rappresenta una mossa effettuata sulla scacchiera.
public record Mossa(Posizione posizione, List<Posizione> catture) {

    // posizione indica la casella in cui viene inserita la nuova pedina.
    //catture contiene l'elenco delle posizioni delle pedine avversarie
    // che verranno girate con questa mossa.
}
