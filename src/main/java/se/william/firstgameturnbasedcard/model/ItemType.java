package se.william.firstgameturnbasedcard.model;

public enum ItemType {
    SMALL_HEALINGPOTION("Small healing potion", 10, 15);

    private final String itemName;
    private final int itemCost;
    private final int healingPower;

    ItemType(String itemName, int itemCost, int healingPower) {
        this.itemName = itemName;
        this.itemCost = itemCost;
        this.healingPower = healingPower;
    }

    public String getItemName() {
        return itemName;
    }

    public int getItemCost() {
        return itemCost;
    }
}
