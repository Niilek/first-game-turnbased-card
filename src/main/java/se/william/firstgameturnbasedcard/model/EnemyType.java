package se.william.firstgameturnbasedcard.model;

public enum EnemyType {
    // ==========================================
    // STANDARD CAMPAIGN (ACT 1–4)
    // ==========================================
    // Act 1 — Deep Ocean
    RAZOR_CRAB("Razor crab", 2, 4, 13, 1, 2, 1, Biome.OCEAN, EnemyRole.TANK, false, false, false, 0.0),
    MORAY("Moray", 3, 4, 10, 0, 0, 1, Biome.OCEAN, EnemyRole.POISONER, false, false, false, 0.15),
    REEF_SHARK("Reef shark", 3, 5, 18, 0, 0, 2, Biome.OCEAN, EnemyRole.BRUISER, false, false, false, 0.0),
    ELECTRIC_EEL("Electric eel", 3, 4, 12, 0, 0, 1, Biome.OCEAN, EnemyRole.SUPPORT, false, false, false, 0.0),
    LIONFISH("Lionfish", 4, 5, 34, 1, 4, 2, Biome.OCEAN, EnemyRole.SUPPORT, true, false, false, 0.25),
    ANGLERFISH("Anglerfish", 5, 8, 44, 1, 0, 4, Biome.OCEAN, EnemyRole.BRUISER, false, true, false, 0.15),
    // Anglerfish Fas 2 — Spawnade djuphavsfiender
    ABYSSAL_JELLY("Abyssal jelly", 3, 5, 13, 0, 1, 1, Biome.OCEAN, EnemyRole.POISONER, false, false, true, 0.25),
    LUMINOUS_MINNOW("Luminous minnow", 4, 5, 12, 0, 0, 1, Biome.OCEAN, EnemyRole.HUNTER, false, false, true, 0.0),

    // Act 2 — Ancient Forest
    ENRAGED_BEAR("Primal bear", 5, 8, 32, 1, 3, 2, Biome.FOREST, EnemyRole.TANK, false, false, false, 0.20),
    DIRE_BOAR("Dire boar", 6, 9, 26, 1, 0, 2, Biome.FOREST, EnemyRole.BRUISER, false, false, false, 0.10),
    VELOCIRAPTOR("Velociraptor", 7, 9, 19, 0, 0, 2, Biome.FOREST, EnemyRole.HUNTER, false, false, false, 0.0),
    VENOM_VIPER("Venom viper", 5, 7, 18, 0, 0, 2, Biome.FOREST, EnemyRole.POISONER, false, false, false, 0.15),
    MOSS_GOLEM("Moss golem", 8, 11, 38, 2, 3, 3, Biome.FOREST, EnemyRole.BRUISER, false, false, false, 0.15),
    THORNBACK_BEETLE("Thornback beetle", 5, 6, 26, 1, 3, 1, Biome.FOREST, EnemyRole.SUPPORT, false, false, false, 0.10),
    SPORE_PUFF("Spore puff", 3, 4, 14, 0, 0, 1, Biome.FOREST, EnemyRole.POISONER, false, false, false, 0.20),
    SABRE_TOOTH("Sabre tooth", 7, 10, 52, 1, 5, 3, Biome.FOREST, EnemyRole.HUNTER, true, false, false, 0.10),
    ANKYLOSAURUS("Ankylosaurus", 9, 14, 88, 2, 8, 5, Biome.FOREST, EnemyRole.TANK, false, true, false, 0.25),

    // Act 3 — Sunspire Metropolis
    SOLAR_TERRAPIN("Solar terrapin", 7, 10, 34, 2, 2, 2, Biome.METROPOLIS, EnemyRole.BRUISER, false, false, false, 0.25),
    MARBLE_AEGIS("Marble aegis", 10, 13, 38, 2, 6, 3, Biome.METROPOLIS, EnemyRole.TANK, false, false, false, 0.25),
    CRESTED_GRYPHON("Crested gryphon", 9, 12, 26, 0, 0, 1, Biome.METROPOLIS, EnemyRole.HUNTER, false, false, false, 0.20),
    SUNSTONE_SPHINX("Sunstone sphinx", 10, 14, 48, 2, 5, 3, Biome.METROPOLIS, EnemyRole.BRUISER, false, false, false, 0.25),
    TIDE_ORACLE("Tide oracle", 8, 11, 34, 1, 4, 2, Biome.METROPOLIS, EnemyRole.SUPPORT, false, false, false, 0.25),
    SOLAR_ARCHON("Solar archon", 11, 15, 68, 2, 6, 4, Biome.METROPOLIS, EnemyRole.SUPPORT, true, false, false, 0.25),
    TIDE_COLOSSUS("Tide colossus", 14, 15, 125, 3, 8, 6, Biome.METROPOLIS, EnemyRole.TANK, false, true, false, 0.35),

    // Act 4 — Cosmic Nebula (Space)
    STAR_PANGOLIN("Star pangolin", 11, 14, 44, 4, 3, 4, Biome.SPACE, EnemyRole.TANK, false, false, false, 0.20),
    ASTRAL_OCTOPUS("Astral octopus", 11, 14, 38, 1, 6, 4, Biome.SPACE, EnemyRole.POISONER, false, false, false, 0.25),
    VOID_STALKER("Void stalker", 10, 14, 36, 1, 2, 2, Biome.SPACE, EnemyRole.BRUISER, false, false, false, 0.25),
    NEBULA_MANTIS("Nebula mantis", 16, 22, 58, 1, 4, 5, Biome.SPACE, EnemyRole.HUNTER, true, false, false, 0.15),
    STARFIRE_DRAGON("Starfire dragon", 18, 23, 145, 3, 8, 7, Biome.SPACE, EnemyRole.BRUISER, false, true, false, 0.40),
    ASTRAL_PORTAL("Astral portal", 0, 0, 26, 0, 0, 0, Biome.SPACE, EnemyRole.SUPPORT, false, false, true, 1.0),
    STAR_WISP("Star wisp", 5, 7, 12, 0, 0, 1, Biome.SPACE, EnemyRole.SUPPORT, false, false, true, 0.25),

    // ==========================================
    // BEYOND THE PORTAL & ALTERNATIVE BIOMES (ACT 5–8)
    // ==========================================
    // Act 5 — Clockwork Forge
    CLOCKWORK_SCARAB("Clockwork scarab", 7, 11, 28, 1, 0, 2, Biome.FORGE, EnemyRole.BRUISER, false, false, false, 0.25),
    BRASS_SENTINEL("Brass sentinel", 8, 12, 30, 2, 5, 3, Biome.FORGE, EnemyRole.TANK, false, false, false, 0.25),
    STEAM_HOUND("Steam hound", 6, 9, 20, 0, 0, 1, Biome.FORGE, EnemyRole.HUNTER, false, false, false, 0.20),
    SIEGE_DRILL("Siege drill", 8, 12, 42, 2, 4, 3, Biome.FORGE, EnemyRole.BRUISER, false, false, false, 0.25),
    ARCH_MECHANIC("Arch mechanic", 9, 13, 60, 2, 5, 4, Biome.FORGE, EnemyRole.SUPPORT, true, false, false, 0.25),
    FORGE_COLOSSUS("Forge colossus", 14, 15, 92, 3, 6, 6, Biome.FORGE, EnemyRole.TANK, false, true, false, 0.35),

    // Alternative Biomes — Ancient Ruins (Temple)
    TEMPLE_GOLEM("Temple golem", 6, 8, 26, 2, 2, 3, Biome.TEMPLE, EnemyRole.TANK, false, false, false, 0.40),
    TEMPLE_BASILISK("Temple basilisk", 9, 12, 20, 0, 2, 3, Biome.TEMPLE, EnemyRole.POISONER, false, false, false, 0.20),
    RELIC_SENTINEL("Relic sentinel", 8, 12, 36, 3, 5, 4, Biome.TEMPLE, EnemyRole.TANK, true, false, false, 0.30),

    // Alternative Biomes — Frozen Peaks (Mountain)
    OGRE("Ogre", 6, 8, 26, 2, 2, 3, Biome.MOUNTAIN, EnemyRole.BRUISER, false, false, false, 0.0),
    MOUNTAIN_YETI("Mountain yeti", 9, 12, 20, 0, 3, 3, Biome.MOUNTAIN, EnemyRole.HUNTER, false, false, false, 0.0),
    OGRE_CHIEF("Ogre chief", 8, 12, 36, 3, 5, 4, Biome.MOUNTAIN, EnemyRole.BRUISER, true, false, false, 0.0),
    WARRIOR_MONK("Warrior monk", 10, 14, 56, 3, 6, 6, Biome.MOUNTAIN, EnemyRole.HUNTER, false, true, false, 0.20);

    public enum EnemyRole {
        TANK,
        BRUISER,
        HUNTER,
        POISONER,
        SUPPORT
    }

    private final String name;
    private final int minDamage;
    private final int maxDamage;
    private final int maxHp;
    private final int armor;
    private final int block;
    private final int cp;
    private final Biome biome;
    private final EnemyRole role;
    private final boolean isElite;
    private final boolean isBoss;
    private final boolean spawnOnly;
    private final double poisonResistance;

    EnemyType(String name, int minDamage, int maxDamage, int maxHp, int armor, int block, int cp,
              Biome biome, EnemyRole role, boolean isElite, boolean isBoss, boolean spawnOnly, double poisonResistance) {
        this.name = name;
        this.minDamage = minDamage;
        this.maxDamage = maxDamage;
        this.maxHp = maxHp;
        this.armor = armor;
        this.block = block;
        this.cp = cp;
        this.biome = biome;
        this.role = role;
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
    public EnemyRole getRole() { return role; }
    public boolean isElite() { return isElite; }
    public boolean isBoss() { return isBoss; }
    public boolean isSpawnOnly() { return spawnOnly; }
    public double getPoisonResistance() { return poisonResistance; }
}
