package se.william.firstgameturnbasedcard.model;

import java.util.List;
import java.util.Random;

public final class NarrativeManager {

    private static final Random RAND = new Random();

    private NarrativeManager() {}

    public static String getShopkeeperLine(Player player, int currentAct, int currentLevel) {
        // 1. Reagera på spelarens ekonomiska eller fysiska läge (hög prioritet)
        if (player.getGold() >= 75) {
            return pickRandom(List.of(
                    "\"Heavy pockets slow you down in the dark... Spend it before the abyss claims it.\"",
                    "\"The dead rarely spend their gold, Traveler. My finest steel is right here.\"",
                    "\"Hoarding coin won't stop a claw to the throat. Invest in survival!\""
            ));
        }

        if (player.getHp() <= (player.getMaxHealth() * 0.40)) {
            return pickRandom(List.of(
                    "\"You're bleeding on my floorboards... Take a tonic before you step back out.\"",
                    "\"One bad blow and your journey ends here. Patch those wounds first.\"",
                    "\"Pale as a drowned sailor. Drink something red before facing what's next.\""
            ));
        }

        // 2. Taktiska varningar inför Boss-noder (var 4:e level i en akt)
        boolean isBeforeBoss = (currentLevel % 4 == 0);
        if (isBeforeBoss) {
            return switch (currentAct) {
                case 1 -> "\"The abyssal lantern flickers ahead... The Anglerfish strikes harder if venom runs in your veins.\"";
                case 2 -> "\"Heavy footsteps shake the roots ahead. Break the Ankylosaurus's guard early, or suffer its crushing blow.\"";
                case 3 -> "\"Steam vents roar in the core chamber. The Forge Colossus shrugs off poison and strikes in twin slams.\"";
                default -> "\"The stars themselves burn at the summit. Prepare for relentless multi-strikes and cosmic fire.\"";
            };
        }

        // 3. Biotop-specifika ledtrådar & stämning
        return switch (currentAct) {
            case 1 -> pickRandom(List.of(
                    "\"Things down here hunt in packs and lace their spines with toxin. Keep your guard up.\"",
                    "\"Fast currents favor quick feet. Dodge well, and strike back like the tide.\"",
                    "\"A bloated deck drowns a traveler faster than deep water. Burn what you don't need.\""
            ));
            case 2 -> pickRandom(List.of(
                    "\"Predators stalk the canopy in pairs. Never leave your flank exposed for long.\"",
                    "\"Thick hides and sharper fangs await in the brush. True armor will save your skin.\"",
                    "\"Evolution favors the adaptable. Evolve your best techniques while you still can.\""
            ));
            case 3 -> pickRandom(List.of(
                    "\"Iron and brass don't bleed easily—poison barely slows these constructs down.\"",
                    "\"Shred their plating or smash through with heavy steel. Half-measures fail in the Forge.\"",
                    "\"The gears never stop turning here. Energy and tempo keep you ahead of the machines.\""
            ));
            default -> pickRandom(List.of(
                    "\"Beyond the atmosphere, every mistake echoes twice as loud.\"",
                    "\"Only perfected decks survive the astral plane. Refine your strategy to its sharpest edge.\"",
                    "\"You've come far from the deep ocean, Traveler. Don't falter at the threshold.\""
            ));
        };
    }

    private static String pickRandom(List<String> lines) {
        return lines.get(RAND.nextInt(lines.size()));
    }
}
