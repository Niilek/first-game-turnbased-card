package se.william.firstgameturnbasedcard.model;

public enum EnemyType {
    // Act 1 (Minion-pool: Razor crab [Tank] eller Moray [Striker])
    RAZOR_CRAB("Razor crab", 2, 3, 12, 1, 2, 1, 1, false, 0.0),      // Tank: 12 HP, 1 Armor, 2 Block, låg skada (2-3)
    MORAY("Moray", 3, 5, 9, 0, 0, 1, 1, false, 0.15),               // Striker: 9 HP, inget försvar, högre skada (3-5) + gift
    LIONFISH("Lionfish", 4, 6, 14, 0, 2, 2, 1, false, 0.25),        // Elite/Stark i Act 1
    ANGLERFISH("Anglerfish", 5, 8, 28, 1, 0, 4, 1, true, 0.15), // Boss (sänkt från 6-9 till 5-8 dmg, +4 HP)

    // Act 2 (Minion-pool: Enraged bear [Tank] eller Wolf [Striker])
    ENRAGED_BEAR("Primal bear", 4, 6, 18, 2, 2, 2, 2, false, 0.0),   // Tank: 18 HP, 2 Armor, 2 Block, lägre skada (4-6)
    VELOCIRAPTOR("Velociraptor", 6, 8, 14, 0, 0, 2, 2, false, 0.0),  // Striker: 14 HP, inget försvar, högre skada (6-8)
    SABRE_TOOTH("Sabre tooth", 6, 9, 22, 1, 3, 3, 2, false, 0.15),    // Elite i Act 2 (CP 3)
    ANKYLOSAURUS("Ankylosaurus", 6, 11, 36, 2, 6, 5, 2, true, 0.25),  // Boss i Act 2 (CP 5)

    /** Act 3 (Minion-pool: Ogre [Tank] eller Mountain yeti [Striker])
     OGRE("Ogre", 6, 8, 26, 2, 2, 3, 3, false, 0.0),                 // Tank: 26 HP, 2 Armor, 2 Block, lägre skada (6-8)
     MOUNTAIN_YETI("Mountain yeti", 9, 12, 20, 0, 3, 3, 3, false, 0.0), // Striker: 20 HP, 0 Armor, hög skada (9-12)
     OGRE_CHIEF("Ogre chief", 8, 12, 28, 3, 5, 4, 3, false, 0.0),    // Elite i Act 3 (CP 4)
     WARRIOR_MONK("Warrior monk", 10, 14, 44, 3, 6, 6, 3, true, 0.20), // Boss (sänkt från 12-16 till 10-14 dmg, +6 HP)
     */
    // Act 3 (Minion-pool: Stone golem [Tank] eller Temple basilisk [Striker])
    TEMPLE_GOLEM("Temple golem", 6, 8, 26, 2, 2, 3, 3, false, 0.50),            // Tank: 26 HP, 2 Armor, 2 Block, 50% Poison Res
    TEMPLE_BASILISK("Temple basilisk", 9, 12, 20, 0, 2, 3, 3, false, 0.20),   // Striker: 20 HP, hög skada (9-12) + gift
    RELIC_SENTINEL("Relic sentinel", 8, 12, 28, 3, 5, 4, 3, false, 0.30),     // Elite i Act 3 (CP 4)
    SOLAR_ARCHON("Solar archon", 10, 14, 44, 3, 6, 6, 3, true, 0.25),         // Boss i Act 3 (CP 6)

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

    public String getName() {return name;}

    public int getMinDamage() {return minDamage;}

    public int getMaxDamage() {return maxDamage;}

    public int getDamage() {return (minDamage + maxDamage) / 2;} // Bakåtkompatibel

    public int getMaxHp() {return maxHp;}

    public int getCp() {return cp;}

    public int getArmor() {return armor;}

    public int getBlock() {return block;}

    public int getAct() {return act;}

    public boolean isBoss() {return isBoss;}

    public boolean isElite() {return this == LIONFISH || this == SABRE_TOOTH || this == RELIC_SENTINEL || this == NEBULA_MANTIS;}

    public double getPoisonResistance() {return poisonResistance;}
}

