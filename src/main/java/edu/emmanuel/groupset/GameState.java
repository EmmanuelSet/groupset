package edu.emmanuel.groupset;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Models a game of Set (the actual game!).
 * Is instantiated when a game begins, and tracks the deck, sets, etc.
 * This class will have methods called by the networking stuff:
 * methods to modify the game state.
 *
 * <p>When a player makes a move, ultimately that will call a method here
 * to impact the game, and get a response of a new game state.
 */
public class GameState {
    private ArrayList<Card> deck;

    /**
     * Creates a new game with a shuffled deck.
     */
    public GameState() {
        //TODO populate and shuffle a deck
        deck = makeDeck();
    }

    private ArrayList<Card> makeDeck() {
        ArrayList<Card> list = new ArrayList<>();
        for (int a = 0; a <= 2; a++) {
            for (int b = 0; b <= 2; b++) {
                for (int c = 0; c <= 2; c++) {
                    for (int d = 0; d <= 2; d++) {
                        list.add(new Card(a, b, c, d));
                    }
                }
            }
        }
        Collections.shuffle(list);
        return list;
    }

    /**
     * Checks whether three player-selected cards form a set.
     * Currently always returns {@code false} until set validation is implemented.
     *
     * @param a the first card
     * @param b the second card
     * @param c the third card
     * @return {@code true} if the cards form a set; currently always {@code false}
     */
    public Boolean checkSet(Card a, Card b, Card c) {
        return false; //clearly a stub, make it be real later.
    }

    /**
     * Starts the game by dealing cards to the table.
     * Not implemented yet; the table remains empty.
     */
    public void startGame() {
        //TODO deal cards from the deck to the table
    }

    /**
     * Returns the number of cards remaining in the deck.
     *
     * @return the number of cards remaining in the deck
     */
    public int getDeckSize() {
        return deck.size();
    }

    /**
     * Returns the cards currently on the table.
     *
     * @return the cards currently on the table
     */
    public List<Card> getTable() {
        //TODO return the cards dealt to the table
        return List.of();
    }

    /**
     * Replaces cards on the table.
     * Not implemented yet.
     *
     * <p>TODO: accept the cards to replace, and decide how an empty deck is handled.
     */
    private void replaceCards() {
        //TODO replace cards on table
        //TODO what's a blank how does that work: figure something out
    }
}


