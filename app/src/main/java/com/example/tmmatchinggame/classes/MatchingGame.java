package com.example.tmmatchinggame.classes;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MatchingGame {

    private List<Card> cards;

    private Card firstSelectedCard, secondSelectedCard;

    private int matchesFound;

    private boolean isCheckingMatch;

    public MatchingGame(List<Card> uniqueCards) {
        initializeGame(uniqueCards);
    }

    // Constructor to restore game from saved state
    public MatchingGame(List<Card> reconstructedCards, int matchesFound, int firstCardPos, int secondCardPos) {
        this.cards = reconstructedCards;
        this.matchesFound = matchesFound;

        //note for sonya to check this
        resetSelections();
    }



    public void initializeGame(List<Card> uniqueCards) {
        cards = new ArrayList<>();
        for (Card card : uniqueCards) {
            Card copy1 = new Card(card.getId(), card.getImage());
            Card copy2 = new Card(card.getId(), card.getImage());
            cards.add(copy1);
            cards.add(copy2);
        }
        Collections.shuffle(cards);
        matchesFound = 0;
        firstSelectedCard = null;
        secondSelectedCard = null;
        isCheckingMatch = false;
    }


    public List<Card> getCards() {
        return cards;
    }

    //Methods for restoring game from saved state
    public int getMatchesFound() {
        return matchesFound;
    }

    public int getFirstCardPos() {
        if (firstSelectedCard == null) {
            return -1;
        }
        return cards.indexOf(firstSelectedCard);
    }

    public int getSecondCardPos() {
        if (secondSelectedCard == null) {
            return -1;
        }
        return cards.indexOf(secondSelectedCard);
    }

    public boolean selectCard(int position) {
        if (isCheckingMatch || cards.get(position).isMatched() || cards.get(position).isFlipped()) {
            return false;
        }

        Card selectedCard = cards.get(position);
        selectedCard.setFlipped(true);

        if (firstSelectedCard == null) {
            firstSelectedCard = selectedCard;
        } else {
            secondSelectedCard = selectedCard;
            isCheckingMatch = true;
        }

        return true;
    }

    public boolean checkForMatch() {
        if (firstSelectedCard != null && secondSelectedCard != null) {
            boolean isMatch = firstSelectedCard.getId() == secondSelectedCard.getId();
            if (isMatch) {
                firstSelectedCard.setMatched(true);
                secondSelectedCard.setMatched(true);
                matchesFound++;
            } else {
                firstSelectedCard.setFlipped(false);
                secondSelectedCard.setFlipped(false);
            }
            resetSelections();
            return isMatch;
        }
        return false;
    }

    public void resetSelections() {
        firstSelectedCard = null;
        secondSelectedCard = null;
        isCheckingMatch = false;
    }

    public boolean isGameOver() {
        return matchesFound == (cards.size() / 2);
    }

    public boolean isReadyToCheckMatch() {
        return firstSelectedCard != null && secondSelectedCard != null;
    }

    public void shuffleCards() {
        Collections.shuffle(cards);

        for (Card card : cards) {
            card.setFlipped(false);
            card.setMatched(false);
        }

        matchesFound = 0;
        firstSelectedCard = null;
        secondSelectedCard = null;
        isCheckingMatch = false;
    }
}
