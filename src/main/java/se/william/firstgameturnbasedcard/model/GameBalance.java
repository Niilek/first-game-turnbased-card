package se.william.firstgameturnbasedcard.model;

public final class GameBalance {

    private GameBalance() {}

    // ==========================================
    // PLAYER BASELINES & CAPS
    // ==========================================
    public static final int PLAYER_START_HP = 30;
    public static final int PLAYER_START_ENERGY = 3;
    public static final int PLAYER_MAX_ENERGY = 5;
    public static final int MAX_WIND_CHARGES = 6;
    public static final int PLAYER_START_MAX_DODGE = 20;
    public static final int PLAYER_ABSOLUTE_MAX_DODGE = 45;
    public static final int PLAYER_TEMP_BOOST_MAX_DODGE = 60;
    public static final int PLAYER_MAX_ARMOR = 10;
    public static final int RING_OF_REGEN_TURNS = 3;
    public static final int PLAYER_TURN_1_START_BLOCK = 5;

    // ==========================================
    // DECK CAPS (MAX COPIES PER CARD LINE)
    // ==========================================
    public static final int MAX_ENERGY_CARDS_IN_DECK = 1;
    public static final int MAX_BLOCK_DRAW_CARDS_IN_DECK = 2;
    public static final int MAX_DODGE_DRAW_CARDS_IN_DECK = 2;
    public static final int MAX_SHIELD_BASH_CARDS_IN_DECK = 2;
    public static final int MAX_WIND_STRIKE_CARDS_IN_DECK = 2;

    // ==========================================
    // DODGE CASH-IN
    // ==========================================
    public static final int CASH_IN_DODGE_EVOLUTION_COST = 15;
    public static final int CASH_IN_BASE_DODGE_GAIN = 3;
    public static final int CASH_IN_MAX_DODGE_GAIN = 4;

    public static final int CASH_IN_DODGE_BOOST_COST = 25;
    public static final int DODGE_BOOST_FLAT_BONUS = 20;

    public static final int CASH_IN_ENERGY_COST = 35;
    public static final int CASH_IN_ENERGY_PERMANENT_DODGE_PENALTY = 10;
    public static final int MAX_DODGE_ENERGY_UPGRADES = 1;

    // ==========================================
    // DEFENSIVE DRAW, ENERGY & DODGE CARDS
    // ==========================================
    public static final int BLOCK_DRAW_T1_CARDS = 2;
    public static final int BLOCK_DRAW_T1_BLOCK = 3;
    public static final int BLOCK_DRAW_T2_CARDS = 3;
    public static final int BLOCK_DRAW_T2_BLOCK = 5;
    public static final int BLOCK_DRAW_T3_CARDS = 4;
    public static final int BLOCK_DRAW_T3_BLOCK = 7;

    public static final int DODGE_DRAW_T1_CARDS = 1;
    public static final int DODGE_DRAW_T1_DODGE = 4;
    public static final int DODGE_DRAW_T2_CARDS = 2;
    public static final int DODGE_DRAW_T2_DODGE = 6;
    public static final int DODGE_DRAW_T3_CARDS = 3;
    public static final int DODGE_DRAW_T3_DODGE = 8;

    public static final int ENERGY_CARD_T1_ENERGY = 1;
    public static final int ENERGY_CARD_T1_DRAW = 1;
    public static final int ENERGY_CARD_T2_ENERGY = 1;
    public static final int ENERGY_CARD_T2_DRAW = 2;

    public static final int DODGE_STEP_T1_DODGE = 4;
    public static final int DODGE_STEP_T1_WIND_CHARGES = 1;
    public static final int DODGE_STEP_T2_DODGE = 6;
    public static final int DODGE_STEP_T2_WIND_CHARGES = 1;

    public static final int ZEPHYR_DANCE_COMBAT_DODGE = 12;
    public static final int ZEPHYR_DANCE_WIND_CHARGES = 2;
    // ==========================================
    // FINISHER & ARMOR CARD BALANCE
    // ==========================================
    public static final int WIND_STRIKE_T1_MAX_CHARGES = 3;
    public static final int WIND_STRIKE_T2_MAX_CHARGES = 5;
    public static final int WIND_STRIKE_T1_DMG_PER_CHARGE = 2;
    public static final int WIND_STRIKE_T2_DMG_PER_CHARGE = 2;
    public static final int WIND_STRIKE_WEAKEN_PCT_PER_CHARGE = 3;

    public static final int WIND_STRIKE_T1_BASE_DMG = 4;
    public static final int WIND_STRIKE_T1_MAX_CONSUME = 12;
    public static final int WIND_STRIKE_T1_MAX_WEAKEN_PCT = 25;
    public static final int WIND_STRIKE_T1_MIN_WEAKEN_FLAT = 1;

    public static final int WIND_STRIKE_T2_BASE_DMG = 6;
    public static final int WIND_STRIKE_T2_MAX_CONSUME = 12;
    public static final int WIND_STRIKE_T2_MAX_WEAKEN_PCT = 25;
    public static final int WIND_STRIKE_T2_MIN_WEAKEN_FLAT = 2;
    public static final int WIND_STRIKE_T2_WEAKEN_PER_STEP = 5;

    public static final int WIND_STRIKE_T3_MIN_WEAKEN_FLAT = 3;
    public static final int WIND_STRIKE_DODGE_PER_BONUS = 3;
    public static final int WIND_STRIKE_WEAKEN_PER_STEP = 3;

    public static final int WIND_STRIKE_LOW_WEAKEN_PCT = 15;
    public static final int WIND_STRIKE_MID_WEAKEN_PCT = 20;

    public static final double SHIELD_BASH_T1_BLOCK_RATIO = 0.50;
    public static final double SHIELD_BASH_T1_ARMOR_MULT = 1.0;
    public static final double SHIELD_BASH_T1_KILL_REFUND = 0.40;

    public static final double SHIELD_BASH_T2_BLOCK_RATIO = 0.65;
    public static final double SHIELD_BASH_T2_ARMOR_MULT = 1.0;
    public static final double SHIELD_BASH_T2_KILL_REFUND = 0.50;

    public static final int SHIELD_BASH_MID_BLOCK_THRESHOLD = 5;
    public static final int SHIELD_BASH_HIGH_BLOCK_THRESHOLD = 10;

    public static final int SHIELD_BASH_LOW_SHRED = 1;
    public static final int SHIELD_BASH_T1_MID_SHRED = 2;
    public static final int SHIELD_BASH_T1_HIGH_SHRED = 3;
    public static final int SHIELD_BASH_T2_MID_SHRED = 3;
    public static final int SHIELD_BASH_T2_HIGH_SHRED = 4;
    // Iron Vanguard Class Ability (Block -> Thorns)
    public static final int IRON_RETALIATION_T1_BLOCK = 6;
    public static final int IRON_RETALIATION_T1_THORNS = 1;
    public static final int IRON_RETALIATION_T2_BLOCK = 10;
    public static final int IRON_RETALIATION_T2_THORNS = 2;
    public static final int IRON_RETALIATION_T3_BLOCK = 14;
    public static final int IRON_RETALIATION_T3_THORNS = 4;

    public static final int FINISHER_LOW_DEBUFF_TURNS = 1;
    public static final int FINISHER_MID_DEBUFF_TURNS = 2;
    public static final int FINISHER_HIGH_DEBUFF_TURNS = 3;

    public static final int FORTIFICATION_T1_BLOCK_PER_TURN = 3;
    public static final int FORTIFICATION_T2_BLOCK_PER_TURN = 5;
    public static final int FORTIFICATION_TURNS = 3;
    public static final int MAX_FORTIFICATION_TURNS = 4;

    public static final int UPWIND_T1_DODGE_PER_TURN = 3;
    public static final int UPWIND_T2_DODGE_PER_TURN = 5;
    public static final int UPWIND_TURNS = 3;
    public static final int MAX_UPWIND_TURNS = 4;

    public static final int CHITIN_PLATING_ARMOR = 1;
    public static final int CHITIN_PLATING_REPEAT_THORNS = 1;
    public static final int IRON_CARAPACE_ARMOR = 1;
    public static final int IRON_CARAPACE_REPEAT_THORNS = 2;
    public static final int ADAMANTINE_PLATE_ARMOR = 2;
    public static final int ADAMANTINE_PLATE_REPEAT_THORNS = 3;

    // ==========================================
    // POISON CARDS BALANCE
    // ==========================================
    public static final int POISON_JAB_T1_VENOM_CHARGES = 1;
    public static final int POISON_JAB_T2_VENOM_CHARGES = 2;

    public static final int VENOM_VEINS_T1_CHARGES = 3;
    public static final int VENOM_VEINS_T2_CHARGES = 5;

    public static final int POISON_DARTS_T1_COUNT = 4;
    public static final int POISON_DARTS_T1_STACKS = 4;
    public static final int POISON_DARTS_T1_MAX_HITS = 2;

    public static final int POISON_DARTS_T2_COUNT = 5;
    public static final int POISON_DARTS_T2_STACKS = 5;
    public static final int POISON_DARTS_T2_MAX_HITS = 3;

    public static final double POISON_CATALYST_CONSUME_RATIO = 0.50;
    public static final int POISON_CATALYST_DMG_MULT = 2;

    // ==========================================
    // ELITE CARD BONUSES
    // ==========================================
    public static final int LIONFISH_BASTION_THORNS = 2;
    public static final int LIONFISH_BASTION_PLUS_THORNS = 3;
    public static final int LIONFISH_TEMPEST_DODGE = 6;
    public static final int LIONFISH_TEMPEST_PLUS_DODGE = 9;

    public static final int SABRE_FANG_DODGE = 6;
    public static final int SABRE_FANG_PLUS_DODGE = 9;
    public static final int SABRE_JAWS_WEAKEN_PCT = 15;
    public static final int SABRE_JAWS_WEAKEN_TURNS = 1;
    public static final int SABRE_JAWS_PLUS_WEAKEN_PCT = 20;
    public static final int SABRE_JAWS_PLUS_WEAKEN_TURNS = 2;
    public static final int SABRE_REND_POISON = 5;
    public static final int SABRE_REND_PLUS_POISON = 7;

    public static final int CLOCKWORK_WRENCH_SHRED = 1;
    public static final int CLOCKWORK_WRENCH_PLUS_SHRED = 2;
    public static final int CLOCKWORK_WRENCH_SHRED_TURNS = 2;
    public static final int CLOCKWORK_GYRO_DODGE = 7;
    public static final int CLOCKWORK_GYRO_DRAW = 1;
    public static final int CLOCKWORK_GYRO_PLUS_DODGE = 10;
    public static final int CLOCKWORK_GYRO_PLUS_DRAW = 2;
    public static final int CLOCKWORK_INJECTOR_POISON = 6;
    public static final int CLOCKWORK_INJECTOR_SHRED = 1;
    public static final int CLOCKWORK_INJECTOR_PLUS_POISON = 9;
    public static final int CLOCKWORK_INJECTOR_PLUS_SHRED = 2;

    public static final int MANTIS_SCYTHE_KILL_ENERGY = 1;
    public static final int MANTIS_SCYTHE_PLUS_KILL_ENERGY = 2;
    public static final int MANTIS_RIFTBLADE_DODGE = 12;
    public static final int MANTIS_RIFTBLADE_SHRED = 1;
    public static final int MANTIS_RIFTBLADE_PLUS_DODGE = 16;
    public static final int MANTIS_RIFTBLADE_PLUS_SHRED = 2;
    public static final int MANTIS_VENOMCLAW_POISON = 9;
    public static final int MANTIS_VENOMCLAW_DRAW = 1;
    public static final int MANTIS_VENOMCLAW_PLUS_POISON = 12;
    public static final int MANTIS_VENOMCLAW_PLUS_DRAW = 2;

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
    public static final int ENEMY_POISON_DECAY_PER_TURN = 2;
    public static final int CATALYST_EXTRA_CAP = 5;
    public static final int ARMOR_POISON_RESIST_PER_POINT = 20;
    public static final double ENEMY_ARMOR_POISON_RESIST_PER_POINT = 0.04;
    public static final double MAX_ENEMY_POISON_RESIST = 0.75;
    public static final int MAX_PLAYER_POISON_RESIST = 75;
    public static final int POTION_POISON_CLEANSE = 3;

    public static int getEnemyPoisonCapForAct(int act) {
        return switch (act) {
            case 1 -> 6;
            case 2 -> 9;
            case 3 -> 12;
            default -> 14;
        };
    }

    public static int getEnemyPoisonStacksForAct(int act) {
        return switch (act) {
            case 1 -> 3;
            case 2 -> 4;
            default -> 5;
        };
    }

    // ==========================================
    // ECONOMY & SHOP PRICING (GOLD)
    // ==========================================
    public static final double ELITE_GOLD_MULTIPLIER = 1.6;
    public static final int BOSS_BONUS_GOLD = 5;
    public static final int REST_BURN_CARD_COST = 10;

    public static int getShopBurnCost(int act) {
        return 14 + (act - 1) * 4;
    }

    public static int getShopUpgradeCost(int act) {
        return 22 + (act - 1) * 5;
    }
}