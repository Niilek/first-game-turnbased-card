package se.william.firstgameturnbasedcard.model;

public enum CardType {

    //Starter cards
    UTILITY_DRAW("Tactical draw", 1, 0, 0, CardTier.STARTER, CardCategory.UTILITY,"Draw 3 cards"),
    UTILITY_ENERGY("Espresso shot", 0, 0, 0, CardTier.STARTER, CardCategory.UTILITY,"Energy +1"),
    ATTACK_1("Quick blows", 1, 3, 0, CardTier.STARTER, CardCategory.ATTACK),
    ATTACK_2("Solid blows", 2, 5, 0, CardTier.STARTER, CardCategory.ATTACK),
    BLOCK_1("Quick block", 1, 0, 3, CardTier.STARTER, CardCategory.BLOCK),
    BLOCK_2("Solid block", 2, 0, 5, CardTier.STARTER, CardCategory.BLOCK),
    COMBO_1("Quick combo", 1, 2, 1, CardTier.STARTER, CardCategory.COMBO),
    COMBO_2("Solid combo", 2, 3, 2, CardTier.STARTER, CardCategory.COMBO),
    //Early cards
    UTILITY_DRAW_1("Masterful draw", 1, 0, 0, CardTier.TIER_1, CardCategory.UTILITY,"Draw 4 cards"),
    UTILITY_ENERGY_1("Adrenaline rush", 0, 0, 0, CardTier.TIER_1, CardCategory.UTILITY,"Energy +2"),
    UTILITY_SHIELD_BASH_1("Shield bash", 0, 0, 0, CardTier.TIER_1, CardCategory.UTILITY_TARGET,"Damage = Armor + block (Consumes block)"),
    POISON_1("Venom Blade", 2, 4, 0, CardTier.TIER_1, CardCategory.POISON),
    ATTACK_3("Heavy blows", 3, 7, 0, CardTier.TIER_1, CardCategory.ATTACK),
    BLOCK_3("Heavy block", 3, 0, 7, CardTier.TIER_1, CardCategory.BLOCK),
    COMBO_3("Heavy combo", 3, 4, 3, CardTier.TIER_1, CardCategory.COMBO),

    //Mid cards
    UTILITY_DRAW_2("Deep draw", 1, 0, 0, CardTier.TIER_2, CardCategory.UTILITY,"Draw 5 cards"),
    UTILITY_SHIELD_BASH_2("Reckless assault", 0, 0, 0, CardTier.TIER_2, CardCategory.UTILITY_TARGET,"Consume block to deal amount + armor + 3 dmg"),
    POISON_DARTS_1("Poison darts", 3, 3, 0, CardTier.TIER_2, CardCategory.UTILITY,"Throw 3 poison darts at random targets (max 2 per enemy)"),
    ATTACK_4("Crushing strike", 3, 11, 0, CardTier.TIER_2, CardCategory.ATTACK),
    BLOCK_4("Fortress wall", 3, 0, 11, CardTier.TIER_2, CardCategory.BLOCK),
    COMBO_4("Apex assault", 3, 6, 6, CardTier.TIER_2, CardCategory.COMBO),

    //Later cards
    ATTACK_5("Cosmic annihilation", 4, 18, 0, CardTier.TIER_3, CardCategory.ATTACK),
    BLOCK_5("Aegis barrier", 4, 0, 18, CardTier.TIER_3, CardCategory.BLOCK),
    COMBO_5("Transcendent fury", 4, 10, 10, CardTier.TIER_3, CardCategory.COMBO);


    private final String cardName;
    private final int energyCost;
    private final int damage;
    private final int block;
    private final String description;
    private final CardCategory category;
    private final CardTier tier;

    CardType(String cardName, int energyCost, int damage, int block, CardTier tier, CardCategory category) {
        this(cardName, energyCost, damage, block, tier, category, "");
    }

    CardType(String cardName, int energyCost, int damage, int block, CardTier tier, CardCategory category, String description) {
        this.cardName = cardName;
        this.energyCost = energyCost;
        this.damage = damage;
        this.block = block;
        this.description = description;
        this.category = category;
        this.tier = tier;
    }

    //All getters
    public String getCardName() {return cardName;}

    public int getEnergyCost() {return energyCost;}

    public int getDamage() {return damage;}

    public int getBlock() {return block;}

    public CardCategory getCategory() {return category;}

    public CardTier getTier() {return tier;}

    public String getDescription() {return description;}

    //Card category
    public enum CardCategory {
        ATTACK("\u001B[38;5;167m"), //Coral-red
        BLOCK("\u001B[34m"),        //Blue
        COMBO("\u001B[35m"),        //Purple
        POISON("\u001B[96m"),       //Cyan
        UTILITY("\u001B[93m"),      //Green
        UTILITY_TARGET("\u001B[93m");      //Green
        public static final String RESET = "\u001B[0m";
        private final String color;

        CardCategory(String color) {this.color = color;}

        //All getters cardCategory
        public String getColor() {
            return color;
        }
    }

    //Card tier
    public enum CardTier {
        STARTER(0),
        TIER_1(1),
        TIER_2(2),
        TIER_3(3);

        private int tierLevel;

        CardTier(int tierLevel) {
            this.tierLevel = tierLevel;
        }

        public int getTierLevel() {
            return tierLevel;
        }
    }


    public boolean requiresTarget() {
        return damage > 0 || this.category == CardCategory.UTILITY_TARGET;
    }

    public CardType getUpgradedCard() {
        return switch (this) {
            case ATTACK_1 -> ATTACK_2;
            case ATTACK_2 -> ATTACK_3;
            case ATTACK_3 -> ATTACK_4;
            case ATTACK_4 -> ATTACK_5;
            case BLOCK_1 -> BLOCK_2;
            case BLOCK_2 -> BLOCK_3;
            case BLOCK_3 -> BLOCK_4;
            case BLOCK_4 -> BLOCK_5;
            case COMBO_1 -> COMBO_2;
            case COMBO_2 -> COMBO_3;
            case COMBO_3 -> COMBO_4;
            case COMBO_4 -> COMBO_5;
            case UTILITY_DRAW -> UTILITY_DRAW_1;
            case UTILITY_DRAW_1 -> UTILITY_DRAW_2;
            case UTILITY_ENERGY -> UTILITY_ENERGY_1;
            case UTILITY_SHIELD_BASH_1 -> UTILITY_SHIELD_BASH_2;
            case POISON_1 -> POISON_DARTS_1;
            default -> null;
        };
    }


    public boolean canUpgrade() {
        return getUpgradedCard() != null;
    }

}
