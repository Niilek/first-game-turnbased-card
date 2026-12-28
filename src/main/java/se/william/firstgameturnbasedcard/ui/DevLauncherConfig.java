package se.william.firstgameturnbasedcard.ui;

import se.william.firstgameturnbasedcard.model.*;

import java.util.concurrent.ThreadLocalRandom;

public class DevLauncherConfig {

    public enum MetaPreset {
        SAVED_FILE,       // Använder din vanliga sparfil (meta.properties)
        FRESH_SAVE,       // Simulerar 0 meta-uppgraderingar (helt ny spelare)
        MID_PROGRESSION,  // Simulerar halvvägs uppgraderad (bra för Akt 3-test)
        MAXED_SAVE        // Simulerar maxade meta-uppgraderingar (bra för Akt 4-test)
    }

    public enum StartScreenTarget {
        COMBAT,         // Hoppar direkt till striden på START_LEVEL
        PATH_CHOICE,    // Hoppar direkt till PathChoiceScreen inför START_LEVEL
        SHOP,           // Hoppar direkt till Merchant Shop (med gott om guld)
        REST,           // Hoppar direkt till Campfire Rest
        CARD_DRAFT,     // Hoppar direkt till CardDraftScreen (belönings-draft)
        DODGE_CASH_IN,  // Hoppar direkt till DodgeCashInScreen (sätter Dodge till 20%)
        BOSS_RELIC      // Hoppar direkt till BossRelicRewardScreen
    }

    public enum TestBuild {
        AUTO_FOR_CLASS, // Väljer automatiskt den arketyp som hör till TEST_CLASS
        POISON,         // Venomancer: Poison, Darts, Catalyst & Lionfish
        SHIELD_BASH,    // Iron Vanguard: Armor, Block, Shield Bash & Sabre Tooth
        WIND_DODGE,     // Phantom Dancer: Upwind, Wind Strike, Combo & Nebula Mantis
        TEMPO_COMBO     // Phantom Dancer: Snabb energi, Draw & Combo
    }

    // =========================================================================
    // SNABB-INSTÄLLNINGAR FÖR TEST (Sätt START_LEVEL = 0 för vanligt spel)
    // =========================================================================
    public static final MetaPreset META_PRESET = MetaPreset.SAVED_FILE;
    public static final int START_LEVEL = 0; // T.ex. 4 = Ocean Boss, 8 = Forest Boss, 12 = Forge Boss, 16 = Space Boss
    public static final boolean FORCE_ELITE = false; // Sätt true för att tvinga Elite-strid på valfri level
    public static final StartScreenTarget START_SCREEN = StartScreenTarget.COMBAT;
    public static final PlayerClass TEST_CLASS = null; // null = väljs automatiskt utifrån TEST_BUILD
    public static final TestBuild TEST_BUILD = TestBuild.AUTO_FOR_CLASS;
    public static final boolean REALISTIC_ACT_GEAR = true;

    public static void applyMetaPreset() {
        MetaProgression meta = MetaProgression.getInstance();
        switch (META_PRESET) {
            case FRESH_SAVE -> meta.applyDevOverride(0, 0, 0, 0, 0);
            case MID_PROGRESSION -> meta.applyDevOverride(2, 1, 1, 1, 1);
            case MAXED_SAVE -> meta.applyDevOverride(4, 4, 2, 2, 2);
            case SAVED_FILE -> meta.load();
        }
    }

    public static boolean isDevJumpActive() {
        return START_LEVEL >= 1 && !(START_LEVEL == 1 && START_SCREEN == StartScreenTarget.BOSS_RELIC);
    }

    public static void applyJump(Player player, EncounterLogic encounter) {
        // 1. Bestäm klass & arketyp så de alltid hänger ihop
        PlayerClass resolvedClass = TEST_CLASS;
        TestBuild resolvedBuild = TEST_BUILD;

        if (resolvedClass == null) {
            resolvedClass = switch (resolvedBuild) {
                case POISON -> PlayerClass.VENOMANCER;
                case SHIELD_BASH -> PlayerClass.IRON_VANGUARD;
                case WIND_DODGE, TEMPO_COMBO -> PlayerClass.PHANTOM_DANCER;
                case AUTO_FOR_CLASS -> PlayerClass.values()[ThreadLocalRandom.current().nextInt(PlayerClass.values().length)];
            };
        }

        if (resolvedBuild == TestBuild.AUTO_FOR_CLASS) {
            resolvedBuild = switch (resolvedClass) {
                case VENOMANCER -> TestBuild.POISON;
                case IRON_VANGUARD -> TestBuild.SHIELD_BASH;
                case PHANTOM_DANCER -> TestBuild.WIND_DODGE;
            };
        }

        player.setPlayerClass(resolvedClass);

        // 2. Stega fram encounter-level
        int targetLevel = (START_SCREEN == StartScreenTarget.PATH_CHOICE && START_LEVEL > 1)
                ? START_LEVEL - 1
                : START_LEVEL;

        while (encounter.getLevel() < targetLevel) {
            encounter.lvlIncrease();
        }
        if (FORCE_ELITE) {
            encounter.setEliteBattle(true);
        }

        if (START_SCREEN == StartScreenTarget.SHOP && player.getGold() < 120) {
            player.gainGold(120);
        }
        if (START_SCREEN == StartScreenTarget.DODGE_CASH_IN && player.getCurrentDodge() < 20) {
            player.increaseMaxDodge(10);
            player.gainDodge(20);
        }

        if (!REALISTIC_ACT_GEAR || START_LEVEL <= 1) {
            return;
        }

        int act = encounter.getCurrentAct();
        int completedActs = act - 1;

        if (completedActs >= 1) {
            player.increaseMaxHealth(6 * completedActs);
            player.increaseBaseEnergy(Math.min(2, completedActs));
            player.increaseMaxDodge(10 * completedActs);
            player.increaseBaseDodge(5 * completedActs);
            player.learnDodgeBoost();
            player.gainGold(45 * completedActs);
        }

        if (act == 2) {
            player.addItem(ItemType.CHAINMAIL);
            player.addItem(ItemType.MEDIUM_HEALINGPOTION);
        } else if (act == 3) {
            player.addItem(ItemType.MEDIUM_HEALINGPOTION);
            player.addItem(ItemType.ENERGY_STIM);
        } else if (act >= 4) {
            player.addItem(ItemType.CHAINMAIL);
            player.addItem(ItemType.LARGE_HEALINGPOTION);
            player.addItem(ItemType.ADRENALINE_VIAL);
        }

        applyBuildDeck(player, act, resolvedBuild);
        player.getDeck().shuffleDeck();
    }

    private static void applyBuildDeck(Player player, int act, TestBuild build) {
        switch (build) {
            case POISON -> {
                // Balanserad Venomancer-build: direkta attacker (för Toxic Splash) + Poison + Block/Draw
                player.getDeck().addCard(CardType.POISON_1);
                player.getDeck().addCard(CardType.ATTACK_3);
                player.getDeck().addCard(CardType.BLOCK_3);
                player.getDeck().addCard(CardType.UTILITY_DRAW_1);
                if (act >= 2) {
                    player.getDeck().addCard(CardType.COMBO_3);
                    player.getDeck().addCard(CardType.ELITE_LIONFISH);
                }
                if (act >= 3) {
                    player.getDeck().addCard(CardType.POISON_DARTS_1);
                    player.getDeck().addCard(CardType.BLOCK_4);
                    player.getDeck().addCard(CardType.UTILITY_ENERGY_1);
                }
                if (act >= 4) {
                    player.getDeck().addCard(CardType.ATTACK_5);
                    player.getDeck().addCard(CardType.POISON_CATALYST);
                    player.getDeck().addCard(CardType.ELITE_LIONFISH_PLUS);
                }
            }
            case SHIELD_BASH -> {
                player.increaseBaseArmor(1);
                player.getDeck().addCard(CardType.UTILITY_SHIELD_BASH_1);
                player.getDeck().addCard(CardType.ARMOR_1);
                player.getDeck().addCard(CardType.BLOCK_3);
                player.getDeck().addCard(CardType.ATTACK_3);
                if (act >= 2) {
                    player.getDeck().addCard(CardType.ARMOR_2);
                    player.getDeck().addCard(CardType.ELITE_SABRE_TOOTH);
                }
                if (act >= 3) {
                    player.getDeck().addCard(CardType.UTILITY_SHIELD_BASH_2);
                    player.getDeck().addCard(CardType.BLOCK_4);
                }
                if (act >= 4) {
                    player.getDeck().addCard(CardType.BLOCK_5);
                    player.getDeck().addCard(CardType.ELITE_ARCH_MECHANIC_PLUS);
                }
            }
            case WIND_DODGE, TEMPO_COMBO -> {
                player.getDeck().addCard(CardType.UTILITY_UPWIND_1);
                player.getDeck().addCard(CardType.UTILITY_WIND_STRIKE_1);
                player.getDeck().addCard(CardType.COMBO_3);
                player.getDeck().addCard(CardType.UTILITY_DRAW_1);
                if (act >= 2) {
                    player.getDeck().addCard(CardType.UTILITY_UPWIND_2);
                    player.getDeck().addCard(CardType.BLOCK_3);
                }
                if (act >= 3) {
                    player.getDeck().addCard(CardType.UTILITY_WIND_STRIKE_2);
                    player.getDeck().addCard(CardType.UTILITY_ENERGY_1);
                }
                if (act >= 4) {
                    player.getDeck().addCard(CardType.COMBO_4);
                    player.getDeck().addCard(CardType.ELITE_NEBULA_MANTIS_PLUS);
                }
            }
            default -> {}
        }
    }
}
