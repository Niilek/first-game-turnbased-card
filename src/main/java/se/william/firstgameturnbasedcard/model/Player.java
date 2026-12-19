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
    private final static int ABSOLUT_MAX_DODGE = 75;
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

    public Player(String playerName) {
        this.playerName = playerName;
        this.deck = new Deck();
        this.hand = new ArrayList<>();
        this.inventory = new ArrayList<>();
        this.maxHealth = 30;
        this.hp = maxHealth;
        this.baseEnergy = 4; // Sänkt från 6 -> gör energi-val och Boss-reliker mycket mer taktiska!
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
        inventory.add(ItemType.SMALL_HEALINGPOTION); //Starting item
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

    /** Returnerar hur många stacks Poison som faktiskt fastnade (0 om spelaren stod emot giftet). */
    public int addPoison(int amount) {
        if (amount <= 0) return 0;
        int resistPct = getPoisonResistancePercent();
        if (resistPct > 0 && rand.nextInt(100) < resistPct) {
            return 0; // Pansaret stod emot giftet!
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

    public int getPoison() {
        return poison;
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
        int total = currentDodge + tempTurnDodge;
        if (dodgeDoubledActive) {
            return Math.min(total * 2, ABSOLUT_MAX_DODGE);
        }
        return Math.min(total, ABSOLUT_MAX_DODGE);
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

    //Armor methods
    public void increaseArmor(int amount) {
        armor = Math.min(maxArmor, armor + amount);
    }

    public void increaseBaseArmor(int amount) {
        baseArmor = Math.min(maxArmor, baseArmor + amount);
    }

    //Energy methods
    public void increaseCurrentEnergy(int amount) {
        energy = Math.min(maxEnergy, energy + amount);
    }

    public void increaseBaseEnergy(int amount) {
        baseEnergy = Math.min(maxEnergy, baseEnergy + amount);
    }

    public boolean canUpgradeEnergyWithDodge() {
        return dodgeEnergyUpgrades < MAX_DODGE_ENERGY_UPGRADES && baseEnergy < maxEnergy;
    }

    public void incrementDodgeEnergyUpgrades() {
        dodgeEnergyUpgrades++;
    }

    //Cards methods
    // Behåll gamla signaturen som fallback om den används i tester/engine:

    public boolean playCard(int handIndex, Enemy target) {
        return playCard(handIndex, target, target != null ? List.of(target) : List.of());
    }

    public boolean playCard(int handIndex, Enemy target, List<Enemy> allEnemies) {
        if (handIndex < 0 || handIndex >= hand.size()) {
            return false;
        }
        CardType card = hand.get(handIndex);

        if (!canAfford(card)) {
            return false;
        }
        if (card.requiresTarget() && (target == null || !target.isAlive())) {
            return false;
        }

        spendEnergy(card.getEnergyCost());
        if (card.getMaxBlock() > 0) {
            addBlock(card.rollBlock());
        }

        if (card.getCategory() == CardType.CardCategory.UTILITY || card.getCategory() == CardType.CardCategory.UTILITY_TARGET) {
            switch (card) {
                case UTILITY_DRAW -> drawCards(3);
                case UTILITY_DRAW_1 -> drawCards(4);
                case UTILITY_DRAW_2 -> drawCards(5);
                case UTILITY_ENERGY -> increaseCurrentEnergy(1);
                case UTILITY_ENERGY_1 -> increaseCurrentEnergy(2);
                case UTILITY_DODGE_1 -> {
                    this.tempTurnDodge += 15;
                    drawCards(1);
                }
                case UTILITY_DODGE_2 -> {
                    this.tempTurnDodge += 25;
                    drawCards(2);
                }
                case POISON_CATALYST -> {
                    if (target != null && target.getPoison() > 0) {
                        target.setPoison(Math.min(30, target.getPoison() * 2));
                        target.triggerPoison();
                    }
                }
                case UTILITY_SHIELD_BASH_1 -> {
                    int savedBlock = this.block;
                    int dmg = savedBlock + this.armor;
                    this.block = 0;
                    if (target != null) {
                        target.takeDamage(dmg);
                        if (!target.isAlive()) {
                            addBlock(savedBlock / 2);
                        }
                    }
                }
                case UTILITY_SHIELD_BASH_2 -> {
                    int savedBlock = this.block;
                    int dmg = 3 + savedBlock + this.armor;
                    this.block = 0;
                    if (target != null) {
                        target.takeDamage(dmg);
                        if (!target.isAlive()) {
                            addBlock((int) Math.ceil(savedBlock * 0.75));
                        }
                    }
                }
                case POISON_DARTS_1 -> applyPoisonDarts(card, allEnemies);
            }
        } else if (target != null) {
            if (card.getCategory() == CardType.CardCategory.POISON) {
                int maxCap = 25; // Gemensamt tak så att även Tier 1-giftkort skalar in i sena akter!
                int rolledPoison = card.rollDamage(); // Rullar 4-6 på Lionfish Spine och 6-8 på Toxic Fangs!
                int newPoison = Math.min(maxCap, target.getPoison() + rolledPoison);
                if (newPoison > target.getPoison()) {
                    target.setPoison(newPoison);
                }
            }
            else {
                target.takeDamage(card.rollDamage());
            }
        }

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
        triggerPoison(); // Tar gift-skada vid start av rundan och minskar med 1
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
                cashInDodge(buff.getPower()); // Tar bort den tillfälliga Dodgen utan att gå under baseDodge!
            }
        }
        activeBuffs.removeIf(ActiveBuff::isExpired);
    }

    public void prepareBattleFlags() {
        this.usedDodgeBoost = false;
        this.dodgeDoubledActive = false;
        this.usedItemThisBattle = false;
        this.poison = 0;
        for (ActiveBuff buff : activeBuffs) {
            if (buff.getType() == ItemType.ItemCategory.DODGE) {
                //cash in dodge does not give a reward here, reused to reduce current dodge
                cashInDodge(buff.getPower());
            }
        }
        activeBuffs.clear();

    }

    private boolean usedItemThisBattle = false;

    public boolean isAlive() {
        if (hp == 0) {
            return false;
        }
        return hp > 0;
    }

    public void restoreHealth(int healing) {
        hp = Math.min(maxHealth, hp + healing);
    }

    public void increaseMaxHealth(int amount) {
        this.maxHealth += amount;
        this.hp += amount; // Ger även motsvarande HP direkt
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
        if (item.isUnique()) {
            addUniqueItem(item);
        } else {
            inventory.add(item);
        }
    }

    public int getCredits() {
        return credits;
    }

    //Items, potions etc.
    public boolean hasItems() {
        return !inventory.isEmpty();
    }

    public boolean useItem(ItemType item) {
        if (usedItemThisBattle) {
            return false;
        }
        if (item.getCategory() == ItemType.ItemCategory.POTION) {
            restoreHealth(item.getEffectPower());
            Math.max(0, this.poison - 3);
        } else if (item.getCategory() == ItemType.ItemCategory.ENERGY) {
            increaseCurrentEnergy(item.getEffectPower());
        } else if (item.getCategory() == ItemType.ItemCategory.DODGE) {
            gainDodge(item.getEffectPower());
        } else if (item.getCategory() == ItemType.ItemCategory.ARMOR) {
            increaseArmor(item.getEffectPower());
        } else if (item.getCategory() == ItemType.ItemCategory.BASE_ARMOR) {
            increaseBaseArmor(item.getEffectPower());
        } else if (item.getCategory() == ItemType.ItemCategory.BLOCK) {
            addBlock(item.getEffectPower());
        }


        if (item.getDuration() > 1) {
            activeBuffs.add(new ActiveBuff(item.getCategory(), item.getEffectPower(), item.getDuration()));
        }
        inventory.remove(item);
        this.usedItemThisBattle = true;
        return true;

    }

    public boolean hasUniqueItem(ItemType item) {
        return uniqueItems.contains(item);
    }

    public void addUniqueItem(ItemType item) {
        if (!hasUniqueItem(item)) {
            uniqueItems.add(item);
            switch (item.getCategory()) {
                case BASE_ARMOR -> increaseBaseArmor(item.getEffectPower());
                // Här kan du enkelt lägga till framtida unika kategorier!
            }
        }
    }

    private void applyPoisonDarts(CardType card, List<Enemy> allEnemies) {
        if (allEnemies == null || allEnemies.isEmpty()) return;

        int maxCap = card.getTier().getTierLevel() * 6;
        java.util.Map<Enemy, Integer> hitsPerEnemy = new java.util.HashMap<>();

        for (int i = 0; i < 3; i++) {
            // Filtrera fram levande fiender som inte redan träffats max antal gånger
            List<Enemy> validTargets = allEnemies.stream()
                    .filter(e -> e.isAlive() && hitsPerEnemy.getOrDefault(e, 0) < 2)
                    .toList();

            if (validTargets.isEmpty()) break;

            Enemy randomTarget = validTargets.get(rand.nextInt(validTargets.size()));
            hitsPerEnemy.put(randomTarget, hitsPerEnemy.getOrDefault(randomTarget, 0) + 1);

            int newPoison = Math.min(maxCap, randomTarget.getPoison() + card.getDamage());
            if (newPoison > randomTarget.getPoison()) {
                randomTarget.setPoison(newPoison);
            }
        }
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

    public int getBaseEnergy() {
        return baseEnergy;
    }

    public int getMaxEnergy() {
        return maxEnergy;
    }

    public int getBaseArmor() {
        return baseArmor;
    }

    public int getArmor() {
        return armor;
    }

    public int getMaxArmor() {
        return maxArmor;
    }

    public List<ItemType> getUniqueItems() {
        return uniqueItems;
    }

    public List<ActiveBuff> getActiveBuffs() {
        return activeBuffs;
    }

    public boolean hasUsedItemThisBattle() {
        return usedItemThisBattle;
    }

}
