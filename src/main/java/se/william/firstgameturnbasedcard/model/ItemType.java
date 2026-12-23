package se.william.firstgameturnbasedcard.model;

public enum ItemType {
    // Potions (helar HP + renar 3 Poison)
    SMALL_HEALINGPOTION("Small healing potion", 12, 10, ItemCategory.POTION),
    MEDIUM_HEALINGPOTION("Medium healing potion", 20, 16, ItemCategory.POTION),
    LARGE_HEALINGPOTION("Large healing potion", 30, 24, ItemCategory.POTION),

    // Energy & Tempo
    ENERGY_STIM("Small energy stim", 12, 2, ItemCategory.ENERGY),
    ADRENALINE_VIAL("Adrenaline vial", 28, 4, ItemCategory.ENERGY),

    // Dodge & Block
    SMOKE_BOMB("Smoke bomb", 18, 15, ItemCategory.DODGE, 3),
    AEGIS_FLASK("Aegis flask", 16, 15, ItemCategory.BLOCK),

    // Armor & Unika Passiva Reliker
    IRON_JUICE("Iron juice", 22, 3, ItemCategory.ARMOR, 3),
    RING_OF_REGEN("Ring of regeneration", 26, 1, ItemCategory.REGEN_GEAR, 1, true),
    CHAINMAIL("Chainmail", 38, 1, ItemCategory.BASE_ARMOR, 1, true),
    DRAGON_SCALE("Dragon scale", 58, 2, ItemCategory.BASE_ARMOR, 1, true),
    WIND_CLOAK("Wind cloak", 38, 5, ItemCategory.DODGE_GEAR, 1, true),
    PIERCING_FANG("Piercing fang", 32, 1, ItemCategory.ARMOR_PEN_GEAR, 1 ,true);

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
        BASE_ARMOR,
        ARMOR_PEN_GEAR,
        DODGE_GEAR,
        REGEN_GEAR,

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
            case POTION -> "Restore " + effectPower + " HP & cure up to " + GameBalance.POTION_POISON_CLEANSE + " Poison";
            case ENERGY -> "+" + effectPower + " Energy" + (duration > 1 ? " (" + duration + " turns)" : "");
            case DODGE -> "+" + effectPower + "% Combat Dodge" + (duration > 1 ? " (" + duration + " turns)" : "");
            case ARMOR -> "+" + effectPower + " Armor" + (duration > 1 ? " (" + duration + " turns)" : "");
            case BASE_ARMOR -> "+" + effectPower + " Permanent Base Armor";
            case ARMOR_PEN_GEAR -> "+" + effectPower + " Permanent Armor Penetration (ignores enemy Armor, min 0)";
            case DODGE_GEAR -> "+" + effectPower + "% Base Dodge & +" + effectPower + "% Max Dodge Cap";
            case BLOCK -> "+" + effectPower + " Block";
            case REGEN_GEAR -> "Heal +" + effectPower + " HP at the start of your first " + GameBalance.RING_OF_REGEN_TURNS + " turns each battle";
        };
    }

    public boolean isUnique() { return unique; }
    public String getItemName() { return itemName; }
    public int getItemCost() { return itemCost; }
    public int getEffectPower() { return effectPower; }
    public ItemCategory getCategory() { return category; }
    public int getDuration() { return duration; }
}
