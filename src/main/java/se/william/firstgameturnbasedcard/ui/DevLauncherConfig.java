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
        RANDOM,       // Slumpar en av de 4 arketyperna varje testkörning
        POISON,       // Venom Blade, Toxic Fangs, Poison Darts, Venom Burst & Lionfish Spine
        SHIELD_BASH,  // Chitin Plating, Iron Carapace, Block & Shield Bash / Reckless Assault
        WIND_DODGE,   // Wind Cloak, Shadow Step, Phantom Veil & Wind Strike / Gale Tempest
        TEMPO_COMBO   // Energy, Draw, Combo & Elite-kort
    }
    public static void applyMetaPreset() {
        MetaProgression meta = MetaProgression.getInstance();
        switch (META_PRESET) {
            case FRESH_SAVE -> meta.applyDevOverride(0, 0, 0, 0, 0);
            case MID_PROGRESSION -> meta.applyDevOverride(2, 1, 1, 1, 1);
            case MAXED_SAVE -> meta.applyDevOverride(4, 4, 2, 1, 3);
            case SAVED_FILE -> meta.load();
        }
    }

    public static final MetaPreset META_PRESET = MetaPreset.SAVED_FILE;
    public static final int START_LEVEL = 0;
    public static final StartScreenTarget START_SCREEN = StartScreenTarget.COMBAT;
    public static final TestBuild TEST_BUILD = TestBuild.RANDOM;

    public static final boolean REALISTIC_ACT_GEAR = true;

    public static boolean isDevJumpActive() {
        return START_LEVEL >= 1 && !(START_LEVEL == 1 && START_SCREEN == StartScreenTarget.BOSS_RELIC);
    }

    public static void applyJump(Player player, EncounterLogic encounter) {
        if (player.getPlayerClass() == null) {
            PlayerClass defaultClass = switch (TEST_BUILD) {
                case POISON -> PlayerClass.VENOMANCER;
                case SHIELD_BASH -> PlayerClass.IRON_VANGUARD;
                case WIND_DODGE -> PlayerClass.PHANTOM_DANCER;
                default -> PlayerClass.values()[ThreadLocalRandom.current().nextInt(PlayerClass.values().length)];
            };
            player.setPlayerClass(PlayerClass.IRON_VANGUARD);
        }

        int targetLevel = (START_SCREEN == StartScreenTarget.PATH_CHOICE && START_LEVEL > 1)
                ? START_LEVEL - 1
                : START_LEVEL;

        while (encounter.getLevel() < targetLevel) {
            encounter.lvlIncrease();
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

        TestBuild chosenBuild = (TEST_BUILD == TestBuild.RANDOM)
                ? switch (ThreadLocalRandom.current().nextInt(4)) {
            case 0 -> TestBuild.POISON;
            case 1 -> TestBuild.SHIELD_BASH;
            case 2 -> TestBuild.WIND_DODGE;
            default -> TestBuild.TEMPO_COMBO;
        }
                : TEST_BUILD;

        if (completedActs >= 1) {
            player.increaseMaxHealth(5 * completedActs);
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
            player.addItem(ItemType.DRAGON_SCALE);
            player.addItem(ItemType.MEDIUM_HEALINGPOTION);
            player.addItem(ItemType.ENERGY_STIM);
        } else if (act >= 4) {
            player.addItem(ItemType.CHAINMAIL);
            player.addItem(ItemType.DRAGON_SCALE);
            player.addItem(ItemType.LARGE_HEALINGPOTION);
            player.addItem(ItemType.ADRENALINE_VIAL);
        }

        applyBuildDeck(player, act, chosenBuild);
        player.getDeck().shuffleDeck();
    }

    private static void applyBuildDeck(Player player, int act, TestBuild build) {
        switch (build) {
            case POISON -> {
                player.getDeck().addCard(CardType.POISON_1);
                player.getDeck().addCard(CardType.ELITE_LIONFISH);
                player.getDeck().addCard(CardType.UTILITY_DRAW_1);
                if (act >= 2) {
                    player.getDeck().addCard(CardType.POISON_2);
                    player.getDeck().addCard(CardType.BLOCK_3);
                }
                if (act >= 3) {
                    player.getDeck().addCard(CardType.POISON_DARTS_1);
                    player.getDeck().addCard(CardType.ELITE_LIONFISH_PLUS);
                }
                if (act >= 4) {
                    player.getDeck().addCard(CardType.POISON_CATALYST);
                    player.getDeck().addCard(CardType.BLOCK_4);
                }
            }
            case SHIELD_BASH -> {
                player.increaseBaseArmor(1);
                player.getDeck().addCard(CardType.UTILITY_SHIELD_BASH_1);
                player.getDeck().addCard(CardType.ARMOR_1);
                player.getDeck().addCard(CardType.BLOCK_3);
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
            case WIND_DODGE -> {
                player.getDeck().addCard(CardType.UTILITY_UPWIND_1);
                player.getDeck().addCard(CardType.UTILITY_WIND_STRIKE_1);
                player.getDeck().addCard(CardType.UTILITY_DRAW_1);
                if (act >= 2) {
                    player.getDeck().addCard(CardType.UTILITY_UPWIND_2);
                    player.getDeck().addCard(CardType.ELITE_SABRE_TOOTH);
                }
                if (act >= 3) {
                    player.getDeck().addCard(CardType.UTILITY_WIND_STRIKE_2);
                    player.getDeck().addCard(CardType.UTILITY_ENERGY_1);
                }
                if (act >= 4) {
                    player.getDeck().addCard(CardType.UTILITY_UPWIND_2);
                    player.getDeck().addCard(CardType.ELITE_NEBULA_MANTIS_PLUS);
                }
            }
            case TEMPO_COMBO -> {
                player.gainDodge(10);
                player.getDeck().addCard(CardType.UTILITY_UPWIND_1);
                player.getDeck().addCard(CardType.UTILITY_ENERGY_1);
                player.getDeck().addCard(CardType.COMBO_3);
                if (act >= 2) {
                    player.getDeck().addCard(CardType.ATTACK_3);
                    player.getDeck().addCard(CardType.ELITE_SABRE_TOOTH);
                }
                if (act >= 3) {
                    player.getDeck().addCard(CardType.UTILITY_UPWIND_2);
                    player.getDeck().addCard(CardType.COMBO_4);
                }
                if (act >= 4) {
                    player.getDeck().addCard(CardType.ATTACK_5);
                    player.getDeck().addCard(CardType.ELITE_NEBULA_MANTIS_PLUS);
                }
            }
        }
    }
}
