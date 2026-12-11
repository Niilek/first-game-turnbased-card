package se.william.firstgameturnbasedcard.model;

public enum CardType {

    QUICK_ATTACK("quick attack", 1, 3, 0),
    MEDIUM_ATTACK("medium attack", 2, 5, 0),
    HEAVY_ATTACK("heavy attack", 3, 7, 0),

    QUICK_BLOCK("quick block", 1, 0, 3),
    MEDIUM_BLOCK("medium block", 2, 0, 5),
    HEAVY_BLOCK("heavy block", 3, 0, 7),

    QUICK_COMBO("quick combo", 1, 2, 2),
    MEDIUM_COMBO("medium combo", 2, 3, 3),
    HEAVY_COMBO("heavy combo", 3, 4, 4);

    private final String cardName;
    private final int energyCost;
    private final int damage;
    private final int block;

    CardType(String cardName, int energyCost, int damage, int block) {
        this.cardName = cardName;
        this.energyCost = energyCost;
        this.damage = damage;
        this.block = block;
    }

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
}
