package se.william.firstgameturnbasedcard.model;

public enum EnemyType {
    // ==========================================
    // STANDARD CAMPAIGN (ACT 1–4)
    // ==========================================

    // Act 1 — Deep Ocean
    RAZOR_CRAB("Razor crab", 2, 4, 13, 1, 2, 1, Biome.OCEAN, false, false, false, 0.0),
    MORAY("Moray", 3, 5, 10, 0, 0, 1, Biome.OCEAN, false, false, false, 0.15),
    ELECTRIC_EEL("Electric eel", 4, 5, 14, 0, 0, 2, Biome.OCEAN, false, false, false, 0.0),
    LIONFISH("Lionfish", 4, 6, 26, 1, 4, 2, Biome.OCEAN, true, false, false, 0.25),
    ANGLERFISH("Anglerfish", 5, 8, 34, 1, 0, 4, Biome.OCEAN, false, true, false, 0.15),

    // Anglerfish Fas 2 — Spawnade djuphavsfiender (dyker ej upp i vanliga strider)
    ABYSSAL_JELLY("Abyssal jelly", 3, 5, 13, 0, 1, 1, Biome.OCEAN, false, false, true, 0.25),
    LUMINOUS_MINNOW("Luminous minnow", 4, 5, 9, 0, 0, 1, Biome.OCEAN, false, false, true, 0.0),

    // Act 2 — Ancient Forest
    ENRAGED_BEAR("Primal bear", 4, 7, 28, 1, 2, 2, Biome.FOREST, false, false, false, 0.25),
    VELOCIRAPTOR("Velociraptor", 6, 8, 16, 0, 0, 2, Biome.FOREST, false, false, false, 0.0),
    VENOM_VIPER("Venom viper", 4, 6, 15, 0, 0, 2, Biome.FOREST, false, false, false, 0.20),
    SABRE_TOOTH("Sabre tooth", 6, 9, 35, 1, 4, 3, Biome.FOREST, true, false, false, 0.15),
    ANKYLOSAURUS("Ankylosaurus", 6, 11, 48, 2, 6, 5, Biome.FOREST, false, true, false, 0.30),

    // Ankylosaurus Fas 2 — Spawnade skogsfiender (dyker ej upp i vanliga strider)
    THORNBACK_BEETLE("Thornback beetle", 3, 4, 20, 1, 2, 1, Biome.FOREST, false, false, true, 0.15),
    SPORE_PUFF("Spore puff", 2, 3, 12, 0, 0, 1, Biome.FOREST, false, false, false, 0.25),

    // Act 3 — Clockwork Forge (Standard Main Act 3)
    CLOCKWORK_SCARAB("Clockwork scarab", 8, 12, 30, 2, 2, 2, Biome.FORGE, false, false, false, 0.35),
    BRASS_SENTINEL("Brass sentinel", 9, 13, 32, 1, 4, 3, Biome.FORGE, false, false, false, 0.35),
    STEAM_HOUND("Steam hound", 7, 10, 21, 0, 0, 1, Biome.FORGE, false, false, false, 0.25),
    ARCH_MECHANIC("Arch mechanic", 9, 13, 44, 2, 5, 4, Biome.FORGE, true, false, false, 0.35),
    FORGE_COLOSSUS("Forge colossus", 12, 16, 80, 3, 6, 6, Biome.FORGE, false, true, false, 0.45),

    // Act 4 — Cosmic Nebula (Space)
    STAR_PANGOLIN("Star pangolin", 9, 12, 40, 4, 0, 4, Biome.SPACE, false, false, false, 0.20),
    ASTRAL_OCTOPUS("Astral octopus", 12, 15, 35, 1, 6, 4, Biome.SPACE, false, false, false, 0.25),
    VOID_STALKER("Void stalker", 11, 15, 33, 0, 2, 2, Biome.SPACE, false, false, false, 0.25),
    NEBULA_MANTIS("Nebula mantis", 16, 22, 58, 1, 4, 5, Biome.SPACE, true, false, false, 0.15),
    STARFIRE_DRAGON("Starfire dragon", 17, 22, 96, 3, 8, 7, Biome.SPACE, false, true, false, 0.40),
    // Starfire Dragon Fas 2 — Astral Rift (Portaler & spawnade fiender)
    ASTRAL_PORTAL("Astral portal", 0, 0, 20, 0, 0, 0, Biome.SPACE, false, false, true, 1.0),
    STAR_WISP("Star wisp", 5, 7, 16, 0, 0, 1, Biome.SPACE, false, false, false, 0.25),


    // ==========================================
    // ALTERNATIVE BIOMES (STEG 2 — SPARADE)
    // ==========================================

    // Alternative Act 3 — Ancient Ruins (Temple)
    TEMPLE_GOLEM("Temple golem", 6, 8, 26, 2, 2, 3, Biome.TEMPLE, false, false, false, 0.40),
    TEMPLE_BASILISK("Temple basilisk", 9, 12, 20, 0, 2, 3, Biome.TEMPLE, false, false, false, 0.20),
    RELIC_SENTINEL("Relic sentinel", 8, 12, 36, 3, 5, 4, Biome.TEMPLE, true, false, false, 0.30),
    SOLAR_ARCHON("Solar archon", 10, 14, 56, 3, 6, 6, Biome.TEMPLE, false, true, false, 0.25),

    // Alternative Act 3 — Frozen Peaks (Mountain)
    OGRE("Ogre", 6, 8, 26, 2, 2, 3, Biome.MOUNTAIN, false, false, false, 0.0),
    MOUNTAIN_YETI("Mountain yeti", 9, 12, 20, 0, 3, 3, Biome.MOUNTAIN, false, false, false, 0.0),
    OGRE_CHIEF("Ogre chief", 8, 12, 36, 3, 5, 4, Biome.MOUNTAIN, true, false, false, 0.0),
    WARRIOR_MONK("Warrior monk", 10, 14, 56, 3, 6, 6, Biome.MOUNTAIN, false, true, false, 0.20);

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
    private final boolean spawnOnly;
    private final double poisonResistance;

    EnemyType(String name, int minDamage, int maxDamage, int maxHp, int armor, int block, int cp,
              Biome biome, boolean isElite, boolean isBoss, boolean spawnOnly, double poisonResistance) {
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
        this.spawnOnly = spawnOnly;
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
    public boolean isSpawnOnly() { return spawnOnly; }
    public double getPoisonResistance() { return poisonResistance; }
}