package cards;

import java.util.Scanner;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Poker {

  private static final Logger log = LoggerFactory.getLogger(Poker.class);
  private static final Scanner kb = new Scanner(System.in);
  private static Hand hand;
  private static Deck deck;
  private static int money;

  public static void main(String[] args) {
    deck = new Deck();
    hand = new Hand();
    money = 20;

    log.info("Let's play Poker!\n");

    while (true) {
      // Shuffle deck and deal the hand
      deck.shuffle();
      for (int i = 0; i < 5; i++)
        hand.setCard(i, deck.dealCard());

      // Print Hand
      log.info("Your Current Hand Is:");
      log.info("{}", hand);

      // Discarding
      doDiscard();

      // Show final hand
      log.info("\nYour Final Hand Is:");
      log.info("{}", hand);

      // Display hand value
      var handValue = getHandValue();
      log.info("Hand Value: {}", handValue);

      // Display money
      money += updateMoney(handValue);
      log.info("Money: ${}", money);

      // Play Again?
      if (money < 1) {
        log.info("You are out of money.");
        break;
      } else {
        System.out.print("Do you want to play again? (y/n) : ");
        if (getOption().equals("N"))
          break;
      }
    }
  }

  private static int updateMoney(String handValue) {
    return switch (handValue) {
      case "Royal Flush" -> 250;
      case "Straight Flush" -> 50;
      case "Four of a Kind" -> 25;
      case "Full House" -> 9;
      case "Flush" -> 6;
      case "Straight" -> 4;
      case "Three of a Kind" -> 3;
      case "Two Pair" -> 2;
      case "Pair" -> 1;
      default -> -1;
    };
  }

  private static String getHandValue() {
    hand.calc();
    if (hand.isRoyalFlush()) return "Royal Flush";
    if (hand.isStraightFlush()) return "Straight Flush";
    if (hand.isFourOfAKind()) return "Four of a Kind";
    if (hand.isFullHouse()) return "Full House";
    if (hand.isFlush()) return "Flush";
    if (hand.isStraight()) return "Straight";
    if (hand.isThreeOfAKind()) return "Three of a Kind";
    if (hand.isTwoPair()) return "Two Pair";
    if (hand.isPair()) return "Pair";
    return "Nothing";
  }

  private static void doDiscard() {
    int discard = -1;

    log.info("Enter the numbers of the cards you wish to discard.");
    log.info("Entering the number of a discarded card retrieves it.");
    log.info("Enter 0 to stop discarding.");

    while (discard != 0) {
      discard = getDiscard();
      if (discard == 0) break;
      hand.discardCard(discard - 1);
      log.info("{}", hand);
      log.info("Select another card or 0 to complete the discard.");
    }
    hand.replaceDiscarded(deck);
  }

  private static int getDiscard() {
    int num = -1;

    while (num < 0 || num > 5) {
      try {
        var input = kb.nextLine();
        num = Integer.parseInt(input);
        if (num < 0 || num > 5)
          throw new NumberFormatException();
      } catch (NumberFormatException ex) {
        log.warn("- Enter a valid integer from 0 to 5");
      }
    }
    return num;
  }

  private static String getOption() {
    while (true) {
      var option = kb.nextLine().toUpperCase();
      if (option.equals("Y") || option.equals("N")) {
        return option;
      } else {
        log.warn("- Enter a valid option: (y/n)");
      }
    }
  }
}
