package se.william.firstgameturnbasedcard.engine;

import se.william.firstgameturnbasedcard.model.*;

import javax.smartcardio.Card;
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
                            + " | Block " + ConsoleColor.blue(String.format("%1d", player.getBlock()))
                            + " | Armor " + ConsoleColor.blue(player.getArmor())
                            + " | Dodge " + String.format("%2d", player.getEffectiveDodge())
                            + " | Credits " + ConsoleColor.yellow(player.getCredits()) + " |");


                    for (Enemy enemy : enemies) {
                        if (enemy.isAlive()) {
                            System.out.println("--- " + String.format("%-10s", enemy.getEnemyName())
                                    + " | Dmg " + ConsoleColor.red(String.format("%4d", enemy.getAttackDamage()))
                                    + " | HP " + ConsoleColor.green(String.format("%2d", enemy.getHp()))
                                    + " | Block " + ConsoleColor.blue(enemy.getBlock())
                                    + " | Poison " + ConsoleColor.cyan((enemy.getPoison())));
                        }
                    }

                    // Player chooses their next item or action
                    for (int i = 0; i < player.getHand().size(); i++) {
                        printCardOption(i + 1, player.getHand().get(i));
                    }
                    if (player.isHasDodgeBoost() && !player.isUsedDodgeBoost())
                        System.out.println("8. Use dodgeBoost");
                    System.out.println(ConsoleColor.green("9. Use item"));
                    System.out.println(ConsoleColor.yellow("0. Finish turn"));

                    int choice = sc.nextInt();
                    if (choice == 9) {
                        if (player.getInventory().isEmpty()) {
                            System.out.println("Your inventory is empty!");
                        } else {
                            System.out.println("Choose an item or action:");
                            for (int i = 0; i < player.getInventory().size(); i++) {
                                printItemOption(i + 1, player.getInventory().get(i), false);
                            }
                            System.out.println("0. Exit inventory");

                            int inventorySlot = sc.nextInt();
                            if (inventorySlot == 0) {
                                System.out.println("Inventory closed");
                            } else if (inventorySlot >= 1 && inventorySlot <= player.getInventory().size()) {
                                ItemType chosenItem = player.getInventory().get(inventorySlot - 1);
                                player.useItem(chosenItem);
                                System.out.println("Used " + chosenItem.getItemName() + "!");
                            }
                        }

                    } else if (choice == 0) {
                        playerTurn = false;
                    } else if (choice >= 1 && choice <= player.getHand().size()) {
                        CardType chosenCard = player.getHand().get(choice - 1);
                        Enemy target = null;
                        // Create a temporary list containing only living enemies
                        if (chosenCard.requiresTarget()) {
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
                            System.out.println(chosenCard.getCategory().getColor() + chosenCard.getCardName() + CardType.CardCategory.RESET + " played!");
                        } else {
                            System.out.println("Not enough energy!");
                        }
                    } else if (choice == 8 && player.isHasDodgeBoost() && !player.isUsedDodgeBoost()) {
                        player.activateDodgeBoost();
                        player.dodgeDoubleUsed();
                        System.out.println("Dodge Boost activated! Dodge doubled for this turn (" + player.getEffectiveDodge() + "%)");
                    }
                }
                //Enemies turn
                if (encounter.hasAliveEnemies()) {
                    int finalDamage = 0;
                    for (Enemy enemy : enemies) {
                        if (enemy.isAlive() && enemy.getPoison() > 0) {
                            int poisonDmg = enemy.triggerPoison();
                            System.out.println(ConsoleColor.cyan(enemy.getEnemyName() + " takes " + poisonDmg + " poison damage!"));
                        }
                        if (enemy.isAlive()) {
                            System.out.println(enemy.getEnemyName() + " attacks for " + enemy.getAttackDamage() + " damage!");
                            int dmgTaken = player.takeDamage(enemy.getAttackDamage());
                            if (dmgTaken == -1) {
                                System.out.println("You dodged the attack!");
                            } else {
                                finalDamage += dmgTaken;
                            }
                        }
                    }
                    System.out.println("You took: " + finalDamage + " damage");
                }
            }
            //End of round and Choose path
            if (player.isAlive()) {
                int earnedCredits = encounter.getBattleCreditReward();
                player.gainCredits(earnedCredits);
                System.out.println("Victory! You gained " + player.gainDodge(5) + "% dodge and "
                        + ConsoleColor.yellow(earnedCredits + " credits") + "!");
                player.prepareBattleFlags();

                if (player.getCurrentDodge() >= 15) {
                    offerDodgeCashIn(sc, player);
                }
                if (encounter.getLevel() % 3 == 0) {
                    chooseCardReward(sc, player);
                }
                chooseNextPath(sc, player);
                encounter.lvlIncrease();
            } else {
                System.out.println("You died!\nLevel reached: " + encounter.getLevel());
            }

        }
    }


    //Helper methods
    static void chooseCardReward(Scanner sc, Player player) {
        List<CardType> rewardOptions = player.getDeck().offerCardReward(3, CardType.CardTier.TIER_1);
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
        if (c.getCategory() == CardType.CardCategory.POISON) {
            System.out.println(number + ". " + c.getCategory().getColor() + c.getCardName() + CardType.CardCategory.RESET
                    + " | Energy " + ConsoleColor.yellow(c.getEnergyCost())
                    + " | Dmg " + ConsoleColor.red(0)
                    + " | Block " + ConsoleColor.blue(c.getBlock())
                    + " | Poison " + ConsoleColor.cyan(c.getDamage()));
        } else if (c.getCategory() == CardType.CardCategory.UTILITY || c.getCategory() == CardType.CardCategory.UTILITY_TARGET) {
            System.out.println(number + ". " + c.getCategory().getColor() + c.getCardName() + CardType.CardCategory.RESET
                    + " | Energy " + ConsoleColor.yellow(c.getEnergyCost())
                    + " | " + ConsoleColor.yellow(c.getDescription()));
        } else {
            System.out.println(number + ". " + c.getCategory().getColor() + c.getCardName() + CardType.CardCategory.RESET
                    + " | Energy " + ConsoleColor.yellow(c.getEnergyCost())
                    + " | Dmg " + ConsoleColor.red(c.getDamage())
                    + " | Block " + ConsoleColor.blue(c.getBlock()));
        }
    }

    static void offerRemoveCard(Scanner sc, Player player) {
        List<CardType> deck = player.getDeck().getPlayerDeck();
        if (deck.isEmpty()) {
            return;
        }
        System.out.println("Choose a card to remove from your deck (or 0 to keep all):");
        for (int i = 0; i < deck.size(); i++) {
            printCardOption(i + 1, deck.get(i));
        }
        System.out.println("0. Keep all cards");

        int choice = sc.nextInt();
        if (choice >= 1 && choice <= deck.size()) {
            CardType removed = deck.get(choice - 1);
            player.getDeck().removeCard(removed);
            System.out.println("Removed " + removed.getCardName() + " from your deck!");
        }
    }

    static void offerDodgeCashIn(Scanner sc, Player player) {
        int dodge = player.getCurrentDodge();
        int choice = 0;
        System.out.println("Dodge: " + dodge + "%");
        if (dodge >= 15 && player.getBaseDodge() < 15) {
            System.out.println("1. get +5% base dodge up to 15");
        }
        if (dodge >= 20) {
            System.out.println("2. get +5% max dodge, up to 75% hard cap");
        }
        if (dodge >= 25 && !player.isHasDodgeBoost()) {
            System.out.println("3. unlock dodgeBoost - double boost for one round, once per battle");
        }

        System.out.println("0. Keep your dodge and move on");
        choice = sc.nextInt();
        if (choice == 1 && dodge >= 15 && player.getBaseDodge() < 15) {
            player.cashInDodge(15);
            player.increaseBaseDodge(5);
        } else if (choice == 2 && dodge >= 20) {
            player.cashInDodge(20);
            player.increaseMaxDodge(5);
        } else if (choice == 3 && dodge >= 25 && !player.isHasDodgeBoost()) {
            player.cashInDodge(25);
            player.learnDodgeBoost();
        }

    }

    static void chooseNextPath(Scanner sc, Player player) {
        System.out.println("\n--- CHOOSE YOUR PATH (HP: " + player.getHp() + "/" + player.getMaxHealth()
                + " | Credits: " + ConsoleColor.yellow(player.getCredits()) + ") ---");
        System.out.println("1. Press onward (Next battle)");
        System.out.println("2. Rest at outpost (Heal 10 HP & optionally remove a card)");
        System.out.println("3. Visit the Merchant (Shop)");

        int choice = sc.nextInt();
        if (choice == 2) {
            int beforeHp = player.getHp();
            player.restoreHealth(10);
            System.out.println("You rested and healed: " + beforeHp + " ---> " + player.getHp() + " HP");
            System.out.println("1. Burn a card (10 credits)\n0. Pass and continue journey");
            int burnCard = sc.nextInt();
            if (burnCard == 1) {
                if (player.spendCredits(10)) {
                    offerRemoveCard(sc, player);
                } else {
                    System.out.println("Not enough credits!");
                }
            }


        } else if (choice == 3) {
            openShop(sc, player);
        } else {
            System.out.println("You press onward into the next sector...");
        }
    }

    //Item shop
    static void openShop(Scanner sc, Player player) {
        String[] hints = {
                "\"To save or to spend, that is the question, Traveler.\"",
                "\"Higher up, the threats travel in packs. Be ready for swarms.\"",
                "\"Temporary gains can be costly, but well timed they can make all the difference.\""
        };
        System.out.println("\nMerchant: " + ConsoleColor.purple(hints[(int) (Math.random() * hints.length)]));

        List<ItemType> stock = new ArrayList<>();
        for (ItemType item : ItemType.values()) {
            if (player.hasUniqueItem(item)) {
                continue;
            }
            stock.add(item);
        }
        boolean shopping = true;
        while (shopping) {
            System.out.println("\n--- SHOP | Credits: " + ConsoleColor.yellow(player.getCredits()) + " ---");
            for (int i = 0; i < stock.size(); i++) {
                printItemOption(i + 1, stock.get(i), true);
            }
            int burnOption = stock.size() + 1;
            System.out.println(burnOption + ". Burn a card from your deck (" + ConsoleColor.yellow("15 credits") + ")");
            System.out.println("0. Leave shop");

            int choice = sc.nextInt();
            if (choice >= 1 && choice <= stock.size()) {
                ItemType chosenItem = stock.get(choice - 1);
                if (player.spendCredits(chosenItem.getItemCost())) {
                    player.addItem(chosenItem);
                    System.out.println("Bought " + chosenItem.getItemName() + "!");
                } else {
                    System.out.println("Not enough credits!");
                }
            } else if (choice == burnOption) {
                if (player.spendCredits(15)) {
                    offerRemoveCard(sc, player);
                } else {
                    System.out.println("Not enough credits!");
                }
            } else if (choice == 0) {
                shopping = false;
                System.out.println("You leave the shop.");
            }
        }
    }

    static void printItemOption(int number, ItemType item, boolean showPrice) {
        String effectText = switch (item.getCategory()) {
            case POTION -> ConsoleColor.green("+" + item.getEffectPower() + " HP");
            case ENERGY -> ConsoleColor.yellow("+" + item.getEffectPower() + " Energy");
            case DODGE -> ConsoleColor.cyan("+" + item.getEffectPower() + "% Dodge");
            case BLOCK -> ConsoleColor.blue("+" + item.getEffectPower() + " Block");
            case ARMOR -> ConsoleColor.purple("+" + item.getEffectPower() + " Armor");
            case BASE_ARMOR -> ConsoleColor.purple("+" + item.getEffectPower() + " Base armor");
        };
        String priceText = showPrice ? " | Cost: " + ConsoleColor.yellow(item.getItemCost()) : "";
        System.out.println(number + ". " + item.getItemName() + " (" + effectText + ")" + priceText);
    }
}


