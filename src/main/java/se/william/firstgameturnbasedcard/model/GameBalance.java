package se.william.firstgameturnbasedcard.model;

public final class GameBalance {

    private GameBalance() {}

    // ==========================================
    // PLAYER BASELINES & CAPS
    // ==========================================
    public static final int PLAYER_START_HP = 30;
    public static final int PLAYER_START_ENERGY = 4;
    public static final int PLAYER_MAX_ENERGY = 8;
    public static final int PLAYER_START_MAX_DODGE = 20;
    public static final int PLAYER_ABSOLUTE_MAX_DODGE = 60;
    public static final int PLAYER_MAX_ARMOR = 50;
    public static final int RING_OF_REGEN_TURNS = 3;

    // ==========================================
    // DODGE CASH-IN (META PROGRESSION)
    // ==========================================
    public static final int CASH_IN_MIN_THRESHOLD = 15;

    public static final int CASH_IN_BASE_DODGE_COST = 15;
    public static final int CASH_IN_BASE_DODGE_GAIN = 5;
    public static final int MAX_CASH_IN_BASE_DODGE = 15;

    public static final int CASH_IN_MAX_DODGE_COST = 20;
    public static final int CASH_IN_MAX_DODGE_GAIN = 10;
    public static final int MAX_CASH_IN_MAX_DODGE = PLAYER_ABSOLUTE_MAX_DODGE;

    public static final int CASH_IN_DODGE_BOOST_COST = 25;
    public static final int CASH_IN_ENERGY_COST = 25;
    public static final int MAX_DODGE_ENERGY_UPGRADES = 1;

    // ==========================================
    // VICTORY & COMBAT REWARDS
    // ==========================================
    public static final int BATTLE_VICTORY_DODGE_GAIN = 5;
    public static final int CARD_DRAFT_SKIP_GOLD = 5;
    public static final int REST_HEAL_AMOUNT = 10;

    // ==========================================
    // BOSS REWARDS
    // ==========================================
    public static final int BOSS_EVO_HP_BONUS = 5;
    public static final int BOSS_RELIC_HEAL_GOLD = 25;
    public static final int BOSS_RELIC_DODGE_BONUS = 8;

    // ==========================================
    // POISON SYSTEM
    // ==========================================
    public static final int PLAYER_MAX_POISON_STACKS = 20;
    public static final int ENEMY_MAX_POISON_STACKS = 25;
    public static final int CATALYST_EXTRA_CAP = 5;
    public static final int ARMOR_POISON_RESIST_PER_POINT = 20; // 20% per Armor
    public static final int MAX_PLAYER_POISON_RESIST = 75;
    public static final int POTION_POISON_CLEANSE = 3;

    public static int getEnemyPoisonCapForAct(int act) {
        return switch (act) {
            case 1 -> 12;
            case 2 -> 16;
            case 3 -> 20;
            default -> ENEMY_MAX_POISON_STACKS; // Act 4 = 25
        };
    }

    public static int getEnemyPoisonStacksForAct(int act) {
        return switch (act) {
            case 1 -> 3;
            case 2 -> 4;
            default -> 5; // Act 3–4
        };
    }

    // ==========================================
    // ECONOMY & SHOP PRICING (GOLD)
    // ==========================================
    public static final double ELITE_GOLD_MULTIPLIER = 1.6;
    public static final int BOSS_BONUS_GOLD = 5;
    public static final int REST_BURN_CARD_COST = 10;

    public static int getShopBurnCost(int act) {
        return 14 + (act - 1) * 4; // 14g -> 18g -> 22g -> 26g
    }

    public static int getShopUpgradeCost(int act) {
        return 22 + (act - 1) * 5; // 22g -> 27g -> 32g -> 37g
    }
}
