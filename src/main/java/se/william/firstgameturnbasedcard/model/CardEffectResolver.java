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
                player.addTempTurnDodge(15);
                player.drawCards(1);
            }
            case UTILITY_DODGE_2 -> {
                player.addTempTurnDodge(25);
                player.drawCards(2);
            }
            case POISON_CATALYST -> {
                if (target != null && target.getPoison() > 0) {
                    target.setPoison(Math.min(30, target.getPoison() * 2));
                    target.triggerPoison();
                }
            }
            case UTILITY_SHIELD_BASH_1 -> resolveShieldBash(player, target, 0, 0.50);
            case UTILITY_SHIELD_BASH_2 -> resolveShieldBash(player, target, 3, 0.75);
            case POISON_DARTS_1 -> applyPoisonDarts(card, allEnemies);
            default -> {
            }
        }
    }

    private static void resolveShieldBash(Player player, Enemy target, int bonusDamage, double refundRatioOnKill) {
        int savedBlock = player.getBlock();
        int dmg = bonusDamage + savedBlock + player.getArmor();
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
            int maxCap = 25;
            int rolledPoison = card.rollDamage();
            int newPoison = Math.min(maxCap, target.getPoison() + rolledPoison);
            if (newPoison > target.getPoison()) {
                target.setPoison(newPoison);
            }
        } else {
            target.takeDamage(card.rollDamage());
        }
    }

    private static void applyPoisonDarts(CardType card, List<Enemy> allEnemies) {
        if (allEnemies == null || allEnemies.isEmpty()) return;

        int maxCap = card.getTier().getTierLevel() * 6;
        Map<Enemy, Integer> hitsPerEnemy = new HashMap<>();

        for (int i = 0; i < 3; i++) {
            List<Enemy> validTargets = allEnemies.stream()
                    .filter(e -> e.isAlive() && hitsPerEnemy.getOrDefault(e, 0) < 2)
                    .toList();

            if (validTargets.isEmpty()) break;

            Enemy randomTarget = validTargets.get(RAND.nextInt(validTargets.size()));
            hitsPerEnemy.put(randomTarget, hitsPerEnemy.getOrDefault(randomTarget, 0) + 1);

            int newPoison = Math.min(maxCap, randomTarget.getPoison() + card.getDamage());
            if (newPoison > randomTarget.getPoison()) {
                randomTarget.setPoison(newPoison);
            }
        }
    }
}
