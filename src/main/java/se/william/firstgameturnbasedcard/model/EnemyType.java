package se.william.firstgameturnbasedcard.model;

import java.util.Random;

public enum EnemyType {
    //Act1
    RAZOR_CRAB("Razor crab", 2, 14, 2, 1, 1),
    MORAY("Moray", 3, 12, 0, 1, 1),
    LIONFISH("Lionfish", 5, 12, 0, 2, 1),
    GIANT_OCTOPUS("Giant octopus", 7, 24, 0, 4, 1, true),
    //Act2
    BOAR("Wild boar", 4, 18, 2, 2, 2),
    WOLF("Wolf", 5, 15, 0, 2, 2),
    SABRE_TOOTH("Sabre tooth", 7, 18, 0, 3, 2),
    ALPHA_BEAR("Enraged bear", 9, 34, 2, 5, 2, true),
    //Act3
    OGRE("Ogre", 8, 22, 0, 3, 3),
    OGRE_CHIEF("Ogre chief", 10, 26, 2, 4, 3),
    MOUNTAIN_YETI("Mountain yeti", 12, 30, 0, 5, 3),
    WARRIOR_MONK("Warrior monk", 13, 38, 4, 6, 3, true);
    //Act4

    private final String name;
    private final int damage;
    private final int maxHp;
    private final int cp;//combatPower
    private int block;
    private int act;
    private boolean isBoss;

    EnemyType(String name, int damage, int maxHp, int block, int cp, int act) {
        this(name, damage, maxHp, block, cp, act, false);
    }

    EnemyType(String name, int damage, int maxHp, int block, int cp, int act, boolean isBoss) {
        this.name = name;
        this.damage = damage;
        this.maxHp = maxHp;
        this.cp = cp;
        this.block = block;
        this.act = act;
        this.isBoss = isBoss;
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

    public int getAct() {return act;}

    public boolean isBoss() {return isBoss;}
}

