package se.william.firstgameturnbasedcard.model;

import java.util.Random;

public enum CardType {

    // ==========================================
    // STARTER CARDS
    // ==========================================
    ATTACK_1("Quick blows", 1, 3, 5, 0, 0, CardTier.STARTER, CardCategory.ATTACK),
    ATTACK_2("Solid blows", 2, 8, 10, 0, 0, CardTier.STARTER, CardCategory.ATTACK),
    BLOCK_1("Quick block", 1, 0, 0, 4, 5, CardTier.STARTER, CardCategory.BLOCK),
    BLOCK_2("Solid block", 2, 0, 0, 9, 11, CardTier.STARTER, CardCategory.BLOCK),
    COMBO_1("Quick combo", 1, 2, 3, 2, 2, CardTier.STARTER, CardCategory.COMBO),
    COMBO_2("Solid combo", 2, 5, 6, 4, 5, CardTier.STARTER, CardCategory.COMBO),

    // ==========================================
    // TIER 1 (Early Campaign: Act 1–2)
    // ==========================================
    UTILITY_DRAW_1("Tactical draw", 1, 0, 0, 3, 3, CardTier.TIER_1, CardCategory.UTILITY, "Draw 2 cards & gain 3 Block"),
    UTILITY_DODGE_DRAW_1("Feint draw", 1, 0, 0, CardTier.TIER_1, CardCategory.UTILITY, "Draw 2 cards & gain +4% Combat Dodge"),
    UTILITY_SHIELD_BASH_1("Shield bash", 1, 0, 0, CardTier.TIER_1, CardCategory.UTILITY_TARGET, "Consume 50% Block: deal that + Armor dmg, -1 to -3 Enemy Armor (1-3t)"),
    UTILITY_FORTIFY_1("Iron fortification", 1, 0, 3, CardTier.TIER_1, CardCategory.BLOCK,
            "Gain 3 Block immediately & +3 Block at the start of your next 3 turns (stacks up to 4t)"),
    UTILITY_UPWIND_1("Upwind", 1, 0, 3, CardTier.TIER_1, CardCategory.BLOCK,
            "Gain 3 Block & +3% Combat Dodge at the start of your next 3 turns (stacks up to 4t)"),
    UTILITY_VENOMVEINS_1("Venom veins", 1, 0, 3, CardTier.TIER_1, CardCategory.BLOCK,
            "Gain 3 Block & +3 Venom Charges (your next 3 direct attacks apply +1 Poison, max 5)"),
    UTILITY_WIND_STRIKE_1("Wind strike", 1, 0, 0, CardTier.TIER_1, CardCategory.UTILITY_TARGET, "Deal 4 dmg & Weaken 15%. Consumes up to 12% temp Dodge & 3 Wind Charges"),
    DODGE_STEP_1("Sidestep", 1, 0, 0, 3, 3, CardTier.TIER_1, CardCategory.UTILITY, "Gain 3 Block & +4% Combat Dodge"),
    ARMOR_1("Chitin plating", 2, 0, 0, 5, 6, CardTier.TIER_1, CardCategory.BLOCK,
            "First play: +" + GameBalance.CHITIN_PLATING_ARMOR + " Armor this battle. Otherwise: +" + GameBalance.CHITIN_PLATING_REPEAT_THORNS + " Thorns (1t)"),
    ARMOR_BRACE_1("Iron brace", 1, 0, 0, 4, 4, CardTier.TIER_1, CardCategory.BLOCK, "Gain 4 Block & +2 Thorns this turn"),
    POISON_1("Venom Blade", 2, 4, 6, 0, 0, CardTier.TIER_1, CardCategory.POISON),
    POISON_JAB_1("Toxic jab", 1, 2, 2, 0, 0, CardTier.TIER_1, CardCategory.POISON, "Deal 2 dmg & apply 2 Poison"),
    ATTACK_3("Heavy blows", 3, 13, 16, 0, 0, CardTier.TIER_1, CardCategory.ATTACK),
    BLOCK_3("Heavy block", 3, 0, 0, 14, 17, CardTier.TIER_1, CardCategory.BLOCK),
    COMBO_3("Heavy combo", 3, 8, 10, 7, 8, CardTier.TIER_1, CardCategory.COMBO),

    // ==========================================
    // TIER 2 (Mid Campaign: Act 2–3)
    // ==========================================
    UTILITY_DRAW_2("Masterful draw", 1, 0, 0, 5, 5, CardTier.TIER_2, CardCategory.UTILITY, "Draw 3 cards & gain 5 Block"),
    UTILITY_DODGE_DRAW_2("Agile draw", 1, 0, 0, CardTier.TIER_2, CardCategory.UTILITY, "Draw 3 cards & gain +6% Combat Dodge"),
    UTILITY_ENERGY_1("Adrenaline rush", 0, 0, 0, CardTier.TIER_2, CardCategory.UTILITY, "Energy +1 & Draw 1 card"),
    UTILITY_SHIELD_BASH_2("Reckless assault", 1, 0, 0, CardTier.TIER_2, CardCategory.UTILITY_TARGET, "Consume 50% Block: deal 65% of total Block + Armor dmg, -1 to -4 Enemy Armor (1-3t)"),
    UTILITY_FORTIFY_2("Aegis fortification", 1, 0, 5, CardTier.TIER_2, CardCategory.BLOCK,
            "Gain 5 Block immediately & +5 Block at the start of your next 3 turns (stacks up to 4t)"),
    UTILITY_BULWARK_PREP("Bulwark stance", 1, 0, 0, 4, 4, CardTier.TIER_2, CardCategory.BLOCK, "Next turn, your Block & Combo cards grant +4 extra Block"),
    UTILITY_UPWIND_2("Upwind+", 1, 0, 5, CardTier.TIER_2, CardCategory.BLOCK,
            "Gain 5 Block & +5% Combat Dodge at the start of your next 3 turns (stacks up to 4t)"),
    UTILITY_VENOMVEINS_2("Venom veins+", 1, 0, 5, CardTier.TIER_2, CardCategory.BLOCK,
            "Gain 5 Block & +5 Venom Charges (your next 5 direct attacks apply +1 Poison, max 5)"),
    UTILITY_WIND_STRIKE_2("Gale tempest", 2, 0, 0, CardTier.TIER_2, CardCategory.UTILITY_TARGET, "Deal 8 dmg & Weaken 20%. Consumes up to 24% temp Dodge & 5 Wind Charges"),
    DODGE_STEP_2("Blur step", 1, 0, 0, 5, 5, CardTier.TIER_2, CardCategory.UTILITY, "Gain 5 Block & +6% Combat Dodge"),
    ARMOR_2("Iron carapace", 2, 0, 0, 7, 8, CardTier.TIER_2, CardCategory.BLOCK,
            "First play: +" + GameBalance.IRON_CARAPACE_ARMOR + " Armor this battle. Otherwise: +" + GameBalance.IRON_CARAPACE_REPEAT_THORNS + " Thorns (1t)"),
    ARMOR_BRACE_2("Steel brace", 1, 0, 0, 6, 6, CardTier.TIER_2, CardCategory.BLOCK, "Gain 6 Block & +3 Thorns this turn"),
    POISON_2("Toxic fangs", 2, 7, 9, 0, 0, CardTier.TIER_2, CardCategory.POISON),
    POISON_JAB_2("Viper strike", 1, 3, 3, 0, 0, CardTier.TIER_2, CardCategory.POISON, "Deal 3 dmg & apply 3 Poison"),
    POISON_DARTS_1("Poison darts", 2, 0, 0, CardTier.TIER_2, CardCategory.POISON, "Throw 3 poison darts at random targets, applying 3 Poison each (max 2 per enemy)"),
    ATTACK_4("Crushing strike", 4, 19, 22, 0, 0, CardTier.TIER_2, CardCategory.ATTACK),
    BLOCK_4("Fortress wall", 4, 0, 0, 20, 23, CardTier.TIER_2, CardCategory.BLOCK),
    COMBO_4("Apex assault", 4, 11, 13, 10, 12, CardTier.TIER_2, CardCategory.COMBO),

    // ==========================================
    // TIER 3 (Shop Upgrade Exclusive)
    // ==========================================
    UTILITY_DRAW_3("Deep draw", 1, 0, 0, 7, 7, CardTier.TIER_3, CardCategory.UTILITY, "Draw 4 cards & gain 7 Block"),
    UTILITY_DODGE_DRAW_3("Phantom draw", 1, 0, 0, CardTier.TIER_3, CardCategory.UTILITY, "Draw 4 cards & gain +8% Combat Dodge"),
    UTILITY_OVERDRIVE("Overdrive", 0, 0, 0, CardTier.TIER_3, CardCategory.UTILITY, "Energy +1 & Draw 2 cards"),
    ARMOR_3("Adamantine plate", 2, 0, 0, 9, 11, CardTier.TIER_3, CardCategory.BLOCK, "First play: +" + GameBalance.ADAMANTINE_PLATE_ARMOR + " Armor this battle. Otherwise: +" + GameBalance.ADAMANTINE_PLATE_REPEAT_THORNS + " Thorns (1t)"),
    UTILITY_ZEPHYR_DANCE("Zephyr dance", 2, 0, 0, CardTier.TIER_3, CardCategory.UTILITY, "+20% Combat Dodge & double your Dodge for 1 turn"),
    POISON_DARTS_2("Venom volley", 2, 0, 0, CardTier.TIER_3, CardCategory.POISON, "Throw 5 poison darts at random targets, applying 3 Poison each (max 3 per enemy)"),
    POISON_CATALYST("Venom burst", 2, 0, 0, CardTier.TIER_3, CardCategory.UTILITY_TARGET, "Double target's Poison (up to Act cap +5) & trigger it"),
    ATTACK_5("Cosmic annihilation", 4, 21, 24, 0, 0, CardTier.TIER_3, CardCategory.ATTACK),
    BLOCK_5("Aegis barrier", 4, 0, 0, 22, 25, CardTier.TIER_3, CardCategory.BLOCK),
    COMBO_5("Transcendent fury", 4, 13, 15, 11, 13, CardTier.TIER_3, CardCategory.COMBO),

    // ==========================================
    // ELITE CARDS (Renodlade roller per Act 1–4 Elite)
    // ==========================================
    // Act 1 — Lionfish
    ELITE_LIONFISH("Lionfish Spine", 2, 6, 7, 0, 0, CardTier.ELITE, CardCategory.POISON, "Apply 6-7 Poison", EnemyType.LIONFISH),
    ELITE_LIONFISH_BASTION("Lionfish Carapace", 2, 4, 6, 6, 6, CardTier.ELITE, CardCategory.COMBO, "+2 Thorns (1t)", EnemyType.LIONFISH),
    ELITE_LIONFISH_TEMPEST("Lionfish Finblade", 2, 7, 9, 0, 0, CardTier.ELITE, CardCategory.COMBO, "+6% Combat Dodge", EnemyType.LIONFISH),

    // Act 2 — Sabre Tooth
    ELITE_SABRE_TOOTH("Sabre Fang", 2, 10, 13, 0, 0, CardTier.ELITE, CardCategory.COMBO, "+6% Combat Dodge", EnemyType.SABRE_TOOTH),
    ELITE_SABRE_TOOTH_BASTION("Sabre Jaws", 2, 6, 8, 7, 7, CardTier.ELITE, CardCategory.COMBO, "Apply 15% Weaken (1t)", EnemyType.SABRE_TOOTH),
    ELITE_SABRE_TOOTH_VENOM("Sabre Rend", 2, 6, 8, 0, 0, CardTier.ELITE, CardCategory.COMBO, "Apply 5 Poison", EnemyType.SABRE_TOOTH),

    // Act 3 — Arch Mechanic
    ELITE_ARCH_MECHANIC("Clockwork Wrench", 2, 9, 11, 5, 5, CardTier.ELITE, CardCategory.COMBO, "Apply -1 Enemy Armor (2t)", EnemyType.ARCH_MECHANIC),
    ELITE_ARCH_MECHANIC_TEMPEST("Clockwork Gyro", 2, 8, 10, 0, 0, CardTier.ELITE, CardCategory.COMBO, "+7% Combat Dodge & Draw 1 card", EnemyType.ARCH_MECHANIC),
    ELITE_ARCH_MECHANIC_VENOM("Clockwork Injector", 2, 5, 7, 0, 0, CardTier.ELITE, CardCategory.COMBO, "Apply 6 Poison & -1 Enemy Armor (2t)", EnemyType.ARCH_MECHANIC),

    // Act 4 — Nebula Mantis
    ELITE_NEBULA_MANTIS("Mantis Scythe", 3, 15, 18, 0, 0, CardTier.ELITE, CardCategory.COMBO, "Restore 1 Energy on kill", EnemyType.NEBULA_MANTIS),
    ELITE_NEBULA_MANTIS_TEMPEST("Mantis Riftblade", 3, 13, 16, 0, 0, CardTier.ELITE, CardCategory.COMBO, "+12% Combat Dodge & -1 Enemy Armor (2t)", EnemyType.NEBULA_MANTIS),
    ELITE_NEBULA_MANTIS_VENOM("Mantis Venomclaw", 3, 10, 12, 0, 0, CardTier.ELITE, CardCategory.COMBO, "Apply 9 Poison & Draw 1 card", EnemyType.NEBULA_MANTIS),

    // Alternative Biomes (Steg 2)
    ELITE_RELIC_SENTINEL("Relic Sentinel", 2, 10, 13, 6, 6, CardTier.ELITE, CardCategory.COMBO, "Gain +1 Armor", EnemyType.RELIC_SENTINEL),
    ELITE_OGRE_CHIEF("Ogre Cleaver", 2, 11, 14, 5, 5, CardTier.ELITE, CardCategory.COMBO, "Next turn +3 Block on cards", EnemyType.OGRE_CHIEF),

    // Evolved Elite cards (Shop Upgrades)
    ELITE_LIONFISH_PLUS("Lionfish Spine+", 2, 8, 10, 0, 0, CardTier.ELITE_EVOLVED, CardCategory.POISON, "Apply 8-10 Poison", EnemyType.LIONFISH),
    ELITE_LIONFISH_BASTION_PLUS("Lionfish Carapace+", 2, 6, 8, 8, 8, CardTier.ELITE_EVOLVED, CardCategory.COMBO, "+3 Thorns (1t)", EnemyType.LIONFISH),
    ELITE_LIONFISH_TEMPEST_PLUS("Lionfish Finblade+", 2, 10, 12, 0, 0, CardTier.ELITE_EVOLVED, CardCategory.COMBO, "+9% Combat Dodge", EnemyType.LIONFISH),

    ELITE_SABRE_TOOTH_PLUS("Sabre Fang+", 2, 13, 17, 0, 0, CardTier.ELITE_EVOLVED, CardCategory.COMBO, "+9% Combat Dodge", EnemyType.SABRE_TOOTH),
    ELITE_SABRE_TOOTH_BASTION_PLUS("Sabre Jaws+", 2, 8, 11, 9, 9, CardTier.ELITE_EVOLVED, CardCategory.COMBO, "Apply 20% Weaken (2t)", EnemyType.SABRE_TOOTH),
    ELITE_SABRE_TOOTH_VENOM_PLUS("Sabre Rend+", 2, 8, 11, 0, 0, CardTier.ELITE_EVOLVED, CardCategory.COMBO, "Apply 7 Poison", EnemyType.SABRE_TOOTH),
    ELITE_ARCH_MECHANIC_PLUS("Clockwork Wrench+", 2, 12, 15, 7, 7, CardTier.ELITE_EVOLVED, CardCategory.COMBO, "Apply -2 Enemy Armor (2t)", EnemyType.ARCH_MECHANIC),
    ELITE_ARCH_MECHANIC_TEMPEST_PLUS("Clockwork Gyro+", 2, 11, 14, 0, 0, CardTier.ELITE_EVOLVED, CardCategory.COMBO, "+10% Combat Dodge & Draw 2 cards", EnemyType.ARCH_MECHANIC),
    ELITE_ARCH_MECHANIC_VENOM_PLUS("Clockwork Injector+", 2, 7, 10, 0, 0, CardTier.ELITE_EVOLVED, CardCategory.COMBO, "Apply 9 Poison & -2 Enemy Armor (2t)", EnemyType.ARCH_MECHANIC),
    ELITE_NEBULA_MANTIS_PLUS("Mantis Scythe+", 3, 19, 23, 0, 0, CardTier.ELITE_EVOLVED, CardCategory.COMBO, "Restore 2 Energy on kill", EnemyType.NEBULA_MANTIS),
    ELITE_NEBULA_MANTIS_TEMPEST_PLUS("Mantis Riftblade+", 3, 17, 21, 0, 0, CardTier.ELITE_EVOLVED, CardCategory.COMBO, "+16% Combat Dodge & -2 Enemy Armor (2t)", EnemyType.NEBULA_MANTIS),
    ELITE_NEBULA_MANTIS_VENOM_PLUS("Mantis Venomclaw+", 3, 14, 17, 0, 0, CardTier.ELITE_EVOLVED, CardCategory.COMBO, "Apply 12 Poison & Draw 2 cards", EnemyType.NEBULA_MANTIS),
    ELITE_RELIC_SENTINEL_PLUS("Relic Sentinel+", 2, 14, 18, 8, 8, CardTier.ELITE_EVOLVED, CardCategory.COMBO, "Gain +2 Armor", EnemyType.RELIC_SENTINEL),
    ELITE_OGRE_CHIEF_PLUS("Ogre Cleaver+", 2, 15, 20, 7, 7, CardTier.ELITE_EVOLVED, CardCategory.COMBO, "Next turn +5 Block on cards", EnemyType.OGRE_CHIEF);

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
    private final EnemyType sourceEnemy;

    CardType(String cardName, int energyCost, int damage, int block, CardTier tier, CardCategory category) {
        this(cardName, energyCost, damage, damage, block, block, tier, category, "", null);
    }

    CardType(String cardName, int energyCost, int damage, int block, CardTier tier, CardCategory category, String description) {
        this(cardName, energyCost, damage, damage, block, block, tier, category, description, null);
    }

    CardType(String cardName, int energyCost, int minDamage, int maxDamage, int minBlock, int maxBlock, CardTier tier, CardCategory category) {
        this(cardName, energyCost, minDamage, maxDamage, minBlock, maxBlock, tier, category, "", null);
    }

    CardType(String cardName, int energyCost, int minDamage, int maxDamage, int minBlock, int maxBlock, CardTier tier, CardCategory category, String description) {
        this(cardName, energyCost, minDamage, maxDamage, minBlock, maxBlock, tier, category, description, null);
    }

    CardType(String cardName, int energyCost, int minDamage, int maxDamage, int minBlock, int maxBlock, CardTier tier, CardCategory category, EnemyType sourceEnemy) {
        this(cardName, energyCost, minDamage, maxDamage, minBlock, maxBlock, tier, category, "", sourceEnemy);
    }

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

    public int rollDamage() {
        if (maxDamage <= minDamage) return minDamage;
        return minDamage + RAND.nextInt(maxDamage - minDamage + 1);
    }

    public int rollBlock() {
        if (maxBlock <= minBlock) return minBlock;
        return minBlock + RAND.nextInt(maxBlock - minBlock + 1);
    }

    public String getDamageText() {
        return (minDamage == maxDamage) ? String.valueOf(minDamage) : minDamage + "-" + maxDamage;
    }

    public String getBlockText() {
        return (minBlock == maxBlock) ? String.valueOf(minBlock) : minBlock + "-" + maxBlock;
    }

    public String getCardName() { return cardName; }
    public int getEnergyCost() { return energyCost; }
    public int getMinDamage() { return minDamage; }
    public int getMaxDamage() { return maxDamage; }
    public int getMinBlock() { return minBlock; }
    public int getMaxBlock() { return maxBlock; }
    public int getDamage() { return (minDamage + maxDamage) / 2; }
    public int getBlock() { return (minBlock + maxBlock) / 2; }
    public CardCategory getCategory() { return category; }
    public CardTier getTier() { return tier; }
    public String getDescription() { return description; }
    public EnemyType getSourceEnemy() { return sourceEnemy; }

    public enum CardCategory {
        ATTACK(" [38;5;167m"),
        BLOCK(" [34m"),
        COMBO(" [35m"),
        POISON(" [96m"),
        UTILITY(" [93m"),
        UTILITY_TARGET(" [93m");
        public static final String RESET = " [0m";
        private final String color;
        CardCategory(String color) { this.color = color; }
        public String getColor() { return color; }
    }

    public enum CardTier {
        STARTER(0),
        TIER_1(1),
        TIER_2(2),
        TIER_3(3),
        TIER_4(4), // Reserverad för framtida alternativa biotoper & Maratonläge
        ELITE(5),
        ELITE_EVOLVED(6);
        private final int tierLevel;
        CardTier(int tierLevel) { this.tierLevel = tierLevel; }
        public int getTierLevel() { return tierLevel; }
    }

    public boolean requiresTarget() {
        return maxDamage > 0 || this.category == CardCategory.UTILITY_TARGET;
    }

    public boolean isEnergyChainCard() {
        return this == UTILITY_ENERGY_1 || this == UTILITY_OVERDRIVE;
    }

    public boolean isBlockDrawChainCard() {
        return this == UTILITY_DRAW_1 || this == UTILITY_DRAW_2 || this == UTILITY_DRAW_3;
    }

    public boolean isDodgeDrawChainCard() {
        return this == UTILITY_DODGE_DRAW_1 || this == UTILITY_DODGE_DRAW_2 || this == UTILITY_DODGE_DRAW_3;
    }

    public boolean isShieldBashChainCard() {
        return this == UTILITY_SHIELD_BASH_1 || this == UTILITY_SHIELD_BASH_2;
    }

    public boolean isWindStrikeChainCard() {
        return this == UTILITY_WIND_STRIKE_1 || this == UTILITY_WIND_STRIKE_2;
    }

    public boolean isDraftUtilityCard() {
        return isEnergyChainCard() || isBlockDrawChainCard() || isDodgeDrawChainCard();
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
            case ARMOR_1 -> ARMOR_2;
            case ARMOR_2 -> ARMOR_3;
            case UTILITY_FORTIFY_1 -> UTILITY_FORTIFY_2;
            case COMBO_1 -> COMBO_2;
            case COMBO_2 -> COMBO_3;
            case COMBO_3 -> COMBO_4;
            case COMBO_4 -> COMBO_5;
            case ARMOR_BRACE_1 -> ARMOR_BRACE_2;
            case DODGE_STEP_1 -> DODGE_STEP_2;
            case POISON_JAB_1 -> POISON_JAB_2;
            case UTILITY_DRAW_1 -> UTILITY_DRAW_2;
            case UTILITY_DRAW_2 -> UTILITY_DRAW_3;
            case UTILITY_DODGE_DRAW_1 -> UTILITY_DODGE_DRAW_2;
            case UTILITY_DODGE_DRAW_2 -> UTILITY_DODGE_DRAW_3;
            case UTILITY_ENERGY_1 -> UTILITY_OVERDRIVE;
            case UTILITY_SHIELD_BASH_1 -> UTILITY_SHIELD_BASH_2;
            case UTILITY_UPWIND_1 -> UTILITY_UPWIND_2;
            case UTILITY_UPWIND_2 -> UTILITY_ZEPHYR_DANCE;
            case UTILITY_WIND_STRIKE_1 -> UTILITY_WIND_STRIKE_2;
            case UTILITY_VENOMVEINS_1 ->  UTILITY_VENOMVEINS_2;
            case POISON_1 -> POISON_2;
            case POISON_2 -> POISON_CATALYST;
            case POISON_DARTS_1 -> POISON_DARTS_2;
            case ELITE_LIONFISH -> ELITE_LIONFISH_PLUS;
            case ELITE_LIONFISH_BASTION -> ELITE_LIONFISH_BASTION_PLUS;
            case ELITE_LIONFISH_TEMPEST -> ELITE_LIONFISH_TEMPEST_PLUS;
            case ELITE_SABRE_TOOTH -> ELITE_SABRE_TOOTH_PLUS;
            case ELITE_SABRE_TOOTH_BASTION -> ELITE_SABRE_TOOTH_BASTION_PLUS;
            case ELITE_SABRE_TOOTH_VENOM -> ELITE_SABRE_TOOTH_VENOM_PLUS;
            case ELITE_ARCH_MECHANIC -> ELITE_ARCH_MECHANIC_PLUS;
            case ELITE_ARCH_MECHANIC_TEMPEST -> ELITE_ARCH_MECHANIC_TEMPEST_PLUS;
            case ELITE_ARCH_MECHANIC_VENOM -> ELITE_ARCH_MECHANIC_VENOM_PLUS;
            case ELITE_NEBULA_MANTIS -> ELITE_NEBULA_MANTIS_PLUS;
            case ELITE_NEBULA_MANTIS_TEMPEST -> ELITE_NEBULA_MANTIS_TEMPEST_PLUS;
            case ELITE_NEBULA_MANTIS_VENOM -> ELITE_NEBULA_MANTIS_VENOM_PLUS;
            default -> null;
        };
    }

    public boolean canUpgrade() {
        return getUpgradedCard() != null;
    }
}