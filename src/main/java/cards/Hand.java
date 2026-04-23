package cards;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;

import com.objectspace.beans.SerializableBean;

public class Hand extends SerializableBean {

  public enum HandType {
    Muck, Pair, TwoPair, Trips, Straight, FullBoat, Flush, StraightFlush, Quads, RoyalFlush
  }

  ArrayList<Card> cards = new ArrayList<>(5);
  HandType type = HandType.Muck;
  boolean isFlush = true;
  boolean isStraight = true;
  boolean isPair = false;
  boolean isTrip = false;
  boolean isFull = false;
  HashMap<Card, Integer> match = new HashMap<>();
  Card highCard;
  Card highMatch = null;
  int highMatchNum = 0;
  Card lowMatch = null;
  int lowMatchNum = 0;

  public Hand() {
  }

  public Hand(ArrayList<Card> c) {
    cards.clear();
    cards.addAll(c);
  }

  public void setCard(int i, Card c) {
    cards.add(i, c);
  }

  @Override
  public String toString() {
    return type.toString() + ":" + cards.toString() + "\n";
  }

  public String toStringGame() {
    var str = new StringBuilder(getHandValue());
    int i = 0;

    for (var aCard : cards) {
      str.append("\t").append(++i + 1).append(": ");
      str.append(aCard.toString());
      if (aCard.isDiscarded()) {
        str.append(" DISCARDED");
      }
      str.append("\n");
    }
    return str.toString();
  }

  public boolean isFlush() {
    return isFlush;
  }

  public void calc() {
    highCard = null;
    Collections.sort(cards);

    for (var aCard : cards) {
      // Check Flush
      if (isFlush && highCard != null
          && !aCard.suit.equals(highCard.getSuit())) {
        isFlush = false;
      }

      if (isStraight && highCard != null
          && highCard.getRank().ordinal() != aCard.getRank().ordinal() - 1) {
        isStraight = false;
      }

      if (highCard != null
          && highCard.getRank().ordinal() == aCard.getRank().ordinal()) {
        if (!isPair) {
          highMatch = aCard;
          highMatchNum = 2;
          isPair = true;
        } else {
          if (!aCard.equals(highMatch)) {
            lowMatch = highMatch;
            lowMatchNum = highMatchNum;
            highMatch = aCard;
            highMatchNum = 2;
          } else {
            highMatchNum = match.get(aCard) + 1;
          }
        }
        match.put(aCard, highMatchNum);
      }
      highCard = aCard;
    }
    setType();
  }

  public void setType() {
    if (isRoyalFlush()) type = HandType.RoyalFlush;
    else if (isStraight() && isFlush()) type = HandType.StraightFlush;
    else if (isFourOfAKind()) type = HandType.Quads;
    else if (isFullHouse()) type = HandType.FullBoat;
    else if (isFlush()) type = HandType.Flush;
    else if (isStraight()) type = HandType.Straight;
    else if (isThreeOfAKind()) type = HandType.Trips;
    else if (isTwoPair()) type = HandType.TwoPair;
    else if (isPair()) type = HandType.Pair;
  }

  @Override
  public int compareTo(SerializableBean obj) {
    if (obj instanceof Hand aHand) {
      if (type.equals(aHand.type))
        return highCard.compareTo(aHand.highCard);
      else
        return type.compareTo(aHand.type);
    }
    return super.compareTo(obj);
  }

  public boolean isPair() {
    return highMatchNum == 2 && lowMatchNum == 0;
  }

  public boolean isThreeOfAKind() {
    return highMatchNum == 3 && lowMatchNum == 0;
  }

  public boolean isStraight() {
    return isStraight;
  }

  public boolean isFourOfAKind() {
    return highMatchNum == 4 || lowMatchNum == 4;
  }

  public boolean isStraightFlush() {
    return isStraight() && isFlush();
  }

  public boolean isRoyalFlush() {
    return isFlush() && isStraight()
        && highCard.getRank() == Card.Rank.ACE;
  }

  public boolean isTwoPair() {
    return highMatchNum == 2 && lowMatchNum == 2;
  }

  public boolean isFullHouse() {
    return (highMatchNum + lowMatchNum) == 5;
  }

  public void discardCard(int index) {
    var aCard = cards.get(index);
    aCard.setDiscarded(!aCard.isDiscarded());
  }

  public void replaceDiscarded(Deck deck) {
    int i = 0;
    for (var aCard : cards) {
      if (aCard.isDiscarded()) {
        setCard(i, deck.dealCard());
      }
      i++;
    }
  }

  public String getHandValue() {
    return type.toString();
  }
}
