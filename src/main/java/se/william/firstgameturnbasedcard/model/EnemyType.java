package se.william.firstgameturnbasedcard.model;

public enum EnemyType {
    GOAT("Goat", 4, 14, 1),
    WOLF("Wolf", 5, 12, 1),
    FARMER("Farmer", 7, 12, 2),
    FIGHTER("Fighter", 9, 15, 3),
    OGRE("Ogre", 12, 22, 4),
    OGRE_CHIEF("OgreChief", 14, 28, 5);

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
