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
                if (player.getBaseArmor() > 0) player.addBlock(GameBalance.CHITIN_PLATING_ARMORED_BONUS_BLOCK);
                player.increaseArmor(GameBalance.CHITIN_PLATING_ARMOR);
                return;
            }
            case ARMOR_2 -> {
                if (player.getBaseArmor() > 0) player.addBlock(GameBalance.IRON_CARAPACE_ARMORED_BONUS_BLOCK);
                player.increaseArmor(GameBalance.IRON_CARAPACE_ARMOR);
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
            case UTILITY_BULWARK_PREP -> {
                player.addNextTurnCardBlockBonus(GameBalance.BULWARK_NEXT_TURN_BLOCK_BONUS);
                return;
            }
            case ELITE_SABRE_TOOTH -> player.gainCombatDodge(GameBalance.SABRE_FANG_DODGE);
            case ELITE_SABRE_TOOTH_PLUS -> player.gainCombatDodge(GameBalance.SABRE_FANG_PLUS_DODGE);
            case ELITE_ARCH_MECHANIC -> {
                if (target != null) target.applyArmorShred(GameBalance.CLOCKWORK_WRENCH_SHRED, GameBalance.CLOCKWORK_WRENCH_SHRED_TURNS);
            }
            case ELITE_ARCH_MECHANIC_PLUS -> {
                if (target != null) target.applyArmorShred(GameBalance.CLOCKWORK_WRENCH_PLUS_SHRED, GameBalance.CLOCKWORK_WRENCH_SHRED_TURNS);
            }
            case ELITE_NEBULA_MANTIS -> player.drawCards(GameBalance.MANTIS_SCYTHE_DRAW);
            case ELITE_NEBULA_MANTIS_PLUS -> player.drawCards(GameBalance.MANTIS_SCYTHE_PLUS_DRAW);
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
            resolveTargetedCombatCard(card, target);
        }
    }

    private static void resolveUtilityCard(Player player, CardType card, Enemy target, List<Enemy> allEnemies) {
        switch (card) {
            // Block + Draw-kedjan (Block läggs på automatiskt ovan via getMaxBlock() > 0)
            case UTILITY_DRAW_1 -> player.drawCards(GameBalance.BLOCK_DRAW_T1_CARDS);
            case UTILITY_DRAW_2 -> player.drawCards(GameBalance.BLOCK_DRAW_T2_CARDS);
            case UTILITY_DRAW_3 -> player.drawCards(GameBalance.BLOCK_DRAW_T3_CARDS);

            // Dodge + Draw-kedjan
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

            // Energy-kedjan (max +1 Energy per kort)
            case UTILITY_ENERGY_1 -> {
                player.increaseCurrentEnergy(1);
                player.drawCards(1);
            }
            case UTILITY_OVERDRIVE -> {
                player.increaseCurrentEnergy(1);
                player.drawCards(2);
            }
            case UTILITY_ASTRAL_SURGE -> {
                player.increaseCurrentEnergy(1);
                player.drawCards(3);
            }

            case UTILITY_DODGE_1 -> {
                player.gainCombatDodge(GameBalance.SHADOW_STEP_COMBAT_DODGE);
                player.addTempTurnDodge(GameBalance.SHADOW_STEP_TURN_DODGE);
            }
            case UTILITY_DODGE_2 -> {
                player.gainCombatDodge(GameBalance.PHANTOM_VEIL_COMBAT_DODGE);
                player.addTempTurnDodge(GameBalance.PHANTOM_VEIL_TURN_DODGE);
                player.drawCards(GameBalance.PHANTOM_VEIL_DRAW);
            }
            case UTILITY_ZEPHYR_DANCE -> {
                player.gainCombatDodge(GameBalance.ZEPHYR_DANCE_COMBAT_DODGE);
                player.activateDodgeBoost();
            }
            case UTILITY_WIND_STRIKE_1 -> resolveWindStrike(
                    player, target,
                    GameBalance.WIND_STRIKE_T1_BASE_DMG,
                    GameBalance.WIND_STRIKE_T1_DODGE_RATIO,
                    GameBalance.WIND_STRIKE_T1_HIGH_WEAKEN_PCT
            );
            case UTILITY_WIND_STRIKE_2 -> resolveWindStrike(
                    player, target,
                    GameBalance.WIND_STRIKE_T2_BASE_DMG,
                    GameBalance.WIND_STRIKE_T2_DODGE_RATIO,
                    GameBalance.WIND_STRIKE_T2_HIGH_WEAKEN_PCT
            );
            case POISON_CATALYST -> {
                if (target != null && target.getPoison() > 0) {
                    int catalystCap = target.getMaxPoisonCap() + GameBalance.CATALYST_EXTRA_CAP;
                    target.setPoison(Math.min(catalystCap, target.getPoison() * 2), catalystCap);
                    target.triggerPoison();
                }
            }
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
            case UTILITY_JUGGERNAUT -> {
                player.increaseArmor(GameBalance.JUGGERNAUT_ARMOR_GAIN);
                if (target != null) {
                    target.takeDamage(player.getArmor() * GameBalance.JUGGERNAUT_ARMOR_DMG_MULT);
                }
            }
            case POISON_DARTS_1 -> applyPoisonDarts(card, allEnemies);
            default -> {}
        }
    }

    private static void resolveWindStrike(Player player, Enemy target, int baseDamage, double dodgeRatio, int highWeakenPercent) {
        int sacrificedDodge = player.consumeCombatDodge();
        int totalDamage = baseDamage + (int) Math.round(sacrificedDodge * dodgeRatio);

        int weakenPercent;
        int weakenTurns;
        if (sacrificedDodge >= GameBalance.WIND_STRIKE_HIGH_DODGE_THRESHOLD) {
            weakenPercent = highWeakenPercent;
            weakenTurns = GameBalance.FINISHER_HIGH_DEBUFF_TURNS;
        } else if (sacrificedDodge >= GameBalance.WIND_STRIKE_MID_DODGE_THRESHOLD) {
            weakenPercent = GameBalance.WIND_STRIKE_MID_WEAKEN_PCT;
            weakenTurns = GameBalance.FINISHER_MID_DEBUFF_TURNS;
        } else {
            weakenPercent = GameBalance.WIND_STRIKE_LOW_WEAKEN_PCT;
            weakenTurns = GameBalance.FINISHER_LOW_DEBUFF_TURNS;
        }

        if (target != null) {
            target.applyWeakened(weakenPercent, weakenTurns);
            target.takeDamage(totalDamage);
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

        player.consumeAllBlock();
        if (target != null) {
            target.applyArmorShred(armorShred, shredTurns);
            target.takeDamage(dmg);
            if (!target.isAlive() && savedBlock > 0 && refundRatioOnKill > 0) {player.addBlock((int) Math.ceil(savedBlock * refundRatioOnKill));
            }
        }
    }
    private static void resolveTargetedCombatCard(CardType card, Enemy target) {
        if (card.getCategory() == CardType.CardCategory.POISON) {
            int maxCap = target.getMaxPoisonCap();
            int rolledPoison = card.rollDamage();
            int newPoison = Math.min(maxCap, target.getPoison() + rolledPoison);
            if (newPoison > target.getPoison()) {
                target.setPoison(newPoison, maxCap);
            }
        } else {
            target.takeDamage(card.rollDamage());
        }
    }
    private static void applyPoisonDarts(CardType card, List allEnemies) {
        if (allEnemies == null || allEnemies.isEmpty()) return;
        Map<Enemy, Integer> hitsPerEnemy = new HashMap<>();
        for (int i = 0; i < 3; i++) {
            List validTargets = allEnemies.stream()
                    .filter(e -> e.isAlive() && hitsPerEnemy.getOrDefault(e, 0) < 2)
                    .toList();
            if (validTargets.isEmpty()) break;
            Enemy randomTarget = validTargets.get(RAND.nextInt(validTargets.size()));
            hitsPerEnemy.put(randomTarget, hitsPerEnemy.getOrDefault(randomTarget, 0) + 1);
            int maxCap = randomTarget.getMaxPoisonCap();
            int newPoison = Math.min(maxCap, randomTarget.getPoison() + card.getDamage());
            if (newPoison > randomTarget.getPoison()) {
                randomTarget.setPoison(newPoison, maxCap);
            }
        }
    }
}