package se.william.firstgameturnbasedcard.model;

import java.util.Random;

public enum CardType {

    // Starter cards
    UTILITY_DRAW("Tactical draw", 1, 0, 0, CardTier.STARTER, CardCategory.UTILITY, "Draw 3 cards"),
    UTILITY_ENERGY("Espresso shot", 0, 0, 0, CardTier.STARTER, CardCategory.UTILITY, "Energy +1"),
    ATTACK_1("Quick blows", 1, 2, 5, 0, 0, CardTier.STARTER, CardCategory.ATTACK),
    ATTACK_2("Solid blows", 2, 5, 9, 0, 0, CardTier.STARTER, CardCategory.ATTACK),
    BLOCK_1("Quick block", 1, 0, 0, 3, 4, CardTier.STARTER, CardCategory.BLOCK),
    BLOCK_2("Solid block", 2, 0, 0, 6, 8, CardTier.STARTER, CardCategory.BLOCK),
    COMBO_1("Quick combo", 1, 2, 3, 1, 2, CardTier.STARTER, CardCategory.COMBO),
    COMBO_2("Solid combo", 2, 4, 5, 3, 4, CardTier.STARTER, CardCategory.COMBO),

    // Early cards (Tier 1)
    UTILITY_DRAW_1("Masterful draw", 1, 0, 0, CardTier.TIER_1, CardCategory.UTILITY, "Draw 4 cards"),
    UTILITY_ENERGY_1("Adrenaline rush", 0, 0, 0, CardTier.TIER_1, CardCategory.UTILITY, "Energy +2"),
    UTILITY_SHIELD_BASH_1("Shield bash", 0, 0, 0, CardTier.TIER_1, CardCategory.UTILITY_TARGET, "Damage = Armor + block (Consumes block)"),
    UTILITY_DODGE_1("Shadow step", 1, 0, 0, CardTier.TIER_1, CardCategory.UTILITY, "+15% Dodge this turn & Draw 1 card"),
    POISON_1("Venom Blade", 2, 4, 6,6,0, CardTier.TIER_1, CardCategory.POISON),
    ATTACK_3("Heavy blows", 3, 9, 15, 0, 0, CardTier.TIER_1, CardCategory.ATTACK),
    BLOCK_3("Heavy block", 3, 0, 0, 10, 13, CardTier.TIER_1, CardCategory.BLOCK),
    COMBO_3("Heavy combo", 3, 6, 8, 5, 7, CardTier.TIER_1, CardCategory.COMBO),

    // Mid cards (Tier 2)
    UTILITY_DRAW_2("Deep draw", 1, 0, 0, CardTier.TIER_2, CardCategory.UTILITY, "Draw 5 cards"),
    UTILITY_SHIELD_BASH_2("Reckless assault", 0, 0, 0, CardTier.TIER_2, CardCategory.UTILITY_TARGET, "Consume block to deal amount + armor + 3 dmg"),
    UTILITY_DODGE_2("Phantom veil", 1, 0, 0, CardTier.TIER_2, CardCategory.UTILITY, "+25% Dodge this turn & Draw 2 cards"),
    POISON_2("Toxic fangs", 2, 6, 8, 0, 0, CardTier.TIER_2, CardCategory.POISON),
    POISON_DARTS_1("Poison darts", 3, 3, 0, CardTier.TIER_2, CardCategory.UTILITY, "Throw 3 poison darts at random targets (max 2 per enemy)"),
    ATTACK_4("Crushing strike", 3, 13, 20, 0, 0, CardTier.TIER_2, CardCategory.ATTACK),
    BLOCK_4("Fortress wall", 3, 0, 0, 14, 18, CardTier.TIER_2, CardCategory.BLOCK),
    COMBO_4("Apex assault", 3, 9, 11, 7, 9, CardTier.TIER_2, CardCategory.COMBO),

    // Later cards (Tier 3)
    POISON_CATALYST("Venom burst", 2, 0, 0, CardTier.TIER_3, CardCategory.UTILITY_TARGET, "Double target's Poison & trigger it immediately"),
    ATTACK_5("Cosmic annihilation", 4, 20, 30, 0, 0, CardTier.TIER_3, CardCategory.ATTACK),
    BLOCK_5("Aegis barrier", 4, 0, 0, 22, 26, CardTier.TIER_3, CardCategory.BLOCK),
    COMBO_5("Transcendent fury", 4, 13, 16, 12, 15, CardTier.TIER_3, CardCategory.COMBO),

    // Elite cards
    ELITE_LIONFISH("Lionfish Spine", 2, 4, 6, 2, 2, CardTier.ELITE, CardCategory.POISON, EnemyType.LIONFISH),
    ELITE_SABRE_TOOTH("Sabre Fang", 2, 6, 9, 3, 3, CardTier.ELITE, CardCategory.COMBO, EnemyType.SABRE_TOOTH),
    ELITE_ARCH_MECHANIC("Clockwork Wrench", 2, 8, 12, 5, 5, CardTier.ELITE, CardCategory.COMBO, EnemyType.ARCH_MECHANIC),
    ELITE_NEBULA_MANTIS("Mantis Scythe", 3, 14, 19, 3, 3, CardTier.ELITE, CardCategory.COMBO, EnemyType.NEBULA_MANTIS),

    // Framtida Elite cards (Steg 2)
    ELITE_RELIC_SENTINEL("Relic Sentinel", 2, 8, 12, 5, 5, CardTier.ELITE, CardCategory.COMBO, EnemyType.RELIC_SENTINEL),
    ELITE_OGRE_CHIEF("Ogre Cleaver", 2, 9, 13, 4, 4, CardTier.ELITE, CardCategory.COMBO, EnemyType.OGRE_CHIEF),

    // Evolved Elite cards
    ELITE_LIONFISH_PLUS("Lionfish Spine+", 2, 7, 10, 4, 4, CardTier.ELITE_EVOLVED, CardCategory.POISON, EnemyType.LIONFISH),
    ELITE_SABRE_TOOTH_PLUS("Sabre Fang+", 2, 10, 14, 5, 5, CardTier.ELITE_EVOLVED, CardCategory.COMBO, EnemyType.SABRE_TOOTH),
    ELITE_ARCH_MECHANIC_PLUS("Clockwork Wrench+", 2, 13, 18, 8, 8, CardTier.ELITE_EVOLVED, CardCategory.COMBO, EnemyType.ARCH_MECHANIC),
    ELITE_NEBULA_MANTIS_PLUS("Mantis Scythe+", 3, 19, 25, 6, 6, CardTier.ELITE_EVOLVED, CardCategory.COMBO, EnemyType.NEBULA_MANTIS),

    // Framtida Evolved Elite cards (Steg 2)
    ELITE_RELIC_SENTINEL_PLUS("Relic Sentinel+", 2, 13, 18, 8, 8, CardTier.ELITE_EVOLVED, CardCategory.COMBO, EnemyType.RELIC_SENTINEL),
    ELITE_OGRE_CHIEF_PLUS("Ogre Cleaver+", 2, 14, 20, 6, 6, CardTier.ELITE_EVOLVED, CardCategory.COMBO, EnemyType.OGRE_CHIEF);



    private static final Random RAND = new Random();
    private final String cardName;
    private final int energyCost;
    private final int minDamage;
    private final int maxDamage;
    private final int minBlock;
    private final int maxBlock;
    private final String description;
    private final CardCategory category;
    private final CardTier tier;
    private final EnemyType sourceEnemy; // NYTT FÄLT

    // 1. Konstruktor för fasta värden utan beskrivning (t.ex. Poison)
    CardType(String cardName, int energyCost, int damage, int block, CardTier tier, CardCategory category) {
        this(cardName, energyCost, damage, damage, block, block, tier, category, "", null);
    }

    // 2. Konstruktor för fasta värden med beskrivning (t.ex. Utility)
    CardType(String cardName, int energyCost, int damage, int block, CardTier tier, CardCategory category, String description) {
        this(cardName, energyCost, damage, damage, block, block, tier, category, description, null);
    }

    // 3. Konstruktor för min/max-spann utan beskrivning (Attack, Block, Combo)
    CardType(String cardName, int energyCost, int minDamage, int maxDamage, int minBlock, int maxBlock, CardTier tier, CardCategory category) {
        this(cardName, energyCost, minDamage, maxDamage, minBlock, maxBlock, tier, category, "", null);
    }

    // 4. Konstruktor för min/max-spann med kopplad fiende (Elite-kort)
    CardType(String cardName, int energyCost, int minDamage, int maxDamage, int minBlock, int maxBlock, CardTier tier, CardCategory category, EnemyType sourceEnemy) {
        this(cardName, energyCost, minDamage, maxDamage, minBlock, maxBlock, tier, category, "", sourceEnemy);
    }

    // 5. Huvudkonstruktor
    CardType(String cardName, int energyCost, int minDamage, int maxDamage, int minBlock, int maxBlock, CardTier tier, CardCategory category, String description, EnemyType sourceEnemy) {
        this.cardName = cardName;
        this.energyCost = energyCost;
        this.minDamage = minDamage;
        this.maxDamage = maxDamage;
        this.minBlock = minBlock;
        this.maxBlock = maxBlock;
        this.tier = tier;
        this.category = category;
        this.description = description;
        this.sourceEnemy = sourceEnemy;
    }

    // Slumpmetoder för strid
    public int rollDamage() {
        if (maxDamage <= minDamage) return minDamage;
        return minDamage + RAND.nextInt(maxDamage - minDamage + 1);
    }

    public int rollBlock() {
        if (maxBlock <= minBlock) return minBlock;
        return minBlock + RAND.nextInt(maxBlock - minBlock + 1);
    }

    // Formaterade texter för UI (t.ex. "2-5" eller "4" om min == max)
    public String getDamageText() {
        return (minDamage == maxDamage) ? String.valueOf(minDamage) : minDamage + "-" + maxDamage;
    }

    public String getBlockText() {
        return (minBlock == maxBlock) ? String.valueOf(minBlock) : minBlock + "-" + maxBlock;
    }

    // Getters
    public String getCardName() {return cardName;}

    public int getEnergyCost() {return energyCost;}

    public int getMinDamage() {return minDamage;}

    public int getMaxDamage() {return maxDamage;}

    public int getMinBlock() {return minBlock;}

    public int getMaxBlock() {return maxBlock;}

    // Bakåtkompatibla getters (returnerar snittet så inget gammalt UI går sönder)
    public int getDamage() {return (minDamage + maxDamage) / 2;}

    public int getBlock() {return (minBlock + maxBlock) / 2;}

    public CardCategory getCategory() {return category;}

    public CardTier getTier() {return tier;}

    public String getDescription() {return description;}

    // Card category
    public enum CardCategory {
        ATTACK("\u001B[38;5;167m"), // Coral-red
        BLOCK("\u001B[34m"),        // Blue
        COMBO("\u001B[35m"),        // Purple
        POISON("\u001B[96m"),       // Cyan
        UTILITY("\u001B[93m"),      // Green
        UTILITY_TARGET("\u001B[93m"); // Green

        public static final String RESET = "\u001B[0m";
        private final String color;

        CardCategory(String color) {this.color = color;}

        public String getColor() {return color;}
    }

    public enum CardTier {
        STARTER(0),
        TIER_1(1),
        TIER_2(2),
        TIER_3(3),
        ELITE(4),
        ELITE_EVOLVED(5);

        private final int tierLevel;

        CardTier(int tierLevel) {this.tierLevel = tierLevel;}

        public int getTierLevel() {return tierLevel;}
    }

    public boolean requiresTarget() {
        return maxDamage > 0 || this.category == CardCategory.UTILITY_TARGET;
    }

    public CardType getUpgradedCard() {
        return switch (this) {
            case ATTACK_1 -> ATTACK_2;
            case ATTACK_2 -> ATTACK_3;
            case ATTACK_3 -> ATTACK_4;
            case ATTACK_4 -> ATTACK_5;
            case BLOCK_1 -> BLOCK_2;
            case BLOCK_2 -> BLOCK_3;
            case BLOCK_3 -> BLOCK_4;
            case BLOCK_4 -> BLOCK_5;
            case COMBO_1 -> COMBO_2;
            case COMBO_2 -> COMBO_3;
            case COMBO_3 -> COMBO_4;
            case COMBO_4 -> COMBO_5;
            case UTILITY_DRAW -> UTILITY_DRAW_1;
            case UTILITY_DRAW_1 -> UTILITY_DRAW_2;
            case UTILITY_ENERGY -> UTILITY_ENERGY_1;
            case UTILITY_SHIELD_BASH_1 -> UTILITY_SHIELD_BASH_2;
            case UTILITY_DODGE_1 -> UTILITY_DODGE_2;
            case POISON_1 -> POISON_2;
            case POISON_2 -> POISON_DARTS_1;
            case ELITE_LIONFISH -> ELITE_LIONFISH_PLUS;
            case ELITE_SABRE_TOOTH -> ELITE_SABRE_TOOTH_PLUS;
            case ELITE_ARCH_MECHANIC -> ELITE_ARCH_MECHANIC_PLUS;
            case ELITE_NEBULA_MANTIS -> ELITE_NEBULA_MANTIS_PLUS;
            //Mountain alt act 3
            case ELITE_OGRE_CHIEF ->  ELITE_OGRE_CHIEF_PLUS;
            //Temple alt act 3
            case ELITE_RELIC_SENTINEL -> ELITE_RELIC_SENTINEL_PLUS;
            default -> null;
        };
    }

    public boolean canUpgrade() {
        return getUpgradedCard() != null;
    }

    // Getter längst ner bland dina andra getters:
    public EnemyType getSourceEnemy() { return sourceEnemy; }
}
