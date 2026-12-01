package edu.emmanuel.groupset;

import java.util.Collection;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import org.springframework.stereotype.Component;

@Component
public class GameInstanceManager {
    private final ConcurrentMap<String, GameSession> games = new ConcurrentHashMap<>();

    public void addGame(GameSession gameSession) {
        games.put(gameSession.getGameId(), gameSession);
    }

    public GameSession getGame(String gameId) {
        return games.get(gameId);
    }

    public boolean hasGame(String gameId) {
        return games.containsKey(gameId);
    }

    public Collection<GameSession> getAllGames() {
        return games.values();
    }
}
