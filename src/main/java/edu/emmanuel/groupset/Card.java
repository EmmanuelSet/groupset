package edu.emmanuel.groupset;

public class Card {
    int color;
    int shape;
    int shade;
    int number;

    public Card(int color, int shape, int shade, int number) {
        this.color = requireValidAttribute(color, "color");
        this.shape = requireValidAttribute(shape, "shape");
        this.shade = requireValidAttribute(shade, "shade");
        this.number = requireValidAttribute(number, "number");
    }

    private static int requireValidAttribute(int value, String name) {
        if (value < 0 || value > 2) {
            throw new IllegalArgumentException(name + " must be 0, 1, or 2, got: " + value);
        }
        return value;
    }

    public int getColor() {
        return color;
    }

    public int getShape() {
        return shape;
    }

    public int getShade() {
        return shade;
    }

    public int getNumber() {
        return number;
    }
}
