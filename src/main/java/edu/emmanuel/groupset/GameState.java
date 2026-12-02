package edu.emmanuel.groupset;

import java.util.ArrayList;
import java.util.Collections;

/* GameState Class
 * Models a game of Set (the actual game!)
 * Is instantiated when a game begins, and tracks the deck, sets, etc.
 * This class will have methods called by the networking stuff:
 * methods to modify the game state.
 *
 * When a player makes a move, ultimately that will call a method here
 * to impact the game, and get a response of a new game state.
 */
public class GameState {
    private ArrayList<Card> deck;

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

    //TODO method to check a player-selected set is a real set
    public Boolean checkSet(Card a, Card b, Card c) {
        return false; // clearly a stub, makeit be real later.
    }

    private void replaceCards() {

    }
}


