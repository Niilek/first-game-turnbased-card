package se.william.firstgameturnbasedcard.model;

public enum ItemType {
    SMALL_HEALINGPOTION("Small healing potion", 10, 10, ItemCategory.POTION),
    MEDIUM_HEALINGPOTION("Medium healing potion", 15, 15, ItemCategory.POTION),
    LARGE_HEALINGPOTION("Large healing potion", 20, 20, ItemCategory.POTION);

    private final String itemName;
    private final int itemCost;
    private final int healingPower;
    private final ItemCategory category;

    public enum ItemCategory {
        POTION;
    }

    ItemType(String itemName, int itemCost, int healingPower, ItemCategory category) {
        this.itemName = itemName;
        this.itemCost = itemCost;
        this.healingPower = healingPower;
        this.category = category;
    }

    //Alla getters
    public String getItemName() {
        return itemName;
    }

    public int getItemCost() {
        return itemCost;
    }

    public ItemCategory getCategory() {
        return category;
    }

    public int getHealingPower() {
        return healingPower;
    }
}
