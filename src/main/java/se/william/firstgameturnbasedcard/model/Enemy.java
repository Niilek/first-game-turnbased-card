package se.william.firstgameturnbasedcard.model;

import java.util.Objects;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

public class Enemy {

    public enum IntentType {
        ATTACK,
        POISON_ATTACK,
        STARFIRE_BLAST,
        DEFEND,
        BUFF_ARMOR,
        BUFF_DAMAGE,   // <-- NY: Bruiser buffar sin egen skada (+2/+3 dmg) + 2 Block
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

        rollNextIntent();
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
    // BOSS ACT 3 — FORGE COLOSSUS (PRESSURE / STEAM VENT)
    // ==========================================
    public int getHeat() {
        return heat;
    }

    public int getMaxHeat() {
        return MAX_HEAT;
    }

    public boolean isCriticalHeat() {
        return type == EnemyType.FORGE_COLOSSUS && heat >= CRITICAL_HEAT && !overheated;
    }

    public boolean isOverheated() {
        return overheated;
    }

    public int getOverheatBonusDamage() {
        return overheatBonusDamage;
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

    public void addHeat(int amount) {
        if (type != EnemyType.FORGE_COLOSSUS || amount <= 0) return;
        int prevHeat = heat;
        heat = Math.min(MAX_HEAT, heat + amount);

        if (prevHeat < CRITICAL_HEAT && heat >= CRITICAL_HEAT) {
            overheatBonusDamage += 2;
        }
        if (heat >= MAX_HEAT) {
            if (!overheated) {
                overheated = true;
                overheatBonusDamage += 2;
            }
        }
    }

    public void triggerSteamVent(boolean forcedByPlayer) {
        if (type != EnemyType.FORGE_COLOSSUS) return;
        this.heat = 0;
        this.overheated = false;
        this.overheatBonusDamage = 0;
        this.block = 0;
        applyArmorShred(2, 2);
        this.steamVentPending = true;
        this.steamVentForcedByPlayer = forcedByPlayer;
    }

    // ==========================================
    // BOSS FAS 2 — ABYSSAL LURE & SHELL LOCK
    // ==========================================
    public boolean shouldTriggerSubmergePhase() {
        return (type == EnemyType.ANGLERFISH || type == EnemyType.ANKYLOSAURUS)
                && bossPhase == 1
                && isAlive()
                && hp <= (type.getMaxHp() / 2);
    }

    public void enterSubmergePhase() {
        this.bossPhase = 2;
        this.submerged = true;
        this.lureChargeStacks = 0;
        this.submergedTurns = 0;
        this.nextIntent = IntentType.LURE_CHARGE;
        this.intentSecondary = 0;

        if (type == EnemyType.ANKYLOSAURUS) {
            this.lureMaxHp = 18; // Shell Lock-sköldmätare
            this.lureHp = lureMaxHp;
            this.block += 6;
            this.intentValue = 4; // +4 Tail Quake-skada per runda
        } else {
            this.lureMaxHp = 13;
            this.lureHp = lureMaxHp;
            this.block += 4;
            this.intentValue = 3; // +3 Eruption-skada per runda
        }
    }

    public void surfaceFromAbyss() {
        if (!submerged) return;
        this.submerged = false;
        this.bossPhase = 3;
        this.lureHp = 0;

        if (type == EnemyType.ANKYLOSAURUS) {
            this.nextIntent = IntentType.MULTI_STRIKE;
            this.intentValue = 5 + permanentDamageBonus;
            this.intentSecondary = 2;
        } else {
            this.nextIntent = IntentType.HEAVY_STRIKE;
            this.intentValue = 5 + lureChargeStacks; // Abyssal Eruption
            this.intentSecondary = 0;
        }
    }

    public boolean isSubmerged() {
        return submerged;
    }

    public int getLureHp() {
        return lureHp;
    }

    public int getLureMaxHp() {
        return lureMaxHp;
    }

    public int getLureChargeStacks() {
        return lureChargeStacks;
    }

    public int getDamageAuraBonus() {
        return (type == EnemyType.LUMINOUS_MINNOW && isAlive()) ? 1 : 0;
    }

    public int getPoisonAuraBonus() {
        return (type == EnemyType.SPORE_PUFF && isAlive() && turnCount >= 2) ? 1 : 0;
    }

    public String getSpriteKey() {
        if (type == EnemyType.ANGLERFISH && submerged) {
            return "anglerfish_submerged";
        }
        if (type == EnemyType.ANKYLOSAURUS && submerged) {
            return "ankylosaurus_submerged";
        }
        if (type == EnemyType.FORGE_COLOSSUS && (overheated || heat >= CRITICAL_HEAT)) {
            return "forge_colossus_overheat";
        }
        return enemyName.toLowerCase().replaceAll("[^a-z0-9]", "");
    }

    public String getDisplayName() {
        if (type == EnemyType.ANGLERFISH && submerged) {
            return "Anglerfish Lure";
        }
        if (type == EnemyType.ANKYLOSAURUS && submerged) {
            return "Ankylosaurus (Shell Lock)";
        }
        if (type == EnemyType.FORGE_COLOSSUS && overheated) {
            return "Colossus (OVERHEAT)";
        }
        return enemyName;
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
                    if (submerged) {
                        nextIntent = IntentType.LURE_CHARGE;
                        intentValue = 3;
                        intentSecondary = 0;
                        return;
                    }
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
                        intentSecondary = 5; // +5 bonusdmg (totalt 15) om spelaren är förgiftad!
                    }
                }
                case ANKYLOSAURUS -> {
                    if (submerged) {
                        nextIntent = IntentType.LURE_CHARGE;
                        intentValue = 4;
                        intentSecondary = 0;
                        return;
                    }
                    int phase = (turnCount - 1) % 3;
                    if (phase == 0) {
                        nextIntent = IntentType.DEFEND;
                        intentValue = 10;
                        intentSecondary = (armor < 3) ? 1 : 0;
                    } else if (phase == 1) {
                        nextIntent = IntentType.HEAVY_STRIKE;
                        intentValue = ((this.block > 0) ? 12 : 6) + permanentDamageBonus;
                        intentSecondary = 0;
                    } else {
                        nextIntent = IntentType.MULTI_STRIKE;
                        intentValue = 5 + permanentDamageBonus;
                        intentSecondary = 2;
                    }
                }
                case FORGE_COLOSSUS -> {
                    int phase = (turnCount - 1) % 3;
                    if (phase == 0) {
                        nextIntent = IntentType.DEFEND;
                        intentValue = 10;
                        intentSecondary = (armor < 5) ? 1 : 0;
                    } else if (phase == 1) {
                        nextIntent = IntentType.MULTI_STRIKE;
                        intentValue = 5 + overheatBonusDamage;
                        intentSecondary = 3;
                    } else {
                        nextIntent = IntentType.HEAVY_STRIKE;
                        intentValue = 16 + overheatBonusDamage;
                        intentSecondary = 0;
                    }
                }
                case STARFIRE_DRAGON -> {
                    int phase = (turnCount - 1) % 4;
                    if (phase == 0) {
                        nextIntent = IntentType.STARFIRE_BLAST;
                        intentValue = 18 + permanentDamageBonus;
                        intentSecondary = 3; // Max Armor Shred (-2 om helt blockad, -3 om den träffar HP)
                    } else if (phase == 1) {
                        nextIntent = IntentType.MULTI_STRIKE;
                        intentValue = 7 + permanentDamageBonus;
                        intentSecondary = 3;
                    } else if (phase == 2) {
                        nextIntent = IntentType.DEFEND;
                        intentValue = 16;
                        intentSecondary = (armor < 5) ? 1 : 0;
                    } else {
                        nextIntent = IntentType.HEAVY_STRIKE;
                        intentValue = 26 + permanentDamageBonus;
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
// 2. ELITE-MÖNSTER
// ==========================================
        if (type.isElite()) {
            switch (type) {
                case LIONFISH -> {
                    int phase = (turnCount - 1) % 3;
                    if (phase == 0) {
                        nextIntent = IntentType.POISON_ATTACK;
                        intentValue = 5;
                        intentSecondary = 2;
                    } else if (phase == 1) {
                        nextIntent = IntentType.MULTI_STRIKE;
                        intentValue = 4;
                        intentSecondary = 2;
                    } else {
                        nextIntent = IntentType.ATTACK;
                        intentValue = ThreadLocalRandom.current().nextInt(minDamage, maxDamage + 1);
                        intentSecondary = 0;
                    }
                }
                case SABRE_TOOTH -> {
                    int phase = (turnCount - 1) % 3;
                    if (phase == 0) {
                        nextIntent = IntentType.POISON_ATTACK;
                        intentValue = 5 + permanentDamageBonus;
                        intentSecondary = 3;
                    } else if (phase == 1) {
                        nextIntent = IntentType.COMBO_STRIKE;
                        intentValue = 5 + permanentDamageBonus;
                        intentSecondary = 4;
                    } else {
                        nextIntent = IntentType.MULTI_STRIKE;
                        intentValue = 4 + permanentDamageBonus;
                        intentSecondary = 2;
                    }
                }
                case ARCH_MECHANIC -> {
                    int phase = (turnCount - 1) % 3;
                    if (phase == 0) {
                        nextIntent = IntentType.HEAVY_STRIKE;
                        intentValue = 13;
                        intentSecondary = 2; // Applicerar -2 Armor Shred (2t)
                    } else if (phase == 1) {
                        nextIntent = IntentType.MULTI_STRIKE;
                        intentValue = 6;
                        intentSecondary = 2; // 6x2 dmg
                    } else {
                        nextIntent = IntentType.COMBO_STRIKE;
                        intentValue = 8;
                        intentSecondary = 7; // 8 dmg + 7 Block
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
// 3. SPAWN-ONLY ADDS & VANLIGA FIENDER
// ==========================================
        if (type == EnemyType.ABYSSAL_JELLY) {
            int phase = (turnCount - 1) % 3;
            if (phase == 0) {
                nextIntent = IntentType.POISON_ATTACK;
                intentValue = 3;
                intentSecondary = 2;
            } else if (phase == 1) {
                nextIntent = IntentType.ATTACK;
                intentValue = ThreadLocalRandom.current().nextInt(minDamage, maxDamage + 1);
                intentSecondary = 0;
            } else {
                nextIntent = IntentType.DEFEND;
                intentValue = 3;
                intentSecondary = 0;
            }
            return;
        }
        if (type == EnemyType.LUMINOUS_MINNOW) {
            nextIntent = IntentType.ATTACK;
            intentValue = ThreadLocalRandom.current().nextInt(minDamage, maxDamage + 1);
            intentSecondary = 0;
            return;
        }
        if (type == EnemyType.ELECTRIC_EEL) {
            int phase = (turnCount - 1) % 3;
            if (phase == 0) {
                nextIntent = IntentType.BUFF_DAMAGE;
                intentValue = 2; // Laddar upp inför Shock Arc
                intentSecondary = 2; // +2 Block
            } else if (phase == 1) {
                nextIntent = IntentType.MULTI_STRIKE;
                intentValue = 2 + permanentDamageBonus; // 2x (2+2 = 4 dmg) = 8 totalt (eller 1+2 = 3x2 = 6 totalt)
                intentSecondary = 2;
            } else {
                nextIntent = IntentType.ATTACK;
                intentValue = ThreadLocalRandom.current().nextInt(minDamage, maxDamage + 1);
                intentSecondary = 0;
            }
            return;
        }
        if (type == EnemyType.THORNBACK_BEETLE) {
            if (turnCount % 2 == 1) {
                nextIntent = IntentType.DEFEND;
                intentValue = 5;
                intentSecondary = 0;
            } else {
                nextIntent = IntentType.ATTACK;
                intentValue = ThreadLocalRandom.current().nextInt(minDamage, maxDamage + 1);
                intentSecondary = 0;
            }
            return;
        }
        if (type == EnemyType.SPORE_PUFF) {
            if (turnCount == 1) {
                nextIntent = IntentType.DEFEND;
                intentValue = 2; // Laddar upp sporer på runda 1
                intentSecondary = 0;
            } else if (turnCount % 2 == 0) {
                nextIntent = IntentType.POISON_ATTACK;
                intentValue = 2;
                intentSecondary = 2;
            } else {
                nextIntent = IntentType.ATTACK;
                intentValue = ThreadLocalRandom.current().nextInt(minDamage, maxDamage + 1);
                intentSecondary = 0;
            }
            return;
        }
        boolean isAggressiveHunter = (type == EnemyType.VELOCIRAPTOR
                || type == EnemyType.ELECTRIC_EEL
                || type == EnemyType.STEAM_HOUND
                || type == EnemyType.VOID_STALKER);
        boolean canPoison = (type == EnemyType.MORAY
                || type == EnemyType.VENOM_VIPER
                || type == EnemyType.TEMPLE_BASILISK
                || type == EnemyType.ASTRAL_OCTOPUS);
        boolean canArmorBuff = (type == EnemyType.RAZOR_CRAB
                || type == EnemyType.CLOCKWORK_SCARAB
                || type == EnemyType.BRASS_SENTINEL
                || type == EnemyType.STAR_PANGOLIN
                || type == EnemyType.TEMPLE_GOLEM);
        int maxArmorCap = switch (type.getAct()) {
            case 1 -> 2;
            case 2 -> 3;
            case 3 -> 4;
            default -> 5;
        };
        boolean isDefensiveOrBuff = (nextIntent == IntentType.DEFEND
                || nextIntent == IntentType.BUFF_ARMOR
                || nextIntent == IntentType.COMBO_STRIKE);
// A. Aggressiva jägare - står aldrig och bara försvarar
        if (isAggressiveHunter) {
            if (turnCount > 1 && nextIntent != IntentType.MULTI_STRIKE && roll < 30) {
                nextIntent = IntentType.MULTI_STRIKE;
                intentValue = Math.max(2, (int) Math.round(minDamage * 0.6));
                intentSecondary = 2;
            } else if (turnCount > 1 && !isDefensiveOrBuff && roll < 45) {
                nextIntent = IntentType.COMBO_STRIKE;
                intentValue = Math.max(2, (int) Math.round(minDamage * 0.75));
                intentSecondary = 2;
            } else {
                nextIntent = IntentType.ATTACK;
                int bound = Math.max(minDamage, maxDamage);
                intentValue = ThreadLocalRandom.current().nextInt(minDamage, bound + 1);
                intentSecondary = 0;
            }
            return;
        }
        // ==========================================
        // ROLL 1: TANK (Taunt + Sköld + Armor Shred)
        // ==========================================
        boolean isTank = (type == EnemyType.RAZOR_CRAB
                || type == EnemyType.ENRAGED_BEAR
                || type == EnemyType.CLOCKWORK_SCARAB
                || type == EnemyType.TEMPLE_GOLEM
                || type == EnemyType.STAR_PANGOLIN);

        // ==========================================
        // ROLL 2: BRUISER (Själv-buffar skada + Tunga slag)
        // ==========================================
        boolean isBruiser = (type == EnemyType.REEF_SHARK
                || type == EnemyType.DIRE_BOAR
                || type == EnemyType.MOSS_GOLEM
                || type == EnemyType.CLOCKWORK_SCARAB
                || type == EnemyType.FURNACE_GOLEM
                || type == EnemyType.VOID_STALKER
                || type == EnemyType.OGRE);

        if (isTank) {
            // Efter en defensiv runda slår tanken till hårt och krossar spelarens Armor!
            if (isDefensiveOrBuff) {
                nextIntent = IntentType.HEAVY_STRIKE;
                intentValue = maxDamage + 1;
                intentSecondary = (type.getAct() >= 3) ? 2 : 1; // Armor Shred!
            } else if (armor < maxArmorCap && roll < 35) {
                nextIntent = IntentType.BUFF_ARMOR;
                intentValue = 1;
                intentSecondary = 3 + type.getAct(); // Ger även Block så Taunt aktiveras!
            } else if (roll < 70) {
                nextIntent = IntentType.COMBO_STRIKE;
                intentValue = Math.max(3, minDamage); // Aldrig svaga "2 dmg"-slag
                intentSecondary = Math.max(3, baseBlock + 1);
            } else {
                nextIntent = IntentType.ATTACK;
                intentValue = ThreadLocalRandom.current().nextInt(minDamage, maxDamage + 1);
                intentSecondary = 0;
            }
            return;
        }

        if (isBruiser) {
            // Bruiser turas om att ladda upp permanent skada (+2/+3 dmg) och slå hårt
            if (nextIntent != IntentType.BUFF_DAMAGE && turnCount % 2 == 1 && roll < 55) {
                nextIntent = IntentType.BUFF_DAMAGE;
                intentValue = (type.getAct() >= 3) ? 3 : 2; // +2 eller +3 permanent skada
                intentSecondary = 2;                        // +2 eget Block
            } else if (nextIntent == IntentType.BUFF_DAMAGE || roll < 45) {
                nextIntent = IntentType.HEAVY_STRIKE;
                intentValue = maxDamage + permanentDamageBonus;
                intentSecondary = (type.getAct() >= 3) ? 1 : 0; // Lätt Armor Shred i Akt 3–4
            } else {
                nextIntent = IntentType.ATTACK;
                int base = ThreadLocalRandom.current().nextInt(minDamage, maxDamage + 1);
                intentValue = base + permanentDamageBonus;
                intentSecondary = 0;
            }
            return;
        }

        // ==========================================
        // ROLL 3: SPECIALIST / BUFFER (Gift & Lag-stöd)
        // ==========================================
        if (canPoison && roll < 45) {
            nextIntent = IntentType.POISON_ATTACK;
            intentValue = Math.max(2, minDamage / 2);
            intentSecondary = GameBalance.getEnemyPoisonStacksForAct(type.getAct());
        } else if (turnCount > 1 && nextIntent != IntentType.BUFF_ALLIES && roll < 68) {
            nextIntent = IntentType.BUFF_ALLIES;
            intentValue = (type.getAct() >= 3) ? 3 : 2; // +Block till allierade (aktiverar Tank-Taunt!)
            intentSecondary = 1;                       // +1 permanent skada till en allierad
        } else {
            nextIntent = IntentType.ATTACK;
            int bound = Math.max(minDamage, maxDamage);
            intentValue = ThreadLocalRandom.current().nextInt(minDamage, bound + 1) + permanentDamageBonus;
            intentSecondary = 0;
        }
    }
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
        int effectiveAura = (type == EnemyType.LUMINOUS_MINNOW) ? 0 : auraDamageBonus;
// Passiv tryckökning varje tur för Forge Colossus
        if (type == EnemyType.FORGE_COLOSSUS) {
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
                    return; // <-- Här avbryter den turen utan att slå, så spelaren ser Eruption-intentet!
                }
            }
            case ATTACK -> {
                int bonusHeat = (type == EnemyType.FORGE_COLOSSUS) ? overheatBonusDamage : 0;
                player.takeDamage(applyWeakenedModifier(intentValue + effectiveAura + bonusHeat));
                if (isBoss && intentSecondary > 0) {
                    this.armor += intentSecondary;
                }
            }
            case HEAVY_STRIKE -> {
                int totalDmg = intentValue + effectiveAura;
                if (type == EnemyType.ANGLERFISH && player.getPoison() > 0 && intentSecondary > 0) {
                    totalDmg += intentSecondary;
                } else if (type == EnemyType.ANKYLOSAURUS && bossPhase != 3) {
                    totalDmg = ((this.block > 0) ? 12 : 6) + permanentDamageBonus + effectiveAura;
                } else if (type == EnemyType.FORGE_COLOSSUS) {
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
                    player.takeDamage(perHitDmg);
                }
            }
            case COMBO_STRIKE -> {
                int bonusHeat = (type == EnemyType.FORGE_COLOSSUS) ? overheatBonusDamage : 0;
                player.takeDamage(applyWeakenedModifier(intentValue + effectiveAura + bonusHeat));
                if (intentSecondary > 0) {
                    this.block += intentSecondary;
                }
            }
            case POISON_ATTACK -> {
                int dmgTaken = player.takeDamage(applyWeakenedModifier(intentValue + effectiveAura));
                if (dmgTaken > 0) {
                    player.addPoison(intentSecondary);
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
                if (isBoss && intentSecondary > 0) {
                    this.armor += intentSecondary;
                }
            }
            case BUFF_ARMOR -> {
                this.armor += Math.max(1, intentValue);
                if (intentSecondary > 0) {
                    this.block += intentSecondary; // Aktiverar Taunt direkt på Tanks!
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
// Om Forge Colossus var överhettad vid slutet av sin tur -> självutlöst Steam Vent!
        if (type == EnemyType.FORGE_COLOSSUS && overheated) {
            triggerSteamVent(false);
        }
        tickDownDebuffs();
        rollNextIntent();
    }
    private void tickDownDebuffs() {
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
                weakenedMinFlatReduction = 0;
            }
        }
    }
    public boolean isTauntEligible() {
        return switch (type) {
            case RAZOR_CRAB,
                 ENRAGED_BEAR,
                 BRASS_SENTINEL,
                 STAR_PANGOLIN,
                 TEMPLE_GOLEM -> true;
            case ANKYLOSAURUS -> !submerged;
            default -> false;
        };
    }

    public boolean hasActiveTaunt() {
        return isAlive() && !submerged && isTauntEligible() && block > 0;
    }

    public void gainBlock(int amount) {
        if (amount > 0) {
            this.block += amount;
        }
    }

    public void gainArmor(int amount) {
        if (amount > 0) {
            this.armor += amount;
        }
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
                ? (int) Math.floor(rawDamage * (weakenedPercent / 100.0))
                : 0;
        int flatFloor = (weakenedMinFlatReduction > 0)
                ? Math.min(rawDamage - 1, weakenedMinFlatReduction)
                : 0;
        int reduction = Math.max(pctReduction, flatFloor);
        return Math.max(1, rawDamage - Math.max(0, reduction));
    }
    private boolean isAttackIntent() {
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
// Forge Colossus: fysisk skada bygger Heat, och att bryta skölden vid 4+ Heat tvingar fram Steam Vent!
        if (type == EnemyType.FORGE_COLOSSUS && damage > 0 && isAlive()) {
            boolean blockBroken = (prevBlock > 0 && this.block == 0);
            if (blockBroken && this.heat >= CRITICAL_HEAT) {
                triggerSteamVent(true);
            } else {
                addHeat(1);
            }
        }
    }
    public boolean isAlive() {
        return hp > 0;
    }
    public int getCreditReward() {
        int base = (cp * 2) + rand.nextInt(cp + 1);
        return isBoss ? base + GameBalance.BOSS_BONUS_GOLD : base;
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
            if (this.poison + landed >= cap) {
                break;
            }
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
        if (poison <= 0) {
            return 0;
        }
        int dmg = poison;
        if (submerged) {
            lureHp = Math.max(0, lureHp - dmg);
            if (lureHp <= 0) {
                surfaceFromAbyss();
            }
        } else {
            hp = Math.max(0, hp - dmg);
        }
        poison = Math.max(0, poison - GameBalance.ENEMY_POISON_DECAY_PER_TURN);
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
    public int getPermanentDamageBonus() {
        return permanentDamageBonus;
    }
    public void addPermanentDamageBonus(int amount) {
        if (amount <= 0) return;
        this.permanentDamageBonus += amount;
        if (isAttackIntent()) {
            this.intentValue += amount;
        }
    }
    public EnemyType getType() {return type;}
    public String getEnemyName() {return enemyName;}
    public int getAttackDamage() {return isAttackIntent() ? applyWeakenedModifier(intentValue) : intentValue;}
    public IntentType getNextIntent() {return nextIntent;}
    public int getIntentValue() {return isAttackIntent() ? applyWeakenedModifier(intentValue) : intentValue;}
    public int getIntentSecondary() {return intentSecondary;}
    public int getHp() {return hp;}
    public int getBlock() {return block;}
    public int getArmor() {return getEffectiveArmor();}
    public int getArmorShredTurns() {return armorShredTurns;}
    public int getWeakenedPercent() {return weakenedPercent;}
    public int getWeakenedTurns() {return weakenedTurns;}
    public int getPoison() {return poison;}
    public double getBasePoisonResistance() {return poisonResistance;}
    public double getPoisonResistance() {return getEffectivePoisonResistance();}
    public boolean isBoss() {return isBoss;}
    public int getArmorShred() {return armorShred;}
}