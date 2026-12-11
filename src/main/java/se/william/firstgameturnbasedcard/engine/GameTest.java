package se.william.firstgameturnbasedcard.engine;

import se.william.firstgameturnbasedcard.model.CardType;
import se.william.firstgameturnbasedcard.model.Deck;
import se.william.firstgameturnbasedcard.model.Enemy;
import se.william.firstgameturnbasedcard.model.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class GameTest {
    static void main() {
        Scanner sc = new Scanner(System.in);
        System.out.println("Enter player name - finish with enter");
        Player player = new Player(sc.nextLine()); //gör till metod senare - felhantering
        Deck deck = player.getDeck();
        List<Enemy>enemies = new ArrayList<>();

        enemies.add(new Enemy("Soldier", 5, 22));
        enemies.add (new Enemy("Goat", 7, 16));
        enemies.add (new Enemy("Ogre", 10, 12));

        //här börjar ny runda
        deck.shuffleDeck();
        while (player.getHp() > 0 && enemies.isAlive()) {
            player.startNewTurn();
            boolean playerTurn = true;

            while (playerTurn && soldier.isAlive()) {
                System.out.println("\n--- " + player.getPlayerName() + ": " + player.getHp() + " HP | Block: " + player.getBlock() + " | Energi: " + player.getEnergy() + " ---");
                System.out.println("--- " + soldier.getEnemyName() + ": " + soldier.getHp() + " HP (Attackerar för " + soldier.getAttackDamage() + ") ---");

                for (int i = 0; i < player.getHand().size(); i++) {
                    CardType c = player.getHand().get(i);
                    System.out.println((i + 1) + ". " + c.getCardName() + " (Cost: " + c.getEnergyCost() + ", Dmg: " + c.getDamage() + ", Block: " + c.getBlock() + ")");
                }
                System.out.println("0. Avsluta runda");
                int choice = sc.nextInt();

                if (choice == 0) {
                    playerTurn = false;
                } else if (choice >= 1 && choice <= player.getHand().size()) {
                    if (player.playCard(choice - 1, soldier)) {
                        System.out.println("Kortet spelades!");
                    } else {
                        System.out.println("Inte tillräckligt med energi!");
                    }
                }
            }
            if (soldier.isAlive()) {
                System.out.println("Soldier attackerar för " + soldier.getAttackDamage() + " skada!");
                player.takeDamage(soldier.getAttackDamage());
            }

        }
        if (player.getHp() > 0) {
            System.out.println("Du besegrade " + soldier.getEnemyName());
        } else {
            System.out.println("Game over!");
        }
    }
}



