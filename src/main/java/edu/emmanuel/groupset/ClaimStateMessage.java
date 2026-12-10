package edu.emmanuel.groupset;

public class ClaimStateMessage {
    private String gameId;
    private boolean active;
    private String playerName;
    private int durationSeconds;
    private boolean expired;

    public ClaimStateMessage() {
    }

    public ClaimStateMessage(String gameId, boolean active, String playerName, int durationSeconds, boolean expired) {
        this.gameId = gameId;
        this.active = active;
        this.playerName = playerName;
        this.durationSeconds = durationSeconds;
        this.expired = expired;
    }

    public String getGameId() {
        return gameId;
    }

    public void setGameId(String gameId) {
        this.gameId = gameId;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public String getPlayerName() {
        return playerName;
    }

    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }

    public int getDurationSeconds() {
        return durationSeconds;
    }

    public void setDurationSeconds(int durationSeconds) {
        this.durationSeconds = durationSeconds;
    }

    public boolean isExpired() {
        return expired;
    }

    public void setExpired(boolean expired) {
        this.expired = expired;
    }
}
