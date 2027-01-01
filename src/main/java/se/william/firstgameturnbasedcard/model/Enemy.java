package se.william.firstgameturnbasedcard.model;

import java.util.Objects;
import java.util.Random;

public class Enemy {

    public enum IntentType {
        ATTACK,
        POISON_ATTACK,
        STARFIRE_BLAST,
        DEFEND,
        BUFF_ARMOR,
        BUFF_DAMAGE,
        BUFF_ALLIES,
        MULTI_STRIKE,
        HEAVY_STRIKE,
        COMBO_STRIKE,
        LURE_CHARGE
    }

    private final Random rand = new Random();
    private final EnemyType type;
    private final String enemyName;
    private final int minDamage;
    private final int maxDamage;
    private final int cp;
    private final int baseBlock;
    private int hp;
    private int block;
    private int armor;
    private int armorShred = 0;
    private int armorShredTurns = 0;
    private int weakenedPercent = 0;
    private int weakenedTurns = 0;
    private int weakenedMinFlatReduction = 0;
    private int poison = 0;
    private int lastPoisonResistedCount = 0;
    private final boolean isBoss;
    private final double poisonResistance;
    private int turnCount = 0;
    private int permanentDamageBonus = 0;
    private int thorns = 0;
    private boolean overclockAllyPending = false;

    // Boss Fas 2 — Anglerfish (Abyssal Lure) & Ankylosaurus (Shell Lock)
    private int bossPhase = 1;
    private boolean submerged = false;
    private int lureHp = 0;
    private int lureMaxHp = 0;
    private int lureChargeStacks = 0;
    private int submergedTurns = 0;

    // Boss Act 3 — Forge Colossus (Pressure / Steam Vent)
    public static final int CRITICAL_HEAT = 4;
    public static final int MAX_HEAT = 6;
    private int heat = 0;
    private boolean overheated = false;
    private int overheatBonusDamage = 0;
    private boolean steamVentPending = false;
    private boolean steamVentForcedByPlayer = false;

    private IntentType nextIntent;
    private int intentValue;
    private int intentSecondary;

    public Enemy(EnemyType type) {
        this.type = Objects.requireNonNull(type, "EnemyType must not be null");
        this.enemyName = type.getName();
        this.minDamage = type.getMinDamage();
        this.maxDamage = type.getMaxDamage();
        this.hp = type.getMaxHp();
        this.cp = type.getCp();
        this.baseBlock = type.getBlock();
        this.block = type.getBlock();
        this.armor = type.getArmor();
        this.isBoss = type.isBoss();
        this.poisonResistance = type.getPoisonResistance();
        // Lionfish startar med +2 Thorns, Thornback Beetle med +1 Thorns
        if (type == EnemyType.LIONFISH || type == EnemyType.THORNBACK_BEETLE) {
            this.thorns = 2;
        }




        rollNextIntent();
    }

    // ==========================================
    // AI & BOSSFASER (Delegeras till EnemyAI)
    // ==========================================
    public void rollNextIntent() {
        EnemyAI.rollNextIntent(this);
    }

    public boolean shouldTriggerSubmergePhase() {
        return EnemyAI.shouldTriggerSubmergePhase(this);
    }

    public void enterSubmergePhase() {
        EnemyAI.enterSubmergePhase(this);
    }

    public void surfaceFromAbyss() {
        EnemyAI.surfaceFromAbyss(this);
    }

    public void addHeat(int amount) {
        EnemyAI.addHeat(this, amount);
    }

    public void triggerSteamVent(boolean forcedByPlayer) {
        EnemyAI.triggerSteamVent(this, forcedByPlayer);
    }

    // ==========================================
    // STRID & TUR-UTFÖRANDE
    // ==========================================
    public void performTurn(Player player) {
        performTurn(player, 0, 0);
    }

    public void performTurn(Player player, int auraDamageBonus) {
        performTurn(player, auraDamageBonus, 0);
    }

    public void performTurn(Player player, int auraDamageBonus, int auraPoisonBonus) {
        if (!isAlive()) return;
        if (nextIntent == null) {
            rollNextIntent();
        }

        // Boss i Submerge / Shell Lock kan aldrig utföra fysiska attacker – bara ladda Lure/Shell!
        if (this.submerged && this.nextIntent != IntentType.LURE_CHARGE) {
            this.nextIntent = IntentType.LURE_CHARGE;
            this.intentValue = (this.type == EnemyType.ANKYLOSAURUS) ? 4 : 3;
            this.intentSecondary = 0;
        }

        int effectiveAura = (type == EnemyType.LUMINOUS_MINNOW) ? 0 : auraDamageBonus;


        if (type == EnemyType.FORGE_COLOSSUS)
            if (isColossus()) {
            addHeat(1);
        }

        switch (nextIntent) {
            case LURE_CHARGE -> {
                this.lureChargeStacks += Math.max(1, intentValue);
                this.block += (type == EnemyType.ANKYLOSAURUS) ? 4 : 3;
                this.submergedTurns++;
                if (this.submergedTurns >= 3) {
                    surfaceFromAbyss();
                    tickDownDebuffs();
                    return;
                }
            }
            case ATTACK -> {
                int bonusHeat = isColossus() ? overheatBonusDamage : 0;
                int dmgTaken = player.takeDamage(applyWeakenedModifier(intentValue + effectiveAura + bonusHeat));
                if (type == EnemyType.SABRE_TOOTH && dmgTaken > 0) {
                    this.permanentDamageBonus += 1; // Blood Frenzy
                }
                if (isBoss && intentSecondary > 0) {
                    this.armor += intentSecondary;
                }
            }

            case HEAVY_STRIKE -> {
                int totalDmg = intentValue + effectiveAura;
                if (type == EnemyType.ANGLERFISH && player.getPoison() > 0 && intentSecondary > 0) {
                    totalDmg += intentSecondary;
                } else if (type == EnemyType.ANKYLOSAURUS && bossPhase != 3) {
                    totalDmg = ((this.block > 0) ? 8 : 4) + permanentDamageBonus + effectiveAura;
                } else if (isColossus()) {
                    totalDmg += overheatBonusDamage;
                }
                int dmgTaken = player.takeDamage(applyWeakenedModifier(totalDmg));
                if (dmgTaken >= 0 && type != EnemyType.ANGLERFISH && intentSecondary > 0) {
                    player.applyArmorShred(intentSecondary, 2);
                }
            }
            case MULTI_STRIKE -> {
                int hits = Math.max(1, intentSecondary);
                int bonusHeat = (type == EnemyType.FORGE_COLOSSUS) ? overheatBonusDamage : 0;
                int perHitDmg = applyWeakenedModifier(intentValue + effectiveAura + bonusHeat);
                for (int i = 0; i < hits; i++) {
                    if (!player.isAlive()) break;
                    int dmgTaken = player.takeDamage(perHitDmg);
                    if (type == EnemyType.SABRE_TOOTH && dmgTaken > 0) {
                        this.permanentDamageBonus += 1;
                    }
                }
                if (type == EnemyType.LIONFISH) {
                    this.thorns = Math.max(this.thorns, 2); // Återställer Toxic Spines
                }
            }

            case COMBO_STRIKE -> {
                int bonusHeat = (type == EnemyType.FORGE_COLOSSUS) ? overheatBonusDamage : 0;
                int dmgTaken = player.takeDamage(applyWeakenedModifier(intentValue + effectiveAura + bonusHeat));
                if (type == EnemyType.SABRE_TOOTH && dmgTaken > 0) {
                    this.permanentDamageBonus += 1;
                }
                if (intentSecondary > 0) {
                    this.block += intentSecondary;
                }
                if (type == EnemyType.ARCH_MECHANIC) {
                    this.overclockAllyPending = true;
                }
            }

            case POISON_ATTACK -> {
                int dmgTaken = player.takeDamage(applyWeakenedModifier(intentValue + effectiveAura));
                if (dmgTaken > 0) {
                    player.addPoison(intentSecondary);
                    if (type == EnemyType.SABRE_TOOTH) {
                        this.permanentDamageBonus += 1;
                    }
                } else if (dmgTaken == 0) {
                    int reducedPoison = intentSecondary / 2;
                    if (reducedPoison > 0) {
                        player.addPoison(reducedPoison);
                    }
                }
            }

            case STARFIRE_BLAST -> {
                player.applyArmorShred(2, 3);
                int dmgTaken = player.takeDamage(applyWeakenedModifier(intentValue + effectiveAura));
                if (dmgTaken > 0) {
                    player.applyArmorShred(Math.max(3, intentSecondary), 3);
                }
            }
            case DEFEND -> {
                this.block = Math.max(this.block, intentValue);
                if (this.poison > 0) {
                    int cleanse = (this.baseBlock >= 5 || this.isBoss) ? 3 : 2;
                    this.poison = Math.max(0, this.poison - cleanse);
                }
            }

            case BUFF_ARMOR -> {
                this.armor += Math.max(1, intentValue);
                if (intentSecondary > 0) {
                    this.block += intentSecondary;
                }
            }
            case BUFF_DAMAGE -> {
                this.permanentDamageBonus += Math.max(1, intentValue);
                if (intentSecondary > 0) {
                    this.block += intentSecondary;
                }
            }
        }

        if (auraPoisonBonus > 0 && isAttackIntent() && player.isAlive()) {
            player.addPoison(auraPoisonBonus);
        }

        if (isColossus() && overheated) {
            triggerSteamVent(false);
        }

        tickDownDebuffs();
        rollNextIntent();
    }

    public void takeDamage(int damage) {
        int prevBlock = this.block;
        int effectiveArmor = submerged ? 0 : getEffectiveArmor();
        int damageAfterArmor = Math.max(0, damage - effectiveArmor);
        int remainingDamage = Math.max(0, damageAfterArmor - block);
        if (block >= damageAfterArmor) {
            block -= damageAfterArmor;
        } else {
            block = 0;
            if (submerged) {
                lureHp = Math.max(0, lureHp - remainingDamage);
                if (lureHp <= 0) {
                    surfaceFromAbyss();
                }
            } else {
                hp = Math.max(0, hp - remainingDamage);
            }
        }

        if (isColossus() && damage > 0 && isAlive()) {
            boolean blockBroken = (prevBlock > 0 && this.block == 0);
            if (blockBroken && this.heat >= CRITICAL_HEAT) {
                triggerSteamVent(true);
            } else {
                addHeat(1);
            }
        }
    }

    public void takeTrueDamage(int damage) {
        if (damage <= 0) return;
        if (submerged) {
            lureHp = Math.max(0, lureHp - damage);
            if (lureHp <= 0) {
                surfaceFromAbyss();
            }
        } else {
            hp = Math.max(0, hp - damage);
        }
    }

    // ==========================================
    // STATUS, GIFT & DEBUFFS
    // ==========================================
    private void tickDownDebuffs() {
        if (armorShredTurns > 0) {
            armorShredTurns--;
            if (armorShredTurns == 0) {
                armorShred = 0;
            }
        }
        if (weakenedTurns > 0) {
            weakenedTurns--;
            if (weakenedTurns == 0) {weakenedPercent = 0;
                weakenedMinFlatReduction = 0;
            }
        }
    }
    public void gainBlock(int amount) {
        if (amount > 0) this.block += amount;
    }
    public void gainArmor(int amount) {
        if (amount > 0) this.armor += amount;
    }
    public void applyArmorShred(int amount, int turns) {
        this.armorShred = Math.max(this.armorShred, amount);
        this.armorShredTurns = Math.max(this.armorShredTurns, turns);
    }
    public void applyWeakened(int percent, int turns) {
        applyWeakened(percent, turns, 0);
    }
    public void applyWeakened(int percent, int turns, int minFlatReduction) {
        this.weakenedPercent = Math.max(this.weakenedPercent, percent);
        this.weakenedTurns = Math.max(this.weakenedTurns, turns);
        this.weakenedMinFlatReduction = Math.max(this.weakenedMinFlatReduction, minFlatReduction);
    }
    private int applyWeakenedModifier(int rawDamage) {
        if (rawDamage <= 0 || (weakenedPercent <= 0 && weakenedMinFlatReduction <= 0)) {
            return rawDamage;
        }
        int pctReduction = (weakenedPercent > 0)
                ? (int) Math.round(rawDamage * (weakenedPercent / 100.0))
                : 0;

        // Dela det fasta reduktionsgolvet med antal träffar om fienden kör Multi-Strike
        int flatFloor = 0;
        if (weakenedMinFlatReduction > 0) {
            int hits = (nextIntent == IntentType.MULTI_STRIKE) ? Math.max(1, intentSecondary) : 1;
            int perHitFlat = (int) Math.ceil((double) weakenedMinFlatReduction / hits);
            flatFloor = Math.min(rawDamage - 1, perHitFlat);
        }

        int reduction = Math.max(pctReduction, flatFloor);
        return Math.max(1, rawDamage - Math.max(0, reduction));
    }
    public int applyPoison(int stacks) {
        if (stacks <= 0) {
            lastPoisonResistedCount = 0;
            return 0;
        }
        int cap = getMaxPoisonCap();
        double effectiveResist = getEffectivePoisonResistance();
        int landed = 0;
        int resisted = 0;
        for (int i = 0; i < stacks; i++) {
            if (this.poison + landed >= cap) break;
            if (rand.nextDouble() >= effectiveResist) {
                landed++;
            } else {
                resisted++;
            }
        }
        this.lastPoisonResistedCount = resisted;
        this.poison += landed;
        return landed;
    }
    public int triggerPoison() {
        if (poison <= 0) return 0;
        int dmg = poison;
        if (submerged) {
            lureHp = Math.max(0, lureHp - dmg);
            if (lureHp <= 0) {
                surfaceFromAbyss();
            }
        } else {
            hp = Math.max(0, hp - dmg);
            if (isColossus() && isAlive()) {
                addHeat(1);
            }
        }
        poison = Math.max(0, poison - GameBalance.ENEMY_POISON_DECAY_PER_TURN);
        return dmg;
    }

    public void addPermanentDamageBonus(int amount) {
        if (amount <= 0) return;
        this.permanentDamageBonus += amount;
        if (nextIntent == IntentType.ATTACK || nextIntent == IntentType.HEAVY_STRIKE
                || nextIntent == IntentType.MULTI_STRIKE || nextIntent == IntentType.POISON_ATTACK
                || nextIntent == IntentType.STARFIRE_BLAST || nextIntent == IntentType.COMBO_STRIKE) {
            this.intentValue += amount;
        }
    }

    // ==========================================
// HJÄLPMETODER & VISUELLT TILLSTÅND
// ==========================================
    public boolean isTauntEligible() {
        return switch (type) {
            case RAZOR_CRAB, ENRAGED_BEAR, MARBLE_AEGIS, BRASS_SENTINEL, STAR_PANGOLIN, TEMPLE_GOLEM -> true;
            case ANKYLOSAURUS -> !submerged;
            default -> false;
        };
    }
    public boolean hasActiveTaunt() {
        return isAlive() && !submerged && isTauntEligible() && block > 0;
    }
    public boolean isAttackIntent() {
        return nextIntent == IntentType.ATTACK
                || nextIntent == IntentType.HEAVY_STRIKE
                || nextIntent == IntentType.MULTI_STRIKE
                || nextIntent == IntentType.COMBO_STRIKE
                || nextIntent == IntentType.POISON_ATTACK
                || nextIntent == IntentType.STARFIRE_BLAST;
    }
    public int getEffectiveArmor() {
        return Math.max(-5, this.armor - this.armorShred);
    }
    public double getEffectivePoisonResistance() {
        double shredPenalty = (armorShredTurns > 0) ? (armorShred * GameBalance.ENEMY_ARMOR_POISON_RESIST_PER_POINT) : 0.0;
        double weakenPenalty = (weakenedTurns > 0) ? (weakenedPercent / 100.0) : 0.0;
        return Math.max(0.0, Math.min(GameBalance.MAX_ENEMY_POISON_RESIST, poisonResistance - shredPenalty - weakenPenalty));
    }
    public int getDamageAuraBonus() {
        return (type == EnemyType.LUMINOUS_MINNOW && isAlive()) ? 1 : 0;
    }
    public int getPoisonAuraBonus() {
        return (type == EnemyType.SPORE_PUFF && isAlive() && turnCount >= 2) ? 1 : 0;
    }
    public String getSpriteKey() {
        if (type == EnemyType.ANGLERFISH && submerged) return "anglerfish_submerged";
        if (type == EnemyType.ANKYLOSAURUS && submerged) return "ankylosaurus_submerged";
        if (type == EnemyType.FORGE_COLOSSUS && (overheated || heat >= CRITICAL_HEAT)) return "forgecolossus_overheat";
        if (type == EnemyType.TIDE_COLOSSUS && (overheated || heat >= CRITICAL_HEAT)) return "tidecolossus_overheat";
        return enemyName.toLowerCase().replaceAll("[^a-z0-9]", "");
    }
    public String getDisplayName() {
        if (type == EnemyType.ANGLERFISH && submerged) return "Anglerfish Lure";
        if (type == EnemyType.ANKYLOSAURUS && submerged) return "Ankylosaurus (Shell Lock)";
        if (type == EnemyType.FORGE_COLOSSUS && overheated) return "Colossus (OVERHEAT)";
        if (type == EnemyType.TIDE_COLOSSUS && overheated) return "Tide Colossus (SURGE)";
        return enemyName;
    }

    public boolean consumeSteamVentForcedFlag() {
        boolean flag = steamVentForcedByPlayer;
        steamVentForcedByPlayer = false;
        return flag;
    }
    public boolean consumeSteamVentPendingFlag() {
        boolean flag = steamVentPending;
        steamVentPending = false;
        return flag;
    }
    private boolean isColossus() {
        return type == EnemyType.FORGE_COLOSSUS || type == EnemyType.TIDE_COLOSSUS;
    }

    // ==========================================
// PACKAGE-PRIVATE HOOKS FÖR EnemyAI
// ==========================================
    void incrementTurnCount() { this.turnCount++; }
    int getTurnCount() { return turnCount; }
    int getMinDamage() { return minDamage; }
    int getMaxDamage() { return maxDamage; }
    int getBaseBlock() { return baseBlock; }
    int getRawArmor() { return armor; }
    public int getBossPhase() { return bossPhase; }
    void setBossPhase(int bossPhase) { this.bossPhase = bossPhase; }
    void setSubmerged(boolean submerged) { this.submerged = submerged; }
    void setLureHp(int lureHp) { this.lureHp = lureHp; }
    void setLureMaxHp(int lureMaxHp) { this.lureMaxHp = lureMaxHp; }
    void setLureChargeStacks(int lureChargeStacks) { this.lureChargeStacks = lureChargeStacks; }
    void setSubmergedTurns(int submergedTurns) { this.submergedTurns = submergedTurns; }
    void setBlock(int block) { this.block = block; }
    void setHeat(int heat) { this.heat = heat; }
    void setOverheated(boolean overheated) { this.overheated = overheated; }
    void addOverheatBonusDamage(int bonus) { this.overheatBonusDamage += bonus; }
    void setOverheatBonusDamage(int value) { this.overheatBonusDamage = value; }
    void setSteamVentFlags(boolean pending, boolean forcedByPlayer) {
        this.steamVentPending = pending;
        this.steamVentForcedByPlayer = forcedByPlayer;
    }
    void setIntent(IntentType intent, int value, int secondary) {
        this.nextIntent = intent;
        this.intentValue = value;
        this.intentSecondary = secondary;
    }

    public boolean consumeOverclockAllyFlag() {
        boolean flag = overclockAllyPending;
        overclockAllyPending = false;
        return flag;
    }

    // ==========================================
// PUBLIKA GETTERS & SETTERS
// ==========================================
    public int getThorns() { return thorns; }
    public void addThorns(int amount) { if (amount > 0) this.thorns += amount; }
    public EnemyType getType() { return type; }
    public String getEnemyName() { return enemyName; }
    public int getAttackDamage() { return isAttackIntent() ? applyWeakenedModifier(intentValue) : intentValue; }
    public IntentType getNextIntent() { return nextIntent; }
    public int getIntentValue() { return isAttackIntent() ? applyWeakenedModifier(intentValue) : intentValue; }
    public int getIntentSecondary() { return intentSecondary; }
    public int getHp() { return hp; }
    public int getBlock() { return block; }
    public int getArmor() { return getEffectiveArmor(); }
    public int getArmorShred() { return armorShred; }
    public int getArmorShredTurns() { return armorShredTurns; }
    public int getWeakenedPercent() { return weakenedPercent; }
    public int getWeakenedTurns() { return weakenedTurns; }
    public int getPoison() { return poison; }
    public int getLastPoisonResistedCount() { return lastPoisonResistedCount; }
    public int getMaxPoisonCap() { return GameBalance.getEnemyPoisonCapForAct(type.getAct()); }
    public void setPoison(int newPoison) { setPoison(newPoison, getMaxPoisonCap()); }
    public void setPoison(int newPoison, int cap) { this.poison = Math.max(0, Math.min(cap, newPoison)); }
    public double getBasePoisonResistance() { return poisonResistance; }
    public double getPoisonResistance() { return getEffectivePoisonResistance(); }
    public boolean isBoss() { return isBoss; }
    public boolean isAlive() { return hp > 0; }
    public int getPermanentDamageBonus() { return permanentDamageBonus; }
    public boolean isSubmerged() { return submerged; }
    public int getLureHp() { return lureHp; }
    public int getLureMaxHp() { return lureMaxHp; }
    public int getLureChargeStacks() { return lureChargeStacks; }
    public int getHeat() { return heat; }
    public int getMaxHeat() { return MAX_HEAT; }
    public boolean isCriticalHeat() { return isColossus() && heat >= CRITICAL_HEAT && !overheated; }
    public boolean isOverheated() { return overheated; }
    public int getOverheatBonusDamage() { return overheatBonusDamage; }
    public int getCreditReward() {
        int base = (cp * 2) + rand.nextInt(cp + 1);
        return isBoss ? base + GameBalance.BOSS_BONUS_GOLD : base;
    }
}