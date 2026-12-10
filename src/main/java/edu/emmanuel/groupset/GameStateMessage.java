package edu.emmanuel.groupset;

import java.util.List;

public class GameStateMessage {
    private String gameId;
    private List<String> players;
    private boolean started;

    public GameStateMessage() {
    }

    public GameStateMessage(String gameId, List<String> players, boolean started) {
        this.gameId = gameId;
        this.players = players;
        this.started = started;
    }

    public String getGameId() {
        return gameId;
    }

    public void setGameId(String gameId) {
        this.gameId = gameId;
    }

    public List<String> getPlayers() {
        return players;
    }

    public void setPlayers(List<String> players) {
        this.players = players;
    }

    public boolean isStarted() {
        return started;
    }

    public void setStarted(boolean started) {
        this.started = started;
    }
}
