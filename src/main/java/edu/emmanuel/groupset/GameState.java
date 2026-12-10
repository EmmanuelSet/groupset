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
     * Checks whether three player-selected cards form a set.
     * Currently always returns {@code false} until set validation is implemented.
     *
     * @param a the first card
     * @param b the second card
     * @param c the third card
     * @return {@code true} if the cards form a set; currently always {@code false}
     */
    public Boolean checkSet(Card a, Card b, Card c) {
        //input: the number for each color, shape, shade, number. Sum them together. Check if it's divisible by 3.
        // output: if all attributes are divisible by 3, it's a set.
        boolean checkColor = (a.color + b.color + c.color) % 3 == 0;
        boolean checkShape = (a.shape + b.shape + c.shape) % 3 == 0;
        boolean checkShade = (a.shade + b.shade + c.shade) % 3 == 0;
        boolean checkNumber = (a.number + b.number + c.number) % 3 == 0;

        return checkColor && checkShape && checkShade && checkNumber;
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
    public void removeCards(Card a, Card b, Card c){
        table.remove(a);
        table.remove(b);
        table.remove(c);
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
    @Override
    public String toString(){
        return "Table: " + table.toString();
    }
}


