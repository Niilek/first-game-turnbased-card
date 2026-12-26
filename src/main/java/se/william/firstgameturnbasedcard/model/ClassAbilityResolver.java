package se.william.firstgameturnbasedcard.model;

import java.util.List;

public final class ClassAbilityResolver {

    private ClassAbilityResolver() {}

    public record BlockToThornsPreview(
            int requiredBlock,
            int thornsGain,
            int nextThreshold,
            boolean canUse
    ) {}

    // ==========================================
    // IRON VANGUARD: Block -> Thorns (Trösklar: 6 / 10 / 14 -> +1 / +3 / +5)
    // ==========================================
    public static BlockToThornsPreview previewBlockToThorns(Player player) {
        int block = player.getBlock();

        if (block >= 14) {
            return new BlockToThornsPreview(14, 5, 0, true);
        }
        if (block >= 10) {
            return new BlockToThornsPreview(10, 3, 14, true);
        }
        if (block >= 6) {
            return new BlockToThornsPreview(6, 1, 10, true);
        }
        return new BlockToThornsPreview(6, 0, 6, false);
    }

    public static boolean useIronVanguardAbility(Player player) {
        BlockToThornsPreview preview = previewBlockToThorns(player);
        if (!preview.canUse()) {
            return false;
        }
        int cost = preview.thornsGain(); // Spenderar lika mycket Block som Thorns man får (1, 3 eller 5)
        player.consumeBlock(cost);
        player.addThorns(preview.thornsGain());
        return true;
    }

    // ==========================================
    // PHANTOM DANCER: Preparation (1x/strid)
    // ==========================================
    public static boolean canUsePhantomDancerAbility(Player player, Enemy target) {
        return !player.hasUsedClassAbilityThisBattle()
                && target != null
                && target.isAlive()
                && player.hasWindStrikeAvailable();
    }

    public static boolean usePhantomDancerAbility(Player player, Enemy target) {
        if (!canUsePhantomDancerAbility(player, target)) return false;

        // Grundskada + max Weaken utan att spendera combat dodge
        target.applyWeakened(
                GameBalance.WIND_STRIKE_T1_MAX_WEAKEN_PCT,
                GameBalance.FINISHER_MID_DEBUFF_TURNS,
                GameBalance.WIND_STRIKE_T1_MIN_WEAKEN_FLAT
        );
        target.takeDamage(GameBalance.WIND_STRIKE_T1_BASE_DMG);

        player.markClassAbilityUsedThisBattle();
        return true;
    }

    // ==========================================
    // VENOMANCER: +1 Poison till övriga mål (1x/strid)
    // ==========================================
    public static boolean canUseVenomancerAbility(Player player, Enemy primaryTarget, List<Enemy> allEnemies) {
        if (player.hasUsedClassAbilityThisBattle() || allEnemies == null) return false;
        return allEnemies.stream().anyMatch(e -> e != null && e.isAlive() && e != primaryTarget);
    }

    public static boolean useVenomancerAbility(Player player, Enemy primaryTarget, List<Enemy> allEnemies) {
        if (!canUseVenomancerAbility(player, primaryTarget, allEnemies)) return false;

        for (Enemy e : allEnemies) {
            if (e != null && e.isAlive() && e != primaryTarget) {
                e.applyPoison(1);
            }
        }
        player.markClassAbilityUsedThisBattle();
        return true;
    }
}