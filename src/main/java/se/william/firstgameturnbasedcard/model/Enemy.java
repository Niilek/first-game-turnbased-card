package se.william.firstgameturnbasedcard.model;

import java.util.Objects;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

public class Enemy {

    public enum IntentType {
        ATTACK,
        POISON_ATTACK,
        DEFEND,
        BUFF_ARMOR,
        MULTI_STRIKE,
        HEAVY_STRIKE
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
    private int poison = 0;
    private int lastPoisonResistedCount = 0;
    private final boolean isBoss;
    private final double poisonResistance;
    private int turnCount = 0;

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

        rollNextIntent();
    }

    public void rollNextIntent() {
        turnCount++;
        int roll = ThreadLocalRandom.current().nextInt(100);

        // ==========================================
        // 1. BOSS-MÖNSTER (Unika taktiska cykler)
        // ==========================================
        if (type.isBoss()) {
            switch (type) {
                case ANGLERFISH -> {
                    int phase = (turnCount - 1) % 3;
                    if (phase == 0) {
                        nextIntent = IntentType.POISON_ATTACK;
                        intentValue = 4;
                        intentSecondary = 3;
                    } else if (phase == 1) {
                        nextIntent = IntentType.DEFEND;
                        intentValue = 8;
                        intentSecondary = (armor < 2) ? 1 : 0;
                    } else {
                        nextIntent = IntentType.HEAVY_STRIKE;
                        intentValue = 10;
                        intentSecondary = 6; // +6 bonusdmg (totalt 16) om spelaren är förgiftad!
                    }
                }
                case ANKYLOSAURUS -> {
                    int phase = (turnCount - 1) % 3;
                    if (phase == 0) {
                        nextIntent = IntentType.DEFEND;
                        intentValue = 14;
                        intentSecondary = (armor < 4) ? 1 : 0;
                    } else if (phase == 1) {
                        nextIntent = IntentType.HEAVY_STRIKE;
                        intentValue = (this.block > 0) ? 15 : 6;
                        intentSecondary = 0;
                    } else {
                        nextIntent = IntentType.MULTI_STRIKE;
                        intentValue = 5;
                        intentSecondary = 2;
                    }
                }
                case FORGE_COLOSSUS -> {
                    int phase = (turnCount - 1) % 3;
                    if (phase == 0) {
                        nextIntent = IntentType.DEFEND;
                        intentValue = 8;
                        intentSecondary = (armor < 6) ? 2 : 0;
                    } else if (phase == 1) {
                        nextIntent = IntentType.MULTI_STRIKE;
                        intentValue = 8;
                        intentSecondary = 2;
                    } else {
                        nextIntent = IntentType.HEAVY_STRIKE;
                        intentValue = 18;
                        intentSecondary = 2; // Vent Steam: tappar 2 Armor efter smällen
                    }
                }
                case STARFIRE_DRAGON -> {
                    int phase = (turnCount - 1) % 4;
                    if (phase == 0) {
                        nextIntent = IntentType.POISON_ATTACK;
                        intentValue = 9;
                        intentSecondary = 4;
                    } else if (phase == 1) {
                        nextIntent = IntentType.MULTI_STRIKE;
                        intentValue = 5;
                        intentSecondary = 3;
                    } else if (phase == 2) {
                        nextIntent = IntentType.DEFEND;
                        intentValue = 16;
                        intentSecondary = (armor < 5) ? 1 : 0;
                    } else {
                        nextIntent = IntentType.HEAVY_STRIKE;
                        intentValue = 26;
                        intentSecondary = 0;
                    }
                }
                default -> {
                    int phase = (turnCount - 1) % 3;
                    if (phase == 0 && armor < 6) {
                        nextIntent = IntentType.BUFF_ARMOR;
                        intentValue = 1;
                        intentSecondary = 0;
                    } else if (phase == 1) {
                        nextIntent = IntentType.MULTI_STRIKE;
                        intentValue = 7;
                        intentSecondary = 2;
                    } else {
                        nextIntent = IntentType.HEAVY_STRIKE;
                        intentValue = maxDamage + 3;
                        intentSecondary = 0;
                    }
                }
            }
            return;
        }

        // ==========================================
        // 2. ELITE-MÖNSTER (Speglar Elite-kortet)
        // ==========================================
        if (type.isElite()) {
            switch (type) {
                case LIONFISH -> {
                    if (turnCount % 2 == 1) {
                        nextIntent = IntentType.POISON_ATTACK;
                        intentValue = 5;
                        intentSecondary = 3;
                    } else {
                        nextIntent = IntentType.MULTI_STRIKE;
                        intentValue = 4;
                        intentSecondary = 2; // 2x4 = 8 skada!
                    }
                }
                case SABRE_TOOTH -> {
                    int phase = (turnCount - 1) % 3;
                    if (phase == 0) {
                        nextIntent = IntentType.ATTACK;
                        intentValue = ThreadLocalRandom.current().nextInt(7, 10);
                        intentSecondary = 0;
                    } else if (phase == 1) {
                        nextIntent = IntentType.POISON_ATTACK;
                        intentValue = 5;
                        intentSecondary = 4;
                    } else {
                        nextIntent = IntentType.DEFEND;
                        intentValue = 8;
                        intentSecondary = 0;
                    }
                }
                case ARCH_MECHANIC -> {
                    int phase = (turnCount - 1) % 3;
                    if (phase == 0 && armor < 5) {
                        nextIntent = IntentType.BUFF_ARMOR;
                        intentValue = 1;
                        intentSecondary = 0;
                    } else if (phase == 1) {
                        nextIntent = IntentType.HEAVY_STRIKE;
                        intentValue = 12;
                        intentSecondary = 0;
                    } else {
                        nextIntent = IntentType.DEFEND;
                        intentValue = 10;
                        intentSecondary = 0;
                    }
                }
                case NEBULA_MANTIS -> {
                    int phase = (turnCount - 1) % 3;
                    if (phase == 0) {
                        nextIntent = IntentType.MULTI_STRIKE;
                        intentValue = 8;
                        intentSecondary = 2;
                    } else if (phase == 1) {
                        nextIntent = IntentType.DEFEND;
                        intentValue = 11;
                        intentSecondary = 0;
                    } else {
                        nextIntent = IntentType.HEAVY_STRIKE;
                        intentValue = 19;
                        intentSecondary = 0;
                    }
                }
                default -> {
                    nextIntent = IntentType.ATTACK;
                    intentValue = ThreadLocalRandom.current().nextInt(minDamage, maxDamage + 1);
                    intentSecondary = 0;
                }
            }
            return;
        }

        // ==========================================
        // 3. VANLIGA FIENDER
        // ==========================================
        boolean canPoison = (type == EnemyType.MORAY
                || type == EnemyType.VENOM_VIPER
                || type == EnemyType.TEMPLE_BASILISK
                || type == EnemyType.ASTRAL_OCTOPUS);

        boolean canArmorBuff = (type == EnemyType.RAZOR_CRAB
                || type == EnemyType.CLOCKWORK_SCARAB
                || type == EnemyType.BRASS_SENTINEL
                || type == EnemyType.STAR_PANGOLIN
                || type == EnemyType.TEMPLE_GOLEM);

        int maxArmorCap = 3;

        if (canPoison && roll < 36) {
            nextIntent = IntentType.POISON_ATTACK;
            intentValue = Math.max(1, minDamage / 2);intentSecondary = GameBalance.getEnemyPoisonStacksForAct(type.getAct());
        } else if (canArmorBuff && armor < maxArmorCap && roll < 24) {
            nextIntent = IntentType.BUFF_ARMOR;
            intentValue = 1;
            intentSecondary = 0;
        } else if (turnCount > 1 && roll < 26) {
            nextIntent = IntentType.DEFEND;
            int scaledBlock = Math.max(3, baseBlock + type.getAct());
            intentValue = scaledBlock;
            intentSecondary = 0;
        } else {
            nextIntent = IntentType.ATTACK;
            int bound = Math.max(minDamage, maxDamage);
            intentValue = ThreadLocalRandom.current().nextInt(minDamage, bound + 1);
            intentSecondary = 0;
        }
    }
    public void performTurn(Player player) {
        if (!isAlive()) return;
        if (nextIntent == null) {
            rollNextIntent();
        }
        switch (nextIntent) {
            case ATTACK -> {
                player.takeDamage(applyWeakenedModifier(intentValue));
                if (isBoss && intentSecondary > 0) {
                    this.armor += intentSecondary;
                }
            }
            case HEAVY_STRIKE -> {
                int totalDmg = intentValue;
                if (type == EnemyType.ANGLERFISH && player.getPoison() > 0) {
                    totalDmg += intentSecondary;
                } else if (type == EnemyType.ANKYLOSAURUS) {
                    totalDmg = (this.block > 0) ? 15 : 6;
                }
                player.takeDamage(applyWeakenedModifier(totalDmg));
                if (type == EnemyType.FORGE_COLOSSUS && intentSecondary > 0) {
                    this.armor = Math.max(0, this.armor - intentSecondary);
                }
            }
            case MULTI_STRIKE -> {
                int hits = Math.max(1, intentSecondary);
                int perHitDmg = applyWeakenedModifier(intentValue);
                for (int i = 0; i < hits; i++) {
                    if (!player.isAlive()) break;
                    player.takeDamage(perHitDmg);
                }
            }
            case POISON_ATTACK -> {
                int dmgTaken = player.takeDamage(applyWeakenedModifier(intentValue));
                if (dmgTaken > 0) {
                    player.addPoison(intentSecondary);
                } else if (dmgTaken == 0) {
                    int reducedPoison = intentSecondary / 2;
                    if (reducedPoison > 0) {
                        player.addPoison(reducedPoison);
                    }
                }
            }
            case DEFEND -> {
                this.block = Math.max(this.block, intentValue);
                if (isBoss && intentSecondary > 0) {
                    this.armor += intentSecondary;
                }
            }
            case BUFF_ARMOR -> this.armor += Math.max(1, intentValue);
        }
        if (armorShredTurns > 0) {
            armorShredTurns--;
            if (armorShredTurns == 0) {
                armorShred = 0;
            }
        }
        if (weakenedTurns > 0) {
            weakenedTurns--;
            if (weakenedTurns == 0) {
                weakenedPercent = 0;
            }
        }
        rollNextIntent();
    }
    public void applyArmorShred(int amount, int turns) {
        this.armorShred = Math.max(this.armorShred, amount);
        this.armorShredTurns = Math.max(this.armorShredTurns, turns);
    }
    public void applyWeakened(int percent, int turns) {
        this.weakenedPercent = Math.max(this.weakenedPercent, percent);
        this.weakenedTurns = Math.max(this.weakenedTurns, turns);
    }
    private int applyWeakenedModifier(int rawDamage) {
        if (weakenedPercent <= 0 || rawDamage <= 0) return rawDamage;
        double mult = Math.max(0.0, 1.0 - (weakenedPercent / 100.0));
        return Math.max(1, (int) Math.round(rawDamage * mult));
    }
    private boolean isAttackIntent() {
        return nextIntent == IntentType.ATTACK
                || nextIntent == IntentType.HEAVY_STRIKE
                || nextIntent == IntentType.MULTI_STRIKE
                || nextIntent == IntentType.POISON_ATTACK;
    }
    public int getEffectiveArmor() {
        return Math.max(-5, this.armor - this.armorShred);
    }
    public double getEffectivePoisonResistance() {
        double dynamicBonus = getEffectiveArmor() * GameBalance.ENEMY_ARMOR_POISON_RESIST_PER_POINT;
        return Math.min(GameBalance.MAX_ENEMY_POISON_RESIST, poisonResistance + dynamicBonus);
    }
    public void takeDamage(int damage) {
        int damageAfterArmor = Math.max(0, damage - getEffectiveArmor());
        int remainingDamage = Math.max(0, damageAfterArmor - block);
        if (block >= damageAfterArmor) {
            block -= damageAfterArmor;
        } else {
            block = 0;
            hp = Math.max(0, hp - remainingDamage);
        }
    }
    public boolean isAlive() {
        return hp > 0;
    }
    public int getCreditReward() {
        int base = (cp * 2) + rand.nextInt(cp + 1);
        return isBoss ? base + GameBalance.BOSS_BONUS_GOLD : base;
    }
    public int triggerPoison() {
        if (poison <= 0) {
            lastPoisonResistedCount = 0;
            return 0;
        }
        double effectiveResist = getEffectivePoisonResistance();
        int dmg = 0;
        int resisted = 0;
        for (int i = 0; i < poison; i++) {
            if (rand.nextDouble() >= effectiveResist) {
                dmg++;
            } else {
                resisted++;
            }
        }
        this.lastPoisonResistedCount = resisted;
        hp = Math.max(0, hp - dmg);
        poison--;
        return dmg;
    }
    public int getLastPoisonResistedCount() {
        return lastPoisonResistedCount;
    }
    public int getMaxPoisonCap() {
        return GameBalance.getEnemyPoisonCapForAct(type.getAct());
    }
    public void setPoison(int newPoison) {
        setPoison(newPoison, getMaxPoisonCap());
    }
    public void setPoison(int newPoison, int cap) {
        this.poison = Math.max(0, Math.min(cap, newPoison));
    }
    public EnemyType getType() { return type; }
    public String getEnemyName() { return enemyName; }
    public int getAttackDamage() { return isAttackIntent() ? applyWeakenedModifier(intentValue) : intentValue; }
    public IntentType getNextIntent() { return nextIntent; }
    public int getIntentValue() { return isAttackIntent() ? applyWeakenedModifier(intentValue) : intentValue; }
    public int getIntentSecondary() { return intentSecondary; }
    public int getHp() { return hp; }
    public int getBlock() { return block; }
    public int getArmor() { return getEffectiveArmor(); }
    public int getArmorShredTurns() { return armorShredTurns; }
    public int getWeakenedPercent() { return weakenedPercent; }
    public int getWeakenedTurns() { return weakenedTurns; }
    public int getPoison() { return poison; }
    public double getBasePoisonResistance() { return poisonResistance; }
    public double getPoisonResistance() { return getEffectivePoisonResistance(); }
    public boolean isBoss() { return isBoss; }
    public int getArmorShred() { return armorShred; }
}