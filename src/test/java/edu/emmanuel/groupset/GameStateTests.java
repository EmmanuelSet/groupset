package edu.emmanuel.groupset;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class GameStateTests {

    @Test
    void generatesFullDeck() {
        GameState game = new GameState();

        assertEquals(81, game.getDeckSize());
    }
}
