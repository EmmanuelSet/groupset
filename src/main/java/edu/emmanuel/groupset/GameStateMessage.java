package edu.emmanuel.groupset;

import java.util.List;

public class GameStateMessage {
    private String gameId;
    private List<String> players;

    public GameStateMessage() {
    }

    public GameStateMessage(String gameId, List<String> players) {
        this.gameId = gameId;
        this.players = players;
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
}
