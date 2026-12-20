package se.william.firstgameturnbasedcard.model;

public enum EnemyType {
    // ==========================================
    // STANDARD CAMPAIGN (ACT 1–4)
    // ==========================================

    // Act 1 — Deep Ocean
    RAZOR_CRAB("Razor crab", 2, 3, 12, 1, 2, 1, Biome.OCEAN, false, false, 0.0),
    MORAY("Moray", 3, 5, 9, 0, 0, 1, Biome.OCEAN, false, false, 0.15),
    LIONFISH("Lionfish", 4, 6, 14, 0, 2, 2, Biome.OCEAN, true, false, 0.25),
    ANGLERFISH("Anglerfish", 5, 8, 28, 1, 0, 4, Biome.OCEAN, false, true, 0.15),

    // Act 2 — Ancient Forest
    ENRAGED_BEAR("Primal bear", 4, 6, 18, 2, 2, 2, Biome.FOREST, false, false, 0.0),
    VELOCIRAPTOR("Velociraptor", 6, 8, 14, 0, 0, 2, Biome.FOREST, false, false, 0.0),
    SABRE_TOOTH("Sabre tooth", 6, 9, 22, 1, 3, 3, Biome.FOREST, true, false, 0.15),
    ANKYLOSAURUS("Ankylosaurus", 6, 11, 42, 2, 6, 5, Biome.FOREST, false, true, 0.35),

    // Act 3 — Clockwork Forge (Standard Main Act 3)
    CLOCKWORK_SCARAB("Clockwork scarab", 6, 8, 25, 3, 2, 3, Biome.FORGE, false, false, 0.40),
    BRASS_SENTINEL("Brass sentinel", 8, 11, 22, 1, 4, 3, Biome.FORGE, false, false, 0.40),
    ARCH_MECHANIC("Arch mechanic", 8, 12, 28, 2, 5, 4, Biome.FORGE, true, false, 0.40),
    FORGE_COLOSSUS("Forge colossus", 10, 14, 54, 4, 6, 6, Biome.FORGE, false, true, 0.50),

    // Act 4 — Cosmic Nebula (Space)
    STAR_PANGOLIN("Star pangolin", 7, 10, 28, 4, 0, 4, Biome.SPACE, false, false, 0.2),
    ASTRAL_OCTOPUS("Astral octopus", 10, 13, 24, 1, 6, 4, Biome.SPACE, false, false, 0.30),
    NEBULA_MANTIS("Nebula mantis", 14, 19, 32, 1, 3, 5, Biome.SPACE, true, false, 0.15),
    STARFIRE_DRAGON("Starfire dragon", 14, 19, 62, 4, 8, 7, Biome.SPACE, false, true, 0.45),

    // ==========================================
    // ALTERNATIVE BIOMES (STEG 2 — SPARADE)
    // ==========================================

    // Alternative Act 3 — Ancient Ruins (Temple)
    TEMPLE_GOLEM("Temple golem", 6, 8, 26, 2, 2, 3, Biome.TEMPLE, false, false, 0.50),
    TEMPLE_BASILISK("Temple basilisk", 9, 12, 20, 0, 2, 3, Biome.TEMPLE, false, false, 0.20),
    RELIC_SENTINEL("Relic sentinel", 8, 12, 28, 3, 5, 4, Biome.TEMPLE, true, false, 0.30),
    SOLAR_ARCHON("Solar archon", 10, 14, 44, 3, 6, 6, Biome.TEMPLE, false, true, 0.25),

    // Alternative Act 3 — Frozen Peaks (Mountain)
    OGRE("Ogre", 6, 8, 26, 2, 2, 3, Biome.MOUNTAIN, false, false, 0.0),
    MOUNTAIN_YETI("Mountain yeti", 9, 12, 20, 0, 3, 3, Biome.MOUNTAIN, false, false, 0.0),
    OGRE_CHIEF("Ogre chief", 8, 12, 28, 3, 5, 4, Biome.MOUNTAIN, true, false, 0.0),
    WARRIOR_MONK("Warrior monk", 10, 14, 44, 3, 6, 6, Biome.MOUNTAIN, false, true, 0.20);

    private final String name;
    private final int minDamage;
    private final int maxDamage;
    private final int maxHp;
    private final int armor;
    private final int block;
    private final int cp;
    private final Biome biome;
    private final boolean isElite;
    private final boolean isBoss;
    private final double poisonResistance;

    EnemyType(String name, int minDamage, int maxDamage, int maxHp, int armor, int block, int cp,
              Biome biome, boolean isElite, boolean isBoss, double poisonResistance) {
        this.name = name;
        this.minDamage = minDamage;
        this.maxDamage = maxDamage;
        this.maxHp = maxHp;
        this.armor = armor;
        this.block = block;
        this.cp = cp;
        this.biome = biome;
        this.isElite = isElite;
        this.isBoss = isBoss;
        this.poisonResistance = poisonResistance;
    }

    public String getName() { return name; }
    public int getMinDamage() { return minDamage; }
    public int getMaxDamage() { return maxDamage; }
    public int getDamage() { return (minDamage + maxDamage) / 2; }
    public int getMaxHp() { return maxHp; }
    public int getCp() { return cp; }
    public int getArmor() { return armor; }
    public int getBlock() { return block; }
    public Biome getBiome() { return biome; }
    public int getAct() { return biome.getDefaultActTier(); }
    public boolean isElite() { return isElite; }
    public boolean isBoss() { return isBoss; }
    public double getPoisonResistance() { return poisonResistance; }
}
