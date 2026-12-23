package se.william.firstgameturnbasedcard.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public enum PlayerClass {
    MISTWARDEN(
            "Mistwarden",
            "Sustain & Dodge Ramp",
            "#38bdf8",
            "Build passive Block and Dodge over time to free up energy for offense.",
            List.of(CardType.UTILITY_FORTIFY_1, CardType.UTILITY_UPWIND_1)
    ),
    IRON_VANGUARD(
            "Iron Vanguard",
            "Armor & Shield Bash",
            "#7dcfff",
            "Stack permanent battle Armor and shatter enemy defenses with Shield Bash.",
            List.of(CardType.ARMOR_1, CardType.UTILITY_SHIELD_BASH_1)
    ),
    PHANTOM_DANCER(
            "Phantom Dancer",
            "Dodge & Wind Strike",
            "#bb9af7",
            "Weave light Block with Combat Dodge to unleash weakening Wind Strikes.",
            List.of(CardType.DODGE_STEP_1, CardType.UTILITY_WIND_STRIKE_1)
    ),
    VENOMANCER(
            "Venomancer",
            "Pure Poison",
            "#9ece6a",
            "Stack lethal venom rapidly and seek Armor Shred to pierce armored foes.",
            List.of(CardType.POISON_1, CardType.POISON_JAB_1)
    ),
    CORROSIVE_BRUISER(
            "Corrosive Bruiser",
            "Armor Shred + Poison",
            "#e0af68",
            "Hybrid style: crack enemy Armor with Shield Bash so your Poison bites deep.",
            List.of(CardType.UTILITY_SHIELD_BASH_1, CardType.POISON_JAB_1)
    ),
    BASTION_STRIKER(
            "Bastion Striker",
            "Armor Block + Heavy Combo",
            "#f7768e",
            "Hybrid style: efficient armored defense paired with heavy two-way combos.",
            List.of(CardType.ARMOR_BRACE_1, CardType.COMBO_3)
    );

    private final String className;
    private final String subtitle;
    private final String accentColor;
    private final String description;
    private final List<CardType> startingCards;

    PlayerClass(String className, String subtitle, String accentColor, String description, List<CardType> startingCards) {
        this.className = className;
        this.subtitle = subtitle;
        this.accentColor = accentColor;
        this.description = description;
        this.startingCards = startingCards;
    }

    public static List<PlayerClass> offerRandomClasses(int amount) {
        List<PlayerClass> pool = new ArrayList<>(List.of(values()));
        Collections.shuffle(pool);
        return pool.subList(0, Math.min(amount, pool.size()));
    }

    public String getClassName() { return className; }
    public String getSubtitle() { return subtitle; }
    public String getAccentColor() { return accentColor; }
    public String getDescription() { return description; }
    public List<CardType> getStartingCards() { return startingCards; }
}
