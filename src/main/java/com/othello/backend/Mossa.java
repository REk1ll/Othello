package com.othello.backend;

import java.util.List;

public record Mossa(Posizione posizione, List<Posizione> catture) {
}
