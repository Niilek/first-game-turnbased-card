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

    public record AbilityUIState(
            String iconPath,
            String fallbackGlyph,
            String labelText,
            boolean canUse,
            String tooltipTitle,
            String tooltipSubtitle,
            String tooltipBody
    ) {}

    // ==========================================
    // UI-TILLSTÅND & TOOLTIP (Används av CombatBottomBar)
    // ==========================================
    public static AbilityUIState getAbilityUIState(
            Player player,
            Enemy selectedTarget,
            List<Enemy> allEnemies,
            boolean isEnemyTurnRunning
    ) {
        PlayerClass pClass = player.getPlayerClass();
        if (pClass == null) return null;

        return switch (pClass) {
            case IRON_VANGUARD -> {
                BlockToThornsPreview preview = previewBlockToThorns(player);
                boolean canUse = !isEnemyTurnRunning && preview.canUse();

                String labelText;
                if (player.hasUsedClassAbilityThisTurn()) {
                    labelText = "USED";
                } else if (!preview.canUse()) {
                    labelText = "NEED 6 BLK";
                } else if (preview.nextThreshold() > 0) {
                    labelText = "-" + preview.thornsGain() + " BLK → +" + preview.thornsGain() + " THN";
                } else {
                    labelText = "MAX: +" + preview.thornsGain() + " THN";
                }

                String nextStepInfo = player.hasUsedClassAbilityThisTurn()
                        ? "\nAlready used this turn."
                        : (preview.nextThreshold() > 0
                        ? "\nNext tier at " + preview.nextThreshold() + " Block."
                        : "\nMaximum tier reached!");

                String tierSummary = String.format(
                        "\n\nTiers: %d Blk (+%d) • %d Blk (+%d) • %d Blk (+%d)",
                        GameBalance.IRON_RETALIATION_T1_BLOCK, GameBalance.IRON_RETALIATION_T1_THORNS,
                        GameBalance.IRON_RETALIATION_T2_BLOCK, GameBalance.IRON_RETALIATION_T2_THORNS,
                        GameBalance.IRON_RETALIATION_T3_BLOCK, GameBalance.IRON_RETALIATION_T3_THORNS
                );

                String body = (preview.canUse()
                        ? "Spend " + preview.thornsGain() + " Block to gain +" + preview.thornsGain() + " Thorns this turn."
                        : "Reach " + GameBalance.IRON_RETALIATION_T1_BLOCK + " Block to unlock (+"
                        + GameBalance.IRON_RETALIATION_T1_THORNS + " Thorns for "
                        + GameBalance.IRON_RETALIATION_T1_THORNS + " Block).")
                        + tierSummary
                        + nextStepInfo;

                String subTitle = String.format(
                        "CLASS ABILITY • 1x PER TURN • THRESHOLDS: %d / %d / %d BLOCK",
                        GameBalance.IRON_RETALIATION_T1_BLOCK,
                        GameBalance.IRON_RETALIATION_T2_BLOCK,
                        GameBalance.IRON_RETALIATION_T3_BLOCK
                );

                yield new AbilityUIState(
                        "/images/icons/icon_shieldbash.png",
                        "🛡",
                        labelText,
                        canUse,
                        "Iron Retaliation",
                        subTitle,
                        body
                );

            }
            case PHANTOM_DANCER -> {
                boolean canUse = !isEnemyTurnRunning && canUsePhantomDancerAbility(player, selectedTarget);
                String labelText = player.hasUsedClassAbilityThisBattle() ? "USED" : "PREPARE";
                String body = "Deal " + GameBalance.WIND_STRIKE_T1_BASE_DMG
                        + " damage and apply max Weaken without spending Combat Dodge.\nRequires a Wind Strike card in your deck or hand.";

                yield new AbilityUIState(
                        "/images/icons/wind_swirl.png",
                        "🌪",
                        labelText,
                        canUse,
                        "Preparation",
                        "CLASS ABILITY • 1x PER BATTLE",
                        body
                );
            }
            case VENOMANCER -> {
                boolean canUse = !isEnemyTurnRunning && canUseVenomancerAbility(player, selectedTarget, allEnemies);
                String labelText = player.isVenomSplashActive()
                        ? "ACTIVE"
                        : (player.hasUsedClassAbilityThisBattle() ? "USED" : "SPLASH ☠");
                String body = "For this turn, every direct attack also applies Poison equal to its Energy cost to all other alive enemies.";

                yield new AbilityUIState(
                        "/images/icons/icon_poison.png",
                        "☠",
                        labelText,
                        canUse,
                        "Toxic Splash",
                        "CLASS ABILITY • 1x PER BATTLE",
                        body
                );
            }
        };
    }

    // ==========================================
    // IRON VANGUARD: Block -> Thorns (1x/tur)
    // ==========================================
    public static BlockToThornsPreview previewBlockToThorns(Player player) {
        if (player.hasUsedClassAbilityThisTurn()) {
            return new BlockToThornsPreview(GameBalance.IRON_RETALIATION_T1_BLOCK, 0, 0, false);
        }

        int block = player.getBlock();
        if (block >= GameBalance.IRON_RETALIATION_T3_BLOCK) {
            return new BlockToThornsPreview(
                    GameBalance.IRON_RETALIATION_T3_BLOCK,
                    GameBalance.IRON_RETALIATION_T3_THORNS,
                    0,
                    true
            );
        }
        if (block >= GameBalance.IRON_RETALIATION_T2_BLOCK) {
            return new BlockToThornsPreview(
                    GameBalance.IRON_RETALIATION_T2_BLOCK,
                    GameBalance.IRON_RETALIATION_T2_THORNS,
                    GameBalance.IRON_RETALIATION_T3_BLOCK,
                    true
            );
        }
        if (block >= GameBalance.IRON_RETALIATION_T1_BLOCK) {
            return new BlockToThornsPreview(
                    GameBalance.IRON_RETALIATION_T1_BLOCK,
                    GameBalance.IRON_RETALIATION_T1_THORNS,
                    GameBalance.IRON_RETALIATION_T2_BLOCK,
                    true
            );
        }
        return new BlockToThornsPreview(
                GameBalance.IRON_RETALIATION_T1_BLOCK,
                0,
                GameBalance.IRON_RETALIATION_T1_BLOCK,
                false
        );
    }

    public static boolean useIronVanguardAbility(Player player) {
        BlockToThornsPreview preview = previewBlockToThorns(player);
        if (!preview.canUse()) {
            return false;
        }
        player.consumeBlock(preview.thornsGain());
        player.addThorns(preview.thornsGain());
        player.markClassAbilityUsedThisTurn();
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
    // VENOMANCER: Toxic Splash (1x/strid)
    // ==========================================
    public static boolean canUseVenomancerAbility(Player player, Enemy primaryTarget, List<Enemy> allEnemies) {
        if (player.hasUsedClassAbilityThisBattle() || player.isVenomSplashActive() || allEnemies == null) return false;
        return allEnemies.stream().anyMatch(e -> e != null && e.isAlive() && e != primaryTarget);
    }

    public static boolean useVenomancerAbility(Player player, Enemy primaryTarget, List<Enemy> allEnemies) {
        if (!canUseVenomancerAbility(player, primaryTarget, allEnemies)) return false;

        player.activateVenomSplash();
        player.markClassAbilityUsedThisBattle();
        return true;
    }
}
