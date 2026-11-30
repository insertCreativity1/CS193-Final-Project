import java.util.Scanner;

public static void main(String[] args) {
    // Game Setup
    Scanner scanner = new Scanner(System.in);
    boolean running = true;
    System.out.println("Welcome to Flip 7!");
    int playerCount = 0;
    boolean valid = false;

    // Win conditions
    String winner = "";
    int winningTotal = 0;

    // Get players
    do {
        System.out.print("Please enter the number of players. (3-18)\n");
        if (scanner.hasNextInt()) {
            playerCount = scanner.nextInt();
            valid = (playerCount >= 3 && playerCount <= 18);
            if (!valid) {
                System.out.println("Out of range. Please try again.");
            }
        } else {
            System.out.println("That's not a valid number. Please try again.");
            scanner.next();
            playerCount = 0;
            valid = false;
        }
    } while (!valid);

    // Setting Players and Deck
    Player[] players = new Player[playerCount];
    for (int i = 0; i < playerCount; i++) {
        System.out.println("Enter the name of the player " + (i + 1) + ": ");
        String name = scanner.next();
        players[i] = new Player(name);
    }
    Deck deck = new Deck();
    deck.shuffle();

    // Main game loop
    String input = "";
    while (running) {
        // Draw cards for active players
        for (int i = 0; i < playerCount; i++) {
            System.out.println("\nIt is " + players[i].getName() + "'s turn.");
            if (players[i].isActive()) {
                valid = false;
                if (players[i].getHand().size() > 0) {
                    System.out.print("Current hand: ");
                    for (Card card : players[i].getHand()) {
                        System.out.print(card.getValue() + " ");
                    }
                    System.out.println();
                }
                do {
                    System.out.println("Would you like to hit or stay?\n1: Hit\n2: Stay");
                    input = scanner.next();
                    // Hit
                    if (input.equals("1")) {
                        valid = true;
                        Card c = players[i].hit(deck);

                        // Action cards queue
                        ArrayList<Card> pending = new ArrayList<>();
                        ArrayList<Player> owners = new ArrayList<>();
                        if (c.getValue().equals("Freeze") || c.getValue().equals("Flip 3")
                                || c.getValue().equals("Swap") || c.getValue().equals("Steal")) {
                            pending.add(c);
                            owners.add(players[i]);
                        }

                        while (!pending.isEmpty()) {
                            // Check for Flip7
                            boolean sevenFlipped = false;
                            for (int j = 0; j < players.length; j++) {
                                if (players[j].flippedSeven()) {
                                    sevenFlipped = true;
                                }
                            }
                            if (sevenFlipped) {
                                pending.clear();
                                owners.clear();
                                break;
                            }

                            Card action = pending.remove(0);
                            Player owner = owners.remove(0);

                            // Steal - take a card from another player
                            if (action.getValue().equals("Steal")) {
                                ArrayList<Player> holders = new ArrayList<>();
                                ArrayList<Card> cards = new ArrayList<>();
                                ArrayList<String> labels = new ArrayList<>();
                                for (Player p : players) {
                                    if (p == owner) {
                                        continue;
                                    }
                                    for (Card face : p.getHand()) {
                                        if (owner.canReceive(face, null)) {
                                            holders.add(p);
                                            cards.add(face);
                                            labels.add(p.getName() + ": " + face.getValue());
                                        }
                                    }
                                }

                                if (cards.isEmpty()) {
                                    System.out.println("There is nothing to steal. Steal is discarded.");
                                } else {
                                    int choice = -1;
                                    while (choice == -1) {
                                        System.out.println(owner.getName() + ", choose a card to steal.");
                                        for (int k = 0; k < labels.size(); k++) {
                                            System.out.println((k + 1) + ": " + labels.get(k));
                                        }
                                        String text = scanner.next();
                                        try {
                                            int n = Integer.parseInt(text);
                                            if (n >= 1 && n <= labels.size()) {
                                                choice = n - 1;
                                            }
                                        } catch (NumberFormatException e) {
                                            e.printStackTrace();
                                        }
                                        if (choice == -1) {
                                            System.out.println("Invalid choice. Please try again.");
                                        }
                                    }

                                    Player victim = holders.get(choice);
                                    Card stolen = cards.get(choice);
                                    System.out.println(owner.getName() + " steals " + stolen.getValue()
                                            + " from " + victim.getName() + ".");
                                    victim.removeCard(stolen);
                                    owner.receiveCard(stolen);
                                }
                                continue;
                            }

                            // Swap - switch cards between two players
                            if (action.getValue().equals("Swap")) {
                                ArrayList<Player> holders = new ArrayList<>();
                                ArrayList<Card> cards = new ArrayList<>();
                                ArrayList<String> labels = new ArrayList<>();
                                for (Player p : players) {
                                    for (Card face : p.getHand()) {
                                        boolean hasPartner = false;
                                        for (Player q : players) {
                                            for (Card otherFace : q.getHand()) {
                                                if (p != q && p.canReceive(otherFace, face)
                                                        && q.canReceive(face, otherFace)) {
                                                    hasPartner = true;
                                                }
                                            }
                                        }
                                        if (hasPartner) {
                                            holders.add(p);
                                            cards.add(face);
                                            labels.add(p.getName() + ": " + face.getValue());
                                        }
                                    }
                                }

                                if (cards.isEmpty()) {
                                    System.out.println("Nothing can be swapped. Swap is discarded.");
                                } else {
                                    int firstChoice = -1;
                                    while (firstChoice == -1) {
                                        System.out.println(owner.getName() + ", choose the first card to swap.");
                                        for (int k = 0; k < labels.size(); k++) {
                                            System.out.println((k + 1) + ": " + labels.get(k));
                                        }
                                        String text = scanner.next();
                                        try {
                                            int n = Integer.parseInt(text);
                                            if (n >= 1 && n <= labels.size()) {
                                                firstChoice = n - 1;
                                            }
                                        } catch (NumberFormatException e) {
                                            e.printStackTrace();
                                        }
                                        if (firstChoice == -1) {
                                            System.out.println("Invalid choice. Please try again.");
                                        }
                                    }
                                    Player swapA = holders.get(firstChoice);
                                    Card cardX = cards.get(firstChoice);

                                    // Second card from another player
                                    ArrayList<Player> holders2 = new ArrayList<>();
                                    ArrayList<Card> cards2 = new ArrayList<>();
                                    ArrayList<String> labels2 = new ArrayList<>();
                                    for (Player q : players) {
                                        for (Card face : q.getHand()) {
                                            if (swapA != q && swapA.canReceive(face, cardX)
                                                    && q.canReceive(cardX, face)) {
                                                holders2.add(q);
                                                cards2.add(face);
                                                labels2.add(q.getName() + ": " + face.getValue());
                                            }
                                        }
                                    }

                                    int secondChoice = -1;
                                    while (secondChoice == -1) {
                                        System.out.println("Swap " + swapA.getName() + "'s " + cardX.getValue()
                                                + " with which card?");
                                        for (int k = 0; k < labels2.size(); k++) {
                                            System.out.println((k + 1) + ": " + labels2.get(k));
                                        }
                                        String text = scanner.next();
                                        try {
                                            int n = Integer.parseInt(text);
                                            if (n >= 1 && n <= labels2.size()) {
                                                secondChoice = n - 1;
                                            }
                                        } catch (NumberFormatException e) {
                                            e.printStackTrace();
                                        }
                                        if (secondChoice == -1) {
                                            System.out.println("Invalid choice. Please try again.");
                                        }
                                    }
                                    Player swapB = holders2.get(secondChoice);
                                    Card cardY = cards2.get(secondChoice);

                                    System.out.println(owner.getName() + " swaps " + swapA.getName() + "'s "
                                            + cardX.getValue() + " with " + swapB.getName() + "'s "
                                            + cardY.getValue() + ".");
                                    // Check for duplicates and busts
                                    swapA.removeCard(cardX);
                                    swapB.removeCard(cardY);
                                    swapA.receiveCard(cardY);
                                    swapB.receiveCard(cardX);
                                }
                                continue;
                            }

                            boolean freeze = action.getValue().equals("Freeze");
                            String actionName;
                            if (freeze) {
                                actionName = "freeze";
                            } else {
                                actionName = "flip 3";
                            }

                            // Nobody left to target: the action is discarded
                            boolean anyActive = false;
                            for (int j = 0; j < players.length; j++) {
                                if (players[j].isActive()) {
                                    anyActive = true;
                                }
                            }
                            if (!anyActive) {
                                System.out.println("No active players left. " + action.getValue() + " is discarded.");
                                continue;
                            }

                            boolean check = false;
                            do {
                                System.out.println(owner.getName() + ", choose a player to " + actionName);
                                input = scanner.next();
                                for (int j = 0; j < players.length; j++) {
                                    if (!check && input.equals(players[j].getName()) && players[j].isActive()) {
                                        check = true;
                                        if (freeze) {
                                            players[j].stay();
                                        } else {
                                            // Flip3 Actions
                                            ArrayList<Card> newActions = players[j].flip3(deck);
                                            for (Card a : newActions) {
                                                pending.add(a);
                                                owners.add(players[j]);
                                            }
                                        }
                                    }
                                }
                                if (!check) {
                                    System.out.println("No active player with that name. Please try again.");
                                }
                            } while (!check);
                        }
                        // Stay
                    } else if (input.equals("2")) {
                        valid = true;
                        players[i].stay();
                    } else {
                        System.out.println("Invalid input. Please try again.");
                    }
                } while (!valid);
            } else {
                System.out.println(players[i].getName() + " is inactive.");
            }
        }

        // Check if the round or the game ended
        int inactivePlayers = 0;
        for (int i = 0; i < playerCount; i++) {
            // Flip 7 ends round
            if (players[i].flippedSeven()) {
                System.out.println(players[i].getName() + " has flipped 7!");
                System.out.println("This round has ended. Counting totals...");
                for (int j = 0; j < playerCount; j++) {
                    players[j].endRound();
                    System.out.println(players[j].getName() + "'s total is " + players[j].getOverallTotal());
                }
            } else if (!players[i].isActive()) {
                inactivePlayers++;
            }

            // Entire game over
            if (players[i].getOverallTotal() >= 200) {
                winner = players[i].getName();
                winningTotal = players[i].getOverallTotal();
                running = false;
            }
        }

        // If all players are inactive, end round
        if (inactivePlayers == playerCount) {
            System.out.println("This round has ended. Counting totals...");
            for (int i = 0; i < playerCount; i++) {
                players[i].endRound();
                System.out.println(players[i].getName() + "'s total is " + players[i].getOverallTotal());

                // Entire game over
                if (players[i].getOverallTotal() >= 200) {
                    winner = players[i].getName();
                    winningTotal = players[i].getOverallTotal();
                    running = false;
                }
            }
        }
    }

    // Game end
    System.out.println();
    System.out.println("Game over.");
    System.out.println(winner + " wins with a total of " + winningTotal);
    System.out.println("The final points:");
    for (int j = 0; j < playerCount; j++) {
        System.out.println(players[j].getName() + "'s total is " + players[j].getOverallTotal());
    }
    System.out.println("Click run to play again.");
    System.out.println();
}