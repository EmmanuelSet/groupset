package edu.emmanuel.groupset;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class GameSession {
    private final String gameId;
    private final String creatorName;
    private volatile boolean acceptingPlayers = true;
    private final List<String> players = new CopyOnWriteArrayList<>();

    public GameSession(String gameId, String creatorName) {
        this.gameId = gameId;
        this.creatorName = creatorName;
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

    public List<String> getPlayers() {
        return List.copyOf(players);
    }

    public void addPlayer(String player) {
        players.add(player);
    }
}
