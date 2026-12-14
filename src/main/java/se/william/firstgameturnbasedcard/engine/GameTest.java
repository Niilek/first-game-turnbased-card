package se.william.firstgameturnbasedcard.engine;

import se.william.firstgameturnbasedcard.model.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class GameTest {
    static void main() {
        Scanner sc = new Scanner(System.in);
        System.out.println("Enter player name - finish with enter");
        Player player = new Player(sc.nextLine()); // Refactor to a separate method later - add error handling

        // Starting draft: choose 3 cards
        for (int i = 0; i < 3; i++) {
            System.out.println("Starting draft, choose 3 cards to add to your deck");
            chooseCardReward(sc, player);
        }

        EncounterLogic encounter = new EncounterLogic();
        // Main game loop starts
        while (player.isAlive()) {
            List<Enemy> enemies = encounter.prepareNextBattle(player);
            // Combat loop
            while (player.getHp() > 0 && encounter.hasAliveEnemies()) {
                player.startNewTurn();
                boolean playerTurn = true;
                // Print status for player and enemies
                while (playerTurn && encounter.hasAliveEnemies()) {
                    System.out.println("--- " + String.format("%-10s", player.getPlayerName())
                            + " | Energy " + ConsoleColor.yellow(String.format("%1d", player.getEnergy()))
                            + " | HP " + ConsoleColor.red(String.format("%2d", player.getHp()))
                            + " | Block " + ConsoleColor.blue(String.format("%1d", player.getBlock())));

                    for (Enemy enemy : enemies) {
                        if (enemy.isAlive()) {
                            System.out.println("--- " + String.format("%-10s", enemy.getEnemyName())
                                    + " | Dmg " + ConsoleColor.red(String.format("%4d", enemy.getAttackDamage()))
                                    + " | HP " + ConsoleColor.green(String.format("%2d", enemy.getHp()))
                                    + " | Block " + ConsoleColor.blue(0));
                        }
                    }

                    // Player chooses their next item or action
                    for (int i = 0; i < player.getHand().size(); i++) {
                        printCardOption(i + 1, player.getHand().get(i));
                    }
                    System.out.println(ConsoleColor.green("9. Use potion"));
                    System.out.println(ConsoleColor.yellow("0. Finish turn"));

                    int choice = sc.nextInt();
                    if (choice == 9 && !player.hasPotion()) {
                        System.out.println("You have no potions");
                    } else if (choice == 9 && player.hasPotion()) {
                        System.out.println("Choose an item or action:\n");
                        int counter = 1;
                        int currentHp = player.getHp();
                        for (ItemType potion : player.getPotions()) {
                            System.out.println(counter + ". " + potion.getItemName() + " + " + potion.getHealingPower() + " HP");
                            counter++;
                        }
                        System.out.println("0. Exit inventory");
                        int inventorySlot = sc.nextInt();
                        if (inventorySlot == 0) {
                            System.out.println("Inventory closed");
                        } else if (inventorySlot >= 1 && inventorySlot <= player.getPotions().size()) {
                            player.usePotion(player.getPotions().get(inventorySlot - 1));
                            System.out.println("You healed from | " + currentHp + " ---> " + player.getHp() + " HP |");
                        }
                    } else if (choice == 0) {
                        playerTurn = false;
                    } else if (choice >= 1 && choice <= player.getHand().size()) {
                        CardType chosenCard = player.getHand().get(choice - 1);
                        Enemy target = null;
                        // Create a temporary list containing only living enemies
                        if (chosenCard.getDamage() > 0) {
                            List<Enemy> alive = new ArrayList<>();
                            for (Enemy enemy : enemies) {
                                if (enemy.isAlive()) {
                                    alive.add(enemy);
                                }
                            }
                            if (alive.size() == 1) {
                                target = alive.get(0);
                            } else {
                                System.out.println("Choose target");
                                for (int i = 0; i < alive.size(); i++) {
                                    System.out.println((i + 1) + ". " + alive.get(i).getEnemyName() + " (" + alive.get(i).getHp() + " HP)");
                                }
                                int targetChoice = sc.nextInt();
                                target = alive.get(targetChoice - 1);
                            }
                        }
                        if (player.playCard(choice - 1, target)) {
                            System.out.println("Card played!");
                        } else {
                            System.out.println("Not enough energy!");
                        }
                    }
                }
                if (encounter.hasAliveEnemies()) {
                    int finalDamage = 0;
                    for (Enemy enemy : enemies) {
                        if (enemy.isAlive()) {
                            System.out.println(enemy.getEnemyName() + " attacks for " + enemy.getAttackDamage() + " damage!");
                            finalDamage += player.takeDamage(enemy.getAttackDamage());
                        }
                    }
                    System.out.println("You took: " + finalDamage + " damage");
                }
            }
            if (player.getHp() > 0) {
                System.out.println("Victory!");
                if (encounter.getLevel() % 3 == 0) {
                    chooseCardReward(sc, player);
                }
                encounter.lvlIncrease();
            } else {
                System.out.println("You died!\nLevel reached: " + encounter.getLevel());
            }
        }
    }

    static void chooseCardReward(Scanner sc, Player player) {
        List<CardType> rewardOptions = player.getDeck().offerCardReward(3);
        System.out.println("Choose your reward, or pass with 0.");
        for (int i = 0; i < rewardOptions.size(); i++) {
            printCardOption(i + 1, rewardOptions.get(i));
        }

        int choice = sc.nextInt();
        if (choice >= 1 && choice <= rewardOptions.size()) {
            player.getDeck().addCard(rewardOptions.get(choice - 1));
        } else if (choice == 0) {
            System.out.println("Nothing that strikes your fancy? Better luck next time");
        }
    }

    static void printCardOption(int number, CardType c) {
        System.out.println(number + ". " + c.getCategory().getColor() + c.getCardName() + CardType.CardCategory.RESET
                + " | Energy " + ConsoleColor.yellow(c.getEnergyCost())
                + " | Dmg " + ConsoleColor.red(c.getDamage())
                + " | Block " + ConsoleColor.blue(c.getBlock()));
    }
}
