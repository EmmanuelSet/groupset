package edu.emmanuel.groupset;

import java.util.List;

public class GameCreatedResponse {
    private String gameId;
    private String topic;
    private List<String> players;

    public GameCreatedResponse() {
    }

    public GameCreatedResponse(String gameId, String topic, List<String> players) {
        this.gameId = gameId;
        this.topic = topic;
        this.players = players;
    }

    public String getGameId() {
        return gameId;
    }

    public void setGameId(String gameId) {
        this.gameId = gameId;
    }

    public String getTopic() {
        return topic;
    }

    public void setTopic(String topic) {
        this.topic = topic;
    }

    public List<String> getPlayers() {
        return players;
    }

    public void setPlayers(List<String> players) {
        this.players = players;
    }
}
