package se.william.firstgameturnbasedcard.model;

public enum EnemyType {
    // Act 1
    RAZOR_CRAB("Razor crab", 2, 3, 10, 1, 1, 1, 1, false, 0.0),
    MORAY("Moray", 2, 4, 12, 0, 0, 1, 1, false, 0.10), // Kan nu använda gift!
    LIONFISH("Lionfish", 4, 6, 12, 0, 2, 2, 1, false, 0.25),
    GIANT_OCTOPUS("Giant octopus", 6, 9, 24, 1, 0, 4, 1, true, 0.15),

    // Act 2
    BOAR("Wild boar", 4, 6, 18, 2, 0, 2, 2, false, 0.0),
    WOLF("Wolf", 5, 7, 15, 0, 2, 2, 2, false, 0.0),
    SABRE_TOOTH("Sabre tooth", 6, 9, 18, 0, 3, 2, 2, false, 0.0),
    ALPHA_BEAR("Enraged bear", 9, 13, 34, 2, 0, 5, 2, true, 0.0),

    // Act 3
    OGRE("Ogre", 7, 10, 22, 2, 0, 3, 3, false, 0.0),
    OGRE_CHIEF("Ogre chief", 8, 12, 26, 3, 5, 4, 3, false, 0.0),
    MOUNTAIN_YETI("Mountain yeti", 11, 15, 30, 0, 5, 3, 3, false, 0.0),
    WARRIOR_MONK("Warrior monk", 12, 16, 38, 3, 6, 6, 3, true, 0.20),

    // Act 4
    STAR_PANGOLIN("Star pangolin", 8, 12, 26, 5, 0, 4, 4, false, 0.0),
    ASTRAL_OCTOPUS("Astral octopus", 11, 15, 30, 1, 8, 5, 4, false, 0.30),
    NEBULA_MANTIS("Nebula mantis", 15, 21, 28, 1, 3, 5, 4, false, 0.15),
    STARFIRE_DRAGON("Starfire dragon", 17, 23, 55, 4, 8, 7, 4, true, 0.25);

    private final String name;
    private final int minDamage;
    private final int maxDamage;
    private final int maxHp;
    private final int armor;
    private final int block;
    private final int cp;
    private final int act;
    private final boolean isBoss;
    private final double poisonResistance;

    EnemyType(String name, int minDamage, int maxDamage, int maxHp, int armor, int block, int cp, int act, boolean isBoss, double poisonResistance) {
        this.name = name;
        this.minDamage = minDamage;
        this.maxDamage = maxDamage;
        this.maxHp = maxHp;
        this.armor = armor;
        this.block = block;
        this.cp = cp;
        this.act = act;
        this.isBoss = isBoss;
        this.poisonResistance = poisonResistance;
    }

    public String getName() { return name; }
    public int getMinDamage() { return minDamage; }
    public int getMaxDamage() { return maxDamage; }
    public int getDamage() { return (minDamage + maxDamage) / 2; } // Bakåtkompatibel
    public int getMaxHp() { return maxHp; }
    public int getCp() { return cp; }
    public int getArmor() { return armor; }
    public int getBlock() { return block; }
    public int getAct() { return act; }
    public boolean isBoss() { return isBoss; }
    public double getPoisonResistance() { return poisonResistance; }
}

