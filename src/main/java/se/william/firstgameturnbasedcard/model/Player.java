package se.william.firstgameturnbasedcard.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

//All attributes, deck, hand
public class Player {
    private final Random rand = new Random();
    private final String playerName;
    private final Deck deck;
    private final List<CardType> hand;
    private final List<ItemType> inventory;

    private int maxHealth;
    private int hp;
    private int energy;
    private int block;
    private final static int ABSOLUT_MAX_DODGE = 75;
    private int baseDodge;
    private int maxDodge;
    private int currentDodge;


    public Player(String playerName) {
        this.playerName = playerName;
        this.deck = new Deck();
        this.hand = new ArrayList<>();
        this.inventory = new ArrayList<>();
        this.maxHealth = 30;
        this.hp = maxHealth;
        this.energy = 5;
        this.baseDodge = 0;
        this.maxDodge = 25;
        this.currentDodge = 0;
        inventory.add(ItemType.SMALL_HEALINGPOTION); //Starting item
    }

    public int takeDamage(int damage) {
        int remainingDamage = damage - block;
        if (block >= damage) {
            block -= damage;
        } else {
            block = 0;
            hp = Math.max(0, hp - remainingDamage);
        }
        return remainingDamage;
    }

    //public void //dodge methods

    public boolean playCard(int handIndex, Enemy target) {
        CardType card = hand.get(handIndex);
        if (!canAfford(card)) {
            return false;
        }
        spendEnergy(card.getEnergyCost());
        addBlock(card.getBlock());
        if (target != null) {
            target.takeDamage(card.getDamage());
        }
        hand.remove(handIndex);
        return true;
    }

    public void drawCards(int amount) {
        for (int i = 0; i < amount; i++) {
            hand.add(deck.drawCard());
        }
    }

    public void startNewTurn() {
        hand.clear();
        energy = 5;
        block = 0;
        drawCards(4);
    }

    public boolean isAlive() {
        if (hp == 0) {
            return false;
        }
        return true;
    }

    public void restoreHealth(int healing) {
        hp = Math.min(maxHealth, hp + healing);
    }

    public boolean canAfford(CardType card) {
        return energy >= card.getEnergyCost();
    }

    public void spendEnergy(int amount) {
        energy -= amount;
    }

    public void addBlock(int amount) {
        block += amount;
    }

    public void clearHand() {
        getHand().clear();
    }

    public boolean hasPotion() {
        for (ItemType item : inventory) {
            if (item.getCategory() == ItemType.ItemCategory.POTION) {
                return true;
            }
        }
        return false;
    }

    public List<ItemType> getPotions() {
        List<ItemType> potions = new ArrayList<>();
        for (ItemType item : inventory) {
            if (item.getCategory() == ItemType.ItemCategory.POTION) {
                potions.add(item);
            }
        }
        return potions;
    }

    public void usePotion(ItemType potion) {
        restoreHealth(potion.getHealingPower());
        inventory.remove(potion);
    }

    //All getters
    public String getPlayerName() {
        return playerName;
    }

    public Deck getDeck() {
        return deck;
    }

    public List<CardType> getHand() {
        return hand;
    }

    public List<ItemType> getInventory() {
        return inventory;
    }

    public int getMaxHealth() {
        return maxHealth;
    }

    public int getHp() {
        return hp;
    }

    public int getEnergy() {
        return energy;
    }

    public int getBlock() {
        return block;
    }

}
