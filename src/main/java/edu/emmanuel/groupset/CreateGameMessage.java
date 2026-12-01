package edu.emmanuel.groupset;

public class CreateGameMessage {
    private String name;

    public CreateGameMessage() {
    }

    public CreateGameMessage(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
