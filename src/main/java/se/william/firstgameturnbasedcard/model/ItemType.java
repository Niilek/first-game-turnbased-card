package se.william.firstgameturnbasedcard.model;

public enum ItemType {
    SMALL_HEALINGPOTION("Small healing potion", 15, 10, ItemCategory.POTION),
    MEDIUM_HEALINGPOTION("Medium healing potion", 20, 15, ItemCategory.POTION),
    LARGE_HEALINGPOTION("Large healing potion", 25, 20, ItemCategory.POTION),
    ENERGY_STIM("Small energy stim", 20, 2, ItemCategory.ENERGY),
    SMOKE_BOMB("Small Smoke bomb", 25, 15, ItemCategory.DODGE);

    private final String itemName;
    private final int itemCost;
    private final int effectPower;
    private final ItemCategory category;

    public enum ItemCategory {
        POTION,
        ENERGY,
        DODGE;
    }

    ItemType(String itemName, int itemCost, int effectPower, ItemCategory category) {
        this.itemName = itemName;
        this.itemCost = itemCost;
        this.effectPower = effectPower;
        this.category = category;
    }

    //Alla getters
    public String getItemName() {return itemName;}

    public int getItemCost() {return itemCost;}

    public int getEffectPower() {return effectPower;}

    public ItemCategory getCategory() {return category;}
}
