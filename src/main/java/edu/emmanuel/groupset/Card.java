package edu.emmanuel.groupset;

public class Card {
    int color;
    int shape;
    int shade;
    int number;

    public Card(int color, int shape, int shade, int number) {
        //todo make sure values are only 0, 1, 2
        this.color = color;
        this.shape = shape;
        this.shade = shade;
        this.number = number;
    }
}
