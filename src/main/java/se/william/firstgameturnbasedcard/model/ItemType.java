package se.william.firstgameturnbasedcard.model;

public enum ItemType {
    SMALL_HEALINGPOTION("Small healing potion", 10);

    private final String itemName;
    private final int itemCost;

    ItemType(String itemName, int itemCost) {
        this.itemName = itemName;
        this.itemCost = itemCost;
    }

    public String getItemName() {
        return itemName;
    }

    public int getItemCost() {
        return itemCost;
    }
}
