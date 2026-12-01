package edu.emmanuel.groupset;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

public class GameSession {
    private final String gameId;
    private final String creatorName;
    private final String creatorSessionId;
    private volatile boolean acceptingPlayers = true;
    private final List<Player> players = new CopyOnWriteArrayList<>();

    public GameSession(String gameId, String creatorName, String creatorSessionId) {
        this.gameId = gameId;
        this.creatorName = creatorName;
        this.creatorSessionId = creatorSessionId;
    }

    public String getGameId() {
        return gameId;
    }

    public String getCreatorName() {
        return creatorName;
    }

    public boolean isAcceptingPlayers() {
        return acceptingPlayers;
    }

    public void setAcceptingPlayers(boolean acceptingPlayers) {
        this.acceptingPlayers = acceptingPlayers;
    }

    public List<Player> getPlayers() {
        return List.copyOf(players);
    }

    public List<String> getPlayerNames() {
        return players.stream().map(Player::getName).toList();
    }

    public String getTopic() {
        return "/topic/game/" + gameId;
    }

    public boolean hasPlayerSession(String sessionId) {
        return players.stream()
                .anyMatch(player -> Objects.equals(player.getSessionId(), sessionId));
    }

    public boolean isCreator(String sessionId) {
        return Objects.equals(creatorSessionId, sessionId) && hasPlayerSession(sessionId);
    }

    public synchronized boolean removePlayer(String sessionId) {
        return players.removeIf(player -> Objects.equals(player.getSessionId(), sessionId));
    }

    /**
     * Atomically adds a player if the game is accepting players and the player's session has not already joined.
     */
    public synchronized JoinResult join(Player player) {
        if (!acceptingPlayers) {
            return JoinResult.NOT_ACCEPTING;
        }
        boolean alreadyJoined = players.stream()
                .anyMatch(existing -> Objects.equals(existing.getSessionId(), player.getSessionId()));
        if (alreadyJoined) {
            return JoinResult.DUPLICATE_SESSION;
        }
        players.add(player);
        return JoinResult.ADDED;
    }

    public enum JoinResult {
        ADDED,
        NOT_ACCEPTING,
        DUPLICATE_SESSION
    }
}
