package se.william.firstgameturnbasedcard.model;

public enum ItemType {
    SMALL_HEALINGPOTION("Small healing potion", 15, 10, ItemCategory.POTION),
    MEDIUM_HEALINGPOTION("Medium healing potion", 20, 15, ItemCategory.POTION),
    LARGE_HEALINGPOTION("Large healing potion", 25, 20, ItemCategory.POTION),
    //Energy
    ENERGY_STIM("Small energy stim", 20, 2, ItemCategory.ENERGY),
    //Dodge
    SMOKE_BOMB("Small Smoke bomb", 25, 15, ItemCategory.DODGE,3),
    //Armor
    IRON_JUICE("Iron juice", 35, 3, ItemCategory.ARMOR,3),
    CHAINMAIL("Chainmail", 45, 2, ItemCategory.BASE_ARMOR, 1, true);

    private final String itemName;
    private final int itemCost;
    private final int effectPower;
    private final ItemCategory category;
    private int duration;
    private final boolean unique;

    public enum ItemCategory {
        POTION,
        ENERGY,
        DODGE,
        ARMOR,
        BASE_ARMOR;
    }

    ItemType(String itemName, int itemCost, int effectPower, ItemCategory category) {
        this(itemName, itemCost, effectPower, category, 1, false);
    }

    ItemType(String itemName, int itemCost, int effectPower, ItemCategory category, int duration) {
        this(itemName, itemCost, effectPower, category, duration, false);
    }

    ItemType(String itemName, int itemCost, int effectPower, ItemCategory category, int duration, boolean unique) {
        this.itemName = itemName;
        this.itemCost = itemCost;
        this.effectPower = effectPower;
        this.category = category;
        this.duration = duration;
        this.unique = unique;
    }

    public boolean isUnique() {return unique;}


    //Alla getters
    public String getItemName() {return itemName;}

    public int getItemCost() {return itemCost;}

    public int getEffectPower() {return effectPower;}

    public ItemCategory getCategory() {return category;}

    public int getDuration() {return duration;}
}
