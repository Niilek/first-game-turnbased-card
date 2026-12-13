package se.william.firstgameturnbasedcard.model;

public enum CardType {

    QUICK_ATTACK("quick attack", 1, 3, 0, CardCategory.ATTACK),
    MEDIUM_ATTACK("medium attack", 2, 5, 0, CardCategory.ATTACK),
    HEAVY_ATTACK("heavy attack", 3, 7, 0, CardCategory.ATTACK),

    QUICK_BLOCK("quick block", 1, 0, 3, CardCategory.BLOCK),
    MEDIUM_BLOCK("medium block", 2, 0, 5, CardCategory.BLOCK),
    HEAVY_BLOCK("heavy block", 3, 0, 7, CardCategory.BLOCK),

    QUICK_COMBO("quick combo", 1, 2, 2, CardCategory.COMBO),
    MEDIUM_COMBO("medium combo", 2, 3, 3, CardCategory.COMBO),
    HEAVY_COMBO("heavy combo", 3, 4, 4, CardCategory.COMBO);

    private final String cardName;
    private final int energyCost;
    private final int damage;
    private final int block;
    private final CardCategory category;

    CardType(String cardName, int energyCost, int damage, int block, CardCategory category) {
        this.cardName = cardName;
        this.energyCost = energyCost;
        this.damage = damage;
        this.block = block;
        this.category = category;
    }

    //Card category
    public enum CardCategory {
        ATTACK("\u001B[38;5;167m"), // Korall-röd
        BLOCK("\u001B[34m"),        // Blå
        COMBO("\u001B[35m"),        //lila
        //Colors to use
        GREEN("\u001B[92m"),
        PUPLE("\u001B[35m"),
        CYAN("\u001B[96m");

        public static final String RESET = "\u001B[0m";
        private final String color;

        CardCategory(String color) {
            this.color = color;
        }

        //All getters cardCategory
        public String getColor() {
            return color;
        }
    }

    //All getters CardType
    public String getCardName() {
        return cardName;
    }

    public int getEnergyCost() {
        return energyCost;
    }

    public int getDamage() {
        return damage;
    }

    public int getBlock() {
        return block;
    }

    public CardCategory getCategory() {
        return category;
    }


}
