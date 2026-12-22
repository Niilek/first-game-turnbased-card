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
            case UTILITY_DRAW -> player.drawCards(2);
            case UTILITY_DRAW_1 -> player.drawCards(3);
            case UTILITY_DRAW_2 -> player.drawCards(4);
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
                    GameBalance.WIND_STRIKE_T1_SHRED,
                    false
            );
            case UTILITY_WIND_STRIKE_2 -> resolveWindStrike(
                    player, target,
                    GameBalance.WIND_STRIKE_T2_BASE_DMG,
                    GameBalance.WIND_STRIKE_T2_DODGE_RATIO,
                    GameBalance.WIND_STRIKE_T2_SHRED,
                    true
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
                    GameBalance.SHIELD_BASH_T1_SHRED,
                    GameBalance.SHIELD_BASH_T1_KILL_REFUND,
                    false
            );
            case UTILITY_SHIELD_BASH_2 -> resolveShieldBash(
                    player, target,
                    GameBalance.SHIELD_BASH_T2_BLOCK_RATIO,
                    GameBalance.SHIELD_BASH_T2_ARMOR_MULT,
                    GameBalance.SHIELD_BASH_T2_SHRED,
                    GameBalance.SHIELD_BASH_T2_KILL_REFUND,
                    true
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

    private static void resolveWindStrike(Player player, Enemy target, int baseDamage, double dodgeRatio, int armorShred, boolean alwaysMaxDuration) {
        int sacrificedDodge = player.consumeCombatDodge();
        int totalDamage = baseDamage + (int) Math.round(sacrificedDodge * dodgeRatio);
        int shredTurns = (alwaysMaxDuration || sacrificedDodge >= GameBalance.WIND_STRIKE_BONUS_THRESHOLD)
                ? GameBalance.FINISHER_BONUS_SHRED_TURNS
                : GameBalance.FINISHER_BASE_SHRED_TURNS;

        if (target != null) {
            target.applyArmorShred(armorShred, shredTurns);
            target.takeDamage(totalDamage);
        }
    }

    private static void resolveShieldBash(Player player, Enemy target, double blockRatio, double armorMult, int armorShred, double refundRatioOnKill, boolean alwaysMaxDuration) {
        int savedBlock = player.getBlock();
        int dmg = (int) Math.round(savedBlock * blockRatio) + (int) Math.round(player.getArmor() * armorMult);
        int shredTurns = (alwaysMaxDuration || savedBlock >= GameBalance.SHIELD_BASH_BONUS_THRESHOLD)
                ? GameBalance.FINISHER_BONUS_SHRED_TURNS
                : GameBalance.FINISHER_BASE_SHRED_TURNS;

        player.consumeAllBlock();
        if (target != null) {
            target.applyArmorShred(armorShred, shredTurns);
            target.takeDamage(dmg);
            if (!target.isAlive() && savedBlock > 0 && refundRatioOnKill > 0) {
                player.addBlock((int) Math.ceil(savedBlock * refundRatioOnKill));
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

    private static void applyPoisonDarts(CardType card, List<Enemy> allEnemies) {
        if (allEnemies == null || allEnemies.isEmpty()) return;

        Map<Enemy, Integer> hitsPerEnemy = new HashMap<>();

        for (int i = 0; i < 3; i++) {
            List<Enemy> validTargets = allEnemies.stream()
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
