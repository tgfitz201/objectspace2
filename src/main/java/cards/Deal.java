package cards;

import java.util.ArrayList;
import java.util.Collections;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.j2eeKit.objectspace.CacheSpace;

public class Deal {

  private static final Logger log = LoggerFactory.getLogger(Deal.class);

  static ArrayList<Hand> hands = new ArrayList<>();

  public static void main(String[] args) {
    int numHands = 7;
    int cardsPerHand = 5;
    var deck = new Deck();
    deck.shuffle();
    var cards = new CacheSpace<Card>(Card.class, "CardSpace");

    for (int i = 0; i < 100; i++) {
      deck.shuffle();
      int j = 0;
      for (var c : deck.deck) {
        c.setKey(j + "-" + i);
        cards.delete(c.getKey());
        cards.create(c);
        c = cards.read(c.getKey());
        log.info("{}", c.toString());
      }
    }
    for (int j = 0; j < 1000; j++) {
      for (int i = 0; i < numHands; i++) {
        deal(deck, cardsPerHand);
      }
    }
    Collections.sort(hands);
    log.info("{}", hands);
  }

  public static ArrayList<Card> deal(Deck deck, int n) {
    var handCards = new ArrayList<Card>(n);
    for (int i = 0; i < n; i++)
      handCards.add(deck.dealCard());
    var aHand = new Hand(handCards);
    aHand.calc();
    if (aHand.isFlush() && aHand.isStraight()) {
      hands.add(aHand);
    }
    return aHand.cards;
  }
}
