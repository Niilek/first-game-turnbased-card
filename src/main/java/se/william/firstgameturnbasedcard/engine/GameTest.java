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
        Deck deck = player.getDeck();

        EncounterLogic encounter = new EncounterLogic();
        encounter.generateEncounter(3);
        List<Enemy> enemies = encounter.getLivingEnemies();

        //här börjar ny runda
        deck.shuffleDeck();
        while (player.getHp() > 0 && encounter.hasAliveEnemies()) {
            player.startNewTurn();
            boolean playerTurn = true;

            while (playerTurn && encounter.hasAliveEnemies()) {
                System.out.println("\n--- " + player.getPlayerName() + ": " + player.getHp() + " HP | Block: " + player.getBlock() + " | Energi: " + player.getEnergy() + " ---");
                for (Enemy enemy : encounter.getLivingEnemies())
                    if (enemy.isAlive()) {
                        System.out.println("--- " + enemy.getEnemyName() + ": " + enemy.getHp() + " HP (Attackerar för " + enemy.getAttackDamage() + ") ---");
                    }

                for (int i = 0; i < player.getHand().size(); i++) {
                    CardType c = player.getHand().get(i);
                    System.out.println((i + 1) + ". " + c.getCardName() + " (Cost: " + c.getEnergyCost() + ", Dmg: " + c.getDamage() + ", Block: " + c.getBlock() + ")");
                }
                System.out.println("0. Avsluta runda");
                int choice = sc.nextInt();

                if (choice == 0) {
                    playerTurn = false;
                } else if (choice >= 1 && choice <= player.getHand().size()) {
                    CardType chosenCard = player.getHand().get(choice - 1);
                    Enemy target = null;

                    if (chosenCard.getDamage() > 0) {
                        List<Enemy> alive = new ArrayList<>();
                        for (Enemy e : enemies) {
                            if (e.isAlive()) {
                                alive.add(e);
                            }
                        }
                        if (alive.size() == 1) {
                            target = alive.get(0);
                        } else {
                            System.out.println("Välj mål");
                            for (int i = 0; i < alive.size(); i++) {
                                System.out.println((i + 1) + ". " + alive.get(i).getEnemyName() + " (" + alive.get(i).getHp() + " HP)");
                            }
                            int targetChoice = sc.nextInt();
                            target = alive.get(targetChoice - 1);
                        }
                    }
                    if (player.playCard(choice - 1, target)) {
                        System.out.println("Kortet spelades!");
                    } else {
                        System.out.println("Inte tillräckligt med energi!");
                    }
                }
            }
            if (encounter.hasAliveEnemies()) {
                for (Enemy enemy : encounter.getLivingEnemies()) {
                    if (enemy.isAlive()) {
                        System.out.println(enemy.getEnemyName() + " attackerar för " + enemy.getAttackDamage() + " skada!");
                        player.takeDamage(enemy.getAttackDamage());
                    }
                }
            }

        }
        if (player.getHp() > 0) {
            System.out.println("Du vann striden!");
        } else {
            System.out.println("Game over!");
        }
    }
}



