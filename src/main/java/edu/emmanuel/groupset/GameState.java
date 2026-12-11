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
    private final ArrayList<Card> deck;
    private ArrayList<Card> table;


    /**
     * Creates a new game with a shuffled deck.
     */
    public GameState() {
        deck = makeDeck();
        table = new ArrayList<>();
    }

    /**
     * Generates a complete deck of 81 unique SET cards
     * and shuffles them into a random order.
     *
     * @return a shuffled deck containing all possible card combinations
     */

    private ArrayList<Card> makeDeck() {
        ArrayList<Card> list = new ArrayList<>();

        for (int color = 0; color <= 2; color++) {
            for (int shape = 0; shape <= 2; shape++) {
                for (int shade = 0; shade <= 2; shade++) {
                    for (int number = 0; number <= 2; number++) {
                        list.add(new Card(color, shape, shade, number));
                    }
                }
            }
        }

        Collections.shuffle(list);
        return list;
    }
    /**
     * Checks whether three cards form a valid Set.
     * For each attribute, the values must be all the same or all different.
     */
    public boolean checkSet(Card a, Card b, Card c) {
        if (a == null || b == null || c == null) {
            return false;
        }
        return isValidAttribute(a.getColor(), b.getColor(), c.getColor())
                && isValidAttribute(a.getShape(), b.getShape(), c.getShape())
                && isValidAttribute(a.getShade(), b.getShade(), c.getShade())
                && isValidAttribute(a.getNumber(), b.getNumber(), c.getNumber());
    }

    private boolean isValidAttribute(int x, int y, int z) {
        boolean allSame = x == y && y == z;
        boolean allDifferent = x != y && x != z && y != z;
        return allSame || allDifferent;
    }

    /**
     * Starts the game by dealing cards to the table.
     * Not implemented yet; the table remains empty.
     */
    public void startGame() {
        for(int i = 0; i < 12 && !deck.isEmpty(); i++){
            table.add(deck.remove(0));
        }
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
        return List.copyOf(table);
    }
    public void removeCards(Card a, Card b, Card c) {
        table.remove(a);
        table.remove(b);
        table.remove(c);
    }

    /**
     * Removes a valid set from the table and deals replacement cards when available.
     */
    public void removeAndReplaceSet(Card a, Card b, Card c) {
        if (!table.contains(a) || !table.contains(b) || !table.contains(c)) {
            return;
        }
        removeCards(a, b, c);
        replaceCards();
    }

    /**
     * Deals cards until the table has 12 cards or the deck is empty.
     */
    private void replaceCards() {
        while (table.size() < 12 && !deck.isEmpty()) {
            table.add(deck.remove(0));
        }
    }
    @Override
    public String toString(){
        return "Table: " + table.toString();
    }
}


