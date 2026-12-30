package se.william.firstgameturnbasedcard.ui;

import se.william.firstgameturnbasedcard.model.*;

import java.util.concurrent.ThreadLocalRandom;

public class DevLauncherConfig {

    public enum MetaPreset {
        SAVED_FILE,       // Använder din vanliga sparfil (meta.properties)
        FRESH_SAVE,       // Simulerar 0 meta-uppgraderingar (helt ny spelare)
        MID_PROGRESSION,  // Simulerar halvvägs uppgraderad (bra för Akt 2–3-test)
        ACT4_TARGET,      // Simulerar Milstolpe 4 (låst R1 Arm/Pen/Crit — idealisk för Akt 4-test)
        MAXED_SAVE        // Simulerar R2 upplåst (bra för sena tester)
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
        WIND_DODGE      // Phantom Dancer: Upwind, Dodge Step, Wind Strike & Nebula Mantis
    }

    // Snabb-konstanter för nivåer:
    // Akt 1 (Ocean): 1-3, Boss = 4 (Anglerfish) | Elite = 2 (Lionfish)
    // Akt 2 (Forest): 5-7, Boss = 8 (Ankylosaurus) | Elite = 6 (Sabre Tooth)
    // Akt 3 (Metropolis): 9-11, Boss = 12 (Tide Colossus) | Elite = 10 (Solar Archon)
    // Akt 4 (Space): 13-15, Boss = 16 (Starfire Dragon) | Elite = 14 (Nebula Mantis)
    public static final MetaPreset META_PRESET = MetaPreset.SAVED_FILE;
    public static final int START_LEVEL = 0; // Sätt till 0 för vanligt spel, eller t.ex. 8 / 12 / 16 för bosstest
    public static final boolean FORCE_ELITE = false; // Sätt true för att tvinga Elite-strid på valfri level
    public static final StartScreenTarget START_SCREEN = StartScreenTarget.COMBAT;
    public static final PlayerClass TEST_CLASS = PlayerClass.IRON_VANGUARD; // null = väljs automatiskt utifrån TEST_BUILD
    public static final TestBuild TEST_BUILD = TestBuild.AUTO_FOR_CLASS;
    public static final boolean REALISTIC_ACT_GEAR = true;

    public static void applyMetaPreset() {
        MetaProgression meta = MetaProgression.getInstance();
        switch (META_PRESET) {
            case FRESH_SAVE -> meta.applyDevOverride(0, 0, 0, 0, 0);
            case MID_PROGRESSION -> meta.applyDevOverride(2, 3, 2, 1, 1);
            case ACT4_TARGET -> meta.applyDevOverride(3, 4, 2, 1, 1);
            case MAXED_SAVE -> meta.applyDevOverride(4, 5, 2, 2, 2);
            case SAVED_FILE -> meta.load();
        }
    }

    public static boolean isDevJumpActive() {
        return START_LEVEL >= 1 && !(START_LEVEL == 1 && START_SCREEN == StartScreenTarget.BOSS_RELIC);
    }

    public static void applyJump(Player player, EncounterLogic encounter) {
        PlayerClass resolvedClass = TEST_CLASS;
        TestBuild resolvedBuild = TEST_BUILD;

        if (resolvedClass == null) {
            resolvedClass = switch (resolvedBuild) {
                case POISON -> PlayerClass.VENOMANCER;
                case SHIELD_BASH -> PlayerClass.IRON_VANGUARD;
                case WIND_DODGE -> PlayerClass.PHANTOM_DANCER;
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

        int targetLevel = (START_SCREEN == StartScreenTarget.PATH_CHOICE && START_LEVEL > 1)
                ? START_LEVEL - 1
                : START_LEVEL;

        while (encounter.getLevel() < targetLevel) {
            encounter.lvlIncrease();
        }
        if (FORCE_ELITE || targetLevel % 4 == 2) {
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
            player.increaseMaxHealth(GameBalance.BOSS_EVO_HP_BONUS * completedActs);
            player.increaseBaseEnergy(Math.min(2, completedActs));
            player.increaseMaxDodge(8 * completedActs);
            player.increaseBaseDodge(6 * completedActs);
            player.learnDodgeBoost();
            player.gainGold(45 * completedActs);

            // Realistiska Boss-reliker från tidigare akter (max 1 av varje)
            player.claimBossRelic("ARMOR");
            player.increaseBaseArmor(1);
        }
        if (completedActs >= 2) {
            player.claimBossRelic("ARMOR_PEN");
            player.increaseArmorPenetration(1);
        }
        if (completedActs >= 3) {
            player.claimBossRelic("DODGE");
            player.increaseBaseDodge(GameBalance.BOSS_RELIC_DODGE_BONUS);
            player.increaseMaxDodge(GameBalance.BOSS_RELIC_DODGE_BONUS);
            player.increasePermanentCritChance(GameBalance.BOSS_RELIC_CRIT_BONUS);
        }

        if (act == 2) {
            player.addUniqueItem(ItemType.CHAINMAIL);
            player.addItem(ItemType.MEDIUM_HEALINGPOTION);
        } else if (act == 3) {
            player.addUniqueItem(ItemType.CHAINMAIL);
            player.addUniqueItem(ItemType.PIERCING_FANG);
            player.addItem(ItemType.MEDIUM_HEALINGPOTION);
        } else if (act >= 4) {
            player.addUniqueItem(ItemType.CHAINMAIL);
            player.addUniqueItem(ItemType.PIERCING_FANG);
            player.addUniqueItem(ItemType.RING_OF_REGEN);
            player.addItem(ItemType.LARGE_HEALINGPOTION);
        }

        applyBuildDeck(player, act, resolvedBuild);
        player.getDeck().shuffleDeck();
    }

    private static void applyBuildDeck(Player player, int act, TestBuild build) {
        switch (build) {
            case POISON -> {
                player.getDeck().addCard(CardType.POISON_1);
                player.getDeck().addCard(CardType.ATTACK_3);
                player.getDeck().addCard(CardType.BLOCK_3);
                player.getDeck().addCard(CardType.UTILITY_DRAW_1);
                if (act >= 2) {
                    player.getDeck().addCard(CardType.POISON_2);
                    player.getDeck().addCard(CardType.ELITE_LIONFISH);
                }
                if (act >= 3) {
                    player.getDeck().addCard(CardType.POISON_DARTS_1);
                    player.getDeck().addCard(CardType.UTILITY_VENOMVEINS_2);
                    player.getDeck().addCard(CardType.UTILITY_ENERGY_1);
                }
                if (act >= 4) {
                    player.getDeck().addCard(CardType.POISON_DARTS_2);
                    player.getDeck().addCard(CardType.POISON_CATALYST);
                    player.getDeck().addCard(CardType.ELITE_ARCH_MECHANIC_VENOM_PLUS);
                }
            }
            case SHIELD_BASH -> {
                player.getDeck().addCard(CardType.UTILITY_SHIELD_BASH_1);
                player.getDeck().addCard(CardType.ARMOR_1);
                player.getDeck().addCard(CardType.BLOCK_3);
                player.getDeck().addCard(CardType.ATTACK_3);
                if (act >= 2) {
                    player.getDeck().addCard(CardType.ARMOR_2);
                    player.getDeck().addCard(CardType.ELITE_SABRE_TOOTH_BASTION);
                }
                if (act >= 3) {
                    player.getDeck().addCard(CardType.UTILITY_SHIELD_BASH_2);
                    player.getDeck().addCard(CardType.UTILITY_FORTIFY_2);
                    player.getDeck().addCard(CardType.UTILITY_ENERGY_1);
                }
                if (act >= 4) {
                    player.getDeck().addCard(CardType.ARMOR_3);
                    player.getDeck().addCard(CardType.BLOCK_5);
                    player.getDeck().addCard(CardType.ELITE_ARCH_MECHANIC_PLUS);
                }
            }
            case WIND_DODGE -> {
                player.getDeck().addCard(CardType.DODGE_STEP_1);
                player.getDeck().addCard(CardType.UTILITY_DODGE_DRAW_1);
                player.getDeck().addCard(CardType.COMBO_3);
                if (act >= 2) {
                    player.getDeck().addCard(CardType.UTILITY_UPWIND_2);
                    player.getDeck().addCard(CardType.ELITE_LIONFISH_TEMPEST);
                }
                if (act >= 3) {
                    player.getDeck().addCard(CardType.UTILITY_WIND_STRIKE_2);
                    player.getDeck().addCard(CardType.DODGE_STEP_2);
                    player.getDeck().addCard(CardType.UTILITY_ENERGY_1);
                }
                if (act >= 4) {
                    player.getDeck().addCard(CardType.UTILITY_ZEPHYR_DANCE);
                    player.getDeck().addCard(CardType.COMBO_4);
                    player.getDeck().addCard(CardType.ELITE_NEBULA_MANTIS_TEMPEST_PLUS);
                }
            }
            default -> {}
        }
    }
}

