package se.william.firstgameturnbasedcard.model;

import java.util.Random;

public enum EnemyType {
    //Act1
    RAZOR_CRAB("Razor crab", 2, 10, 1, 1, 1, 1),
    MORAY("Moray", 3, 12, 0, 1, 1),
    LIONFISH("Lionfish", 5, 12, 0, 2, 2, 1, 0.25),
    GIANT_OCTOPUS("Giant octopus", 7, 24, 1, 0, 4, 1, true, 0.15),
    //Act2
    BOAR("Wild boar", 5, 18, 2, 0, 2, 2),
    WOLF("Wolf", 6, 15, 0, 2, 2),
    SABRE_TOOTH("Sabre tooth", 7, 18, 0, 3, 2),
    ALPHA_BEAR("Enraged bear", 11, 34, 2, 0, 5, 2, true, 0.0),
    //Act3
    OGRE("Ogre", 8, 22, 2, 0, 3, 3),
    OGRE_CHIEF("Ogre chief", 10, 26, 3, 5, 4, 3),
    MOUNTAIN_YETI("Mountain yeti", 13, 30, 0, 5, 3),
    WARRIOR_MONK("Warrior monk", 14, 38, 3, 6, 6, 3, true, 0.2),
    //Act4
    STAR_PANGOLIN("Star pangolin", 10, 26, 5, 0, 4, 4),
    ASTRAL_OCTOPUS("Astral octopus", 13, 30, 1, 8, 5, 4, 0.30),
    NEBULA_MANTIS("Nebula mantis", 18, 28, 1, 3, 5, 4, 0.15),
    STARFIRE_DRAGON("Starfire dragon", 20, 55, 4, 8, 7, 4, true, 0.25);

    private final String name;
    private final int damage;
    private final int maxHp;
    private final int cp;//combatPower
    private final int armor;
    private final int block;
    private final int act;
    private boolean isBoss;
    private final double poisonResistance;

    //Without special resistances and boss type
    EnemyType(String name, int damage, int maxHp, int block, int cp, int act) {
        this(name, damage, maxHp, 0, block, cp, act, false, 0.0);
    }

    //without poison Res
    EnemyType(String name, int damage, int maxHp, int armor, int block, int cp, int act) {
        this(name, damage, maxHp, armor, block, cp, act, false, 0.0);
    }

    //without poison Res
    EnemyType(String name, int damage, int maxHp, int armor, int block, int cp, int act, double poisonResistance) {
        this(name, damage, maxHp, armor, block, cp, act, false, poisonResistance);
    }

    //Boss check
    EnemyType(String name, int damage, int maxHp, int armor, int block, int cp, int act, boolean isBoss, double poisonResistance) {
        this.name = name;
        this.damage = damage;
        this.maxHp = maxHp;
        this.cp = cp;
        this.armor = armor;
        this.block = block;
        this.act = act;
        this.isBoss = isBoss;
        this.poisonResistance = poisonResistance;
    }

    //All getters
    public String getName() {return name;}

    public int getDamage() {return damage;}

    public int getMaxHp() {return maxHp;}

    public int getCp() {return cp;}

    public int getArmor() {return armor;}

    public int getBlock() {return block;}

    public int getAct() {return act;}

    public boolean isBoss() {return isBoss;}

    public double getPoisonResistance() {return poisonResistance;}
}

