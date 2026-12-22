package se.william.firstgameturnbasedcard.model;

public final class GameBalance {

    private GameBalance() {}

    // ==========================================
    // PLAYER BASELINES & CAPS
    // ==========================================
    public static final int PLAYER_START_HP = 30;
    public static final int PLAYER_START_ENERGY = 3;
    public static final int PLAYER_MAX_ENERGY = 8;
    public static final int PLAYER_START_MAX_DODGE = 20;
    public static final int PLAYER_ABSOLUTE_MAX_DODGE = 60;
    public static final int PLAYER_MAX_ARMOR = 50;
    public static final int RING_OF_REGEN_TURNS = 3;

    // ==========================================
    // DECK CAPS (MAX COPIES PER CARD LINE)
    // ==========================================
    public static final int MAX_ENERGY_CARDS_IN_DECK = 2;
    public static final int MAX_BLOCK_DRAW_CARDS_IN_DECK = 2;
    public static final int MAX_DODGE_DRAW_CARDS_IN_DECK = 2;
    public static final int MAX_SHIELD_BASH_CARDS_IN_DECK = 2;
    public static final int MAX_WIND_STRIKE_CARDS_IN_DECK = 2;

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
    // DEFENSIVE DRAW CHAINS (1 ENERGY)
    // ==========================================
    public static final int BLOCK_DRAW_T1_CARDS = 2;
    public static final int BLOCK_DRAW_T1_BLOCK = 3;
    public static final int BLOCK_DRAW_T2_CARDS = 3;
    public static final int BLOCK_DRAW_T2_BLOCK = 5;
    public static final int BLOCK_DRAW_T3_CARDS = 4;
    public static final int BLOCK_DRAW_T3_BLOCK = 7;

    public static final int DODGE_DRAW_T1_CARDS = 2;
    public static final int DODGE_DRAW_T1_DODGE = 4;
    public static final int DODGE_DRAW_T2_CARDS = 3;
    public static final int DODGE_DRAW_T2_DODGE = 6;
    public static final int DODGE_DRAW_T3_CARDS = 4;
    public static final int DODGE_DRAW_T3_DODGE = 8;

    // ==========================================
    // FINISHER, DEFENSE & UTILITY CARD BALANCE
    // ==========================================
    // Wind Strike / Gale Tempest -> Weakened (sänker fiendens attackskada i steg)
    public static final int WIND_STRIKE_DMG_PER_CASH_IN = 2;      // +2 skada per cash-in
    public static final int WIND_STRIKE_WEAKEN_PER_CASH_IN = 5;   // +5% Weaken per cash-in
    public static final int WIND_STRIKE_MAX_WEAKEN_PCT = 35;      // Tak på 35%

    public static final int WIND_STRIKE_T1_MAX_CASH_INS = 2;      // Max 2 CI räknas på Tier 1 (+4 dmg, -20% Weaken)
    public static final int WIND_STRIKE_T2_MAX_CASH_INS = 5;      // Max 5 CI räknas på Tier 2 (+10 dmg, -35% Weaken)
    public static final int WIND_STRIKE_T1_BASE_DMG = 3;
    public static final double WIND_STRIKE_T1_DODGE_RATIO = 0.50;

    public static final int WIND_STRIKE_T2_BASE_DMG = 5;
    public static final double WIND_STRIKE_T2_DODGE_RATIO = 0.75;

    public static final int WIND_STRIKE_LOW_WEAKEN_PCT = 10;
    public static final int WIND_STRIKE_MID_WEAKEN_PCT = 20;
    public static final int WIND_STRIKE_T1_HIGH_WEAKEN_PCT = 25;
    public static final int WIND_STRIKE_T2_HIGH_WEAKEN_PCT = 30;

    // Shield Bash / Reckless Assault -> Armor Shred (sänker fiendens Armor & Poison Resistance i steg)
    public static final double SHIELD_BASH_T1_BLOCK_RATIO = 0.50;
    public static final double SHIELD_BASH_T1_ARMOR_MULT = 1.0;
    public static final double SHIELD_BASH_T1_KILL_REFUND = 0.40;

    public static final double SHIELD_BASH_T2_BLOCK_RATIO = 0.65;
    public static final double SHIELD_BASH_T2_ARMOR_MULT = 1.0;
    public static final double SHIELD_BASH_T2_KILL_REFUND = 0.50;

    public static final int SHIELD_BASH_MID_BLOCK_THRESHOLD = 6;
    public static final int SHIELD_BASH_HIGH_BLOCK_THRESHOLD = 12;

    public static final int SHIELD_BASH_LOW_SHRED = 1;
    public static final int SHIELD_BASH_T1_MID_SHRED = 2;
    public static final int SHIELD_BASH_T1_HIGH_SHRED = 3;
    public static final int SHIELD_BASH_T2_MID_SHRED = 3;
    public static final int SHIELD_BASH_T2_HIGH_SHRED = 4;

    public static final int FINISHER_LOW_DEBUFF_TURNS = 1;
    public static final int FINISHER_MID_DEBUFF_TURNS = 2;
    public static final int FINISHER_HIGH_DEBUFF_TURNS = 3;

    // Fortification (stackbar varaktighet upp till 4 turer)
    public static final int FORTIFICATION_T1_BLOCK_PER_TURN = 3;
    public static final int FORTIFICATION_T2_BLOCK_PER_TURN = 5;
    public static final int FORTIFICATION_TURNS = 3;
    public static final int MAX_FORTIFICATION_TURNS = 4;

    // Upwind (spegling av Fortification fast för Combat Dodge, upp till 4 turer)
    public static final int UPWIND_T1_DODGE_PER_TURN = 3; // Sänkt från 4
    public static final int UPWIND_T2_DODGE_PER_TURN = 5;
    public static final int UPWIND_TURNS = 3;
    public static final int MAX_UPWIND_TURNS = 4;

    public static final int CHITIN_PLATING_ARMOR = 1;
    public static final int CHITIN_PLATING_ARMORED_BONUS_BLOCK = 2;
    public static final int IRON_CARAPACE_ARMOR = 2;
    public static final int IRON_CARAPACE_ARMORED_BONUS_BLOCK = 3;

    public static final int BULWARK_NEXT_TURN_BLOCK_BONUS = 4;
    public static final int JUGGERNAUT_ARMOR_GAIN = 2;
    public static final int JUGGERNAUT_ARMOR_DMG_MULT = 3;

    public static final int ZEPHYR_DANCE_COMBAT_DODGE = 20;

    // ==========================================
    // ELITE CARD BONUSES
    // ==========================================
    public static final int SABRE_FANG_DODGE = 6;
    public static final int SABRE_FANG_PLUS_DODGE = 9;
    public static final int CLOCKWORK_WRENCH_SHRED = 2;
    public static final int CLOCKWORK_WRENCH_PLUS_SHRED = 3;
    public static final int CLOCKWORK_WRENCH_SHRED_TURNS = 3;
    public static final int MANTIS_SCYTHE_DRAW = 1;
    public static final int MANTIS_SCYTHE_PLUS_DRAW = 2;
    public static final int RELIC_SENTINEL_ARMOR = 1;
    public static final int RELIC_SENTINEL_PLUS_ARMOR = 2;
    public static final int OGRE_CLEAVER_NEXT_TURN_BLOCK = 3;
    public static final int OGRE_CLEAVER_PLUS_NEXT_TURN_BLOCK = 5;

    // ==========================================
    // VICTORY, ELITE & BOSS REWARDS
    // ==========================================
    public static final int BATTLE_VICTORY_DODGE_GAIN = 5;
    public static final int ELITE_VICTORY_HP_BONUS = 5;
    public static final int CARD_DRAFT_SKIP_GOLD = 5;
    public static final int REST_HEAL_AMOUNT = 10;

    public static final int BOSS_EVO_HP_BONUS = 5;
    public static final int BOSS_RELIC_HEAL_GOLD = 25;
    public static final int BOSS_RELIC_DODGE_BONUS = 8;

    // ==========================================
    // POISON SYSTEM
    // ==========================================
    public static final int PLAYER_MAX_POISON_STACKS = 20;
    public static final int ENEMY_MAX_POISON_STACKS = 20;
    public static final int ENEMY_POISON_DECAY_PER_TURN = 1;
    public static final int CATALYST_EXTRA_CAP = 5;
    public static final int ARMOR_POISON_RESIST_PER_POINT = 20; // 20% per Armor (Player)
    public static final double ENEMY_ARMOR_POISON_RESIST_PER_POINT = 0.10; // +10% per effektiv Armor (Enemy)
    public static final double MAX_ENEMY_POISON_RESIST = 0.75; // Max 75% total resistans
    public static final int MAX_PLAYER_POISON_RESIST = 75;
    public static final int POTION_POISON_CLEANSE = 3;

    public static int getEnemyPoisonCapForAct(int act) {
        return switch (act) {
            case 1 -> 6;  // Sänkt från 8
            case 2 -> 8;  // Sänkt från 11
            case 3 -> 11; // Sänkt från 14
            default -> 14; // Sänkt från 18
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