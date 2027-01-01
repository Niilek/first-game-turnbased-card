package se.william.firstgameturnbasedcard.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Player {

    // ==========================================
    // KONSTANTER & VERKTYG
    // ==========================================
    public static final int RING_OF_REGEN_TURNS = GameBalance.RING_OF_REGEN_TURNS;
    public static final int MAX_VENOM_CHARGES = 6;
    public static final int MAX_WIND_CHARGES = 6;
    private final Random rand = new Random();
    // ==========================================
    // IDENTITET, LEK, INVENTORY & META-PROGRESS
    // ==========================================
    private final String playerName;
    private PlayerClass playerClass;
    private final Deck deck;
    private final List<CardType> hand;
    private final List<ItemType> inventory;
    private final List<ItemType> uniqueItems = new ArrayList<>();
    private final List<ActiveBuff> activeBuffs = new ArrayList<>();
    private final java.util.Map<String, Integer> claimedBossRelicCounts = new java.util.HashMap<>();
    private int credits;
    private int dodgeEnergyUpgrades = 0;
    private int permanentTurnStartBlock = 0;
    // ==========================================
    // HÄLSA & ENERGI
    // ==========================================
    private int maxHealth;
    private int hp;
    private int baseEnergy;
    private int energy;
    private int maxEnergy;
    // ==========================================
    // FÖRSVAR (BLOCK, ARMOR & DODGE)
    // ==========================================
    private int block;
    private int activeCardBlockBonus = 0;
    private int nextTurnCardBlockBonus = 0;
    private int baseArmor;
    private int armor;
    private int maxArmor;
    private int combatBonusArmor = 0;
    private int armorPenetration = 0;
    private int armorShred = 0;
    private int armorShredTurns = 0;
    private int baseDodge;
    private int maxDodge;
    private int savedRunDodge;
    private int combatDodge;
    private int earnedCombatDodge;
    private int tempTurnDodge = 0;
    private int dodgeCashIns = 0;
    private boolean hasDodgeBoost;
    private boolean usedDodgeBoost;
    private boolean dodgeDoubledActive;
    // ==========================================
    // OFFENSIV, CRIT & STATUS-EFFEKTER
    // ==========================================
    private int permanentBonusDamage = 0;
    private boolean lastAttackWasCrit = false;
    private int combatBonusCritChance = 0;
    private int bonusCritUntilNextCrit = 0;
    private int baseThorns = 0;
    private int thorns = 0;
    private int poison = 0;
    // ==========================================
    // KLASS-MEKANIKER & STRIDSFLAGGOR
    // ==========================================
    private boolean usedClassAbilityThisBattle = false;
    private boolean usedClassAbilityThisTurn = false;
    private int venomCharges = 0;
    private boolean venomSplashActive = false;
    private int windCharges = 0;
    private int combatTurnCount = 0;
    private boolean usedItemThisBattle = false;
    private boolean usedArmorCardThisBattle = false;

    public Player(String playerName) {
        this.playerName = playerName;
        this.deck = new Deck();
        this.hand = new ArrayList<>();
        this.inventory = new ArrayList<>();
        this.maxHealth = GameBalance.PLAYER_START_HP;
        this.hp = maxHealth;
        this.baseEnergy = GameBalance.PLAYER_START_ENERGY;
        this.energy = baseEnergy;
        this.maxEnergy = GameBalance.PLAYER_MAX_ENERGY;
        this.credits = 0;
        this.baseDodge = 0;
        this.maxDodge = GameBalance.PLAYER_START_MAX_DODGE;
        this.savedRunDodge = 0;
        this.combatDodge = 0;
        this.hasDodgeBoost = false;
        this.usedDodgeBoost = false;
        this.dodgeDoubledActive = false;
        this.baseArmor = 0;
        this.armor = baseArmor;
        this.maxArmor = GameBalance.PLAYER_MAX_ARMOR;
        inventory.add(ItemType.SMALL_HEALINGPOTION);
    }

    // ==========================================
    // HEALTH, DAMAGE & POISON
    // ==========================================
    public int takeDamage(int damage) {
        if (tryDodge()) {
            return -1;
        }
        int damageAfterArmor = Math.max(0, damage - getEffectiveArmor());
        int remainingDamage = Math.max(0, damageAfterArmor - block);

        if (block >= damageAfterArmor) {
            block -= damageAfterArmor;
        } else {
            block = 0;
            hp = Math.max(0, hp - remainingDamage);
        }
        return remainingDamage;
    }

    public void restoreHealth(int healing) {
        hp = Math.min(maxHealth, hp + healing);
    }

    public void increaseMaxHealth(int amount) {
        this.maxHealth += amount;
        this.hp += amount;
    }
    public int getPoisonResistancePercent() {
        int effArmor = getEffectiveArmor();
        if (effArmor < 0) {
            return Math.max(-50, effArmor * 10);
        }
        return Math.min(GameBalance.MAX_PLAYER_POISON_RESIST, effArmor * GameBalance.ARMOR_POISON_RESIST_PER_POINT);
    }

    public int addPoison(int amount) {
        if (amount <= 0) return 0;
        int resistPct = getPoisonResistancePercent();
        if (resistPct > 0 && rand.nextInt(100) < resistPct) {
            return 0;
        }
        int before = this.poison;
        this.poison = Math.min(GameBalance.PLAYER_MAX_POISON_STACKS, this.poison + amount);
        return this.poison - before;
    }

    public int triggerPoison() {
        if (poison <= 0) return 0;
        int dmg = poison;
        hp = Math.max(0, hp - dmg);
        poison--;
        return dmg;
    }

    // Thorns
    public void addThorns(int amount) {
        this.thorns += amount;
    }

    public void increaseBaseThorns(int amount) {
        if (amount > 0) {
            this.baseThorns += amount;
            this.thorns = Math.max(this.thorns, this.baseThorns);
        }
    }

    public int getBaseThorns() {
        return baseThorns;
    }
    // ==========================================
    // ARMOR SHRED
    // ==========================================
    public void applyArmorShred(int amount, int turns) {
        if (amount <= 0 || turns <= 0) return;
        this.armorShred = Math.max(this.armorShred, amount);
        this.armorShredTurns = Math.max(this.armorShredTurns, turns);
    }

    public int getEffectiveArmor() {
        return Math.max(-5, this.armor - this.armorShred);
    }

    // ==========================================
    // DODGE (COMBAT VS. META RUN PROGRESSION)
    // ==========================================
    public boolean tryDodge() {
        return (rand.nextInt(100) < getEffectiveDodge());
    }

    public int gainDodge(int amount) {
        int startingDodge = savedRunDodge;
        if (savedRunDodge < maxDodge) {
            savedRunDodge = Math.min(savedRunDodge + amount, maxDodge);
        }
        combatDodge = Math.max(combatDodge, savedRunDodge);
        return savedRunDodge - startingDodge;
    }

    public int gainCombatDodge(int amount) {
        int before = combatDodge;
        combatDodge = Math.min(maxDodge, combatDodge + amount);
        int actualGain = Math.max(0, combatDodge - before);
        this.earnedCombatDodge += actualGain;
        return actualGain;
    }


    public int getAvailableDodgeAboveBase() {
        return Math.max(0, this.combatDodge - this.baseDodge);
    }

    public int consumeCombatDodge(int maxConsume) {
        int availableAboveBase = getAvailableDodgeAboveBase();
        int consumed = Math.min(availableAboveBase, Math.max(0, maxConsume));
        if (consumed <= 0) {
            return 0;
        }
        this.combatDodge = Math.max(this.baseDodge, this.combatDodge - consumed);
        this.earnedCombatDodge = Math.max(0, this.earnedCombatDodge - consumed);
        return consumed;
    }

    public void addTempTurnDodge(int amount) {
        this.tempTurnDodge += amount;
    }

    public int getEffectiveDodge() {
        int total = combatDodge + tempTurnDodge;
        if (dodgeDoubledActive) {
            return Math.min(total + GameBalance.DODGE_BOOST_FLAT_BONUS, GameBalance.PLAYER_TEMP_BOOST_MAX_DODGE);
        }
        return Math.min(total, GameBalance.PLAYER_ABSOLUTE_MAX_DODGE);
    }

    public int cashInDodge(int amount) {
        savedRunDodge = Math.max(baseDodge, savedRunDodge - amount);
        combatDodge = savedRunDodge;
        dodgeCashIns++;
        return amount;
    }

    public void increaseBaseDodge(int amount) {
        baseDodge = Math.min(maxDodge, baseDodge + amount);
        savedRunDodge = Math.max(savedRunDodge, baseDodge);
        combatDodge = Math.max(combatDodge, savedRunDodge);
    }

    public void increaseMaxDodge(int amount) {
        maxDodge = Math.min(GameBalance.PLAYER_ABSOLUTE_MAX_DODGE, maxDodge + amount);
    }
    public void sacrificeDodgeForEnergy(int cashInCost, int permanentBasePenalty) {
        cashInDodge(cashInCost);
        baseDodge = Math.max(0, baseDodge - permanentBasePenalty);
        savedRunDodge = Math.min(savedRunDodge, baseDodge);
        combatDodge = Math.min(combatDodge, Math.max(baseDodge, savedRunDodge));
    }
    public void learnDodgeBoost() { this.hasDodgeBoost = true; }

    public void activateHandMulligan() {
        if (!hasDodgeBoost || usedDodgeBoost || hand.isEmpty()) return;
        int currentHandSize = hand.size();
        deck.discardAll(hand);
        hand.clear();
        drawCards(currentHandSize);
        this.usedDodgeBoost = true;
    }

    // ==========================================
    // ARMOR, BLOCK, ENERGY & BUFFS
    // ==========================================
    public void addBlock(int amount) { block += amount; }

    public void consumeAllBlock() { this.block = 0; }

    public void addNextTurnCardBlockBonus(int amount) { this.nextTurnCardBlockBonus += amount; }

    public void increaseTurnStartBlock(int amount) {
        if (amount > 0) {
            this.permanentTurnStartBlock += amount;
        }
    }

    public int getPermanentTurnStartBlock() {
        return permanentTurnStartBlock;
    }
    public void increaseArmor(int amount) {
        combatBonusArmor += amount;
        armor = Math.min(maxArmor, baseArmor + combatBonusArmor);
    }

    public void increaseBaseArmor(int amount) {
        baseArmor = Math.min(maxArmor, baseArmor + amount);
        armor = Math.min(maxArmor, baseArmor + combatBonusArmor);
    }

    public void increaseArmorPenetration(int amount) { this.armorPenetration += amount; }

    public void spendEnergy(int amount) { energy -= amount; }

    public void increaseCurrentEnergy(int amount) { energy = Math.min(maxEnergy, energy + amount); }

    public void increaseBaseEnergy(int amount) { baseEnergy = Math.min(maxEnergy, baseEnergy + amount); }

    public void incrementDodgeEnergyUpgrades() { dodgeEnergyUpgrades++; }

    public void addMultiTurnBlockBuff(int blockPerTurn, int turns, int maxCap) {
        int maxStoredDuration = GameBalance.MAX_FORTIFICATION_TURNS + 1;
        for (ActiveBuff buff : activeBuffs) {
            if (buff.getType() == ItemType.ItemCategory.BLOCK && !buff.isExpired()) {
                buff.stackWith(blockPerTurn, turns, maxStoredDuration, maxCap);
                return;
            }
        }
        activeBuffs.add(new ActiveBuff(
                ItemType.ItemCategory.BLOCK,
                Math.min(maxCap, blockPerTurn),
                Math.min(maxStoredDuration, turns + 1)
        ));
    }

    public void addMultiTurnDodgeBuff(int dodgePerTurn, int turns, int maxCap) {
        int maxStoredDuration = GameBalance.MAX_UPWIND_TURNS + 1;
        for (ActiveBuff buff : activeBuffs) {
            if (buff.getType() == ItemType.ItemCategory.DODGE && !buff.isExpired()) {
                buff.stackWith(dodgePerTurn, turns, maxStoredDuration, maxCap);
                return;
            }
        }
        activeBuffs.add(new ActiveBuff(
                ItemType.ItemCategory.DODGE,
                Math.min(maxCap, dodgePerTurn),
                Math.min(maxStoredDuration, turns + 1)
        ));
    }


    // ==========================================
    // CARDS, HAND & TURN LIFECYCLE
    // ==========================================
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

    public void clearHand() { hand.clear(); }

    public void addCombatBonusCritChance(int amount) {
        if (amount > 0) {
            this.combatBonusCritChance = Math.min(GameBalance.MAX_ARMOR_CARD_COMBAT_CRIT, this.combatBonusCritChance + amount);
        }
    }
    public void prepareBattleFlags() {
        this.lastAttackWasCrit = false;
        this.venomSplashActive = false;
        this.usedClassAbilityThisBattle = false;
        this.usedClassAbilityThisTurn = false;
        this.usedDodgeBoost = false;
        this.dodgeDoubledActive = false;
        this.usedItemThisBattle = false;
        this.usedArmorCardThisBattle = false;
        this.combatDodge = Math.max(baseDodge, savedRunDodge);
        this.venomCharges = (this.playerClass == PlayerClass.VENOMANCER) ? 0 : 0;
        this.bonusCritUntilNextCrit = 0;
        this.combatBonusCritChance = 0;
        this.earnedCombatDodge = 0;
        this.combatTurnCount = 0;
        this.poison = 0;
        this.armorShred = 0;
        this.armorShredTurns = 0;
        this.combatBonusArmor = 0;
        this.activeCardBlockBonus = 0;
        this.nextTurnCardBlockBonus = 0;
        this.thorns = this.baseThorns;
        activeBuffs.clear();
        resetWindCharges();
    }

    public void startNewTurn() {
        deck.discardAll(hand);
        hand.clear();
        energy = baseEnergy;
        block = 0;

        armor = Math.min(maxArmor, baseArmor + combatBonusArmor);
        // Meta-progression start-Block varje tur
        if (this.permanentTurnStartBlock > 0) {
            addBlock(this.permanentTurnStartBlock);
        }
        this.usedClassAbilityThisTurn = false;
        this.activeCardBlockBonus = this.nextTurnCardBlockBonus;
        this.nextTurnCardBlockBonus = 0;
        drawCards(5);
        this.tempTurnDodge = 0;
        this.thorns = this.baseThorns;
        this.dodgeDoubledActive = false;
        this.venomSplashActive = false;
        this.combatTurnCount++;
        if (this.combatTurnCount == 1) {
            addBlock(GameBalance.PLAYER_TURN_1_START_BLOCK);
        }
        if (hasUniqueItem(ItemType.RING_OF_REGEN) && this.combatTurnCount <= GameBalance.RING_OF_REGEN_TURNS) {
            restoreHealth(ItemType.RING_OF_REGEN.getEffectPower());
        }
        for (ActiveBuff buff : activeBuffs) {
            buff.tickDown();
            if (!buff.isExpired()) {
                if (buff.getType() == ItemType.ItemCategory.ARMOR) {
                    this.armor = Math.min(maxArmor, this.armor + buff.getPower());
                } else if (buff.getType() == ItemType.ItemCategory.ENERGY) {
                    increaseCurrentEnergy(buff.getPower());
                } else if (buff.getType() == ItemType.ItemCategory.BLOCK) {
                    addBlock(buff.getPower());
                } else if (buff.getType() == ItemType.ItemCategory.DODGE) {
                    gainCombatDodge(buff.getPower());
                }
            }
        }
        activeBuffs.removeIf(ActiveBuff::isExpired);
    }

    public int endTurn() {
        this.tempTurnDodge = 0;
        this.dodgeDoubledActive = false;
        if (this.armorShredTurns > 0) {
            this.armorShredTurns--;
            if (this.armorShredTurns <= 0) {
                this.armorShred = 0;
            }
        }
        return triggerPoison();
    }

    // ==========================================
    // GOLD, CREDITS & ITEMS
    // ==========================================
    public void gainGold(int amount) { this.credits += amount; }
    public boolean spendGold(int amount) {
        if (credits < amount) return false;
        credits -= amount;
        return true;
    }
    public void gainCredits(int amount) { gainGold(amount); }
    public boolean spendCredits(int amount) { return spendGold(amount); }
    public void addItem(ItemType item) {
        if (item.isUnique()) {
            addUniqueItem(item);
        } else {
            inventory.add(item);
        }
    }
    public boolean useItem(ItemType item) {
        if (usedItemThisBattle) return false;
        switch (item.getCategory()) {
            case POTION -> {
                restoreHealth(item.getEffectPower());
                this.poison = Math.max(0, this.poison - GameBalance.POTION_POISON_CLEANSE);
            }
            case ENERGY -> increaseCurrentEnergy(item.getEffectPower());
            case DODGE -> gainCombatDodge(item.getEffectPower());
            case ARMOR -> this.armor = Math.min(maxArmor, this.armor + item.getEffectPower());
            case BASE_ARMOR -> increaseBaseArmor(item.getEffectPower());
            case ARMOR_PEN_GEAR -> increaseArmorPenetration(item.getEffectPower());
            case BLOCK -> addBlock(item.getEffectPower());
            case DODGE_GEAR -> {
                increaseMaxDodge(item.getEffectPower());
                increaseBaseDodge(item.getEffectPower());
            }
            case REGEN_GEAR -> {}
        }
        if (item.getDuration() > 1) {
            activeBuffs.add(new ActiveBuff(item.getCategory(), item.getEffectPower(), item.getDuration()));
        }
        inventory.remove(item);
        this.usedItemThisBattle = true;
        return true;
    }
    public void addUniqueItem(ItemType item) {
        if (!hasUniqueItem(item)) {
            uniqueItems.add(item);
            if (item.getCategory() == ItemType.ItemCategory.BASE_ARMOR) {
                increaseBaseArmor(item.getEffectPower());
            } else if (item.getCategory() == ItemType.ItemCategory.DODGE_GEAR) {
                increaseMaxDodge(item.getEffectPower());
                increaseBaseDodge(item.getEffectPower());
            } else if (item.getCategory() == ItemType.ItemCategory.ARMOR_PEN_GEAR) {
                increaseArmorPenetration(item.getEffectPower());
            }
        }
    }

    public int getWindCharges() {
        return windCharges;
    }

    public void gainWindCharges(int amount) {
        if (amount <= 0) return;
        windCharges = Math.min(GameBalance.MAX_WIND_CHARGES, windCharges + amount);
    }

    public int consumeWindCharges(int maxToConsume) {
        if (windCharges <= 0 || maxToConsume <= 0) return 0;
        int consumed = Math.min(windCharges, Math.max(0, maxToConsume));
        windCharges -= consumed;
        return consumed;
    }

    public void resetWindCharges() {
        windCharges = 0;
    }


    public PlayerClass getPlayerClass() { return playerClass; }
    public void setPlayerClass(PlayerClass playerClass) {
        this.playerClass = playerClass;
        this.deck.applyPlayerClass(playerClass);
        this.venomCharges = (playerClass == PlayerClass.VENOMANCER) ? 0 : 0;
    }

    public boolean hasUsedClassAbilityThisBattle() { return usedClassAbilityThisBattle; }
    public void markClassAbilityUsedThisBattle() { this.usedClassAbilityThisBattle = true; }

    public int getVenomCharges() { return venomCharges; }
    public void gainVenomCharges(int amount) {
        if (amount <= 0) return;
        venomCharges = Math.min(MAX_VENOM_CHARGES, venomCharges + amount);
    }
    public boolean consumeVenomCharge() {
        if (venomCharges <= 0) return false;
        venomCharges--;
        return true;
    }

    public boolean hasWindStrikeAvailable() {
        return hand.stream().anyMatch(CardType::isWindStrikeChainCard)
                || deck.getPlayerDeck().stream().anyMatch(CardType::isWindStrikeChainCard);
    }
    public void activateVenomSplash() { this.venomSplashActive = true; }

    public int getClaimedBossRelicCount(String relicId) {
        return claimedBossRelicCounts.getOrDefault(relicId, 0);
    }

    public void claimBossRelic(String relicId) {
        claimedBossRelicCounts.put(relicId, getClaimedBossRelicCount(relicId) + 1);
    }
    private int permanentBonusCritChance = 0;
    private double bonusCritDamageMultiplier = 0.0;

    public void increasePermanentDamage(int amount) {
        if (amount > 0) {
            this.permanentBonusDamage += amount;
        }
    }

    public int getPermanentBonusDamage() {
        return permanentBonusDamage;
    }

    public void increasePermanentCritChance(int amount) {
        if (amount > 0) {
            this.permanentBonusCritChance += amount;
        }
    }

    public void increaseCritDamageMultiplier(double amount) {
        if (amount > 0) {
            this.bonusCritDamageMultiplier += amount;
        }
    }

    public double getEffectiveCritDamageMultiplier() {
        return GameBalance.CRIT_DAMAGE_MULTIPLIER + bonusCritDamageMultiplier;
    }

    public int getEffectiveCritChance() {
        int crit = GameBalance.BASE_CRIT_CHANCE + permanentBonusCritChance + combatBonusCritChance + bonusCritUntilNextCrit;
        if (playerClass == PlayerClass.IRON_VANGUARD) {
            crit += GameBalance.IRON_VANGUARD_BONUS_CRIT;
        }
        if (playerClass == PlayerClass.VENOMANCER) {
            crit += GameBalance.VENOMANCER_BONUS_CRIT + (venomCharges * GameBalance.CRIT_PER_VENOM_CHARGE);
        }
        if (playerClass == PlayerClass.PHANTOM_DANCER) {
            crit += GameBalance.PHANTOM_DANCER_BONUS_CRIT;
        }
        return Math.min(GameBalance.MAX_CRIT_CHANCE, crit);
    }

    public int getEffectiveCritChanceForCard(CardType card) {
        return getEffectiveCritChance();
    }

    public boolean rollCritForCard(CardType card) {
        boolean isCrit = rand.nextInt(100) < getEffectiveCritChance();
        this.lastAttackWasCrit = isCrit;
        if (isCrit) {
            this.bonusCritUntilNextCrit = 0;
        }
        return isCrit;
    }

    public void addBonusCritUntilNextCrit(int amount) {
        if (amount > 0) {
            this.bonusCritUntilNextCrit = Math.min(GameBalance.MAX_CRIT_CHANCE, this.bonusCritUntilNextCrit + amount);
        }
    }

    public boolean wasLastAttackCrit() {
        return this.lastAttackWasCrit;
    }

    public boolean consumeLastAttackWasCrit() {
        boolean wasCrit = this.lastAttackWasCrit;
        this.lastAttackWasCrit = false;
        return wasCrit;
    }

    // ==========================================
    // ALL GETTERS & BOOLEAN CHECKS
    // ==========================================
    public boolean isVenomSplashActive() { return venomSplashActive; }
    public String getPlayerName() { return playerName; }
    public Deck getDeck() { return deck; }
    public List<CardType> getHand() { return hand; }
    public List<ItemType> getInventory() { return inventory; }
    public List<ItemType> getUniqueItems() { return uniqueItems; }
    public List<ActiveBuff> getActiveBuffs() { return activeBuffs; }
    public int getMaxHealth() { return maxHealth; }
    public int getHp() { return hp; }
    public boolean isAlive() { return hp > 0; }
    public boolean canBeTargeted() { return isAlive(); }
    public int getGold() { return credits; }
    public int getCredits() { return credits; }
    public int getEnergy() { return energy; }
    public int getBaseEnergy() { return baseEnergy; }
    public int getMaxEnergy() { return maxEnergy; }
    public boolean canAfford(CardType card) { return energy >= card.getEnergyCost(); }
    public boolean canUpgradeEnergyWithDodge() {return dodgeEnergyUpgrades < GameBalance.MAX_DODGE_ENERGY_UPGRADES && baseEnergy < maxEnergy;}
    public int getEarnedCombatDodge() { return earnedCombatDodge; }
    public int getBlock() { return block; }
    public void consumeBlock(int amount) {this.block = Math.max(0, this.block - amount);}
    public int getActiveCardBlockBonus() { return activeCardBlockBonus; }
    public int getNextTurnCardBlockBonus() { return nextTurnCardBlockBonus; }
    public int getThorns() {return thorns;}
    public int getBaseArmor() { return baseArmor; }
    public int getArmor() { return armor; }
    public int getMaxArmor() { return maxArmor; }
    public boolean hasUsedArmorCardThisBattle() { return usedArmorCardThisBattle; }
    public void markArmorCardUsedThisBattle() { this.usedArmorCardThisBattle = true; }
    public int getArmorPenetration() { return armorPenetration; }
    public int getArmorShred() { return armorShred; }
    public int getArmorShredTurns() { return armorShredTurns; }
    public int getPoison() { return poison; }
    public int getBaseDodge() { return baseDodge; }
    public int getMaxDodge() { return maxDodge; }
    public int getCurrentDodge() { return savedRunDodge; }
    public int getCombatDodge() { return combatDodge; }
    public int getTempTurnDodge() { return tempTurnDodge; }
    public int getDodgeCashIns() { return dodgeCashIns; }
    public boolean isHasDodgeBoost() { return hasDodgeBoost; }
    public boolean isUsedDodgeBoost() { return usedDodgeBoost; }
    public boolean isDodgeDoubledActive() { return dodgeDoubledActive; }
    public boolean hasItems() { return !inventory.isEmpty(); }
    public boolean hasUniqueItem(ItemType item) { return uniqueItems.contains(item); }
    public boolean hasUsedItemThisBattle() { return usedItemThisBattle; }
    public int getCombatTurnCount() { return combatTurnCount; }
    public boolean hasUsedClassAbilityThisTurn() { return usedClassAbilityThisTurn; }
    public void markClassAbilityUsedThisTurn() { this.usedClassAbilityThisTurn = true; }
}