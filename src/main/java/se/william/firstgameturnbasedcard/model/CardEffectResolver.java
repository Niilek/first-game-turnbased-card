package se.william.firstgameturnbasedcard.model;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class CardEffectResolver {

    private static final Random RAND = new Random();

    public static void resolve(Player player, CardType card, Enemy target, List<Enemy> allEnemies) {
        if (card.getMaxBlock() > 0) {
            player.addBlock(card.rollBlock());
        }

        switch (card) {
            case ARMOR_1 -> {
                if (player.getBaseArmor() > 0) player.addBlock(2);
                player.increaseArmor(1);
                return;
            }
            case ARMOR_2 -> {
                if (player.getBaseArmor() > 0) player.addBlock(3);
                player.increaseArmor(2);
                return;
            }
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
            case UTILITY_DRAW -> player.drawCards(3);
            case UTILITY_DRAW_1 -> player.drawCards(4);
            case UTILITY_DRAW_2 -> player.drawCards(5);
            case UTILITY_ENERGY -> player.increaseCurrentEnergy(1);
            case UTILITY_ENERGY_1 -> player.increaseCurrentEnergy(2);
            case UTILITY_DODGE_1 -> {
                player.gainCombatDodge(10);
                player.addTempTurnDodge(5);
                player.drawCards(1);
            }
            case UTILITY_DODGE_2 -> {
                player.gainCombatDodge(15);
                player.addTempTurnDodge(10);
                player.drawCards(2);
            }
            case UTILITY_WIND_STRIKE_1 -> resolveWindStrike(player, target, 4, 2, 2);
            case UTILITY_WIND_STRIKE_2 -> resolveWindStrike(player, target, 6, 3, 2);
            case POISON_CATALYST -> {
                if (target != null && target.getPoison() > 0) {
                    int catalystCap = target.getMaxPoisonCap() + GameBalance.CATALYST_EXTRA_CAP;
                    target.setPoison(Math.min(catalystCap, target.getPoison() * 2), catalystCap);
                    target.triggerPoison();
                }
            }
            case UTILITY_SHIELD_BASH_1 -> resolveShieldBash(player, target, 0, 0.50);
            case UTILITY_SHIELD_BASH_2 -> resolveShieldBash(player, target, 3, 0.75);
            case POISON_DARTS_1 -> applyPoisonDarts(card, allEnemies);
            default -> {}
        }
    }

    private static void resolveWindStrike(Player player, Enemy target, int baseDamage, int armorShred, int shredTurns) {
        int sacrificedDodge = player.consumeCombatDodge();
        int totalDamage = baseDamage + (sacrificedDodge / 2);
        if (target != null) {
            target.applyArmorShred(armorShred, shredTurns);
            target.takeDamage(totalDamage);
        }
    }

    private static void resolveShieldBash(Player player, Enemy target, int bonusDamage, double refundRatioOnKill) {
        int savedBlock = player.getBlock();
        int dmg = bonusDamage + savedBlock + (player.getArmor() * 2);
        player.consumeAllBlock();
        if (target != null) {
            target.takeDamage(dmg);
            if (!target.isAlive() && savedBlock > 0) {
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