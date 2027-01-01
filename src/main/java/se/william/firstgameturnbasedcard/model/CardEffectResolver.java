package se.william.firstgameturnbasedcard.model;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class CardEffectResolver {

    private static final Random RAND = new Random();

    public static void resolve(Player player, CardType card, Enemy target, List<Enemy> allEnemies) {
        if (card.getMaxBlock() > 0) {
            int bonusBlock = (card.getCategory() == CardType.CardCategory.BLOCK || card.getCategory() == CardType.CardCategory.COMBO)
                    ? player.getActiveCardBlockBonus()
                    : 0;
            player.addBlock(card.rollBlock() + bonusBlock);
        }

        switch (card) {
            case ARMOR_1 -> {
                if (!player.hasUsedArmorCardThisBattle()) {
                    player.increaseArmor(GameBalance.CHITIN_PLATING_ARMOR);
                    player.markArmorCardUsedThisBattle();
                } else {
                    player.addCombatBonusCritChance(GameBalance.CHITIN_PLATING_REPEAT_CRIT);
                }
            }
            case ARMOR_2 -> {
                if (!player.hasUsedArmorCardThisBattle()) {
                    player.increaseArmor(GameBalance.IRON_CARAPACE_ARMOR);
                    player.markArmorCardUsedThisBattle();
                } else {
                    player.addCombatBonusCritChance(GameBalance.IRON_CARAPACE_REPEAT_CRIT);
                }
            }
            case ARMOR_3 -> {
                if (!player.hasUsedArmorCardThisBattle()) {
                    player.increaseArmor(GameBalance.ADAMANTINE_PLATE_ARMOR);
                    player.markArmorCardUsedThisBattle();
                } else {
                    player.addCombatBonusCritChance(GameBalance.ADAMANTINE_PLATE_REPEAT_CRIT);
                }
            }

            case DODGE_STEP_1 -> {
                player.gainCombatDodge(GameBalance.DODGE_STEP_T1_DODGE);
                player.gainWindCharges(GameBalance.DODGE_STEP_T1_WIND_CHARGES);
                player.addBonusCritUntilNextCrit(GameBalance.DODGE_STEP_T1_CRIT);
                return;
            }
            case DODGE_STEP_2 -> {
                player.gainCombatDodge(GameBalance.DODGE_STEP_T2_DODGE);
                player.gainWindCharges(GameBalance.DODGE_STEP_T2_WIND_CHARGES);
                player.addBonusCritUntilNextCrit(GameBalance.DODGE_STEP_T2_CRIT);
                return;
            }
            case UTILITY_FORTIFY_1 -> {
                player.addMultiTurnBlockBuff(
                        GameBalance.FORTIFICATION_T1_BLOCK_PER_TURN,
                        GameBalance.FORTIFICATION_TURNS,
                        GameBalance.FORTIFICATION_BLOCK_CAP_T1_T2
                );
                return;
            }
            case UTILITY_FORTIFY_2 -> {
                player.addMultiTurnBlockBuff(
                        GameBalance.FORTIFICATION_T2_BLOCK_PER_TURN,
                        GameBalance.FORTIFICATION_TURNS,
                        GameBalance.FORTIFICATION_BLOCK_CAP_T1_T2
                );
                return;
            }
            case UTILITY_FORTIFY_3 -> {
                player.addMultiTurnBlockBuff(
                        GameBalance.FORTIFICATION_T3_BLOCK_PER_TURN,
                        GameBalance.FORTIFICATION_TURNS,
                        GameBalance.FORTIFICATION_BLOCK_CAP_T3
                );
                return;
            }
            case UTILITY_UPWIND_1 -> {
                player.addMultiTurnBlockBuff(
                        GameBalance.UPWIND_T1_BLOCK_PER_TURN,
                        GameBalance.UPWIND_TURNS,
                        GameBalance.PHANTOM_BLOCK_CAP_T1_T2
                );
                player.addMultiTurnDodgeBuff(
                        GameBalance.UPWIND_T1_DODGE_PER_TURN,
                        GameBalance.UPWIND_TURNS,
                        GameBalance.PHANTOM_DODGE_CAP_T1_T2
                );
            }
            case UTILITY_UPWIND_2 -> {
                player.addMultiTurnBlockBuff(
                        GameBalance.UPWIND_T2_BLOCK_PER_TURN,
                        GameBalance.UPWIND_TURNS,
                        GameBalance.PHANTOM_BLOCK_CAP_T1_T2
                );
                player.addMultiTurnDodgeBuff(
                        GameBalance.UPWIND_T2_DODGE_PER_TURN,
                        GameBalance.UPWIND_TURNS,
                        GameBalance.PHANTOM_DODGE_CAP_T1_T2
                );
            }
            case UTILITY_ZEPHYR_DANCE -> {
                player.addMultiTurnBlockBuff(
                        GameBalance.UPWIND_T3_BLOCK_PER_TURN,
                        GameBalance.MAX_UPWIND_TURNS,
                        GameBalance.PHANTOM_BLOCK_CAP_T3
                );
                player.addMultiTurnDodgeBuff(
                        GameBalance.UPWIND_T3_DODGE_PER_TURN,
                        GameBalance.MAX_UPWIND_TURNS,
                        GameBalance.PHANTOM_DODGE_CAP_T3
                );
            }
            case POISON_JAB_1, POISON_JAB_2, POISON_JAB_3 -> {
                if (target != null) {
                    int maxHybridBonus = switch (card) {
                        case POISON_JAB_1 -> 2;
                        case POISON_JAB_2 -> 3;
                        default -> 4;
                    };
                    int poisonDmgBonus = Math.min(maxHybridBonus, target.getPoison() / 2);
                    int base = card.rollDamage() + poisonDmgBonus;
                    dealPhysicalDamage(player, target, applyCritIfRolled(player, card, base + player.getPermanentBonusDamage()));

                    int poisonStacks = switch (card) {
                        case POISON_JAB_1 -> GameBalance.POISON_JAB_T1_POISON;
                        case POISON_JAB_2 -> GameBalance.POISON_JAB_T2_POISON;
                        default -> GameBalance.POISON_JAB_T3_POISON;
                    };
                    target.applyPoison(poisonStacks);

                    int charges = switch (card) {
                        case POISON_JAB_1 -> GameBalance.POISON_JAB_T1_VENOM_CHARGES;
                        case POISON_JAB_2 -> GameBalance.POISON_JAB_T2_VENOM_CHARGES;
                        default -> GameBalance.POISON_JAB_T3_VENOM_CHARGES;
                    };
                    player.gainVenomCharges(charges);
                    applyVenomAndSplash(player, card, target, allEnemies);
                }
                return;
            }

            case POISON_DARTS_1 -> {
                applyPoisonDarts(allEnemies,
                        GameBalance.POISON_DARTS_T1_COUNT,
                        GameBalance.POISON_DARTS_T1_STACKS,
                        GameBalance.POISON_DARTS_T1_MAX_HITS);
                return;
            }
            case POISON_DARTS_2 -> {
                applyPoisonDarts(allEnemies,
                        GameBalance.POISON_DARTS_T2_COUNT,
                        GameBalance.POISON_DARTS_T2_STACKS,
                        GameBalance.POISON_DARTS_T2_MAX_HITS);
                return;
            }
            case UTILITY_VENOMVEINS_1 -> {
                player.addMultiTurnDodgeBuff(
                        GameBalance.VENOM_VEINS_T1_DODGE_PER_TURN,
                        GameBalance.FORTIFICATION_TURNS,
                        GameBalance.VENOM_DODGE_CAP_T1_T2
                );
                player.gainVenomCharges(GameBalance.VENOM_VEINS_T1_CHARGES);
                return;
            }
            case UTILITY_VENOMVEINS_2 -> {
                player.addMultiTurnDodgeBuff(
                        GameBalance.VENOM_VEINS_T2_DODGE_PER_TURN,
                        GameBalance.FORTIFICATION_TURNS,
                        GameBalance.VENOM_DODGE_CAP_T1_T2
                );
                player.gainVenomCharges(GameBalance.VENOM_VEINS_T2_CHARGES);
                return;
            }
            case UTILITY_VENOMVEINS_3 -> {
                player.addMultiTurnDodgeBuff(
                        GameBalance.VENOM_VEINS_T3_DODGE_PER_TURN,
                        GameBalance.FORTIFICATION_TURNS,
                        GameBalance.VENOM_DODGE_CAP_T3
                );
                player.gainVenomCharges(GameBalance.VENOM_VEINS_T3_CHARGES);
                return;
            }

            // ==========================================
            // ELITE CARDS & UPGRADES
            // ==========================================
            case ELITE_LIONFISH -> {
                if (target != null) target.applyPoison(GameBalance.LIONFISH_SPINE_POISON);
            }
            case ELITE_LIONFISH_PLUS -> {
                if (target != null) target.applyPoison(GameBalance.LIONFISH_SPINE_PLUS_POISON);
            }
            case ELITE_LIONFISH_BASTION -> player.addThorns(GameBalance.LIONFISH_BASTION_THORNS);
            case ELITE_LIONFISH_BASTION_PLUS -> player.addThorns(GameBalance.LIONFISH_BASTION_PLUS_THORNS);
            case ELITE_LIONFISH_TEMPEST -> player.gainCombatDodge(GameBalance.LIONFISH_TEMPEST_DODGE);
            case ELITE_LIONFISH_TEMPEST_PLUS -> player.gainCombatDodge(GameBalance.LIONFISH_TEMPEST_PLUS_DODGE);

            case ELITE_SABRE_TOOTH -> player.gainCombatDodge(GameBalance.SABRE_FANG_DODGE);
            case ELITE_SABRE_TOOTH_PLUS -> player.gainCombatDodge(GameBalance.SABRE_FANG_PLUS_DODGE);
            case ELITE_SABRE_TOOTH_BASTION -> {
                if (target != null) target.applyWeakened(GameBalance.SABRE_JAWS_WEAKEN_PCT, GameBalance.SABRE_JAWS_WEAKEN_TURNS);
            }
            case ELITE_SABRE_TOOTH_BASTION_PLUS -> {
                if (target != null) target.applyWeakened(GameBalance.SABRE_JAWS_PLUS_WEAKEN_PCT, GameBalance.SABRE_JAWS_PLUS_WEAKEN_TURNS);
            }
            case ELITE_SABRE_TOOTH_VENOM -> {
                if (target != null) target.applyPoison(GameBalance.SABRE_REND_POISON);
            }
            case ELITE_SABRE_TOOTH_VENOM_PLUS -> {
                if (target != null) target.applyPoison(GameBalance.SABRE_REND_PLUS_POISON);
            }

            case ELITE_ARCH_MECHANIC -> {
                if (target != null) target.applyArmorShred(GameBalance.CLOCKWORK_WRENCH_SHRED, GameBalance.CLOCKWORK_WRENCH_SHRED_TURNS);
            }
            case ELITE_ARCH_MECHANIC_PLUS -> {
                if (target != null) target.applyArmorShred(GameBalance.CLOCKWORK_WRENCH_PLUS_SHRED, GameBalance.CLOCKWORK_WRENCH_SHRED_TURNS);
            }
            case ELITE_ARCH_MECHANIC_TEMPEST -> {
                player.gainCombatDodge(GameBalance.CLOCKWORK_GYRO_DODGE);
                player.drawCards(GameBalance.CLOCKWORK_GYRO_DRAW);
            }
            case ELITE_ARCH_MECHANIC_TEMPEST_PLUS -> {
                player.gainCombatDodge(GameBalance.CLOCKWORK_GYRO_PLUS_DODGE);
                player.drawCards(GameBalance.CLOCKWORK_GYRO_PLUS_DRAW);
            }
            case ELITE_ARCH_MECHANIC_VENOM -> {
                if (target != null) {
                    target.applyPoison(GameBalance.CLOCKWORK_INJECTOR_POISON);
                    target.applyArmorShred(GameBalance.CLOCKWORK_INJECTOR_SHRED, GameBalance.CLOCKWORK_WRENCH_SHRED_TURNS);
                }
            }
            case ELITE_ARCH_MECHANIC_VENOM_PLUS -> {
                if (target != null) {
                    target.applyPoison(GameBalance.CLOCKWORK_INJECTOR_PLUS_POISON);
                    target.applyArmorShred(GameBalance.CLOCKWORK_INJECTOR_PLUS_SHRED, GameBalance.CLOCKWORK_WRENCH_SHRED_TURNS);
                }
            }

            case ELITE_NEBULA_MANTIS -> {
                if (target != null && !target.isAlive()) {
                    player.increaseCurrentEnergy(GameBalance.MANTIS_SCYTHE_KILL_ENERGY);
                }
            }
            case ELITE_NEBULA_MANTIS_PLUS -> {
                if (target != null && !target.isAlive()) {
                    player.increaseCurrentEnergy(GameBalance.MANTIS_SCYTHE_PLUS_KILL_ENERGY);
                }
            }
            case ELITE_NEBULA_MANTIS_TEMPEST -> {
                player.gainCombatDodge(GameBalance.MANTIS_RIFTBLADE_DODGE);
                player.addBonusCritUntilNextCrit(GameBalance.MANTIS_RIFTBLADE_CRIT);
            }
            case ELITE_NEBULA_MANTIS_TEMPEST_PLUS -> {
                player.gainCombatDodge(GameBalance.MANTIS_RIFTBLADE_PLUS_DODGE);
                player.addBonusCritUntilNextCrit(GameBalance.MANTIS_RIFTBLADE_PLUS_CRIT);
            }

            case ELITE_RELIC_SENTINEL -> player.increaseArmor(GameBalance.RELIC_SENTINEL_ARMOR);
            case ELITE_RELIC_SENTINEL_PLUS -> player.increaseArmor(GameBalance.RELIC_SENTINEL_PLUS_ARMOR);
            case ELITE_OGRE_CHIEF -> player.addNextTurnCardBlockBonus(GameBalance.OGRE_CLEAVER_NEXT_TURN_BLOCK);
            case ELITE_OGRE_CHIEF_PLUS -> player.addNextTurnCardBlockBonus(GameBalance.OGRE_CLEAVER_PLUS_NEXT_TURN_BLOCK);
            default -> {}
        }
        if (card.getCategory() == CardType.CardCategory.UTILITY
                || card.getCategory() == CardType.CardCategory.UTILITY_TARGET) {
            resolveUtilityCard(player, card, target, allEnemies);
        } else if (target != null) {
            resolveTargetedCombatCard(player, card, target, allEnemies);
        }
    }
    private static void resolveUtilityCard(Player player, CardType card, Enemy target, List <Enemy> allEnemies) {
        switch (card) {
            case UTILITY_DRAW_1 -> {
                player.drawCards(GameBalance.BLOCK_DRAW_T1_CARDS);
                player.gainCombatDodge(GameBalance.BLOCK_DRAW_T1_DODGE);
            }
            case UTILITY_DRAW_2 -> {
                player.drawCards(GameBalance.BLOCK_DRAW_T2_CARDS);
                player.gainCombatDodge(GameBalance.BLOCK_DRAW_T2_DODGE);
            }
            case UTILITY_DRAW_3 -> {
                player.drawCards(GameBalance.BLOCK_DRAW_T3_CARDS);
                player.gainCombatDodge(GameBalance.BLOCK_DRAW_T3_DODGE);
            }
            case UTILITY_ENERGY_1 -> {
                player.increaseCurrentEnergy(GameBalance.ENERGY_CARD_T1_ENERGY);
                player.drawCards(GameBalance.ENERGY_CARD_T1_DRAW);
            }
            case UTILITY_OVERDRIVE -> {
                player.increaseCurrentEnergy(GameBalance.ENERGY_CARD_T2_ENERGY);
                player.drawCards(GameBalance.ENERGY_CARD_T2_DRAW);
            }
            case UTILITY_WIND_STRIKE_1 -> resolveWindStrike(
                    card, player, target,
                    GameBalance.WIND_STRIKE_T1_BASE_DMG,
                    GameBalance.WIND_STRIKE_LOW_WEAKEN_PCT,
                    GameBalance.WIND_STRIKE_T1_MAX_WEAKEN_PCT,
                    GameBalance.WIND_STRIKE_T1_MAX_CONSUME,
                    GameBalance.WIND_STRIKE_T1_MIN_WEAKEN_FLAT,
                    GameBalance.WIND_STRIKE_T1_MAX_CHARGES,
                    GameBalance.WIND_STRIKE_T1_DMG_PER_CHARGE
            );
            case UTILITY_WIND_STRIKE_2 -> resolveWindStrike(
                    card, player, target,
                    GameBalance.WIND_STRIKE_T2_BASE_DMG,
                    GameBalance.WIND_STRIKE_MID_WEAKEN_PCT,
                    GameBalance.WIND_STRIKE_T2_MAX_WEAKEN_PCT,
                    GameBalance.WIND_STRIKE_T2_MAX_CONSUME,
                    GameBalance.WIND_STRIKE_T2_MIN_WEAKEN_FLAT,
                    GameBalance.WIND_STRIKE_T2_MAX_CHARGES,
                    GameBalance.WIND_STRIKE_T2_DMG_PER_CHARGE
            );
            case POISON_CATALYST -> {
                if (target != null && target.getPoison() > 0) {
                    int currentPoison = target.getPoison();
                    int consumed = (int) Math.ceil(currentPoison * GameBalance.POISON_CATALYST_CONSUME_RATIO);
                    int remaining = Math.max(0, currentPoison - consumed);
                    int burstTrueDmg = consumed * GameBalance.POISON_CATALYST_DMG_MULT;
                    int burstBlock = consumed * GameBalance.POISON_CATALYST_BLOCK_PER_CONSUMED;
                    target.setPoison(remaining, target.getMaxPoisonCap());
                    target.takeTrueDamage(burstTrueDmg);
                    if (burstBlock > 0) {
                        player.addBlock(burstBlock);
                    }
                    if (!target.isAlive() && remaining > 0 && allEnemies != null) {
                        for (Enemy other : allEnemies) {
                            if (other != null && other.isAlive() && other != target) {
                                other.applyPoison(remaining);
                            }
                        }
                    }
                }
            }
            case UTILITY_SHIELD_BASH_1 -> resolveShieldBash(
                    card, player, target,
                    GameBalance.SHIELD_BASH_T1_BLOCK_RATIO,
                    GameBalance.SHIELD_BASH_T1_ARMOR_MULT,
                    GameBalance.SHIELD_BASH_T1_MID_SHRED,
                    GameBalance.SHIELD_BASH_T1_HIGH_SHRED,
                    GameBalance.SHIELD_BASH_T1_KILL_REFUND
            );
            case UTILITY_SHIELD_BASH_2 -> resolveShieldBash(
                    card, player, target,
                    GameBalance.SHIELD_BASH_T2_BLOCK_RATIO,
                    GameBalance.SHIELD_BASH_T2_ARMOR_MULT,
                    GameBalance.SHIELD_BASH_T2_MID_SHRED,
                    GameBalance.SHIELD_BASH_T2_HIGH_SHRED,
                    GameBalance.SHIELD_BASH_T2_KILL_REFUND
            );
            default -> {}
        }
    }
    private static void resolveWindStrike(
            CardType card,
            Player player,
            Enemy target,
            int baseDamage,
            int baseWeakenPercent,
            int maxWeakenPercent,
            int maxConsume,
            int minFlatReduction,
            int maxCharges,
            int dmgPerCharge
    ) {
        int consumedCharges = player.consumeWindCharges(maxCharges);
        int totalDamage = baseDamage + (consumedCharges * dmgPerCharge) + player.getPermanentBonusDamage();
        int consumedDodge = player.consumeCombatDodge(maxConsume);

        int dodgeSteps = consumedDodge / GameBalance.WIND_STRIKE_DODGE_PER_BONUS;
        int weakenPercent = Math.min(
                maxWeakenPercent,
                baseWeakenPercent + (dodgeSteps * GameBalance.WIND_STRIKE_WEAKEN_PER_STEP)
        );

        int weakenTurns;
        int effectiveMinFlat = minFlatReduction;

        if (card == CardType.UTILITY_WIND_STRIKE_2) {
            // Gale Tempest (T2): 1 bas -> 2 vid >= 8% Dodge -> 3 vid >= 16% Dodge (max 2 rundors Weaken)
            if (consumedDodge >= 16) {
                weakenTurns = GameBalance.FINISHER_MID_DEBUFF_TURNS;
                effectiveMinFlat = Math.max(effectiveMinFlat, 3);
            } else if (consumedDodge >= 8) {
                weakenTurns = GameBalance.FINISHER_MID_DEBUFF_TURNS;
                effectiveMinFlat = Math.max(effectiveMinFlat, 2);
            } else {
                weakenTurns = GameBalance.FINISHER_LOW_DEBUFF_TURNS;
                effectiveMinFlat = Math.max(effectiveMinFlat, 1);
            }
        } else {
            // Wind Strike (T1): 0 torr -> 1 vid >= 1 charge eller >= 6% Dodge -> 2 vid >= 12% Dodge (max 2 rundors Weaken)
            if (consumedDodge >= 12) {
                weakenTurns = GameBalance.FINISHER_MID_DEBUFF_TURNS;
                effectiveMinFlat = Math.max(effectiveMinFlat, 2);
            } else if (consumedDodge >= 6 || consumedCharges >= 1) {
                weakenTurns = GameBalance.FINISHER_MID_DEBUFF_TURNS;
                effectiveMinFlat = Math.max(effectiveMinFlat, 1);
            } else {
                weakenTurns = GameBalance.FINISHER_LOW_DEBUFF_TURNS;
                effectiveMinFlat = 0;
            }
        }

        if (target != null) {
            target.applyWeakened(weakenPercent, weakenTurns, effectiveMinFlat);
            dealPhysicalDamage(player, target, applyCritIfRolled(player, card, totalDamage));
        }
    }
    private static void resolveShieldBash(
            CardType card,
            Player player,
            Enemy target,
            double blockRatio,
            double armorMult,
            int midShred,
            int highShred,
            double refundRatioOnKill
    ) {
        int savedBlock = player.getBlock();
        int dmg = (int) Math.round(savedBlock * blockRatio) + (int) Math.round(player.getEffectiveArmor() * armorMult) + player.getPermanentBonusDamage();
        int armorShred;
        int shredTurns;
        if (savedBlock >= GameBalance.SHIELD_BASH_HIGH_BLOCK_THRESHOLD) {
            armorShred = highShred;
            shredTurns = GameBalance.FINISHER_HIGH_DEBUFF_TURNS;
        } else if (savedBlock >= GameBalance.SHIELD_BASH_MID_BLOCK_THRESHOLD) {
            armorShred = midShred;
            shredTurns = GameBalance.FINISHER_MID_DEBUFF_TURNS;
        } else {
            armorShred = GameBalance.SHIELD_BASH_LOW_SHRED;
            shredTurns = GameBalance.FINISHER_LOW_DEBUFF_TURNS;
        }
        int consumedBlock = (int) Math.ceil(savedBlock * GameBalance.SHIELD_BASH_BLOCK_CONSUME_RATIO);
        player.consumeBlock(consumedBlock);
        if (target != null) {
            target.applyArmorShred(armorShred, shredTurns);
            dealPhysicalDamage(player, target, applyCritIfRolled(player, card, dmg));
            if (!target.isAlive() && consumedBlock > 0 && refundRatioOnKill > 0) {
                player.addBlock((int) Math.ceil(consumedBlock * refundRatioOnKill));
            }
        }
    }
    private static void resolveTargetedCombatCard(Player player, CardType card, Enemy target, List allEnemies) {
        if (card.getCategory() == CardType.CardCategory.POISON) {
            target.applyPoison(card.rollDamage());
            applyVenomAndSplash(player, card, target, allEnemies);
        } else {
            int rawDamage = card.rollDamage() + player.getPermanentBonusDamage();
            int finalDamage = applyCritIfRolled(player, card, rawDamage);
            dealPhysicalDamage(player, target, finalDamage);
            CardType.CardCategory category = card.getCategory();
            boolean isDirectAttack = (category == CardType.CardCategory.ATTACK
                    || category == CardType.CardCategory.COMBO);
            if (isDirectAttack && player.getPlayerClass() == PlayerClass.PHANTOM_DANCER) {
                player.gainWindCharges(1);
            }
            if (isDirectAttack) {
                applyVenomAndSplash(player, card, target, allEnemies);
            }
            if (!target.isAlive()) {
                if (card == CardType.ELITE_NEBULA_MANTIS) {
                    player.increaseCurrentEnergy(GameBalance.MANTIS_SCYTHE_KILL_ENERGY);
                } else if (card == CardType.ELITE_NEBULA_MANTIS_PLUS) {
                    player.increaseCurrentEnergy(GameBalance.MANTIS_SCYTHE_PLUS_KILL_ENERGY);
                }
            }
        }
    }
    private static void applyVenomAndSplash(Player player, CardType card, Enemy primaryTarget, List<Enemy> allEnemies) {
        if (player.getPlayerClass() != PlayerClass.VENOMANCER) return;

        boolean wasCrit = player.wasLastAttackCrit();
        int cappedSplashEnergy = Math.min(2, Math.max(1, card.getEnergyCost()));

        if (primaryTarget != null && primaryTarget.isAlive()) {
            int maxChargesToSpend = wasCrit ? 2 : 1;
            int chargesSpent = 0;
            for (int i = 0; i < maxChargesToSpend; i++) {
                if (player.consumeVenomCharge()) {
                    chargesSpent++;
                } else {
                    break;
                }
            }
            if (chargesSpent > 0) {
                primaryTarget.applyPoison(chargesSpent);
            }
        }

        if (player.isVenomSplashActive() && allEnemies != null) {
            // Konsumera max 1 Venom Charge för att boosta splash; Crit ger +1 extra splash-spridning
            int bonusChargeSpent = player.consumeVenomCharge() ? 1 : 0;
            int critSplashBonus = wasCrit ? 1 : 0;
            int splashPoison = cappedSplashEnergy + bonusChargeSpent + critSplashBonus;
            for (Enemy other : allEnemies) {
                if (other != null && other.isAlive() && other != primaryTarget
                        && other.getType() != EnemyType.ASTRAL_PORTAL) {
                    other.applyPoison(splashPoison);
                }
            }
        }
    }

    private static void dealPhysicalDamage(Player player, Enemy target, int baseDamage) {
        if (target == null) return;
        int pen = player.getArmorPenetration();
        int bonusFromPen = 0;
        if (pen > 0 && target.getArmor() > 0) {
            bonusFromPen = Math.min(pen, target.getArmor());
        }
        target.takeDamage(baseDamage + bonusFromPen);
    }
    private static void applyPoisonDarts(List<Enemy> allEnemies, int dartCount, int poisonPerDart, int maxHitsPerEnemy) {
        if (allEnemies == null || allEnemies.isEmpty()) return;
        Map<Enemy, Integer> hitsPerEnemy = new HashMap<>();
        for (int i = 0; i < dartCount; i++) {
            List <Enemy> validTargets = allEnemies.stream()
                    .filter(e -> e.isAlive() && hitsPerEnemy.getOrDefault(e, 0) < maxHitsPerEnemy)
                    .toList();
            if (validTargets.isEmpty()) break;
            Enemy randomTarget = validTargets.get(RAND.nextInt(validTargets.size()));
            hitsPerEnemy.put(randomTarget, hitsPerEnemy.getOrDefault(randomTarget, 0) + 1);
            randomTarget.applyPoison(poisonPerDart);
        }
    }
    private static int applyCritIfRolled(Player player, CardType card, int baseDamage) {
        if (baseDamage <= 0) return 0;
        if (!player.rollCritForCard(card)) {
            return baseDamage;
        }
        return (int) Math.ceil(baseDamage * player.getEffectiveCritDamageMultiplier());
    }
}