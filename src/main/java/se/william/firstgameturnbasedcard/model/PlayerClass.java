package se.william.firstgameturnbasedcard.model;

import java.util.List;

public enum PlayerClass {
    IRON_VANGUARD(
            "Iron Vanguard",
            "Armor & Shield Bash",
            "#7dcfff",
            "Stack permanent Armor and heavy Block, then shatter enemy defenses with Shield Bash.",
            List.of(CardType.UTILITY_FORTIFY_1, CardType.UTILITY_SHIELD_BASH_1)
    ),
    PHANTOM_DANCER(
            "Phantom Dancer",
            "Dodge, Crit & Wind Strike",
            "#bb9af7",
            "Weave Combat Dodge, Crit, and Wind Charges to unleash weakening Wind Strikes.",
            List.of(CardType.UTILITY_UPWIND_1, CardType.UTILITY_WIND_STRIKE_1)
    ),
    VENOMANCER(
            "Venomancer",
            "Venom & Toxic Siphon",
            "#9ece6a",
            "Build Venom Charges and spread lethal Poison while Toxic Siphon turns enemy venom into Block.",
            List.of(CardType.UTILITY_VENOMVEINS_1, CardType.POISON_JAB_1)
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
        return List.of(values());
    }

    public List<CardType> getStartingClassCards() {
        return switch (this) {
            case IRON_VANGUARD -> List.of(CardType.UTILITY_FORTIFY_1, CardType.UTILITY_SHIELD_BASH_1);
            case PHANTOM_DANCER -> List.of(CardType.UTILITY_UPWIND_1, CardType.UTILITY_WIND_STRIKE_1);
            case VENOMANCER -> List.of(CardType.UTILITY_VENOMVEINS_1, CardType.POISON_JAB_1);
        };
    }

    public String getClassName() { return className; }
    public String getSubtitle() { return subtitle; }
    public String getAccentColor() { return accentColor; }
    public String getDescription() { return description; }
    public List<CardType> getStartingCards() { return startingCards; }
}
