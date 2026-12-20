package se.william.firstgameturnbasedcard.ui;

import se.william.firstgameturnbasedcard.model.CardType;
import se.william.firstgameturnbasedcard.model.EncounterLogic;
import se.william.firstgameturnbasedcard.model.ItemType;
import se.william.firstgameturnbasedcard.model.Player;

import java.util.concurrent.ThreadLocalRandom;

public class DevLauncherConfig {

    public enum TestBuild {
        RANDOM,       // Slumpar en av de 3 arktyperna varje testkörning
        POISON,       // Venom Blade, Toxic Fangs, Poison Darts, Venom Burst & Lionfish Spine
        SHIELD_BASH,  // Armor, Heavy/Fortress Block, Shield Bash / Reckless Assault
        TEMPO_COMBO   // Dodge, Draw, Energy, Combo & Elite-kort
    }

    // =========================================================================
    // ÄNDRA ENDAST DESSA TVÅ RADER NÄR DU VILL TESTA EN SPECIFIK AKT / BUILD!
    //
    //  0 = Normal startskärm (VIKTIGT: Sätt till 0 innan du bygger för itch.io!)
    //  1 = Act 1: Deep Ocean (Start)        |  4 = Act 1 Boss (Anglerfish)
    //  5 = Act 2: Ancient Forest (Start)    |  8 = Act 2 Boss (Ankylosaurus)
    //  9 = Act 3: Ancient Ruins (Start)     | 12 = Act 3 Boss (Solar Archon)
    // 13 = Act 4: Cosmic Nebula (Start)     | 16 = Act 4 Boss (Starfire Dragon)
    // =========================================================================
    public static final int START_LEVEL = 0;
    public static final TestBuild TEST_BUILD = TestBuild.RANDOM;

    // Sätt till true för att få realistisk akt-skalad styrka & kortlek vid teststart
    public static final boolean REALISTIC_ACT_GEAR = true;

    public static boolean isDevJumpActive() {
        return START_LEVEL > 1;
    }

    public static void applyJump(Player player, EncounterLogic encounter) {
        while (encounter.getLevel() < START_LEVEL) {
            encounter.lvlIncrease();
        }
        if (!REALISTIC_ACT_GEAR || START_LEVEL <= 1) {
            return;
        }

        int act = encounter.getCurrentAct(); // 1..4
        int completedActs = act - 1;         // 0 vid Act 1, 1 vid Act 2, 2 vid Act 3, 3 vid Act 4

        TestBuild chosenBuild = (TEST_BUILD == TestBuild.RANDOM)
                ? switch (ThreadLocalRandom.current().nextInt(3)) {
            case 0 -> TestBuild.POISON;
            case 1 -> TestBuild.SHIELD_BASH;
            default -> TestBuild.TEMPO_COMBO;
        }
                : TEST_BUILD;

        // 1. Realistisk progression per avklarad akt (motsvarar Boss Relics, Dodge Cash-Ins & Shop)
        if (completedActs >= 1) {
            player.increaseMaxHealth(10 * completedActs);
            player.increaseBaseEnergy(Math.min(2, completedActs)); // +1 Energy i Act 2, +2 i Act 3–4
            player.increaseMaxDodge(15 * completedActs);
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

        // 2. Lägg till akt-anpassade kort för vald/slumpad arktyp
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
                player.getDeck().addCard(CardType.BLOCK_3);
                player.getDeck().addCard(CardType.UTILITY_ENERGY_1);
                if (act >= 2) {
                    player.getDeck().addCard(CardType.BLOCK_3);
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
            case TEMPO_COMBO -> {
                player.gainDodge(10);
                player.getDeck().addCard(CardType.UTILITY_DODGE_1);
                player.getDeck().addCard(CardType.UTILITY_ENERGY_1);
                player.getDeck().addCard(CardType.COMBO_3);
                if (act >= 2) {
                    player.getDeck().addCard(CardType.ATTACK_3);
                    player.getDeck().addCard(CardType.ELITE_SABRE_TOOTH);
                }
                if (act >= 3) {
                    player.getDeck().addCard(CardType.UTILITY_DODGE_2);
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
