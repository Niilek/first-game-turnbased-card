package se.william.firstgameturnbasedcard.engine;

import se.william.firstgameturnbasedcard.model.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class GameTest {
    static void main() {
        Scanner sc = new Scanner(System.in);
        System.out.println("Enter player name - finish with enter");
        Player player = new Player(sc.nextLine()); //gör till metod senare - felhantering
        EncounterLogic encounter = new EncounterLogic();
        //spelloopen börjar
        while (player.isAlive()) {
            List<Enemy> enemies = encounter.prepareNextBattle(player);
            //spelarens tur
            while (player.getHp() > 0 && encounter.hasAliveEnemies()) {
                player.startNewTurn();
                boolean playerTurn = true;
                //skriv ut status för spelare och fiender
                while (playerTurn && encounter.hasAliveEnemies()) {
                    System.out.println("--- " + String.format("%-10s", player.getPlayerName()) + " | Energy\u001B[93m" + String.format("%2d", player.getEnergy()) + "\u001B[0m | HP \u001B[38;5;167m" + String.format("%2d", player.getHp()) + "\u001B[0m | Block\u001B[34m" + String.format("%2d", player.getBlock()) + "\u001B[0m");
                    for (Enemy enemy : enemies)
                        if (enemy.isAlive()) {
                            System.out.println("--- " + String.format("%-10s", enemy.getEnemyName()) + " | Dmg \u001B[38;5;167m" + String.format("%4d", enemy.getAttackDamage()) + "\u001B[0m | HP \u001B[92m" + String.format("%2d", enemy.getHp()) + "\u001B[0m | Block \u001B[34m0\u001B[0m");
                        }

                    //Spelaren väljer sitt nästa item eller drag
                    for (int i = 0; i < player.getHand().size(); i++) {
                        CardType c = player.getHand().get(i);
                        System.out.println((i + 1) + ". " + c.getCategory().getColor() + c.getCardName() + CardType.CardCategory.RESET + " | Energy \u001B[93m" + c.getEnergyCost() + "\u001B[0m | Dmg \u001B[38;5;167m" + c.getDamage() + "\u001B[0m | Block \u001B[34m" + c.getBlock() + "\u001B[0m");
                    }
                    System.out.println("\u001B[92m9. Use potion\u001B[0m");
                    System.out.println("\u001B[93m0. Finish turn\u001B[0m");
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
                        //tillfällig lista skapas med endast levande fiender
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
                encounter.lvlIncrease();
            } else {
                System.out.println("You died!\nLevel reached: " + encounter.getLevel());
            }
        }
    }
}
