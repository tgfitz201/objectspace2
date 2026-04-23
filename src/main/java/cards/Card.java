package cards;

import java.util.ArrayList;

import com.objectspace.beans.SerializableBean;

class Card extends SerializableBean {

  private static final transient ArrayList<Card> protoDeck = new ArrayList<>();

  // Initialize prototype deck
  static {
    int i = 0;
    for (var suit : Suit.values())
      for (var rank : Rank.values())
        protoDeck.add(new Card(rank, suit, ++i));
  }

  public static ArrayList<Card> newDeck() {
    return new ArrayList<>(protoDeck);
  }

  public enum Rank {
    DEUCE, THREE, FOUR, FIVE, SIX, SEVEN, EIGHT, NINE, TEN, JACK, QUEEN, KING, ACE
  }

  public enum Suit {
    CLUBS, DIAMONDS, HEARTS, SPADES
  }

  protected Rank rank;
  protected Suit suit;
  protected boolean discarded;
  protected Integer cardId;

  Card() {
  }

  Card(Rank r, Suit s, int cid) {
    suit = s;
    rank = r;
    cardId = cid;
    discarded = false;
  }

  Card(Card c) {
    suit = c.suit;
    rank = c.rank;
    cardId = c.getCardId();
    discarded = c.isDiscarded();
  }

  public Rank getRank() {
    return rank;
  }

  public void setRank(Rank rank) {
    this.rank = rank;
  }

  public Suit getSuit() {
    return suit;
  }

  public void setSuit(Suit suit) {
    this.suit = suit;
  }

  public boolean isDiscarded() {
    return discarded;
  }

  public void setDiscarded(boolean discarded) {
    this.discarded = discarded;
  }

  public Integer getCardId() {
    return cardId;
  }

  public void setCardId(Integer cardId) {
    this.cardId = cardId;
  }

  @Override
  public String toString() {
    return rank + " of " + suit;
  }

  @Override
  public int compareTo(SerializableBean obj) {
    if (obj instanceof Card card) {
      return rank.compareTo(card.getRank());
    }
    return super.compareTo(obj);
  }
}
