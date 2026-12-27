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
                    player.addThorns(GameBalance.CHITIN_PLATING_REPEAT_THORNS);
                }
                return;
            }
            case ARMOR_2 -> {
                if (!player.hasUsedArmorCardThisBattle()) {
                    player.increaseArmor(GameBalance.IRON_CARAPACE_ARMOR);
                    player.markArmorCardUsedThisBattle();
                } else {
                    player.addThorns(GameBalance.IRON_CARAPACE_REPEAT_THORNS);
                }
                return;
            }
            case ARMOR_3 -> {
                if (!player.hasUsedArmorCardThisBattle()) {
                    player.increaseArmor(GameBalance.ADAMANTINE_PLATE_ARMOR);
                    player.markArmorCardUsedThisBattle();
                } else {
                    player.addThorns(GameBalance.ADAMANTINE_PLATE_REPEAT_THORNS);
                }
                return;
            }
            case DODGE_STEP_1 -> {
                player.gainCombatDodge(4);
                player.gainWindCharges(1);
                return;
            }
            case DODGE_STEP_2 -> {
                player.gainCombatDodge(6);
                player.gainWindCharges(1);
                return;
            }
            case UTILITY_FORTIFY_1 -> {
                player.addMultiTurnBlockBuff(GameBalance.FORTIFICATION_T1_BLOCK_PER_TURN, GameBalance.FORTIFICATION_TURNS);
                return;
            }
            case UTILITY_FORTIFY_2 -> {
                player.addMultiTurnBlockBuff(GameBalance.FORTIFICATION_T2_BLOCK_PER_TURN, GameBalance.FORTIFICATION_TURNS);
                return;
            }
            case POISON_JAB_1, POISON_JAB_2 -> {
                if (target != null) {
                    int base = card.rollDamage();
                    dealPhysicalDamage(player, target, base);
                    target.applyPoison(base);
                    player.gainVenomCharges(card == CardType.POISON_JAB_1 ? 1 : 2);
                    if (player.isVenomSplashActive() && allEnemies != null) {
                        for (Enemy other : allEnemies) {
                            if (other != null && other.isAlive() && other != target) {
                                other.applyPoison(1);
                            }
                        }
                    }
                }
                return;
            }
            case POISON_DARTS_1 -> {
                applyPoisonDarts(allEnemies, 3, 3, 2); // 3 pilar, 3 Poison/pil, max 2 träffar per fiende
                return;
            }
            case POISON_DARTS_2 -> {
                applyPoisonDarts(allEnemies, 5, 3, 3); // 5 pilar, 3 Poison/pil, max 3 träffar per fiende
                return;
            }
            case UTILITY_VENOMVEINS_1 -> {
                player.gainVenomCharges(3);
                return;
            }
            case UTILITY_VENOMVEINS_2 -> {
                player.gainVenomCharges(5);
                return;
            }

            // ==========================================
            // ELITE CARDS & UPGRADES (3 VARIANTS PER ELITE)
            // ==========================================
            // Act 1 — Lionfish
            case ELITE_LIONFISH_BASTION -> player.addThorns(2);
            case ELITE_LIONFISH_BASTION_PLUS -> player.addThorns(3);
            case ELITE_LIONFISH_TEMPEST -> player.gainCombatDodge(6);
            case ELITE_LIONFISH_TEMPEST_PLUS -> player.gainCombatDodge(9);

            // Act 2 — Sabre Tooth
            case ELITE_SABRE_TOOTH -> player.gainCombatDodge(GameBalance.SABRE_FANG_DODGE);
            case ELITE_SABRE_TOOTH_PLUS -> player.gainCombatDodge(GameBalance.SABRE_FANG_PLUS_DODGE);
            case ELITE_SABRE_TOOTH_BASTION -> {
                if (target != null) target.applyWeakened(15, 1);
            }
            case ELITE_SABRE_TOOTH_BASTION_PLUS -> {
                if (target != null) target.applyWeakened(20, 2);
            }
            case ELITE_SABRE_TOOTH_VENOM -> {
                if (target != null) target.applyPoison(5);
            }
            case ELITE_SABRE_TOOTH_VENOM_PLUS -> {
                if (target != null) target.applyPoison(7);
            }

            // Act 3 — Arch Mechanic
            case ELITE_ARCH_MECHANIC -> {
                if (target != null) target.applyArmorShred(1, GameBalance.CLOCKWORK_WRENCH_SHRED_TURNS);
            }
            case ELITE_ARCH_MECHANIC_PLUS -> {
                if (target != null) target.applyArmorShred(2, GameBalance.CLOCKWORK_WRENCH_SHRED_TURNS);
            }
            case ELITE_ARCH_MECHANIC_TEMPEST -> {
                player.gainCombatDodge(7);
                player.drawCards(1);
            }
            case ELITE_ARCH_MECHANIC_TEMPEST_PLUS -> {
                player.gainCombatDodge(10);
                player.drawCards(2);
            }
            case ELITE_ARCH_MECHANIC_VENOM -> {
                if (target != null) {
                    target.applyPoison(6);
                    target.applyArmorShred(1, 2);
                }
            }
            case ELITE_ARCH_MECHANIC_VENOM_PLUS -> {
                if (target != null) {
                    target.applyPoison(9);
                    target.applyArmorShred(2, 2);
                }
            }

            // Act 4 — Nebula Mantis
            case ELITE_NEBULA_MANTIS_TEMPEST -> {
                player.gainCombatDodge(12);
                if (target != null) target.applyArmorShred(1, 2);
            }
            case ELITE_NEBULA_MANTIS_TEMPEST_PLUS -> {
                player.gainCombatDodge(16);
                if (target != null) target.applyArmorShred(2, 2);
            }


            // Alternative Biomes (Steg 2)
            case ELITE_RELIC_SENTINEL -> player.increaseArmor(GameBalance.RELIC_SENTINEL_ARMOR);
            case ELITE_RELIC_SENTINEL_PLUS -> player.increaseArmor(GameBalance.RELIC_SENTINEL_PLUS_ARMOR);
            case ELITE_OGRE_CHIEF -> player.addNextTurnCardBlockBonus(GameBalance.OGRE_CLEAVER_NEXT_TURN_BLOCK);
            case ELITE_OGRE_CHIEF_PLUS ->
                    player.addNextTurnCardBlockBonus(GameBalance.OGRE_CLEAVER_PLUS_NEXT_TURN_BLOCK);
            default -> {}
        }

        if (card.getCategory() == CardType.CardCategory.UTILITY
                || card.getCategory() == CardType.CardCategory.UTILITY_TARGET) {
            resolveUtilityCard(player, card, target, allEnemies);
        } else if (target != null) {
            resolveTargetedCombatCard(player, card, target, allEnemies);
        }
    }

    private static void resolveUtilityCard(Player player, CardType card, Enemy target, List<Enemy> allEnemies) {
        switch (card) {
            case UTILITY_DRAW_1 -> player.drawCards(GameBalance.BLOCK_DRAW_T1_CARDS);
            case UTILITY_DRAW_2 -> player.drawCards(GameBalance.BLOCK_DRAW_T2_CARDS);
            case UTILITY_DRAW_3 -> player.drawCards(GameBalance.BLOCK_DRAW_T3_CARDS);

            case UTILITY_DODGE_DRAW_1 -> {
                player.gainCombatDodge(GameBalance.DODGE_DRAW_T1_DODGE);
                player.drawCards(GameBalance.DODGE_DRAW_T1_CARDS);
            }
            case UTILITY_DODGE_DRAW_2 -> {
                player.gainCombatDodge(GameBalance.DODGE_DRAW_T2_DODGE);
                player.drawCards(GameBalance.DODGE_DRAW_T2_CARDS);
            }
            case UTILITY_DODGE_DRAW_3 -> {
                player.gainCombatDodge(GameBalance.DODGE_DRAW_T3_DODGE);
                player.drawCards(GameBalance.DODGE_DRAW_T3_CARDS);
            }

            case UTILITY_ENERGY_1 -> {
                player.increaseCurrentEnergy(1);
                player.drawCards(1);
            }
            case UTILITY_OVERDRIVE -> {
                player.increaseCurrentEnergy(1);
                player.drawCards(2);
            }

            case UTILITY_UPWIND_1 ->
                    player.addMultiTurnDodgeBuff(GameBalance.UPWIND_T1_DODGE_PER_TURN, GameBalance.UPWIND_TURNS);
            case UTILITY_UPWIND_2 ->
                    player.addMultiTurnDodgeBuff(GameBalance.UPWIND_T2_DODGE_PER_TURN, GameBalance.UPWIND_TURNS);

            case UTILITY_ZEPHYR_DANCE -> {
                player.gainCombatDodge(GameBalance.ZEPHYR_DANCE_COMBAT_DODGE);
                player.activateDodgeBoost();
            }
            case UTILITY_WIND_STRIKE_1 -> resolveWindStrike(
                    player, target,
                    GameBalance.WIND_STRIKE_T1_BASE_DMG,
                    GameBalance.WIND_STRIKE_LOW_WEAKEN_PCT,
                    GameBalance.WIND_STRIKE_T1_MAX_WEAKEN_PCT,
                    GameBalance.WIND_STRIKE_T1_MAX_CONSUME,
                    GameBalance.WIND_STRIKE_T1_MIN_WEAKEN_FLAT,
                    GameBalance.WIND_STRIKE_T1_MAX_CHARGES,
                    GameBalance.WIND_STRIKE_T1_DMG_PER_CHARGE
            );
            case UTILITY_WIND_STRIKE_2 -> resolveWindStrike(
                    player, target,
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
                    int consumed = (int) Math.ceil(currentPoison * 0.50);
                    int remaining = Math.max(0, currentPoison - consumed);
                    int burstTrueDmg = consumed * 2;

                    // Sätt kvarvarande Poison och gör direkt True Damage (ignorerar Block & Armor)
                    target.setPoison(remaining, target.getMaxPoisonCap());
                    target.takeTrueDamage(burstTrueDmg); // Om metoden heter takePoisonDamage/directHpDamage i Enemy.java, använd den!

                    // On kill: sprid kvarvarande Poison till övriga levande fiender
                    if (!target.isAlive() && remaining > 0 && allEnemies != null) {
                        for (Enemy other : allEnemies) {
                            if (other != null && other.isAlive() && other != target) {
                                other.applyPoison(remaining);
                            }
                        }
                    }
                }
            }

            case UTILITY_VENOMVEINS_1 -> player.gainVenomCharges(3);
            case UTILITY_VENOMVEINS_2 -> player.gainVenomCharges(5);

            case UTILITY_SHIELD_BASH_1 -> resolveShieldBash(
                    player, target,
                    GameBalance.SHIELD_BASH_T1_BLOCK_RATIO,
                    GameBalance.SHIELD_BASH_T1_ARMOR_MULT,
                    GameBalance.SHIELD_BASH_T1_MID_SHRED,
                    GameBalance.SHIELD_BASH_T1_HIGH_SHRED,
                    GameBalance.SHIELD_BASH_T1_KILL_REFUND
            );
            case UTILITY_SHIELD_BASH_2 -> resolveShieldBash(
                    player, target,
                    GameBalance.SHIELD_BASH_T2_BLOCK_RATIO,
                    GameBalance.SHIELD_BASH_T2_ARMOR_MULT,
                    GameBalance.SHIELD_BASH_T2_MID_SHRED,
                    GameBalance.SHIELD_BASH_T2_HIGH_SHRED,
                    GameBalance.SHIELD_BASH_T2_KILL_REFUND
            );
        }
    }

    private static void resolveWindStrike(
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
        int totalDamage = baseDamage + (consumedCharges * dmgPerCharge);

        int consumedDodge = player.consumeCombatDodge(maxConsume);
        int dodgeSteps = consumedDodge / GameBalance.WIND_STRIKE_DODGE_PER_BONUS;
        int weakenPercent = Math.min(
                maxWeakenPercent,
                baseWeakenPercent + (dodgeSteps * GameBalance.WIND_STRIKE_WEAKEN_PER_STEP)
        );

        int weakenTurns;
        int effectiveMinFlat = minFlatReduction;
        if (consumedDodge >= 12) {
            weakenTurns = GameBalance.FINISHER_HIGH_DEBUFF_TURNS;
            effectiveMinFlat = Math.max(effectiveMinFlat, GameBalance.WIND_STRIKE_T3_MIN_WEAKEN_FLAT);
        } else if (consumedDodge >= 6) {
            weakenTurns = GameBalance.FINISHER_MID_DEBUFF_TURNS;
        } else {
            weakenTurns = GameBalance.FINISHER_LOW_DEBUFF_TURNS;
        }

        if (target != null) {
            target.applyWeakened(weakenPercent, weakenTurns, effectiveMinFlat);
            dealPhysicalDamage(player, target, totalDamage);
        }
    }

    private static void resolveShieldBash(Player player, Enemy target, double blockRatio, double armorMult, int midShred, int highShred, double refundRatioOnKill) {
        int savedBlock = player.getBlock();
        int dmg = (int) Math.round(savedBlock * blockRatio) + (int) Math.round(player.getArmor() * armorMult);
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
        int consumedBlock = (int) Math.ceil(savedBlock * 0.50);
        player.consumeBlock(consumedBlock);
        if (target != null) {
            target.applyArmorShred(armorShred, shredTurns);
            dealPhysicalDamage(player, target, dmg);
            if (!target.isAlive() && consumedBlock > 0 && refundRatioOnKill > 0) {
                player.addBlock((int) Math.ceil(consumedBlock * refundRatioOnKill));
            }
        }
    }

    private static void resolveTargetedCombatCard(Player player, CardType card, Enemy target, List<Enemy> allEnemies) {

        if (card.getCategory() == CardType.CardCategory.POISON) {
            target.applyPoison(card.rollDamage());
        } else {
            dealPhysicalDamage(player, target, card.rollDamage());

            CardType.CardCategory category = card.getCategory();
            boolean isDirectAttack = (category == CardType.CardCategory.ATTACK
                    || category == CardType.CardCategory.COMBO);

            if (isDirectAttack && player.getPlayerClass() == PlayerClass.PHANTOM_DANCER) {
                player.gainWindCharges(1);
            }

            if (isDirectAttack && target.isAlive() && player.getVenomCharges() > 0 && player.getPlayerClass() == PlayerClass.VENOMANCER) {
                if (player.consumeVenomCharge()) {
                    target.applyPoison(1);
                }
            }

            if (isDirectAttack && player.isVenomSplashActive() && allEnemies != null) {
                for (Enemy other : allEnemies) {
                    if (other != null && other.isAlive() && other != target) {
                        other.applyPoison(1);
                    }
                }
            }


            if (!target.isAlive()) {
                if (card == CardType.ELITE_NEBULA_MANTIS) {
                    player.increaseCurrentEnergy(1);
                } else if (card == CardType.ELITE_NEBULA_MANTIS_PLUS) {
                    player.increaseCurrentEnergy(2);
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
            List<Enemy> validTargets = allEnemies.stream()
                    .filter(e -> e.isAlive() && hitsPerEnemy.getOrDefault(e, 0) < maxHitsPerEnemy)
                    .toList();

            if (validTargets.isEmpty()) break;

            Enemy randomTarget = validTargets.get(RAND.nextInt(validTargets.size()));
            hitsPerEnemy.put(randomTarget, hitsPerEnemy.getOrDefault(randomTarget, 0) + 1);
            randomTarget.applyPoison(poisonPerDart);
        }
    }
}