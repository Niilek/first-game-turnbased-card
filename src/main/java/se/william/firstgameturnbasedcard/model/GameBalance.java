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
    public static final int PLAYER_ABSOLUTE_MAX_DODGE = 36;
    public static final int PLAYER_TEMP_BOOST_MAX_DODGE = 50;
    public static final int PLAYER_MAX_ARMOR = 10;
    public static final int RING_OF_REGEN_TURNS = 3;
    public static final int PLAYER_TURN_1_START_BLOCK = 4;
    public static final double POISON_CATALYST_CONSUME_RATIO = 0.50;
    public static final int POISON_CATALYST_DMG_MULT = 2;
    public static final int POISON_CATALYST_BLOCK_PER_CONSUMED = 1;

    // ==========================================
    // CRITICAL HIT SYSTEM (FIXED VALUES + CRIT)
    // ==========================================
    public static final int BASE_CRIT_CHANCE = 5;
    public static final int PHANTOM_DANCER_BONUS_CRIT = 0;
    public static final int IRON_VANGUARD_BONUS_CRIT = 0;
    public static final int VENOMANCER_BONUS_CRIT = 3;
    public static final int CRIT_PER_VENOM_CHARGE = 3;
    public static final double CRIT_DAMAGE_MULTIPLIER = 1.5;     // 1.5x skada vid kritisk träff (avrundat uppåt)
    public static final double META_CRIT_DMG_STEP = 0.15;        // +15% Crit Damage per rank i MetaProgression
    public static final int MAX_CRIT_CHANCE = 60;

    // ==========================================
    // DECK CAPS (MAX COPIES PER CARD LINE)
    // ==========================================
    public static final int MAX_ENERGY_CARDS_IN_DECK = 1;
    public static final int MAX_BLOCK_DRAW_CARDS_IN_DECK = 1;
    public static final int MAX_SHIELD_BASH_CARDS_IN_DECK = 2;
    public static final int MAX_WIND_STRIKE_CARDS_IN_DECK = 2;
    public static final int MAX_DODGE_STEP_CARDS_IN_DECK = 2;
    public static final int MAX_ARMOR_CARDS_IN_DECK = 2;
    public static final int MAX_FORTIFY_CARDS_IN_DECK = 2;
    public static final int MAX_UPWIND_CARDS_IN_DECK = 2;
    public static final int MAX_VENOM_VEINS_CARDS_IN_DECK = 2;

    // ==========================================
    // DODGE CASH-IN
    // ==========================================
    public static final int CASH_IN_DODGE_EVOLUTION_COST = 15;
    public static final int CASH_IN_BASE_DODGE_GAIN = 3;
    public static final int CASH_IN_MAX_DODGE_GAIN = 4;

    public static final int CASH_IN_DODGE_BOOST_COST = 25;
    public static final int DODGE_BOOST_FLAT_BONUS = 20;

    public static final int CASH_IN_ENERGY_COST = 35;
    public static final int MAX_DODGE_ENERGY_UPGRADES = 1;

    // ==========================================
    // VICTORY, ELITE & BOSS REWARDS
    // ==========================================
    public static int getBossRelicHealGold(int act) {return 15 + Math.max(0, act - 1) * 5;}
    public static final int CARD_DRAFT_SKIP_GOLD = 5;
    public static final int ELITE_DRAFT_SKIP_GOLD = 10;
    public static final int BATTLE_VICTORY_DODGE_GAIN = 5;
    public static final int ELITE_VICTORY_HP_BONUS = 5;
    public static final double REST_HEAL_PERCENT = 0.35;

    public static final int BOSS_EVO_HP_BONUS = 5;
    public static final double BOSS_RELIC_HEAL_PERCENT = 0.50;
    public static final int BOSS_RELIC_DODGE_BONUS = 5;
    public static final int BOSS_RELIC_CRIT_BONUS = 4;
    public static final int BOSS_RELIC_PEN_CRIT_BONUS = 5;
    // ==========================================
    // MULTI-TURN BLOCK & DODGE BUFFS + CAPS
    // ==========================================
    public static final int FORTIFICATION_TURNS = 3;
    public static final int MAX_FORTIFICATION_TURNS = 4;
    public static final int UPWIND_TURNS = 3;
    public static final int MAX_UPWIND_TURNS = 4;
    // Iron Vanguard (Fortify)
    public static final int FORTIFICATION_T1_BLOCK_PER_TURN = 2;
    public static final int FORTIFICATION_T2_BLOCK_PER_TURN = 4;
    public static final int FORTIFICATION_T3_BLOCK_PER_TURN = 7;
    public static final int FORTIFICATION_BLOCK_CAP_T1_T2 = 5;
    public static final int FORTIFICATION_BLOCK_CAP_T3 = 7;
    // Phantom Dancer (Upwind / Zephyr Aura)
    public static final int UPWIND_T1_BLOCK_PER_TURN = 2;
    public static final int UPWIND_T2_BLOCK_PER_TURN = 3;
    public static final int UPWIND_T3_BLOCK_PER_TURN = 4;
    public static final int UPWIND_T1_DODGE_PER_TURN = 2;
    public static final int UPWIND_T2_DODGE_PER_TURN = 3;
    public static final int UPWIND_T3_DODGE_PER_TURN = 4;
    public static final int PHANTOM_BLOCK_CAP_T1_T2 = 3;
    public static final int PHANTOM_BLOCK_CAP_T3 = 4;
    public static final int PHANTOM_DODGE_CAP_T1_T2 = 3;
    public static final int PHANTOM_DODGE_CAP_T3 = 4;
    // Venomancer (Venom Veins)
    public static final int VENOM_VEINS_T1_CHARGES = 3;
    public static final int VENOM_VEINS_T2_CHARGES = 5;
    public static final int VENOM_VEINS_T3_CHARGES = 6;
    public static final int VENOM_VEINS_T1_DODGE_PER_TURN = 2;
    public static final int VENOM_VEINS_T2_DODGE_PER_TURN = 3;
    public static final int VENOM_VEINS_T3_DODGE_PER_TURN = 4;
    public static final int VENOM_DODGE_CAP_T1_T2 = 4;
    public static final int VENOM_DODGE_CAP_T3 = 6;

    // ==========================================
    // DEFENSIVE DRAW, ENERGY & DODGE CARDS
    // ==========================================
    public static final int BLOCK_DRAW_T1_CARDS = 2;
    public static final int BLOCK_DRAW_T2_CARDS = 3;
    public static final int BLOCK_DRAW_T3_CARDS = 3;

    public static final int BLOCK_DRAW_T1_DODGE = 2;
    public static final int BLOCK_DRAW_T2_DODGE = 3;
    public static final int BLOCK_DRAW_T3_DODGE = 4;

    public static final int ENERGY_CARD_T1_ENERGY = 1;
    public static final int ENERGY_CARD_T1_DRAW = 1;
    public static final int ENERGY_CARD_T2_ENERGY = 1;
    public static final int ENERGY_CARD_T2_DRAW = 2;
    // Phantom Dancer Crit-kort (stackar tills nästa Crit)

    public static final int DODGE_STEP_T1_CRIT = 3;
    public static final int DODGE_STEP_T2_CRIT = 5;
    public static final int DODGE_STEP_T1_DODGE = 3;
    public static final int DODGE_STEP_T1_WIND_CHARGES = 0;
    public static final int DODGE_STEP_T2_DODGE = 4;
    public static final int DODGE_STEP_T2_WIND_CHARGES = 0;

    // ==========================================
    // FINISHER & ARMOR CARD BALANCE
    // ==========================================
    // Wind Strike (T1) & Gale Tempest (T2)
    public static final int WIND_STRIKE_T1_BASE_DMG = 6;
    public static final int WIND_STRIKE_T1_DMG_PER_CHARGE = 1;
    public static final int WIND_STRIKE_T1_MAX_CHARGES = 3;
    public static final int WIND_STRIKE_T1_MAX_CONSUME = 12;

    public static final int WIND_STRIKE_T2_BASE_DMG = 8;
    public static final int WIND_STRIKE_T2_DMG_PER_CHARGE = 1;
    public static final int WIND_STRIKE_T2_MAX_CHARGES = 4;
    public static final int WIND_STRIKE_T2_MAX_CONSUME = 16;

    public static final int WIND_STRIKE_DODGE_PER_BONUS = 4;
    public static final int WIND_STRIKE_WEAKEN_PER_STEP = 2;

    public static final int WIND_STRIKE_LOW_WEAKEN_PCT = 12;
    public static final int WIND_STRIKE_T1_MAX_WEAKEN_PCT = 16;

    public static final int WIND_STRIKE_MID_WEAKEN_PCT = 18;
    public static final int WIND_STRIKE_T2_MAX_WEAKEN_PCT = 22;

    public static final int WIND_STRIKE_T1_MIN_WEAKEN_FLAT = 0;
    public static final int WIND_STRIKE_T2_MIN_WEAKEN_FLAT = 1;
    public static final int WIND_STRIKE_T3_MIN_WEAKEN_FLAT = 2;
    //Shield bash ---------------------------------------------
    public static final int SHIELD_BASH_MID_BLOCK_THRESHOLD = 5;
    public static final int SHIELD_BASH_HIGH_BLOCK_THRESHOLD = 10;
    public static final double SHIELD_BASH_T1_BLOCK_RATIO = 0.50;
    public static final double SHIELD_BASH_T1_ARMOR_MULT = 1.0;
    public static final double SHIELD_BASH_T1_KILL_REFUND = 0.30;

    public static final double SHIELD_BASH_T2_BLOCK_RATIO = 0.65;
    public static final double SHIELD_BASH_T2_ARMOR_MULT = 1.0;
    public static final double SHIELD_BASH_T2_KILL_REFUND = 0.40;

    public static final int SHIELD_BASH_LOW_SHRED = 1;
    public static final int SHIELD_BASH_T1_MID_SHRED = 2;
    public static final int SHIELD_BASH_T1_HIGH_SHRED = 2;
    public static final int SHIELD_BASH_T2_MID_SHRED = 2;
    public static final int SHIELD_BASH_T2_HIGH_SHRED = 3;

    public static final int FINISHER_LOW_DEBUFF_TURNS = 1;
    public static final int FINISHER_MID_DEBUFF_TURNS = 2;
    public static final int FINISHER_HIGH_DEBUFF_TURNS = 3;

    public static final int CHITIN_PLATING_ARMOR = 1;
    public static final int CHITIN_PLATING_REPEAT_CRIT = 3;
    public static final int IRON_CARAPACE_ARMOR = 1;
    public static final int IRON_CARAPACE_REPEAT_CRIT = 5;
    public static final int ADAMANTINE_PLATE_ARMOR = 1;
    public static final int ADAMANTINE_PLATE_REPEAT_CRIT = 7;
    public static final int MAX_ARMOR_CARD_COMBAT_CRIT = 18;

    // Iron Vanguard Class Ability (Block -> Shield Bash Crit)
    public static final int IRON_FOCUS_T1_THRESHOLD = 8;
    public static final int IRON_FOCUS_T1_BLOCK_COST = 3;
    public static final int IRON_FOCUS_T1_CRIT_GAIN = 20;

    public static final int IRON_FOCUS_T2_THRESHOLD = 12;
    public static final int IRON_FOCUS_T2_BLOCK_COST = 4;
    public static final int IRON_FOCUS_T2_CRIT_GAIN = 30;

    public static final int IRON_FOCUS_T3_THRESHOLD = 16;
    public static final int IRON_FOCUS_T3_BLOCK_COST = 5;
    public static final int IRON_FOCUS_T3_CRIT_GAIN = 40;

    // ==========================================
    // ELITE CARD BONUSES
    // ==========================================
    public static final int LIONFISH_SPINE_POISON = 4;
    public static final int LIONFISH_SPINE_PLUS_POISON = 6;
    public static final int LIONFISH_BASTION_THORNS = 2;
    public static final int LIONFISH_BASTION_PLUS_THORNS = 3;
    public static final int LIONFISH_TEMPEST_DODGE = 4;
    public static final int LIONFISH_TEMPEST_PLUS_DODGE = 6;

    public static final int SABRE_FANG_DODGE = 4;
    public static final int SABRE_FANG_PLUS_DODGE = 6;
    public static final int SABRE_JAWS_WEAKEN_PCT = 15;
    public static final int SABRE_JAWS_WEAKEN_TURNS = 1;
    public static final int SABRE_JAWS_PLUS_WEAKEN_PCT = 20;
    public static final int SABRE_JAWS_PLUS_WEAKEN_TURNS = 2;
    public static final int SABRE_REND_POISON = 5;
    public static final int SABRE_REND_PLUS_POISON = 7;

    public static final int CLOCKWORK_WRENCH_SHRED = 1;
    public static final int CLOCKWORK_WRENCH_PLUS_SHRED = 2;
    public static final int CLOCKWORK_WRENCH_SHRED_TURNS = 2;
    public static final int CLOCKWORK_GYRO_DODGE = 4;
    public static final int CLOCKWORK_GYRO_DRAW = 1;
    public static final int CLOCKWORK_GYRO_PLUS_DODGE = 6;
    public static final int CLOCKWORK_GYRO_PLUS_DRAW = 2;
    public static final int CLOCKWORK_INJECTOR_POISON = 6;
    public static final int CLOCKWORK_INJECTOR_SHRED = 1;
    public static final int CLOCKWORK_INJECTOR_PLUS_POISON = 9;
    public static final int CLOCKWORK_INJECTOR_PLUS_SHRED = 2;

    public static final int MANTIS_SCYTHE_KILL_ENERGY = 1;
    public static final int MANTIS_SCYTHE_PLUS_KILL_ENERGY = 2;
    public static final int MANTIS_RIFTBLADE_DODGE = 4;
    public static final int MANTIS_RIFTBLADE_CRIT = 5;
    public static final int MANTIS_RIFTBLADE_PLUS_DODGE = 6;
    public static final int MANTIS_RIFTBLADE_PLUS_CRIT = 8;

    public static final int RELIC_SENTINEL_ARMOR = 1;
    public static final int RELIC_SENTINEL_PLUS_ARMOR = 1;
    public static final int OGRE_CLEAVER_NEXT_TURN_BLOCK = 3;
    public static final int OGRE_CLEAVER_PLUS_NEXT_TURN_BLOCK = 5;

    // ==========================================
    // POISON CARDS BALANCE
    // ==========================================
    public static final int POISON_JAB_T1_POISON = 2;
    public static final int POISON_JAB_T2_POISON = 4;
    public static final int POISON_JAB_T3_POISON = 5;

    public static final int POISON_JAB_T1_VENOM_CHARGES = 0;
    public static final int POISON_JAB_T2_VENOM_CHARGES = 1;
    public static final int POISON_JAB_T3_VENOM_CHARGES = 2;

    public static final int POISON_DARTS_T1_COUNT = 3;
    public static final int POISON_DARTS_T1_STACKS = 3;
    public static final int POISON_DARTS_T1_MAX_HITS = 2;

    public static final int POISON_DARTS_T2_COUNT = 5;
    public static final int POISON_DARTS_T2_STACKS = 4;
    public static final int POISON_DARTS_T2_MAX_HITS = 3;

    // ==========================================
    // POISON SYSTEM
    // ==========================================
    public static final int PLAYER_MAX_POISON_STACKS = 20;
    public static final int ENEMY_POISON_DECAY_PER_TURN = 2;
    public static final int ARMOR_POISON_RESIST_PER_POINT = 20;
    public static final double ENEMY_ARMOR_POISON_RESIST_PER_POINT = 0.04;
    public static final double MAX_ENEMY_POISON_RESIST = 0.75;
    public static final int MAX_PLAYER_POISON_RESIST = 75;
    public static final int POTION_POISON_CLEANSE = 3;

    public static int getEnemyPoisonCapForAct(int act) {
        return switch (act) {
            case 1 -> 6;
            case 2 -> 8;
            case 3 -> 10;
            default -> 12;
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
    public static final int REST_BURN_CARD_COST = 0;
    public static final int SHOP_ENERGY_CARD_COST = 48;
    public static int getShopBurnCost(int act) {
        return 14 + (act - 1) * 4;
    }
    public static int getShopUpgradeCost(int act) {
        return 22 + (act - 1) * 5;
    }

    // ==========================================
    // CLASS PASSIVES & MISC COMBAT CONSTANTS
    // ==========================================
    public static final double SHIELD_BASH_BLOCK_CONSUME_RATIO = 0.50;
    public static final int VENOMANCER_TOXIC_SIPHON_MAX_BLOCK = 10;

    // ==========================================
    // BOSS & ELITE MECHANICS
    // ==========================================
    public static final int ANGLERFISH_LURE_HP = 13;
    public static final int ANGLERFISH_SUBMERGE_BLOCK = 4;
    public static final int ANGLERFISH_LURE_CHARGE_PER_TURN = 3;

    public static final int ANKYLOSAURUS_SHELL_HP = 22;
    public static final int ANKYLOSAURUS_SUBMERGE_BLOCK = 6;
    public static final int ANKYLOSAURUS_SHELL_CHARGE_PER_TURN = 4;
    public static final int ANKYLOSAURUS_SURFACE_DMG_BONUS = 3;

    public static final int FORGE_COLOSSUS_VENT_SHRED = 2;
    public static final int FORGE_COLOSSUS_VENT_SHRED_TURNS = 2;
    public static final int FORGE_COLOSSUS_VENT_PERM_DMG = 1;

    public static final int ARCH_MECHANIC_OVERCLOCK_BLOCK = 5;
    public static final int ARCH_MECHANIC_OVERCLOCK_DMG = 1;
    public static final int THORNBACK_ENRAGE_DMG_PER_TURN = 1;
    public static final int NEBULA_MANTIS_APEX_DMG_PER_DEAD_ALLY = 2;

    public static final int ASTRAL_RIFT_MELT_INTERVAL = 3;
    public static final int ASTRAL_RIFT_MELT_SHRED = 2;
    public static final int ASTRAL_RIFT_MELT_TURNS = 2;
    public static final int ASTRAL_PORTAL_OVERCHARGE_DMG = 1;

}
