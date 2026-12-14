package se.william.firstgameturnbasedcard.model;

public enum CardType {

    //Starter cards
    QUICK_ATTACK("Quick blows", 1, 3, 0, CardTier.STARTER, CardCategory.ATTACK),
    MEDIUM_ATTACK("Solid blows", 2, 5, 0, CardTier.STARTER, CardCategory.ATTACK),
    QUICK_BLOCK("Quick block", 1, 0, 3, CardTier.STARTER, CardCategory.BLOCK),
    MEDIUM_BLOCK("Solid block", 2, 0, 5, CardTier.STARTER, CardCategory.BLOCK),
    QUICK_COMBO("Quick combo", 1, 2, 2, CardTier.STARTER, CardCategory.COMBO),
    MEDIUM_COMBO("Solid combo", 2, 3, 3, CardTier.STARTER, CardCategory.COMBO),
    //Early cards
    HEAVY_ATTACK("Heavy blows", 3, 7, 0, CardTier.EARLY, CardCategory.ATTACK),
    HEAVY_BLOCK("Heavy block", 3, 0, 7, CardTier.EARLY, CardCategory.BLOCK),
    HEAVY_COMBO("Heavy combo", 3, 4, 4, CardTier.EARLY, CardCategory.COMBO);
    //Mid cards

    //Later cards
    private final String cardName;
    private final int energyCost;
    private final int damage;
    private final int block;
    private final CardCategory category;
    private final CardTier tier;

    CardType(String cardName, int energyCost, int damage, int block, CardTier tier, CardCategory category) {
        this.cardName = cardName;
        this.energyCost = energyCost;
        this.damage = damage;
        this.block = block;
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

    //Card category
    public enum CardCategory {
        ATTACK("\u001B[38;5;167m"), // Korall-röd
        BLOCK("\u001B[34m"),        // Blå
        COMBO("\u001B[35m");        //lila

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
        STARTER,
        EARLY,
        MID,
        Late;
    }


}
