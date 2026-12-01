package edu.emmanuel.groupset;

public class Player {
    private final String name;
    private final String sessionId;

    public Player(String name, String sessionId) {
        this.name = name;
        this.sessionId = sessionId;
    }

    public String getName() {
        return name;
    }

    public String getSessionId() {
        return sessionId;
    }
}
