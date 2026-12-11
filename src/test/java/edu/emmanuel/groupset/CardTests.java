package edu.emmanuel.groupset;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class CardTests {

    @Test
    void storesAllAttributes() {
        Card card = new Card(0, 1, 2, 0);

        assertEquals(0, card.getColor());
        assertEquals(1, card.getShape());
        assertEquals(2, card.getShade());
        assertEquals(0, card.getNumber());
    }

    @Test
    void acceptsLowestAndHighestValidValues() {
        assertDoesNotThrow(() -> new Card(0, 0, 0, 0));
        assertDoesNotThrow(() -> new Card(2, 2, 2, 2));
    }

    @Test
    void rejectsInvalidColor() {
        assertThrows(IllegalArgumentException.class, () -> new Card(-1, 0, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> new Card(3, 0, 0, 0));
    }

    @Test
    void rejectsInvalidShape() {
        assertThrows(IllegalArgumentException.class, () -> new Card(0, -1, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> new Card(0, 3, 0, 0));
    }

    @Test
    void rejectsInvalidShade() {
        assertThrows(IllegalArgumentException.class, () -> new Card(0, 0, -1, 0));
        assertThrows(IllegalArgumentException.class, () -> new Card(0, 0, 3, 0));
    }

    @Test
    void rejectsInvalidNumber() {
        assertThrows(IllegalArgumentException.class, () -> new Card(0, 0, 0, -1));
        assertThrows(IllegalArgumentException.class, () -> new Card(0, 0, 0, 3));
    }
}
