package edu.emmanuel.groupset;

public class Card {
    int color;
    int shape;
    int shade;
    int number;

    public Card(int color, int shape, int shade, int number) {
        //todo make sure values are only 0, 1, 2
        if (number >= 0 && number <=2 &&
                shape >= 0 && shape <= 2 &&
                shade >= 0 && shade <= 2 &&
                color >= 0 && color <= 2){

            this.color = color;
            this.shape = shape;
            this.shade = shade;
            this.number = number;

        } else {
            throw new IllegalArgumentException("Invalid value");
        }
    }
}
