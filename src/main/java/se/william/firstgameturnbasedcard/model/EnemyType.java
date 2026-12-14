package se.william.firstgameturnbasedcard.model;

import java.util.Random;

public enum EnemyType {
    GOAT("Goat", 2, 14, 0,1),
    WOLF("Wolf", 3, 12, 0,1),
    FARMER("Farmer", 5, 12, 0,2),
    FIGHTER("Fighter", 7, 15, 0,3),
    OGRE("Ogre", 10, 22, 0,4),
    OGRE_CHIEF("OgreChief", 12, 28, 0,5);

    private final String name;
    private final int damage;
    private final int maxHp;
    private final int cp;//combatPower
    private int block;

    EnemyType(String name, int damage, int maxHp, int block, int cp) {
        this.name = name;
        this.damage = damage;
        this.maxHp = maxHp;
        this.cp = cp;
        this.block = block;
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

    public int getBlock() {
        return block;
    }

}

