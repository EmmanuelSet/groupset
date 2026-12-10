package edu.emmanuel.groupset;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

public class GameSession {
    private final String gameId;
    private final String creatorName;
    private final String creatorSessionId;
    private volatile boolean acceptingPlayers = true;
    private boolean started;
    private String claimingSessionId;
    private String claimingPlayerName;
    private long claimId;
    private long claimExpiresAt;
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

    public synchronized boolean start(String sessionId) {
        if (!acceptingPlayers || !isCreator(sessionId)) {
            return false;
        }
        acceptingPlayers = false;
        started = true;
        return true;
    }

    public synchronized boolean isStarted() {
        return started;
    }

    public synchronized long claimSet(String sessionId, int durationSeconds) {
        if (!started || claimingSessionId != null || !hasPlayerSession(sessionId)) {
            return -1;
        }
        Player player = players.stream()
                .filter(existing -> Objects.equals(existing.getSessionId(), sessionId))
                .findFirst()
                .orElseThrow();
        claimingSessionId = sessionId;
        claimingPlayerName = player.getName();
        claimExpiresAt = System.currentTimeMillis() + durationSeconds * 1000L;
        return ++claimId;
    }

    public synchronized boolean isClaimActive() {
        return claimingSessionId != null;
    }

    public synchronized String getClaimingPlayerName() {
        return claimingPlayerName;
    }

    public synchronized long getClaimTimeRemainingMillis(long claimId) {
        if (claimingSessionId == null || this.claimId != claimId) {
            return -1;
        }
        return Math.max(0, claimExpiresAt - System.currentTimeMillis());
    }

    public synchronized boolean expireClaim(long claimId) {
        if (claimingSessionId == null || this.claimId != claimId) {
            return false;
        }
        claimingSessionId = null;
        claimingPlayerName = null;
        claimExpiresAt = 0;
        return true;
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
