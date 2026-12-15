package com.javasharks.escapethespecs.repository;

import com.javasharks.escapethespecs.model.Game;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Repositorio en memoria: cada partida vive mientras la aplicación está en ejecución y se pierde
 * al reiniciar, como permite RT-004 (CLR-014).
 */
@Repository
public class InMemoryGameRepository implements GameRepository {

    private final Map<UUID, Game> games = new ConcurrentHashMap<>();

    @Override
    public Game save(Game game) {
        games.put(game.id(), game);
        return game;
    }

    @Override
    public Optional<Game> findById(UUID id) {
        return Optional.ofNullable(games.get(id));
    }
}
