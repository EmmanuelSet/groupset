package edu.emmanuel.groupset;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Interactive console driver for exercising {@link GameState}.
 */
public class SimulationDriver {
    private static final String[] COLORS = {"red", "green", "purple"};
    private static final String[] SHAPES = {"oval", "squiggle", "diamond"};
    private static final String[] SHADES = {"solid", "striped", "open"};

    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            GameState gameState = new GameState();
            gameState.startGame();
            System.out.println("=== Group Set Simulation Driver ===");
            printState(gameState);

            boolean running = true;
            while (running) {
                printMenu();
                String choice = readLine(scanner, "Choose an option: ");
                if (choice == null) {
                    System.out.println();
                    break;
                }
                if ("1".equals(choice)) {
                    printState(gameState);
                } else if ("2".equals(choice)) {
                    checkSet(gameState, scanner);
                } else if ("3".equals(choice)) {
                    gameState = new GameState();
                    gameState.startGame();
                    System.out.println("New game created.");
                    printState(gameState);
                } else if ("4".equals(choice)) {
                    running = false;
                } else {
                    System.out.println("Unknown option. Enter 1-4.");
                }
            }
        }
        System.out.println("Goodbye.");
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("1) Show game state");
        System.out.println("2)) Check a set");
        System.out.println("3) Start a new game");
        System.out.println("4) Quit");
    }

    private static void printState(GameState gameState) {
        System.out.println("Deck: " + gameState.getDeckSize() + " cards");
        List<Card> table = gameState.getTable();
        if (table.isEmpty()) {
            System.out.println("Table: empty (table support is not implemented yet)");
            return;
        }
        System.out.println("Table: " + table.size() + " cards");
        for (int i = 0; i < table.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + describe(table.get(i)));
        }
    }

    private static void checkSet(GameState gameState, Scanner scanner) {
        List<Card> table = gameState.getTable();
        List<Card> selected = new ArrayList<>();
        if (table.size() >= 3) {
            printState(gameState);
            while (selected.size() < 3) {
                String prompt = "Card " + (selected.size() + 1) + " (1-" + table.size() + "): ";
                Integer index = readIndex(scanner, prompt, table.size());
                if (index == null) {
                    System.out.println("Set check cancelled.");
                    return;
                }
                Card card = table.get(index);
                if (selected.contains(card)) {
                    System.out.println("That card is already selected.");
                    continue;
                }
                selected.add(card);
            }
        } else {
            System.out.println("The table is not implemented yet. Enter three cards manually.");
            while (selected.size() < 3) {
                Card card = readCard(scanner, selected.size() + 1);
                if (card == null) {
                    System.out.println("Set check cancelled.");
                    return;
                }
                selected.add(card);
            }
        }

        if (gameState.checkSet(selected.get(0), selected.get(1), selected.get(2))) {
            System.out.println("That is a set.");
            System.out.println("Card replacement is not implemented yet.");
        } else {
            System.out.println("That is not a set.");
        }
    }

    private static Card readCard(Scanner scanner, int cardNumber) {
        while (true) {
            String prompt = "Card " + cardNumber + " (color shape shade number, each 0-2): ";
            String input = readLine(scanner, prompt);
            if (input == null || input.isEmpty()) {
                return null;
            }
            String[] parts = input.split("\\s+");
            if (parts.length != 4) {
                System.out.println("Enter four values: color shape shade number.");
                continue;
            }
            try {
                int color = Integer.parseInt(parts[0]);
                int shape = Integer.parseInt(parts[1]);
                int shade = Integer.parseInt(parts[2]);
                int number = Integer.parseInt(parts[3]);
                if (!isCardValue(color) || !isCardValue(shape)
                        || !isCardValue(shade) || !isCardValue(number)) {
                    System.out.println("Each value must be between 0 and 2.");
                    continue;
                }
                return new Card(color, shape, shade, number);
            } catch (NumberFormatException ignored) {
                System.out.println("Each value must be a number from 0 to 2.");
            }
        }
    }

    private static Integer readIndex(Scanner scanner, String prompt, int max) {
        while (true) {
            String input = readLine(scanner, prompt);
            if (input == null || input.isEmpty()) {
                return null;
            }
            try {
                int value = Integer.parseInt(input);
                if (value >= 1 && value <= max) {
                    return value - 1;
                }
            } catch (NumberFormatException ignored) {
                // Fall through to the error message below.
            }
            System.out.println("Enter a number from 1 to " + max + ", or press Enter to cancel.");
        }
    }

    private static String readLine(Scanner scanner, String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            return null;
        }
        return scanner.nextLine().trim();
    }

    private static boolean isCardValue(int value) {
        return value >= 0 && value <= 2;
    }

    private static String describe(Card card) {
        return COLORS[card.Color()] + " " + SHADES[card.Shade()] + " " + SHAPES[card.Shape()]
                + " x" + (card.Number() + 1);
    }
}
