package se.william.firstgameturnbasedcard.ui;

import se.william.firstgameturnbasedcard.model.EncounterLogic;
import se.william.firstgameturnbasedcard.model.CardType;
import se.william.firstgameturnbasedcard.model.Player;

public class DevLauncherConfig {

    // =========================================================================
    // ÄNDRA ENDAST DENNA SIFFRA NÄR DU VILL TESTA EN SPECIFIK AKT ELLER BOSS!
    //
    //  0 = Normal startskärm (VIKTIGT: Sätt till 0 innan du bygger för itch.io!)
    //  1 = Act 1: Deep Ocean (Start)        |  4 = Act 1 Boss (Giant Octopus)
    //  5 = Act 2: Ancient Forest (Start)    |  8 = Act 2 Boss (Ankylosaurus)
    //  9 = Act 3: Ancient Ruins (Start)     | 12 = Act 3 Boss (Solar Archon)
    // 13 = Act 4: Cosmic Nebula (Start)     | 16 = Act 4 Boss (Starfire Dragon)
    // =========================================================================
    public static final int START_LEVEL = 12;

    // Sätt till true för att få starka testkort & 999 guld vid teststart
    public static final boolean GOD_MODE_TEST_GEAR = true;

    public static boolean isDevJumpActive() {
        return START_LEVEL > 0;
    }

    public static void applyJump(Player player, EncounterLogic encounter) {
        while (encounter.getLevel() < START_LEVEL) {
            encounter.lvlIncrease();
        }
        if (GOD_MODE_TEST_GEAR) {
            player.gainCredits(999);
            player.getDeck().addCard(CardType.ATTACK_5);
            player.getDeck().addCard(CardType.BLOCK_5);
            player.getDeck().shuffleDeck();
        }
    }
}
