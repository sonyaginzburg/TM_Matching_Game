package com.example.tmmatchinggame.classes;

public class Card {
    private int id;
    private int image;
    private boolean isMatched;
    private boolean isFlipped;

    public Card(int id, int image){
        this.id = id;
        this.image = image;
        this.isMatched = false;
        this.isFlipped = false;
    }

    //constructor to recreate card from saved state
    public Card(int id, int image, boolean isMatched, boolean isFlipped){
        this.id = id;
        this.image = image;
        this.isMatched = isMatched;
        this.isFlipped = isFlipped;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setImage(int image) {
        this.image = image;
    }

    public void setMatched(boolean isMatched){
        this.isMatched = isMatched;
    }

    public void setFlipped(boolean isFlipped) {
        this.isFlipped = isFlipped;
    }

    public int getId() {
        return id;
    }

    public int getImage() {
        return image;
    }

    public boolean isMatched() {
        return isMatched;
    }

    public boolean isFlipped() {
        return isFlipped;
    }
}
