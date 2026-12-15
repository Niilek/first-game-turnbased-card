package se.william.firstgameturnbasedcard.model;

public class ActiveBuff {
    private final ItemType.ItemCategory type;
    private final int power;
    private int turnsRemaining;

    public ActiveBuff(ItemType.ItemCategory type, int power, int duration) {
        this.type = type;
        this.power = power;
        this.turnsRemaining = duration;
    }

    public void tickDown() {
        turnsRemaining--;
    }

    public boolean isExpired() {
        return turnsRemaining <= 0;
    }

    public ItemType.ItemCategory getType() { return type; }
    public int getPower() { return power; }
    public int getTurnsRemaining() { return turnsRemaining; }
}
