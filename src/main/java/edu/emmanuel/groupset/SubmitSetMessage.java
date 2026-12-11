package edu.emmanuel.groupset;

import java.util.List;

public class SubmitSetMessage {
    private String gameId;
    private List<Integer> cardIndexes;

    public SubmitSetMessage() {
    }

    public SubmitSetMessage(String gameId, List<Integer> cardIndexes) {
        this.gameId = gameId;
        this.cardIndexes = cardIndexes;
    }

    public String getGameId() {
        return gameId;
    }

    public void setGameId(String gameId) {
        this.gameId = gameId;
    }

    public List<Integer> getCardIndexes() {
        return cardIndexes;
    }

    public void setCardIndexes(List<Integer> cardIndexes) {
        this.cardIndexes = cardIndexes;
    }
}
