package edu.emmanuel.groupset;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.function.Supplier;

/**
 * Interactive console driver for exercising {@link GameState}.
 *
 * <p>This is a development harness. Each operation reports when the
 * corresponding {@link GameState} feature is not implemented yet, so a feature
 * can be filled in without changing the driver.
 */
public class SimulationDriver {
    private static final String[] COLORS = {"red", "green", "purple"};
    private static final String[] SHAPES = {"oval", "squiggle", "diamond"};
    private static final String[] SHADES = {"solid", "striped", "open"};

    private final Scanner scanner;
    private GameState gameState;
    private int setsFound;
    private boolean gameOver;

    private SimulationDriver(Scanner scanner) {
        this.scanner = scanner;
    }

    /**
     * Runs the interactive driver.
     *
     * @param args unused
     */
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            new SimulationDriver(scanner).run();
        }
        System.out.println("Goodbye.");
    }

    private void run() {
        System.out.println("=== Group Set Simulation ===");
        startNewGame();

        boolean running = true;
        while (running) {
            printMenu();
            String choice = readLine("Choose an option: ");
            if (choice == null) {
                System.out.println();
                break;
            }
            if ("1".equals(choice)) {
                printState();
            } else if ("2".equals(choice)) {
                playSet();
            } else if ("3".equals(choice)) {
                checkSelectedCards();
            } else if ("4".equals(choice)) {
                replaceSelectedCards();
            } else if ("5".equals(choice)) {
                cancelClaim();
            } else if ("6".equals(choice)) {
                startNewGame();
            } else if ("7".equals(choice)) {
                running = false;
            } else {
                System.out.println("Unknown option. Enter 1-7.");
            }
        }
    }

    private void printMenu() {
        System.out.println();
        System.out.println("Sets found: " + setsFound);
        System.out.println("1) Show game state");
        System.out.println("2) Play a set (claim, select, check, replace)");
        System.out.println("3) Check three cards (without claiming)");
        System.out.println("4) Replace three cards (without checking)");
        System.out.println("5) Cancel active claim");
        System.out.println("6) Start a new game");
        System.out.println("7) Quit");
    }

    private void startNewGame() {
        gameState = new GameState();
        setsFound = 0;
        gameOver = false;
        if (runAction("Starting the game", gameState::startGame)) {
            System.out.println("New game started.");
        }
        printState();
    }

    private void printState() {
        System.out.println("Deck: " + gameState.getDeckSize() + " cards");
        List<Card> table = gameState.getTable();
        if (table.isEmpty()) {
            System.out.println("Table: empty");
        } else {
            System.out.println("Table: " + table.size() + " cards");
            for (int i = 0; i < table.size(); i++) {
                System.out.println("  " + (i + 1) + ". " + describe(table.get(i)));
            }
        }

        Boolean claimActive = query("Claim status", gameState::isWaitingForSet, null);
        if (claimActive != null) {
            System.out.println("Claim active: " + (claimActive ? "yes" : "no"));
        }

        Boolean setAvailable = query("Set detection", gameState::hasSetOnTable, null);
        if (setAvailable != null) {
            System.out.println("Set on table: " + (setAvailable ? "yes" : "no"));
        }

        if (gameOver) {
            System.out.println("Game over: yes");
        } else {
            Boolean over = query("Game-over detection", gameState::isGameOver, null);
            if (over != null) {
                System.out.println("Game over: " + (over ? "yes" : "no"));
                if (over) {
                    gameOver = true;
                    System.out.println("Game over. Sets found: " + setsFound);
                }
            }
        }
    }

    private void playSet() {
        if (gameOver) {
            System.out.println("The game is over. Start a new game first.");
            return;
        }

        Boolean claimed = query("Claiming a set", gameState::claimSet, null);
        if (claimed == null) {
            return;
        }
        if (!claimed) {
            System.out.println("A set is already claimed.");
            return;
        }
        System.out.println("Set claimed.");

        List<Card> selected = selectCards();
        if (selected == null) {
            cancelClaim();
            return;
        }
        checkSelected(selected, true);
    }

    private void checkSelectedCards() {
        if (gameOver) {
            System.out.println("The game is over. Start a new game first.");
            return;
        }
        List<Card> selected = selectCards();
        if (selected == null) {
            return;
        }
        checkSelected(selected, false);
    }

    private void replaceSelectedCards() {
        if (gameOver) {
            System.out.println("The game is over. Start a new game first.");
            return;
        }
        List<Card> selected = selectCards();
        if (selected == null) {
            return;
        }
        replaceSelected(selected, false);
    }

    private void checkSelected(List<Card> selected, boolean replaceIfValid) {
        Boolean valid = query("Set checking",
                () -> gameState.checkSet(selected.get(0), selected.get(1), selected.get(2)), null);
        if (valid == null) {
            if (replaceIfValid) {
                cancelClaim();
            }
            return;
        }
        if (!valid) {
            System.out.println("That is not a set.");
            return;
        }
        System.out.println("That is a set.");
        if (replaceIfValid) {
            replaceSelected(selected, true);
        }
    }

    private void replaceSelected(List<Card> selected, boolean countSet) {
        boolean replaced = runAction("Card replacement",
                () -> gameState.replaceCards(selected.get(0), selected.get(1), selected.get(2)));
        if (!replaced) {
            return;
        }
        if (countSet) {
            setsFound++;
        }
        System.out.println("Cards replaced.");
        printState();
    }

    private void cancelClaim() {
        if (runAction("Cancelling a claim", gameState::cancelClaim)) {
            System.out.println("Claim cancelled.");
        }
    }

    private List<Card> selectCards() {
        List<Card> table = gameState.getTable();
        if (table.size() < 3) {
            System.out.println("There are fewer than three cards on the table.");
            return null;
        }
        printState();

        List<Card> selected = new ArrayList<>();
        while (selected.size() < 3) {
            String prompt = "Card " + (selected.size() + 1)
                    + " (1-" + table.size() + ", Enter to cancel): ";
            Integer index = readIndex(prompt, table.size());
            if (index == null) {
                System.out.println("Selection cancelled.");
                return null;
            }
            Card card = table.get(index);
            if (selected.contains(card)) {
                System.out.println("That card is already selected.");
                continue;
            }
            selected.add(card);
        }
        return selected;
    }

    private Integer readIndex(String prompt, int max) {
        while (true) {
            String input = readLine(prompt);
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

    private String readLine(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            return null;
        }
        return scanner.nextLine().trim();
    }

    private static String describe(Card card) {
        return COLORS[card.color] + " " + SHADES[card.shade] + " " + SHAPES[card.shape]
                + " x" + (card.number + 1);
    }

    private static boolean runAction(String feature, Runnable action) {
        try {
            action.run();
            return true;
        } catch (UnsupportedOperationException e) {
            System.out.println(feature + " is not implemented yet.");
            return false;
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Error: " + e.getMessage());
            return false;
        }
    }

    private static <T> T query(String feature, Supplier<T> supplier, T fallback) {
        try {
            return supplier.get();
        } catch (UnsupportedOperationException e) {
            System.out.println(feature + " is not implemented yet.");
            return fallback;
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Error: " + e.getMessage());
            return fallback;
        }
    }
}
