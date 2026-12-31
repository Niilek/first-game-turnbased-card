package se.william.firstgameturnbasedcard.model;

public enum CardType {

    // ==========================================
    // STARTER CARDS
    // ==========================================
    ATTACK_1("Quick blows", 1, 4, 0, CardTier.STARTER, CardCategory.ATTACK),
    ATTACK_2("Solid blows", 2, 9, 0, CardTier.STARTER, CardCategory.ATTACK),
    BLOCK_1("Quick block", 1, 0, 5, CardTier.STARTER, CardCategory.BLOCK),
    BLOCK_2("Solid block", 2, 0, 10, CardTier.STARTER, CardCategory.BLOCK),
    COMBO_1("Quick combo", 1, 3, 2, CardTier.STARTER, CardCategory.COMBO),
    COMBO_2("Solid combo", 2, 6, 5, CardTier.STARTER, CardCategory.COMBO),

    // ==========================================
    // TIER 1 (Early Campaign: Act 1–2)
    // ==========================================
    UTILITY_DRAW_1("Tactical draw", 1, 0, 4, CardTier.TIER_1, CardCategory.UTILITY, "Draw 2 cards & gain 3 Block"),
    UTILITY_FORTIFY_1("Iron fortification", 1, 0, 3, CardTier.TIER_1, CardCategory.BLOCK, "Gain 3 Block immediately & +3 Block at the start of your next 3 turns (max 5/t, stacks up to 4t)"),
    ARMOR_1("Chitin plating", 1, 0, 4, CardTier.TIER_1, CardCategory.BLOCK, "Gain 4 Block & +1 Armor (once per battle, else +3% Crit for this battle)"),
    UTILITY_SHIELD_BASH_1("Shield bash", 1, 0, 0, CardTier.TIER_1, CardCategory.UTILITY_TARGET, "Consume 50% Block: deal that + Armor dmg, -1 to -2 Enemy Armor (1-3t)"),
    UTILITY_UPWIND_1("Upwind", 1, 0, 2, CardTier.TIER_1, CardCategory.BLOCK, "Gain 2 Block immediately, plus +2 Block & +2% Combat Dodge at the start of your next 3 turns (max 4/4%, stacks up to 4t)"),
    DODGE_STEP_1("Sidestep", 1, 0, 3, CardTier.TIER_1, CardCategory.UTILITY, "Gain 3 Block, +3% Combat Dodge & +5% Crit (until next Crit)"),
    UTILITY_WIND_STRIKE_1("Wind strike", 1, 0, 0, CardTier.TIER_1, CardCategory.UTILITY_TARGET, "Deal 6 dmg (+1/charge) & Weaken 12-16%. Consumes up to 12% Combat Dodge & 3 Wind Charges"),
    UTILITY_VENOMVEINS_1("Venom veins", 1, 0, 3, CardTier.TIER_1, CardCategory.POISON, "Gain 3 Block, +3 Venom Charges & +2% Combat Dodge at the start of your next 3 turns (max 4%, stacks up to 4t)"),
    POISON_JAB_1("Toxic jab", 1, 3, 0, CardTier.TIER_1, CardCategory.POISON, "Deal 3 physical dmg (+1 per 2 target Poison, max +2) & apply 2 Poison"),
    POISON_1("Venom Blade", 2, 5, 0, CardTier.TIER_1, CardCategory.POISON),
    POISON_CATALYST("Venom burst", 1, 0, 0, CardTier.TIER_1, CardCategory.UTILITY_TARGET, "Consume 50% Poison: deal 2x consumed as true dmg & gain Block equal to consumed. On kill: spread remaining Poison"),
    ATTACK_3("Heavy blows", 3, 15, 0, CardTier.TIER_1, CardCategory.ATTACK),
    BLOCK_3("Heavy block", 3, 0, 16, CardTier.TIER_1, CardCategory.BLOCK),
    COMBO_3("Heavy combo", 3, 9, 8, CardTier.TIER_1, CardCategory.COMBO),

    // ==========================================
    // TIER 2 (Mid Campaign: Act 2–3)
    // ==========================================
    UTILITY_DRAW_2("Masterful draw", 1, 0, 5, CardTier.TIER_2, CardCategory.UTILITY, "Draw 3 cards & gain 5 Block"),
    UTILITY_ENERGY_1("Energy surge", 0, 0, 0, CardTier.TIER_2, CardCategory.UTILITY, "Energy +1 & Draw 1 card"),
    UTILITY_FORTIFY_2("Aegis fortification", 1, 0, 5, CardTier.TIER_2, CardCategory.BLOCK, "Gain 5 Block immediately & +5 Block at the start of your next 3 turns (max 5/t, stacks up to 4t)"),
    ARMOR_2("Iron carapace", 1, 0, 6, CardTier.TIER_2, CardCategory.BLOCK, "Gain 6 Block & +1 Armor (once per battle, else +5% Crit for this battle)"),
    UTILITY_SHIELD_BASH_2("Reckless assault", 1, 0, 0, CardTier.TIER_2, CardCategory.UTILITY_TARGET, "Consume 50% Block: deal 65% of total Block + Armor dmg, -1 to -3 Enemy Armor (1-3t)"),
    UTILITY_UPWIND_2("Upwind+", 1, 0, 3, CardTier.TIER_2, CardCategory.BLOCK, "Gain 3 Block immediately, plus +3 Block & +3% Combat Dodge at the start of your next 3 turns (max 4/4%, stacks up to 4t)"),
    DODGE_STEP_2("Blur step", 1, 0, 4, CardTier.TIER_2, CardCategory.UTILITY, "Gain 4 Block, +3% Combat Dodge & +8% Crit (until next Crit)"),
    UTILITY_WIND_STRIKE_2("Gale tempest", 2, 0, 0, CardTier.TIER_2, CardCategory.UTILITY_TARGET, "Deal 7 dmg (+1/charge) & Weaken 18-22%. Consumes up to 16% Combat Dodge & 4 Wind Charges"),
    UTILITY_VENOMVEINS_2("Venom veins+", 1, 0, 5, CardTier.TIER_2, CardCategory.POISON, "Gain 5 Block, +4 Venom Charges & +3% Combat Dodge at the start of your next 3 turns (max 4%, stacks up to 4t)"),
    POISON_2("Toxic fangs", 2, 7, 0, CardTier.TIER_2, CardCategory.POISON),
    POISON_JAB_2("Viper strike", 2, 4, 0, CardTier.TIER_2, CardCategory.POISON, "Deal 4 physical dmg (+1 per 2 target Poison, max +3), apply 4 Poison & +1 Venom Charge"),
    POISON_DARTS_1("Poison darts", 2, 0, 0, CardTier.TIER_2, CardCategory.UTILITY, "Throw 3 poison darts at random targets, applying 4 Poison each (max 2 per enemy)"),
    ATTACK_4("Crushing strike", 4, 21, 0, CardTier.TIER_2, CardCategory.ATTACK),
    BLOCK_4("Fortress wall", 4, 0, 22, CardTier.TIER_2, CardCategory.BLOCK),
    COMBO_4("Apex assault", 4, 12, 11, CardTier.TIER_2, CardCategory.COMBO),

    // ==========================================
    // TIER 3 (Shop Upgrade Exclusive)
    // ==========================================
    UTILITY_DRAW_3("Deep draw", 2, 0, 7, CardTier.TIER_3, CardCategory.UTILITY, "Draw 3 cards & gain 7 Block"),
    UTILITY_OVERDRIVE("Overdrive", 0, 0, 0, CardTier.TIER_3, CardCategory.UTILITY, "Energy +1 & Draw 2 cards"),
    UTILITY_FORTIFY_3("Regenerating wall", 2, 0, 6, CardTier.TIER_3, CardCategory.BLOCK, "Gain 6 Block immediately & +6 Block at the start of your next 3 turns (max 7/t, stacks up to 4t)"),
    UTILITY_ZEPHYR_DANCE("Zephyr aura", 1, 0, 4, CardTier.TIER_3, CardCategory.BLOCK, "Gain 4 Block immediately, plus +3 Block & +4% Combat Dodge at the start of your next 4 turns (max 4/4%, stacks up to 4t)"),
    UTILITY_VENOMVEINS_3("Venomous aegis", 1, 0, 7, CardTier.TIER_3, CardCategory.POISON, "Gain 7 Block, +6 Venom Charges & +4% Combat Dodge at the start of your next 3 turns (max 6%, stacks up to 4t)"),
    POISON_JAB_3("Cobra punch", 2, 5, 0, CardTier.TIER_3, CardCategory.POISON, "Deal 5 physical dmg (+1 per 2 target Poison, max +4), apply 5 Poison & +2 Venom Charges"),
    POISON_DARTS_2("Venom volley", 2, 0, 0, CardTier.TIER_3, CardCategory.UTILITY, "Throw 5 poison darts at random targets, applying 4 Poison each (max 3 per enemy)"),
    ARMOR_3("Adamantine plate", 1, 0, 8, CardTier.TIER_3, CardCategory.BLOCK, "Gain 8 Block & +1 Armor (once per battle, else +7% Crit for this battle)"),
    ATTACK_5("Cosmic annihilation", 4, 23, 0, CardTier.TIER_3, CardCategory.ATTACK),
    BLOCK_5("Aegis barrier", 4, 0, 24, CardTier.TIER_3, CardCategory.BLOCK),
    COMBO_5("Transcendent fury", 4, 14, 12, CardTier.TIER_3, CardCategory.COMBO),


    // ==========================================
    // ELITE CARDS (Renodlade roller per Act 1–4 Elite)
    // ==========================================
    // Act 1 — Lionfish
    ELITE_LIONFISH("Lionfish Spine", 2, 7, 0, CardTier.ELITE, CardCategory.POISON, "Apply 7 Poison", EnemyType.LIONFISH),
    ELITE_LIONFISH_BASTION("Lionfish Carapace", 2, 5, 6, CardTier.ELITE, CardCategory.COMBO, "+2 Thorns (1t)", EnemyType.LIONFISH),
    ELITE_LIONFISH_TEMPEST("Lionfish Finblade", 2, 8, 0, CardTier.ELITE, CardCategory.COMBO, "+6% Combat Dodge", EnemyType.LIONFISH),

    // Act 2 — Sabre Tooth
    ELITE_SABRE_TOOTH("Sabre Fang", 2, 12, 0, CardTier.ELITE, CardCategory.COMBO, "+6% Combat Dodge", EnemyType.SABRE_TOOTH),
    ELITE_SABRE_TOOTH_BASTION("Sabre Jaws", 2, 7, 7, CardTier.ELITE, CardCategory.COMBO, "Apply 15% Weaken (1t)", EnemyType.SABRE_TOOTH),
    ELITE_SABRE_TOOTH_VENOM("Sabre Rend", 2, 7, 0, CardTier.ELITE, CardCategory.COMBO, "Apply 5 Poison", EnemyType.SABRE_TOOTH),

    // Act 3 — Arch Mechanic
    ELITE_ARCH_MECHANIC("Clockwork Wrench", 2, 10, 5, CardTier.ELITE, CardCategory.COMBO, "Apply -1 Enemy Armor (2t)", EnemyType.ARCH_MECHANIC),
    ELITE_ARCH_MECHANIC_TEMPEST("Clockwork Gyro", 2, 9, 0, CardTier.ELITE, CardCategory.COMBO, "+7% Combat Dodge & Draw 1 card", EnemyType.ARCH_MECHANIC),
    ELITE_ARCH_MECHANIC_VENOM("Clockwork Injector", 2, 6, 0, CardTier.ELITE, CardCategory.COMBO, "Apply 6 Poison & -1 Enemy Armor (2t)", EnemyType.ARCH_MECHANIC),

    // Act 4 — Nebula Mantis
    ELITE_NEBULA_MANTIS("Mantis Scythe", 3, 17, 0, CardTier.ELITE, CardCategory.COMBO, "Restore 1 Energy on kill", EnemyType.NEBULA_MANTIS),
    ELITE_NEBULA_MANTIS_TEMPEST("Mantis Riftblade", 3, 15, 0, CardTier.ELITE, CardCategory.COMBO, "+12% Combat Dodge & -1 Enemy Armor (2t)", EnemyType.NEBULA_MANTIS),
    ELITE_NEBULA_MANTIS_VENOM("Mantis Venomclaw", 3, 11, 0, CardTier.ELITE, CardCategory.COMBO, "Apply 9 Poison & Draw 1 card", EnemyType.NEBULA_MANTIS),

    // Alternative Biomes
    ELITE_RELIC_SENTINEL("Relic Sentinel", 2, 12, 6, CardTier.ELITE, CardCategory.COMBO, "Gain +1 Armor", EnemyType.RELIC_SENTINEL),
    ELITE_OGRE_CHIEF("Ogre Cleaver", 2, 13, 5, CardTier.ELITE, CardCategory.COMBO, "Next turn +3 Block on cards", EnemyType.OGRE_CHIEF),

    // Evolved Elite cards (Shop Upgrades)
    ELITE_LIONFISH_PLUS("Lionfish Spine+", 2, 9, 0, CardTier.ELITE_EVOLVED, CardCategory.POISON, "Apply 9 Poison", EnemyType.LIONFISH),
    ELITE_LIONFISH_BASTION_PLUS("Lionfish Carapace+", 2, 7, 8, CardTier.ELITE_EVOLVED, CardCategory.COMBO, "+3 Thorns (1t)", EnemyType.LIONFISH),
    ELITE_LIONFISH_TEMPEST_PLUS("Lionfish Finblade+", 2, 11, 0, CardTier.ELITE_EVOLVED, CardCategory.COMBO, "+9% Combat Dodge", EnemyType.LIONFISH),

    ELITE_SABRE_TOOTH_PLUS("Sabre Fang+", 2, 15, 0, CardTier.ELITE_EVOLVED, CardCategory.COMBO, "+9% Combat Dodge", EnemyType.SABRE_TOOTH),
    ELITE_SABRE_TOOTH_BASTION_PLUS("Sabre Jaws+", 2, 10, 9, CardTier.ELITE_EVOLVED, CardCategory.COMBO, "Apply 20% Weaken (2t)", EnemyType.SABRE_TOOTH),
    ELITE_SABRE_TOOTH_VENOM_PLUS("Sabre Rend+", 2, 10, 0, CardTier.ELITE_EVOLVED, CardCategory.COMBO, "Apply 7 Poison", EnemyType.SABRE_TOOTH),
    ELITE_ARCH_MECHANIC_PLUS("Clockwork Wrench+", 2, 14, 7, CardTier.ELITE_EVOLVED, CardCategory.COMBO, "Apply -2 Enemy Armor (2t)", EnemyType.ARCH_MECHANIC),
    ELITE_ARCH_MECHANIC_TEMPEST_PLUS("Clockwork Gyro+", 2, 13, 0, CardTier.ELITE_EVOLVED, CardCategory.COMBO, "+10% Combat Dodge & Draw 2 cards", EnemyType.ARCH_MECHANIC),
    ELITE_ARCH_MECHANIC_VENOM_PLUS("Clockwork Injector+", 2, 9, 0, CardTier.ELITE_EVOLVED, CardCategory.COMBO, "Apply 9 Poison & -2 Enemy Armor (2t)", EnemyType.ARCH_MECHANIC),
    ELITE_NEBULA_MANTIS_PLUS("Mantis Scythe+", 3, 21, 0, CardTier.ELITE_EVOLVED, CardCategory.COMBO, "Restore 2 Energy on kill", EnemyType.NEBULA_MANTIS),
    ELITE_NEBULA_MANTIS_TEMPEST_PLUS("Mantis Riftblade+", 3, 19, 0, CardTier.ELITE_EVOLVED, CardCategory.COMBO, "+16% Combat Dodge & -2 Enemy Armor (2t)", EnemyType.NEBULA_MANTIS),
    ELITE_NEBULA_MANTIS_VENOM_PLUS("Mantis Venomclaw+", 3, 16, 0, CardTier.ELITE_EVOLVED, CardCategory.COMBO, "Apply 12 Poison & Draw 2 cards", EnemyType.NEBULA_MANTIS),
    ELITE_RELIC_SENTINEL_PLUS("Relic Sentinel+", 2, 16, 8, CardTier.ELITE_EVOLVED, CardCategory.COMBO, "Gain +2 Armor", EnemyType.RELIC_SENTINEL),
    ELITE_OGRE_CHIEF_PLUS("Ogre Cleaver+", 2, 18, 7, CardTier.ELITE_EVOLVED, CardCategory.COMBO, "Next turn +5 Block on cards", EnemyType.OGRE_CHIEF);
    private final String cardName;
    private final int energyCost;
    private final int damage;
    private final int block;
    private final String description;
    private final CardCategory category;
    private final CardTier tier;
    private final EnemyType sourceEnemy;
    CardType(String cardName, int energyCost, int damage, int block, CardTier tier, CardCategory category) {
        this(cardName, energyCost, damage, block, tier, category, "", null);
    }
    CardType(String cardName, int energyCost, int damage, int block, CardTier tier, CardCategory category, String description) {
        this(cardName, energyCost, damage, block, tier, category, description, null);
    }
    CardType(String cardName, int energyCost, int damage, int block, CardTier tier, CardCategory category, String description, EnemyType sourceEnemy) {
        this.cardName = cardName;
        this.energyCost = energyCost;
        this.damage = damage;
        this.block = block;
        this.tier = tier;
        this.category = category;
        this.description = description;
        this.sourceEnemy = sourceEnemy;
    }
    public int getFixedDamage() { return damage; }
    public int getFixedBlock() { return block; }
    public int rollDamage() { return damage; }
    public int rollBlock() { return block; }
    public String getDamageText() { return String.valueOf(damage); }
    public String getBlockText() { return String.valueOf(block); }
    public String getCardName() { return cardName; }
    public int getEnergyCost() { return energyCost; }
    public int getMinDamage() { return damage; }
    public int getMaxDamage() { return damage; }
    public int getMinBlock() { return block; }
    public int getMaxBlock() { return block; }
    public int getDamage() { return damage; }
    public int getBlock() { return block; }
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
        TIER_4(4),
        ELITE(5),
        ELITE_EVOLVED(6);
        private final int tierLevel;
        CardTier(int tierLevel) { this.tierLevel = tierLevel; }
        public int getTierLevel() { return tierLevel; }
    }
    public boolean requiresTarget() {
        return damage > 0 || this.category == CardCategory.UTILITY_TARGET;
    }
    public boolean isEnergyChainCard() {
        return this == UTILITY_ENERGY_1 || this == UTILITY_OVERDRIVE;
    }
    public boolean isBlockDrawChainCard() {return this == UTILITY_DRAW_1 || this == UTILITY_DRAW_2 || this == UTILITY_DRAW_3;}
    public boolean isDodgeStepChainCard() {
        return this == DODGE_STEP_1 || this == DODGE_STEP_2;
    }
    public boolean isArmorChainCard() {return this == ARMOR_1 || this == ARMOR_2 || this == ARMOR_3;}
    public boolean isShieldBashChainCard() {
        return this == UTILITY_SHIELD_BASH_1 || this == UTILITY_SHIELD_BASH_2;
    }
    public boolean isWindStrikeChainCard() {
        return this == UTILITY_WIND_STRIKE_1 || this == UTILITY_WIND_STRIKE_2;
    }
    public boolean isDraftUtilityCard() {
        return isEnergyChainCard() || isBlockDrawChainCard();
    }
    public boolean isFortifyChainCard() {return this == UTILITY_FORTIFY_1 || this == UTILITY_FORTIFY_2 || this == UTILITY_FORTIFY_3;}
    public boolean isUpwindChainCard() {return this == UTILITY_UPWIND_1 || this == UTILITY_UPWIND_2 || this == UTILITY_ZEPHYR_DANCE;}
    public boolean isVenomVeinsChainCard() {return this == UTILITY_VENOMVEINS_1 || this == UTILITY_VENOMVEINS_2 || this == UTILITY_VENOMVEINS_3;}
    public boolean isPoisonJabChainCard() {return this == POISON_JAB_1 || this == POISON_JAB_2 || this == POISON_JAB_3;}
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
            case UTILITY_FORTIFY_2 -> UTILITY_FORTIFY_3;
            case COMBO_1 -> COMBO_2;
            case COMBO_2 -> COMBO_3;
            case COMBO_3 -> COMBO_4;
            case COMBO_4 -> COMBO_5;
            case DODGE_STEP_1 -> DODGE_STEP_2;
            case POISON_JAB_1 -> POISON_JAB_2;
            case POISON_JAB_2 -> POISON_JAB_3;
            case UTILITY_DRAW_1 -> UTILITY_DRAW_2;
            case UTILITY_DRAW_2 -> UTILITY_DRAW_3;
            case UTILITY_ENERGY_1 -> UTILITY_OVERDRIVE;
            case UTILITY_SHIELD_BASH_1 -> UTILITY_SHIELD_BASH_2;
            case UTILITY_UPWIND_1 -> UTILITY_UPWIND_2;
            case UTILITY_UPWIND_2 -> UTILITY_ZEPHYR_DANCE;
            case UTILITY_WIND_STRIKE_1 -> UTILITY_WIND_STRIKE_2;
            case UTILITY_VENOMVEINS_1 -> UTILITY_VENOMVEINS_2;
            case UTILITY_VENOMVEINS_2 -> UTILITY_VENOMVEINS_3;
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