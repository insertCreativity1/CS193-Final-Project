import java.util.ArrayList;

public class Player {
    // Instance Variables
    String name;
    ArrayList<Card> hand;
    boolean active;
    int numCount;
    int total;
    int overallTotal;

    // Constructor
    public Player (String name) {
        this.name = name;
        this.hand = new ArrayList<Card>();
        this.active = true;
        this.numCount = 0;
        this.total = 0;
        int overallTotal = 0;
    }

    // Hit - when a player draws a card
    public Card hit(Deck deck) {
        boolean valid = true;
        Card c = deck.deal();
        System.out.println("Your card is " + c.getValue());
        // Check if there's a duplicate card
        if (c.getType().equals("Number")) {
            for (Card card : hand) {
                if (c.getValue().equals(card.getValue())) {
                    // Second Chance saves
                    if (!this.secondChance(true)) {
                        active = false;
                        try {
                            Thread.sleep(200);
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                            e.printStackTrace();
                        }
                        System.out.println(name + " busted!\nPlay again next round.");
                        hand.clear();
                    } else {
                        System.out.println(name + " used their Second Chance! The duplicate "
                                + c.getValue() + " and the Second Chance are discarded.");
                    }
                    valid = false;
                    break;
                }
            }
            // Add card to hand
            if (valid) {
                hand.add(c);
                numCount++;
            }
        } else if (c.getType().equals("Modify") || c.getValue().equals("Second Chance")) {
            hand.add(c);
        }
        return c;
    }

    // When a player chooses to not draw anymore
    public void stay() {
        active = false;
        System.out.println(name + " is not active for the rest of this round.");
    }

    // Check for Flip 7 - when a player has 7 number cards
    public boolean flippedSeven () {
        return active && numCount >= 7;
    }

    // Returns if a player has a "Second Chance" card
    public boolean secondChance(boolean check) {
        for (int i = 0; i < hand.size(); i++) {
            if (hand.get(i).getValue().equals("Second Chance")) {
                if (check) {
                    hand.remove(i);
                }
                return true;
            }
        }
        return false;
    }

    // Flip3 action card - forces a player to flip 3 cards in a row
    public ArrayList<Card> flip3(Deck deck) {
        ArrayList<Card> pending = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            Card c = this.hit(deck);

            // Set action cards aside
            if (c.getType().equals("Action") && !c.getValue().equals("Second Chance")) {
                pending.add(c);
                continue;
            }
            if (hand.size() == 0 || flippedSeven()) {
                break;
            }
        }
        if (!active || flippedSeven()) {
            pending.clear();
        }
        return pending;
    }

    // Removes card from player's hand
    public void removeCard(Card card) {
        if (hand.remove(card) && card.getType().equals("Number")) {
            numCount--;
        }
    }

    // Check that only one second chance is in a hand
    public boolean canReceive(Card incoming, Card leaving) {
        if (incoming.getValue().equals("Second Chance") && secondChance(false)) {
            return leaving != null && leaving.getValue().equals("Second Chance");
        }
        return true;
    }

    // Adds card from another player
    public boolean receiveCard(Card c) {
        if (c.getType().equals("Number")) {
            boolean duplicate = false;
            for (Card card : hand) {
                if (card.getType().equals("Number") && card.getValue().equals(c.getValue())) {
                    duplicate = true;
                    break;
                }
            }
            if (duplicate) {
                if (secondChance(true)) {
                    System.out.println(name + " used their Second Chance! The duplicate "
                            + c.getValue() + " and the Second Chance are discarded.");
                    return true;
                }
                active = false;
                System.out.println(name + " busted!\nPlay again next round.");
                hand.clear();
                numCount = 0;
                return false;
            }
            hand.add(c);
            numCount++;
        } else {
            hand.add(c);
        }
        return true;
    }

    // Clear player's hand when each round ends
    public void endRound() {
        if (hand.size() > 0) {
            ArrayList<String> modifiers = new ArrayList<>();
            for (Card card : hand) {
                if (card.getType().equals("Number")) {
                    total += Integer.parseInt(card.getValue());
                } else if (card.getType().equals("Modify")) {
                    modifiers.add(card.getValue());
                }
            }
            // Add modifiers to total
            for (String s : modifiers) {
                if (s.equals("+2")) {
                    total += 2;
                } else if (s.equals("+4")) {
                    total += 4;
                } else if (s.equals("+6")) {
                    total += 6;
                }  else if (s.equals("+8")) {
                    total += 8;
                } else if (s.equals("+10")) {
                    total += 10;
                } else if (s.equals("x2")) {
                    total *= 2;
                }
            }
            // Flip7 bonus adds 15 points
            if (this.flippedSeven()) {
                total += 15;
            }
        }
        overallTotal += total;
        hand.clear();
        active = true;
        numCount = 0;
    }

    // Getters
    public String getName() {
        return name;
    }

    public ArrayList<Card> getHand() {
        return hand;
    }

    // A player is active per round, inactive when chose to stay or busted
    public boolean isActive() {
        return active;
    }

    public int getTotal() {
        return total;
    }

    public int getOverallTotal() {
        return overallTotal;
    }
}