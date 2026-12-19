package se.william.firstgameturnbasedcard.model;

public enum ItemType {
    // Potions (lite dyrare för bättre ekonomi-balans)
    SMALL_HEALINGPOTION("Small healing potion", 20, 10, ItemCategory.POTION),
    MEDIUM_HEALINGPOTION("Medium healing potion", 30, 16, ItemCategory.POTION),
    LARGE_HEALINGPOTION("Large healing potion", 42, 24, ItemCategory.POTION),

    // Energy & Tempo
    ENERGY_STIM("Small energy stim", 25, 2, ItemCategory.ENERGY),
    ADRENALINE_VIAL("Adrenaline vial", 40, 4, ItemCategory.ENERGY),

    // Dodge & Block (perfekt synergi med Shield Bash!)
    SMOKE_BOMB("Smoke bomb", 30, 15, ItemCategory.DODGE, 3),
    AEGIS_FLASK("Aegis flask", 28, 12, ItemCategory.BLOCK),

    // Armor (Chainmail sänkt till +1 Base Armor för bättre Act 2-balans, ny dyrare relik)
    IRON_JUICE("Iron juice", 35, 3, ItemCategory.ARMOR, 3),
    CHAINMAIL("Chainmail", 45, 1, ItemCategory.BASE_ARMOR, 1, true),
    DRAGON_SCALE("Dragon scale", 75, 2, ItemCategory.BASE_ARMOR, 1, true);

    private final String itemName;
    private final int itemCost;
    private final int effectPower;
    private final ItemCategory category;
    private final int duration;
    private final boolean unique;

    public enum ItemCategory {
        POTION,
        ENERGY,
        DODGE,
        BLOCK,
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
    public String getDescription() {
        return switch (category) {
            case POTION -> "Restore " + effectPower + " HP & cure up to 3 Poison";
            case ENERGY -> "+" + effectPower + " Energy" + (duration > 1 ? " (" + duration + " turns)" : "");
            case DODGE -> "+" + effectPower + "% Dodge" + (duration > 1 ? " (" + duration + " turns)" : "");
            case ARMOR -> "+" + effectPower + " Armor" + (duration > 1 ? " (" + duration + " turns)" : "");
            case BASE_ARMOR -> "+" + effectPower + " Permanent Base Armor";
            case BLOCK -> "+" + effectPower + " Block";
        };
    }

    public boolean isUnique() { return unique; }
    public String getItemName() { return itemName; }
    public int getItemCost() { return itemCost; }
    public int getEffectPower() { return effectPower; }
    public ItemCategory getCategory() { return category; }
    public int getDuration() { return duration; }
}
