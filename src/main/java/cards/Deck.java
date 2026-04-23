package cards;

import java.util.ArrayList;
import java.util.Collections;

/**
 * Deck - a deck of playing cards
 */
public class Deck {

  ArrayList<Card> orderedDeck;
  ArrayList<Card> shuffledDeck;
  Card[] deck;
  private int cardsUsed;

  public Deck() {
    orderedDeck = Card.newDeck();
    shuffle();
  }

  public void shuffle() {
    shuffledDeck = new ArrayList<>(orderedDeck);
    Collections.shuffle(shuffledDeck);
    Collections.shuffle(shuffledDeck);
    deck = shuffledDeck.toArray(new Card[0]);
    cardsUsed = 0;
  }

  public int cardsLeft() {
    return 52 - cardsUsed;
  }

  public Card dealCard() {
    if (cardsUsed == 52)
      shuffle();
    cardsUsed++;
    return deck[cardsUsed - 1];
  }
}
