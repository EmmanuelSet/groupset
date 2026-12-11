package edu.emmanuel.groupset;

public class Card {
    private final int color;
    private final int shape;
    private final int shade;
    private final int number;


    public Card(int color, int shape, int shade, int number) {
        this.color = validate(color, "color");
        this.shape = validate(shape, "shape");
        this.shade = validate(shade, "shade");
        this.number = validate(number, "number");
    }

    private static int validate(int value, String attribute) {
        if (value < 0 || value > 2) {
            throw new IllegalArgumentException(
                    attribute + " must be 0, 1, or 2 but was " + value);
        }
        return value;
    }

    public int Color() {
        return color;
    }

    public int Shape() {
        return shape;
    }

    public int Shade() {
        return shade;
    }

    public int Number() {
        return number;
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
