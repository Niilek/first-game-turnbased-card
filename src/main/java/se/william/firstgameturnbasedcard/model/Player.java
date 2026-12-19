package se.william.firstgameturnbasedcard.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Player {
    private final Random rand = new Random();
    private final String playerName;
    private final Deck deck;
    private final List<CardType> hand;
    private final List<ItemType> inventory;
    private final List<ItemType> uniqueItems = new ArrayList<>();
    private final List<ActiveBuff> activeBuffs = new ArrayList<>();

    private int maxHealth;
    private int hp;
    private int energy;
    private int baseEnergy;
    private int maxEnergy;
    private int dodgeEnergyUpgrades = 0;
    private static final int MAX_DODGE_ENERGY_UPGRADES = 2;
    private int block;
    private int credits;
    private static final int ABSOLUT_MAX_DODGE = 75;
    private int baseDodge;
    private int maxDodge;
    private int currentDodge;
    private int tempTurnDodge = 0;
    private boolean hasDodgeBoost;
    private boolean usedDodgeBoost;
    private boolean dodgeDoubledActive;
    private int baseArmor;
    private int armor;
    private int maxArmor;
    private int poison = 0;
    private boolean usedItemThisBattle = false;

    public Player(String playerName) {
        this.playerName = playerName;
        this.deck = new Deck();
        this.hand = new ArrayList<>();
        this.inventory = new ArrayList<>();
        this.maxHealth = 30;
        this.hp = maxHealth;
        this.baseEnergy = 4;
        this.energy = baseEnergy;
        this.maxEnergy = 8;
        this.credits = 0;
        this.baseDodge = 0;
        this.maxDodge = 25;
        this.currentDodge = 0;
        this.hasDodgeBoost = false;
        this.usedDodgeBoost = false;
        this.dodgeDoubledActive = false;
        this.baseArmor = 0;
        this.armor = baseArmor;
        this.maxArmor = 50;
        inventory.add(ItemType.SMALL_HEALINGPOTION);
    }

    public int takeDamage(int damage) {
        if (tryDodge()) {
            return -1;
        }
        int damageAfterBlock = Math.max(0, damage - block);
        int remainingDamage = Math.max(0, damageAfterBlock - armor);

        if (block >= damage) {
            block -= damage;
        } else {
            block = 0;
            hp = Math.max(0, hp - remainingDamage);
        }
        return remainingDamage;
    }

    public int getPoisonResistancePercent() {
        return Math.min(75, this.armor * 20);
    }

    public int addPoison(int amount) {
        if (amount <= 0) return 0;
        int resistPct = getPoisonResistancePercent();
        if (resistPct > 0 && rand.nextInt(100) < resistPct) {
            return 0;
        }
        int before = this.poison;
        this.poison = Math.min(20, this.poison + amount);
        return this.poison - before;
    }

    public int triggerPoison() {
        if (poison <= 0) return 0;
        int dmg = poison;
        hp = Math.max(0, hp - dmg);
        poison--;
        return dmg;
    }

    // Dodge methods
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

    public void addTempTurnDodge(int amount) {
        this.tempTurnDodge += amount;
    }

    public int getEffectiveDodge() {
        int total = currentDodge + tempTurnDodge;
        if (dodgeDoubledActive) {
            return Math.min(total * 2, ABSOLUT_MAX_DODGE);
        }
        return Math.min(total, ABSOLUT_MAX_DODGE);
    }

    public int cashInDodge(int amount) {
        currentDodge = Math.max(baseDodge, currentDodge - amount);
        return amount;
    }

    public void increaseBaseDodge(int amount) {
        baseDodge = Math.min(maxDodge, baseDodge + amount);
        currentDodge = Math.max(currentDodge, baseDodge);
    }

    public void increaseMaxDodge(int amount) {
        maxDodge = Math.min(ABSOLUT_MAX_DODGE, maxDodge + amount);
    }

    public void learnDodgeBoost() { this.hasDodgeBoost = true; }
    public void activateDodgeBoost() { this.dodgeDoubledActive = true; }
    public void dodgeDoubleUsed() { this.usedDodgeBoost = true; }

    // Armor & Energy methods
    public void increaseArmor(int amount) { armor = Math.min(maxArmor, armor + amount); }
    public void increaseBaseArmor(int amount) { baseArmor = Math.min(maxArmor, baseArmor + amount); }
    public void increaseCurrentEnergy(int amount) { energy = Math.min(maxEnergy, energy + amount); }
    public void increaseBaseEnergy(int amount) { baseEnergy = Math.min(maxEnergy, baseEnergy + amount); }

    public boolean canUpgradeEnergyWithDodge() {
        return dodgeEnergyUpgrades < MAX_DODGE_ENERGY_UPGRADES && baseEnergy < maxEnergy;
    }

    public void incrementDodgeEnergyUpgrades() {
        dodgeEnergyUpgrades++;
    }

    // Card methods
    public boolean playCard(int handIndex, Enemy target) {
        return playCard(handIndex, target, target != null ? List.of(target) : List.of());
    }

    public boolean playCard(int handIndex, Enemy target, List<Enemy> allEnemies) {
        if (handIndex < 0 || handIndex >= hand.size()) return false;
        CardType card = hand.get(handIndex);

        if (!canAfford(card)) return false;
        if (card.requiresTarget() && (target == null || !target.isAlive())) return false;

        spendEnergy(card.getEnergyCost());
        CardEffectResolver.resolve(this, card, target, allEnemies);

        CardType played = hand.remove(handIndex);
        deck.discard(played);
        return true;
    }

    public void drawCards(int amount) {
        for (int i = 0; i < amount; i++) {
            CardType drawn = deck.drawCard();
            if (drawn != null) {
                hand.add(drawn);
            }
        }
    }

    public void startNewTurn() {
        deck.discardAll(hand);
        hand.clear();
        energy = baseEnergy;
        block = 0;
        armor = baseArmor;
        drawCards(5);
        this.tempTurnDodge = 0;
        this.dodgeDoubledActive = false;

        for (ActiveBuff buff : activeBuffs) {
            buff.tickDown();
            if (!buff.isExpired()) {
                if (buff.getType() == ItemType.ItemCategory.ARMOR) {
                    increaseArmor(buff.getPower());
                } else if (buff.getType() == ItemType.ItemCategory.ENERGY) {
                    increaseCurrentEnergy(buff.getPower());
                }
            } else if (buff.getType() == ItemType.ItemCategory.DODGE) {
                cashInDodge(buff.getPower());
            }
        }
        activeBuffs.removeIf(ActiveBuff::isExpired);
    }

    /** Körs när spelaren avslutar sin tur (innan fienderna agerar). Returnerar tagen giftskada. */
    public int endTurn() {
        this.tempTurnDodge = 0;
        this.dodgeDoubledActive = false;
        return triggerPoison();
    }


    public void prepareBattleFlags() {
        this.usedDodgeBoost = false;
        this.dodgeDoubledActive = false;
        this.usedItemThisBattle = false;
        this.poison = 0;
        for (ActiveBuff buff : activeBuffs) {
            if (buff.getType() == ItemType.ItemCategory.DODGE) {
                cashInDodge(buff.getPower());
            }
        }
        activeBuffs.clear();
    }

    public boolean isAlive() { return hp > 0; }
    public void restoreHealth(int healing) { hp = Math.min(maxHealth, hp + healing); }

    public void increaseMaxHealth(int amount) {
        this.maxHealth += amount;
        this.hp += amount;
    }

    public boolean canAfford(CardType card) { return energy >= card.getEnergyCost(); }
    public void spendEnergy(int amount) { energy -= amount; }
    public void addBlock(int amount) { block += amount; }
    public void consumeAllBlock() { this.block = 0; }
    public void clearHand() { getHand().clear(); }

    // Credits & Items
    public void gainCredits(int amount) { this.credits += amount; }

    public boolean spendCredits(int amount) {
        if (credits < amount) return false;
        credits -= amount;
        return true;
    }

    public void addItem(ItemType item) {
        if (item.isUnique()) {
            addUniqueItem(item);
        } else {
            inventory.add(item);
        }
    }

    public boolean hasItems() { return !inventory.isEmpty(); }

    public boolean useItem(ItemType item) {
        if (usedItemThisBattle) return false;

        switch (item.getCategory()) {
            case POTION -> {
                restoreHealth(item.getEffectPower());
                this.poison = Math.max(0, this.poison - 3);
            }
            case ENERGY -> increaseCurrentEnergy(item.getEffectPower());
            case DODGE -> gainDodge(item.getEffectPower());
            case ARMOR -> increaseArmor(item.getEffectPower());
            case BASE_ARMOR -> increaseBaseArmor(item.getEffectPower());
            case BLOCK -> addBlock(item.getEffectPower());
        }

        if (item.getDuration() > 1) {
            activeBuffs.add(new ActiveBuff(item.getCategory(), item.getEffectPower(), item.getDuration()));
        }
        inventory.remove(item);
        this.usedItemThisBattle = true;
        return true;
    }

    public boolean hasUniqueItem(ItemType item) { return uniqueItems.contains(item); }

    public void addUniqueItem(ItemType item) {
        if (!hasUniqueItem(item)) {
            uniqueItems.add(item);
            if (item.getCategory() == ItemType.ItemCategory.BASE_ARMOR) {
                increaseBaseArmor(item.getEffectPower());
            }
        }
    }
    // Gold & Items (med bakåtkompatibla alias för Credits)
    public int getGold() { return credits; }
    public void gainGold(int amount) { this.credits += amount; }

    public boolean spendGold(int amount) {
        if (credits < amount) return false;
        credits -= amount;
        return true;
    }

    public int getCredits() { return getGold(); }

    // Getters
    public String getPlayerName() { return playerName; }
    public Deck getDeck() { return deck; }
    public List<CardType> getHand() { return hand; }
    public List<ItemType> getInventory() { return inventory; }
    public int getMaxHealth() { return maxHealth; }
    public int getHp() { return hp; }
    public int getEnergy() { return energy; }
    public int getBlock() { return block; }
    public int getBaseDodge() { return baseDodge; }
    public int getMaxDodge() { return maxDodge; }
    public int getCurrentDodge() { return currentDodge; }
    public boolean isHasDodgeBoost() { return hasDodgeBoost; }
    public boolean isUsedDodgeBoost() { return usedDodgeBoost; }
    public boolean isDodgeDoubledActive() { return dodgeDoubledActive; }
    public int getBaseEnergy() { return baseEnergy; }
    public int getMaxEnergy() { return maxEnergy; }
    public int getBaseArmor() { return baseArmor; }
    public int getArmor() { return armor; }
    public int getMaxArmor() { return maxArmor; }
    public int getPoison() { return poison; }
    public List<ItemType> getUniqueItems() { return uniqueItems; }
    public List<ActiveBuff> getActiveBuffs() { return activeBuffs; }
    public boolean hasUsedItemThisBattle() { return usedItemThisBattle; }

}