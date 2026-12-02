package edu.emmanuel.groupset;

import java.util.Collection;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import org.springframework.stereotype.Component;

@Component
public class GameInstanceManager {
    private final ConcurrentMap<String, GameSession> games = new ConcurrentHashMap<>();
    private final ConcurrentMap<String, String> sessionGames = new ConcurrentHashMap<>();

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

    public void bindSession(String sessionId, GameSession gameSession) {
        if (sessionId == null) {
            return;
        }
        sessionGames.put(sessionId, gameSession.getGameId());
    }

    public GameSession getGameForSession(String sessionId) {
        if (sessionId == null) {
            return null;
        }
        String gameId = sessionGames.get(sessionId);
        return gameId == null ? null : games.get(gameId);
    }

    public GameSession removePlayerFromCurrentGame(String sessionId) {
        if (sessionId == null) {
            return null;
        }
        String gameId = sessionGames.remove(sessionId);
        if (gameId == null) {
            return null;
        }
        GameSession gameSession = games.get(gameId);
        if (gameSession != null) {
            gameSession.removePlayer(sessionId);
        }
        return gameSession;
    }
}
