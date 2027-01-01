package se.william.firstgameturnbasedcard.model;

import java.util.concurrent.ThreadLocalRandom;

public final class EnemyAI {

    private EnemyAI() {}

    // ==========================================
    // 1. VÄLJ NÄSTA DRAG (INTENT)
    // ==========================================
    public static void rollNextIntent(Enemy enemy) {
        if (enemy.isSubmerged()) {
            int chargeStep = (enemy.getType() == EnemyType.ANKYLOSAURUS)
                    ? GameBalance.ANKYLOSAURUS_SHELL_CHARGE_PER_TURN
                    : GameBalance.ANGLERFISH_LURE_CHARGE_PER_TURN;
            enemy.setIntent(Enemy.IntentType.LURE_CHARGE, chargeStep, 0);
            return;
        }
        enemy.incrementTurnCount();
        int turnCount = enemy.getTurnCount();
        EnemyType type = enemy.getType();
        int roll = ThreadLocalRandom.current().nextInt(100);

        // 1. BOSS-MÖNSTER (Unika taktiska cykler)
        if (type.isBoss()) {
            rollBossIntent(enemy, type, turnCount);
            return;
        }

        // 2. ELITE-MÖNSTER
        if (type.isElite()) {
            rollEliteIntent(enemy, type, turnCount);
            return;
        }

        // 3. SPAWN-ONLY ADDS & VANLIGA FIENDER
        if (rollSpecialEnemyIntent(enemy, type, turnCount)) {
            return;
        }
        rollRoleBasedIntent(enemy, type, turnCount, roll);
    }

    private static void rollBossIntent(Enemy enemy, EnemyType type, int turnCount) {
        switch (type) {
            case ANGLERFISH -> {
                if (enemy.isSubmerged()) {
                    enemy.setIntent(Enemy.IntentType.LURE_CHARGE, 3, 0);
                    return;
                }
                int phase = (turnCount - 1) % 3;
                if (phase == 0) {
                    enemy.setIntent(Enemy.IntentType.POISON_ATTACK, 9, 3);
                } else if (phase == 1) {
                    enemy.setIntent(Enemy.IntentType.DEFEND, 8, (enemy.getRawArmor() < 2) ? 1 : 0);
                } else {
                    enemy.setIntent(Enemy.IntentType.HEAVY_STRIKE, 10, 5); // +5 bonusdmg om spelaren är förgiftad
                }
            }
            case ANKYLOSAURUS -> {
                int phase = (turnCount - 1) % 3;
                if (phase == 0) {
                    enemy.setIntent(Enemy.IntentType.DEFEND, 8, 0);
                } else if (phase == 1) {
                    int dmg = (enemy.getBlock() > 0) ? 8 : 4;
                    enemy.setIntent(Enemy.IntentType.HEAVY_STRIKE, dmg + enemy.getPermanentDamageBonus(), 0);
                } else {
                    enemy.setIntent(Enemy.IntentType.MULTI_STRIKE, 5 + enemy.getPermanentDamageBonus(), 2);
                }
            }

            case FORGE_COLOSSUS, TIDE_COLOSSUS -> {
                int phase = (turnCount - 1) % 3;
                int totalBonus = enemy.getPermanentDamageBonus() + enemy.getOverheatBonusDamage();
                if (phase == 0) {
                    enemy.setIntent(Enemy.IntentType.DEFEND, 10, (enemy.getRawArmor() < 4) ? 1 : 0);
                } else if (phase == 1) {
                    enemy.setIntent(Enemy.IntentType.MULTI_STRIKE, 7 + totalBonus, 2); // 7x2 = 14 bas (skalar med +1 per Surge)
                } else {
                    enemy.setIntent(Enemy.IntentType.HEAVY_STRIKE, 15 + totalBonus, 0); // 15 bas (skalar med +1 per Surge)
                }
            }


            case STARFIRE_DRAGON -> {
                int phase = (turnCount - 1) % 4;
                if (phase == 0) {
                    enemy.setIntent(Enemy.IntentType.STARFIRE_BLAST, 20 + enemy.getPermanentDamageBonus(), 3);
                } else if (phase == 1) {
                    enemy.setIntent(Enemy.IntentType.MULTI_STRIKE, 8 + enemy.getPermanentDamageBonus(), 3);
                } else if (phase == 2) {
                    enemy.setIntent(Enemy.IntentType.DEFEND, 16, (enemy.getRawArmor() < 5) ? 1 : 0);
                } else {
                    enemy.setIntent(Enemy.IntentType.HEAVY_STRIKE, 28 + enemy.getPermanentDamageBonus(), 0);
                }
            }
            default -> {
                int phase = (turnCount - 1) % 3;
                if (phase == 0 && enemy.getRawArmor() < 6) {
                    enemy.setIntent(Enemy.IntentType.BUFF_ARMOR, 1, 0);
                } else if (phase == 1) {
                    enemy.setIntent(Enemy.IntentType.MULTI_STRIKE, 7, 2);
                } else {
                    enemy.setIntent(Enemy.IntentType.HEAVY_STRIKE, enemy.getMaxDamage() + 3, 0);
                }
            }
        }
    }

    private static void rollEliteIntent(Enemy enemy, EnemyType type, int turnCount) {
        switch (type) {
            case LIONFISH -> {
                int phase = (turnCount - 1) % 3;
                if (phase == 0) {
                    enemy.setIntent(Enemy.IntentType.POISON_ATTACK, 5, 2);
                } else if (phase == 1) {
                    enemy.setIntent(Enemy.IntentType.MULTI_STRIKE, 4, 2);
                } else {
                    enemy.setIntent(Enemy.IntentType.ATTACK, randomDamage(enemy), 0);
                }
            }
            case SABRE_TOOTH -> {
                int phase = (turnCount - 1) % 3;
                if (phase == 0) {
                    enemy.setIntent(Enemy.IntentType.POISON_ATTACK, 4 + enemy.getPermanentDamageBonus(), 2);
                } else if (phase == 1) {
                    enemy.setIntent(Enemy.IntentType.COMBO_STRIKE, 4 + enemy.getPermanentDamageBonus(), 3);
                } else {
                    enemy.setIntent(Enemy.IntentType.MULTI_STRIKE, 3 + enemy.getPermanentDamageBonus(), 2);
                }
            }

            case ARCH_MECHANIC, SOLAR_ARCHON -> {
                int phase = (turnCount - 1) % 3;
                int bonus = enemy.getPermanentDamageBonus();
                if (phase == 0) {
                    enemy.setIntent(Enemy.IntentType.HEAVY_STRIKE, 14 + bonus, 2);
                } else if (phase == 1) {
                    enemy.setIntent(Enemy.IntentType.MULTI_STRIKE, 7 + bonus, 2);
                } else {
                    enemy.setIntent(Enemy.IntentType.COMBO_STRIKE, 9 + bonus, 8);
                }
            }
            case NEBULA_MANTIS -> {
                int phase = (turnCount - 1) % 3;
                int bonus = enemy.getPermanentDamageBonus();
                if (phase == 0) {
                    enemy.setIntent(Enemy.IntentType.MULTI_STRIKE, 9 + bonus, 2);
                } else if (phase == 1) {
                    enemy.setIntent(Enemy.IntentType.COMBO_STRIKE, 12 + bonus, 8);
                } else {
                    enemy.setIntent(Enemy.IntentType.HEAVY_STRIKE, 21 + bonus, 0);
                }
            }
            default -> enemy.setIntent(Enemy.IntentType.ATTACK, randomDamage(enemy), 0);
        }
    }

    private static boolean rollSpecialEnemyIntent(Enemy enemy, EnemyType type, int turnCount) {
        switch (type) {
            case ABYSSAL_JELLY -> {
                int phase = (turnCount - 1) % 3;
                if (phase == 0) {
                    enemy.setIntent(Enemy.IntentType.POISON_ATTACK, 3, 2);
                } else if (phase == 1) {
                    enemy.setIntent(Enemy.IntentType.ATTACK, randomDamage(enemy), 0);
                } else {
                    enemy.setIntent(Enemy.IntentType.DEFEND, 3, 0);
                }
                return true;
            }
            case LUMINOUS_MINNOW -> {
                enemy.setIntent(Enemy.IntentType.ATTACK, randomDamage(enemy), 0);
                return true;
            }
            case ELECTRIC_EEL -> {
                int phase = (turnCount - 1) % 3;
                if (phase == 0) {
                    enemy.setIntent(Enemy.IntentType.BUFF_DAMAGE, 1, 2);
                } else if (phase == 1) {
                    enemy.setIntent(Enemy.IntentType.MULTI_STRIKE, 2 + enemy.getPermanentDamageBonus(), 2);
                } else {
                    enemy.setIntent(Enemy.IntentType.ATTACK, randomDamage(enemy), 0);
                }
                return true;
            }
            case THORNBACK_BEETLE -> {
                if (turnCount % 2 == 1) {
                    enemy.setIntent(Enemy.IntentType.DEFEND, 5, 0);
                } else {
                    enemy.setIntent(Enemy.IntentType.ATTACK, randomDamage(enemy), 0);
                }
                return true;
            }
            case SPORE_PUFF -> {
                if (turnCount == 1) {
                    enemy.setIntent(Enemy.IntentType.DEFEND, 2, 0);
                } else if (turnCount % 2 == 0) {
                    enemy.setIntent(Enemy.IntentType.POISON_ATTACK, 2, 2);
                } else {
                    enemy.setIntent(Enemy.IntentType.ATTACK, randomDamage(enemy), 0);
                }
                return true;
            }
            default -> {
                return false;
            }
            case STAR_WISP -> {
                // Varannan tur ren attack, varannan tur en liten själv-block + attack (Combo Strike)
                if (turnCount % 2 == 1) {
                    enemy.setIntent(Enemy.IntentType.ATTACK, randomDamage(enemy), 0);
                } else {
                    enemy.setIntent(Enemy.IntentType.COMBO_STRIKE, enemy.getMinDamage(), 3);
                }
                return true;
            }
            case TIDE_ORACLE -> {
                // Specialist: 50% chans att öppna med grupp-buff på tur 1, annars våg-attack
                int phase = (turnCount == 1)
                        ? ThreadLocalRandom.current().nextInt(2)
                        : (turnCount - 1) % 3;
                if (phase == 0) {
                    enemy.setIntent(Enemy.IntentType.BUFF_ALLIES, 4, 1);
                } else if (phase == 1) {
                    enemy.setIntent(Enemy.IntentType.HEAVY_STRIKE, randomDamage(enemy) + enemy.getPermanentDamageBonus(), 1);
                } else {
                    enemy.setIntent(Enemy.IntentType.POISON_ATTACK, Math.max(6, enemy.getMinDamage() - 1) + enemy.getPermanentDamageBonus(), 3);
                }
                return true;
            }
        }
    }

    private static void rollRoleBasedIntent(Enemy enemy, EnemyType type, int turnCount, int roll) {
        int minDamage = enemy.getMinDamage();
        int maxDamage = enemy.getMaxDamage();
        Enemy.IntentType prevIntent = enemy.getNextIntent();

        int maxArmorCap = switch (type.getAct()) {
            case 1 -> 2;
            case 2 -> 3;
            case 3 -> 4;
            default -> 5;
        };

        boolean isDefensiveOrBuff = (prevIntent == Enemy.IntentType.DEFEND
                || prevIntent == Enemy.IntentType.BUFF_ARMOR
                || prevIntent == Enemy.IntentType.COMBO_STRIKE);

        switch (type.getRole()) {
            case TANK -> {
                if (isDefensiveOrBuff && roll < 50) {
                    enemy.setIntent(Enemy.IntentType.HEAVY_STRIKE, maxDamage + 1, (type.getAct() >= 3) ? 2 : 1);
                } else if (!isDefensiveOrBuff && enemy.getRawArmor() < maxArmorCap && roll < 30) {
                    enemy.setIntent(Enemy.IntentType.BUFF_ARMOR, 1, (type.getAct() >= 3) ? 4 : 3);
                } else if (prevIntent != Enemy.IntentType.COMBO_STRIKE && roll < 60) {
                    int comboBlk = Math.max(2, (int) Math.ceil(enemy.getBaseBlock() * 0.6));
                    enemy.setIntent(Enemy.IntentType.COMBO_STRIKE, Math.max(3, minDamage + 1), comboBlk);
                } else {
                    enemy.setIntent(Enemy.IntentType.ATTACK, randomDamage(enemy), 0);
                }
            }
            case BRUISER -> {
                // Bruisers öppnar alltid offensivt på tur 1 och trappar upp först från tur 2+
                if (turnCount >= 2 && prevIntent != Enemy.IntentType.BUFF_DAMAGE && roll < 40) {
                    int dmgBuff = switch (type.getAct()) {
                        case 1 -> 1;
                        case 2 -> 2;
                        default -> 3;
                    };
                    int blockBuff = switch (type.getAct()) {
                        case 1 -> 2;
                        case 2 -> 3;
                        default -> 4;
                    };
                    enemy.setIntent(Enemy.IntentType.BUFF_DAMAGE, dmgBuff, blockBuff);
                } else if (prevIntent == Enemy.IntentType.BUFF_DAMAGE && roll < 55) {
                    enemy.setIntent(Enemy.IntentType.HEAVY_STRIKE, maxDamage + enemy.getPermanentDamageBonus(), (type.getAct() >= 3) ? 1 : 0);
                } else {
                    enemy.setIntent(Enemy.IntentType.ATTACK, randomDamage(enemy) + enemy.getPermanentDamageBonus(), 0);
                }
            }
            case HUNTER -> {
                if (turnCount > 1 && prevIntent != Enemy.IntentType.MULTI_STRIKE && roll < 35) {
                    enemy.setIntent(Enemy.IntentType.MULTI_STRIKE, Math.max(2, (int) Math.round(minDamage * 0.6)) + enemy.getPermanentDamageBonus(), 2);
                } else if (turnCount > 1 && !isDefensiveOrBuff && roll < 50) {
                    enemy.setIntent(Enemy.IntentType.COMBO_STRIKE, Math.max(2, (int) Math.round(minDamage * 0.75)) + enemy.getPermanentDamageBonus(), 2);
                } else {
                    enemy.setIntent(Enemy.IntentType.ATTACK, randomDamage(enemy) + enemy.getPermanentDamageBonus(), 0);
                }
            }
            case POISONER -> {
                if (roll < 45) {
                    int poisonHitDmg = (type == EnemyType.ASTRAL_OCTOPUS)
                            ? Math.max(8, minDamage - 3) + enemy.getPermanentDamageBonus()
                            : Math.max(2, minDamage / 2) + enemy.getPermanentDamageBonus();
                    enemy.setIntent(
                            Enemy.IntentType.POISON_ATTACK,
                            poisonHitDmg,
                            GameBalance.getEnemyPoisonStacksForAct(type.getAct())
                    );
                } else {
                    enemy.setIntent(Enemy.IntentType.ATTACK, randomDamage(enemy) + enemy.getPermanentDamageBonus(), 0);
                }
            }
            case SUPPORT -> {
                if (turnCount > 1 && prevIntent != Enemy.IntentType.BUFF_ALLIES && roll < 45) {
                    enemy.setIntent(Enemy.IntentType.BUFF_ALLIES, (type.getAct() >= 3) ? 3 : 2, 1);
                } else {
                    enemy.setIntent(Enemy.IntentType.ATTACK, randomDamage(enemy) + enemy.getPermanentDamageBonus(), 0);
                }
            }
        }
    }

    private static int randomDamage(Enemy enemy) {
        int min = enemy.getMinDamage();
        int max = Math.max(min, enemy.getMaxDamage());
        return ThreadLocalRandom.current().nextInt(min, max + 1);
    }

    // ==========================================
    // 2. BOSSFASER & SPECIALMEKANIKER
    // ==========================================
    public static boolean shouldTriggerSubmergePhase(Enemy enemy) {
        EnemyType type = enemy.getType();
        return (type == EnemyType.ANGLERFISH || type == EnemyType.ANKYLOSAURUS)
                && enemy.getBossPhase() == 1
                && enemy.isAlive()
                && enemy.getHp() <= (type.getMaxHp() / 2);
    }

    public static void enterSubmergePhase(Enemy enemy) {
        enemy.setBossPhase(2);
        enemy.setSubmerged(true);
        enemy.setLureChargeStacks(0);
        enemy.setSubmergedTurns(0);
        if (enemy.getType() == EnemyType.ANKYLOSAURUS) {
            enemy.setLureMaxHp(GameBalance.ANKYLOSAURUS_SHELL_HP);
            enemy.setLureHp(GameBalance.ANKYLOSAURUS_SHELL_HP);
            enemy.gainBlock(GameBalance.ANKYLOSAURUS_SUBMERGE_BLOCK);
            enemy.setIntent(Enemy.IntentType.LURE_CHARGE, GameBalance.ANKYLOSAURUS_SHELL_CHARGE_PER_TURN, 0);
        } else {
            enemy.setLureMaxHp(GameBalance.ANGLERFISH_LURE_HP);
            enemy.setLureHp(GameBalance.ANGLERFISH_LURE_HP);
            enemy.gainBlock(GameBalance.ANGLERFISH_SUBMERGE_BLOCK);
            enemy.setIntent(Enemy.IntentType.LURE_CHARGE, GameBalance.ANGLERFISH_LURE_CHARGE_PER_TURN, 0);
        }
    }

    public static void surfaceFromAbyss(Enemy enemy) {
        if (!enemy.isSubmerged()) return;
        enemy.setSubmerged(false);
        enemy.setBossPhase(3);
        enemy.setLureHp(0);
        if (enemy.getType() == EnemyType.ANKYLOSAURUS) {
            enemy.addPermanentDamageBonus(GameBalance.ANKYLOSAURUS_SURFACE_DMG_BONUS);
            enemy.setIntent(Enemy.IntentType.MULTI_STRIKE, 6 + enemy.getPermanentDamageBonus(), 2);
        } else {
            enemy.setIntent(Enemy.IntentType.HEAVY_STRIKE, 5 + enemy.getLureChargeStacks(), 0);
        }
    }

    public static void addHeat(Enemy enemy, int amount) {
        if ((enemy.getType() != EnemyType.FORGE_COLOSSUS && enemy.getType() != EnemyType.TIDE_COLOSSUS) || amount <= 0) return;
        int prevHeat = enemy.getHeat();
        int newHeat = Math.min(Enemy.MAX_HEAT, prevHeat + amount);
        enemy.setHeat(newHeat);
        if (prevHeat < Enemy.CRITICAL_HEAT && newHeat >= Enemy.CRITICAL_HEAT) {
            enemy.addOverheatBonusDamage(2);
        }
        if (newHeat >= Enemy.MAX_HEAT && !enemy.isOverheated()) {
            enemy.setOverheated(true);
            enemy.addOverheatBonusDamage(2);
        }
    }

    public static void triggerSteamVent(Enemy enemy, boolean forcedByPlayer) {
        if (enemy.getType() != EnemyType.FORGE_COLOSSUS && enemy.getType() != EnemyType.TIDE_COLOSSUS) return;
        enemy.setHeat(0);
        enemy.setOverheated(false);
        enemy.setOverheatBonusDamage(0);
        enemy.setBlock(0);
        enemy.applyArmorShred(GameBalance.FORGE_COLOSSUS_VENT_SHRED, GameBalance.FORGE_COLOSSUS_VENT_SHRED_TURNS);
        enemy.addPermanentDamageBonus(GameBalance.FORGE_COLOSSUS_VENT_PERM_DMG);
        enemy.setSteamVentFlags(true, forcedByPlayer);
    }
    public static void forceStandardAttackIntent(Enemy enemy) {
        if (enemy == null || !enemy.isAlive() || enemy.isSubmerged() || enemy.getType().isBoss()) return;
        int dmg = randomDamage(enemy) + enemy.getPermanentDamageBonus();
        enemy.setIntent(Enemy.IntentType.ATTACK, dmg, 0);
    }
}