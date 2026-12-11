package se.william.firstgameturnbasedcard.model;

public enum EnemyType {
    WOLF("Wolf", 7, 12, 1),
    GOAT("Goat", 7, 12, 1),
    FARMER("Farmer", 7, 12, 2),
    SOLDIER("Soldier", 7, 12, 3);

    private final String name;
    private final int damage;
    private final int maxHp;
    private final int cp;//combatPower

    EnemyType(String name, int damage, int maxHp, int cp) {
        this.name = name;
        this.damage = damage;
        this.maxHp = maxHp;
        this.cp = cp;
    }
    //All getters
    public String getName() {
        return name;
    }

    public int getDamage() {
        return damage;
    }

    public int getMaxHp() {
        return maxHp;
    }

    public int getCp() {
        return cp;
    }
}
