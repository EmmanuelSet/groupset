package edu.emmanuel.groupset;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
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

    @Test
    void startGameUsesDeterministicDeckWithKnownSet() {
        List<Card> deterministicDeck = new ArrayList<>();
        for (int color = 0; color <= 2; color++) {
            for (int shape = 0; shape <= 2; shape++) {
                for (int shade = 0; shade <= 2; shade++) {
                    for (int number = 0; number <= 2; number++) {
                        deterministicDeck.add(new Card(color, shape, shade, number));
                    }
                }
            }
        }

        GameState game = new GameState(deterministicDeck);
        game.startGame();

        List<Card> table = game.getTable();
        Card a = table.get(0);
        Card b = table.get(1);
        Card c = table.get(2);

        assertEquals(0, a.getColor());
        assertEquals(0, b.getColor());
        assertEquals(0, c.getColor());
        assertEquals(0, a.getShape());
        assertEquals(0, b.getShape());
        assertEquals(0, c.getShape());
        assertEquals(0, a.getShade());
        assertEquals(0, b.getShade());
        assertEquals(0, c.getShade());
        assertEquals(0, a.getNumber());
        assertEquals(1, b.getNumber());
        assertEquals(2, c.getNumber());
        assertTrue(isSet(a, b, c));
    }

    private static boolean isSet(Card a, Card b, Card c) {
        return isSetAttribute(a.getColor(), b.getColor(), c.getColor())
                && isSetAttribute(a.getShape(), b.getShape(), c.getShape())
                && isSetAttribute(a.getShade(), b.getShade(), c.getShade())
                && isSetAttribute(a.getNumber(), b.getNumber(), c.getNumber());
    }

    private static boolean isSetAttribute(int x, int y, int z) {
        return (x == y && y == z) || (x != y && y != z && x != z);
    }
}
