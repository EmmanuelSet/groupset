package edu.emmanuel.groupset;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class GameStateTests {

    @Test
    void generatesFullDeck() {
        GameState game = new GameState();

        assertEquals(81, game.getDeckSize());
    }

    @Test
    void dealsExtraCardsWhenNoSetIsPresent() {
        GameState game = new GameState();
        game.startGame();

        game.noSetPresent();

        assertEquals(15, game.getTable().size());
        assertEquals(66, game.getDeckSize());
    }
}
