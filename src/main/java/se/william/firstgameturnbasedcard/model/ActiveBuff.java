package se.william.firstgameturnbasedcard.model;

public class ActiveBuff {
    private final ItemType.ItemCategory type;
    private int power;
    private int turnsRemaining;

    public ActiveBuff(ItemType.ItemCategory type, int power, int turnsRemaining) {
        this.type = type;
        this.power = power;
        this.turnsRemaining = turnsRemaining;
    }

    public void tickDown() {
        if (turnsRemaining > 0) {
            turnsRemaining--;
        }
    }

    public boolean isExpired() {
        return turnsRemaining <= 0;
    }

    public void stackWith(int extraPower, int extraTurns, int maxStoredDuration, int maxCap) {
        this.power = Math.max(this.power, extraPower);
        this.turnsRemaining = Math.min(maxStoredDuration, this.turnsRemaining + extraTurns);
    }

    public ItemType.ItemCategory getType() {
        return type;
    }

    public int getPower() {
        return power;
    }

    public int getTurnsRemaining() {
        return turnsRemaining;
    }
}
