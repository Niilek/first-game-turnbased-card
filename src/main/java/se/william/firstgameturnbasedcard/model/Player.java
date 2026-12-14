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
    private int credits;
    private final static int ABSOLUT_MAX_DODGE = 75;
    private int baseDodge;
    private int maxDodge;
    private int currentDodge;
    private boolean hasDodgeBoost;
    private boolean usedDodgeBoost;
    private boolean dodgeDoubledActive;

    public Player(String playerName) {
        this.playerName = playerName;
        this.deck = new Deck();
        this.hand = new ArrayList<>();
        this.inventory = new ArrayList<>();
        this.maxHealth = 30;
        this.hp = maxHealth;
        this.energy = 5;
        this.credits = 0;
        this.baseDodge = 0;
        this.maxDodge = 25;
        this.currentDodge = 0;
        this.hasDodgeBoost = false;
        this.usedDodgeBoost = false;
        this.dodgeDoubledActive = false;
        inventory.add(ItemType.SMALL_HEALINGPOTION); //Starting item
    }

    public int takeDamage(int damage) {
        if (tryDodge()) {
            return -1;
        }
        int remainingDamage = Math.max(0, damage - block);
        if (block >= damage) {
            block -= damage;
        } else {
            block = 0;
            hp = Math.max(0, hp - remainingDamage);
        }
        return remainingDamage;
    }

    //Credit methods
    public void gainCredits(int amount) {
        this.credits += amount;
    }

    public boolean spendCredits(int amount) {
        if (credits < amount) {
            return false;
        }
        credits -= amount;
        return true;
    }

    public void addItem(ItemType item) {
        inventory.add(item);
    }

    public int getCredits() {
        return credits;
    }

    //dodge methods
    public boolean tryDodge() {
        return (rand.nextInt(100) < getEffectiveDodge());
    }

    public int gainDodge(int amount) {
        int startingDodge = currentDodge;
        if (currentDodge < maxDodge) {
            currentDodge = Math.min(currentDodge + amount, maxDodge);
        }
        return currentDodge - startingDodge;
    }

    public int getEffectiveDodge() {
        if (dodgeDoubledActive) {
            return Math.min(currentDodge * 2, ABSOLUT_MAX_DODGE);
        } else {
            return currentDodge;
        }
    }

    public int cashInDodge(int amount) {
        int sacrificed = amount;
        currentDodge = Math.max(baseDodge, currentDodge - amount);
        return sacrificed;
    }

    public void increaseBaseDodge(int amount) {
        baseDodge = Math.min(maxDodge, baseDodge + amount);
        currentDodge = Math.max(currentDodge, baseDodge);
    }

    public void increaseMaxDodge(int amount) {
        maxDodge = Math.min(ABSOLUT_MAX_DODGE, maxDodge + amount);
    }

    public void learnDodgeBoost() {
        this.hasDodgeBoost = true;
    }

    public void activateDodgeBoost() {
        this.dodgeDoubledActive = true;
    }

    public void dodgeDoubleUsed() {
        this.usedDodgeBoost = true;
    }


    //Cards methods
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
        this.dodgeDoubledActive = false;
    }

    public void prepareBattleFlags() {
        this.usedDodgeBoost = false;
        this.dodgeDoubledActive = false;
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

    public int getBaseDodge() {
        return baseDodge;
    }

    public int getMaxDodge() {
        return maxDodge;
    }

    public int getCurrentDodge() {
        return currentDodge;
    }

    public boolean isHasDodgeBoost() {
        return hasDodgeBoost;
    }

    public boolean isUsedDodgeBoost() {
        return usedDodgeBoost;
    }

    public boolean isDodgeDoubledActive() {
        return dodgeDoubledActive;
    }
}