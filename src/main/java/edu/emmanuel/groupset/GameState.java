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
    private boolean claimed = false;

    /**
     * Creates a new game with a shuffled deck.
     */
    public GameState() {
        deck = makeDeck();
        table = new ArrayList<>();
    }

    /**
     * Creates a new game with a caller-provided deck order.
     *
     * @param deckOrder cards to use as the deck in draw order
     */
    GameState(List<Card> deckOrder) {
        deck = new ArrayList<>(deckOrder);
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
     *
     * <p>Not implemented yet. Throws an exception so callers can distinguish a
     * missing feature from an invalid set.
     *
     * @param a the first card
     * @param b the second card
     * @param c the third card
     * @return {@code true} if the cards form a set
     * @throws UnsupportedOperationException until set validation is implemented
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
        for (int i = 0; i < 12 && !deck.isEmpty(); i++) {
            table.add(deck.remove(0));
        }
    }




    /**
     * Claims the table (I see a set!) and freeze the game
     *fails by returning false if the game is already frozen
     *
     * @return {@code true} if the claim was granted
     *
     */
    public synchronized boolean claimSet() {
        if (claimed) {
            return false;
        }
        claimed = true;
        return true;
    }

    /**
     * Ends freeze and checks the chosen cards,
     *
     * @param a the first card
     * @param b the second card
     * @param c the third card
     * @return {@code true} true if the cards from a set, false if not
     * @throws IllegalStateException if game is not Frozen
     */

    public synchronized boolean submitSet(Card a, Card b, Card c) {
        if (!claimed) {
            throw new IllegalStateException("No active claim: call claimSet() first.");
        }
        try {
            return checkSet(a, b, c);
        } finally {
            claimed = false;
        }
    }

    /**
     * Reports whether a set claim is currently active.
     *
     * <p>Not implemented yet.
     *
     * @return {@code true} if a set claim is active
     * @throws UnsupportedOperationException until set claiming is implemented
     */
    public boolean isWaitingForSet() {
        throw notImplemented("Claim status");
    }

    /**
     * Cancels the active set claim.
     *
     * <p>Not implemented yet.
     *
     * @throws UnsupportedOperationException until set claiming is implemented
     */
    public void cancelClaim() {
        throw notImplemented("Cancelling a claim");
    }

    /**
     * Reports whether any three cards on the table form a set.
     *
     * <p>Not implemented yet.
     *
     * @return {@code true} if a set is available on the table
     * @throws UnsupportedOperationException until set detection is implemented
     */
    public boolean hasSetOnTable() {
        throw notImplemented("Set detection");
    }

    /**
     * Deals up to three additional cards when no set
     * is found on the table
     */

    public void noSetPresent() {
        for (int i = 0; i < 3 && !deck.isEmpty(); i++) {
            table.add(deck.remove(0));
        }
    }


    /**
     * Reports whether the game has ended.
     *
     * <p>Not implemented yet. The intended contract is to return {@code true}
     * when the deck is empty and no set remains on the table.
     *
     * @return {@code true} if the game is over
     * @throws UnsupportedOperationException until game-over detection is implemented
     */
    public boolean isGameOver() {
        throw notImplemented("Game-over detection");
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

    /**
     * Removes three selected cards from the table.
     *
     * @param a the first card to remove
     * @param b the second card to remove
     * @param c the third card to remove
     */
    public void removeCards(Card a, Card b, Card c) {
        table.remove(a);
        table.remove(b);
        table.remove(c);
    }

    /**
     * Removes three selected cards and replenishes the table
     * until it contains 12 cards or the deck is empty.
     *
     * @param a the first card to replace
     * @param b the second card to replace
     * @param c the third card to replace
     */
    public void replaceCards(Card a, Card b, Card c) {
        removeCards(a, b, c);

        while (table.size() < 12 && !deck.isEmpty()) {
            table.add(deck.removeFirst());
        }
    }

    private static UnsupportedOperationException notImplemented(String feature) {
        return new UnsupportedOperationException(feature + " is not implemented yet");
    }

    @Override
    public String toString() {
        return "Table: " + table.toString();
    }
}


