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
    POISON_DARTS_1("Poison darts", 3, 3, 0, CardTier.TIER_2, CardCategory.UTILITY,"Throw 3 poison darts at random targets (max 2 per enemy)");
    //Later cards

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


}
