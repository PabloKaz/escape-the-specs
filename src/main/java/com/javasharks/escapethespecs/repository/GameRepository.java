package com.javasharks.escapethespecs.repository;

import com.javasharks.escapethespecs.model.Game;

import java.util.Optional;
import java.util.UUID;

/** Almacenamiento de partidas (research.md R-02). */
public interface GameRepository {

    Game save(Game game);

    Optional<Game> findById(UUID id);
}
