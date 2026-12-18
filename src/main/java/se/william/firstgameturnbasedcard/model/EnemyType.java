package se.william.firstgameturnbasedcard.model;

public enum EnemyType {
    // Act 1 (Minion-pool: Razor crab [Tank] eller Moray [Striker])
    RAZOR_CRAB("Razor crab", 2, 3, 12, 1, 2, 1, 1, false, 0.0),      // Tank: 12 HP, 1 Armor, 2 Block, låg skada (2-3)
    MORAY("Moray", 3, 5, 9, 0, 0, 1, 1, false, 0.15),               // Striker: 9 HP, inget försvar, högre skada (3-5) + gift
    LIONFISH("Lionfish", 4, 6, 14, 0, 2, 2, 1, false, 0.25),        // Elite/Stark i Act 1
    GIANT_OCTOPUS("Giant octopus", 5, 8, 28, 1, 0, 4, 1, true, 0.15), // Boss (sänkt från 6-9 till 5-8 dmg, +4 HP)

    // Act 2 (Minion-pool: Wild boar [Tank] eller Wolf [Striker])
    BOAR("Wild boar", 4, 6, 20, 2, 0, 2, 2, false, 0.0),            // Tank: 20 HP, 2 Armor, måttlig skada (4-6)
    WOLF("Wolf", 6, 8, 14, 0, 1, 2, 2, false, 0.0),                 // Striker: 14 HP, högre skada (6-8)
    SABRE_TOOTH("Sabre tooth", 6, 9, 20, 0, 3, 3, 2, false, 0.0),   // Höjd till CP 3 så den blir tydlig Elite i Act 2
    ALPHA_BEAR("Enraged bear", 8, 11, 38, 2, 0, 5, 2, true, 0.0),   // Boss (sänkt från 9-13 till 8-11 dmg, +4 HP)

    // Act 3 (Minion-pool: Ogre [Tank] eller Mountain yeti [Striker])
    OGRE("Ogre", 6, 8, 26, 2, 2, 3, 3, false, 0.0),                 // Tank: 26 HP, 2 Armor, 2 Block, lägre skada (6-8)
    MOUNTAIN_YETI("Mountain yeti", 9, 12, 20, 0, 3, 3, 3, false, 0.0), // Striker: 20 HP, 0 Armor, hög skada (9-12)
    OGRE_CHIEF("Ogre chief", 8, 12, 28, 3, 5, 4, 3, false, 0.0),    // Elite i Act 3 (CP 4)
    WARRIOR_MONK("Warrior monk", 10, 14, 44, 3, 6, 6, 3, true, 0.20), // Boss (sänkt från 12-16 till 10-14 dmg, +6 HP)

    // Act 4 (Minion-pool: Star pangolin [Tank] eller Astral octopus [Striker/Control])
    STAR_PANGOLIN("Star pangolin", 7, 10, 28, 4, 0, 4, 4, false, 0.0), // Tank: 28 HP, 4 Armor, lägre skada (7-10)
    ASTRAL_OCTOPUS("Astral octopus", 10, 13, 24, 1, 6, 4, 4, false, 0.30), // Sänkt till CP 4 så Act 4 har 2 minion-alternativ!
    NEBULA_MANTIS("Nebula mantis", 14, 19, 32, 1, 3, 5, 4, false, 0.15), // Elite i Act 4 (CP 5)
    STARFIRE_DRAGON("Starfire dragon", 14, 19, 62, 4, 8, 7, 4, true, 0.25); // Boss (sänkt från 17-23 till 14-19 dmg, +7 HP)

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

