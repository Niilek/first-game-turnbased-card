package se.william.firstgameturnbasedcard.model;

import java.util.List;

public final class ClassAbilityResolver {

    private ClassAbilityResolver() {}

    public record ShieldBashCritPreview(
            int thresholdBlock,
            int blockCost,
            int critGain,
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
                ShieldBashCritPreview preview = previewShieldBashCrit(player);
                boolean canUse = !isEnemyTurnRunning && preview.canUse();

                String labelText;
                if (player.hasUsedClassAbilityThisTurn()) {
                    labelText = "USED";
                } else if (!preview.canUse()) {
                    labelText = "NEED " + GameBalance.IRON_FOCUS_T1_THRESHOLD + " BLK";
                } else if (preview.nextThreshold() > 0) {
                    labelText = "-" + preview.blockCost() + " BLK → +" + preview.critGain() + "% CRIT";
                } else {
                    labelText = "MAX: +" + preview.critGain() + "% CRIT";
                }

                String nextStepInfo = player.hasUsedClassAbilityThisTurn()
                        ? "\nAlready used this turn."
                        : (preview.nextThreshold() > 0
                        ? "\nNext tier at " + preview.nextThreshold() + " Block."
                        : "\nMaximum tier reached!");

                String tierSummary = String.format(
                        "\n\nTiers: %d Blk (-%d → +%d%%) • %d Blk (-%d → +%d%%) • %d Blk (-%d → +%d%%)",
                        GameBalance.IRON_FOCUS_T1_THRESHOLD, GameBalance.IRON_FOCUS_T1_BLOCK_COST, GameBalance.IRON_FOCUS_T1_CRIT_GAIN,
                        GameBalance.IRON_FOCUS_T2_THRESHOLD, GameBalance.IRON_FOCUS_T2_BLOCK_COST, GameBalance.IRON_FOCUS_T2_CRIT_GAIN,
                        GameBalance.IRON_FOCUS_T3_THRESHOLD, GameBalance.IRON_FOCUS_T3_BLOCK_COST, GameBalance.IRON_FOCUS_T3_CRIT_GAIN
                );

                String body = (preview.canUse()
                        ? "Spend " + preview.blockCost() + " Block to gain +" + preview.critGain()
                        + "% Crit Chance until your next critical hit (Current Crit: "
                        + player.getEffectiveCritChance() + "%)."
                        : "Reach " + GameBalance.IRON_FOCUS_T1_THRESHOLD + " Block to unlock (spend "
                        + GameBalance.IRON_FOCUS_T1_BLOCK_COST + " Block for +"
                        + GameBalance.IRON_FOCUS_T1_CRIT_GAIN + "% Crit Chance).")
                        + tierSummary
                        + nextStepInfo;

                String subTitle = String.format(
                        "CLASS ABILITY • 1x PER TURN • THRESHOLDS: %d / %d / %d BLOCK",
                        GameBalance.IRON_FOCUS_T1_THRESHOLD,
                        GameBalance.IRON_FOCUS_T2_THRESHOLD,
                        GameBalance.IRON_FOCUS_T3_THRESHOLD
                );

                yield new AbilityUIState(
                        "/images/icons/icon_shieldbash.png",
                        "🛡",
                        labelText,
                        canUse,
                        "Shield Charge",
                        subTitle,
                        body
                );
            }
            case PHANTOM_DANCER -> {
                int cost = CardType.UTILITY_WIND_STRIKE_1.getEnergyCost();
                boolean canUse = !isEnemyTurnRunning && canUsePhantomDancerAbility(player, selectedTarget);
                String labelText;
                if (player.hasUsedClassAbilityThisBattle()) {
                    labelText = "USED";
                } else if (player.getEnergy() < cost) {
                    labelText = "NEED " + cost + " ENE";
                } else {
                    labelText = cost + " ENE: WIND STRIKE";
                }

                String body = "Spend " + cost + " Energy to unleash a Tier 1 Wind Strike (1x per battle).\n"
                        + "Consumes up to " + GameBalance.WIND_STRIKE_T1_MAX_CONSUME + "% Combat Dodge and "
                        + GameBalance.WIND_STRIKE_T1_MAX_CHARGES + " Wind Charges.\n"
                        + "Requires a Wind Strike card in your deck or hand.";

                yield new AbilityUIState(
                        "/images/icons/wind_swirl.png",
                        "🌪",
                        labelText,
                        canUse,
                        "Preparation",
                        "CLASS ABILITY • " + cost + " ENERGY • 1x PER BATTLE",
                        body
                );
            }

            case VENOMANCER -> {
                boolean canUse = !isEnemyTurnRunning && canUseVenomancerAbility(player, selectedTarget, allEnemies);
                String labelText = player.isVenomSplashActive()
                        ? "ACTIVE"
                        : (player.hasUsedClassAbilityThisBattle() ? "USED" : "SPLASH ☠");
                String body = "For this turn, every direct attack also applies Poison equal to its Energy cost (max 2) to all other alive enemies.\n\n"
                        + "Venom Charges (" + player.getVenomCharges() + "/" + Player.MAX_VENOM_CHARGES + "): "
                        + "Direct attacks consume 1 charge to apply +1 Poison and grant +"
                        + GameBalance.CRIT_PER_VENOM_CHARGE + "% Crit Chance per charge (Current Crit: "
                        + player.getEffectiveCritChance() + "%). Critical hits consume up to 2 charges for 2 Poison!";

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
    // IRON VANGUARD: Block -> Shield Bash Crit (1x/tur)
    // ==========================================
    public static ShieldBashCritPreview previewShieldBashCrit(Player player) {
        if (player.hasUsedClassAbilityThisTurn()) {
            return new ShieldBashCritPreview(GameBalance.IRON_FOCUS_T1_THRESHOLD, 0, 0, 0, false);
        }

        int block = player.getBlock();
        if (block >= GameBalance.IRON_FOCUS_T3_THRESHOLD) {
            return new ShieldBashCritPreview(
                    GameBalance.IRON_FOCUS_T3_THRESHOLD,
                    GameBalance.IRON_FOCUS_T3_BLOCK_COST,
                    GameBalance.IRON_FOCUS_T3_CRIT_GAIN,
                    0,
                    true
            );
        }
        if (block >= GameBalance.IRON_FOCUS_T2_THRESHOLD) {
            return new ShieldBashCritPreview(
                    GameBalance.IRON_FOCUS_T2_THRESHOLD,
                    GameBalance.IRON_FOCUS_T2_BLOCK_COST,
                    GameBalance.IRON_FOCUS_T2_CRIT_GAIN,
                    GameBalance.IRON_FOCUS_T3_THRESHOLD,
                    true
            );
        }
        if (block >= GameBalance.IRON_FOCUS_T1_THRESHOLD) {
            return new ShieldBashCritPreview(
                    GameBalance.IRON_FOCUS_T1_THRESHOLD,
                    GameBalance.IRON_FOCUS_T1_BLOCK_COST,
                    GameBalance.IRON_FOCUS_T1_CRIT_GAIN,
                    GameBalance.IRON_FOCUS_T2_THRESHOLD,
                    true
            );
        }
        return new ShieldBashCritPreview(
                GameBalance.IRON_FOCUS_T1_THRESHOLD,
                0,
                0,
                GameBalance.IRON_FOCUS_T1_THRESHOLD,
                false
        );
    }

    public static boolean useIronVanguardAbility(Player player) {
        ShieldBashCritPreview preview = previewShieldBashCrit(player);
        if (!preview.canUse()) {
            return false;
        }
        player.consumeBlock(preview.blockCost());
        player.addBonusCritUntilNextCrit(preview.critGain());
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
                && player.hasWindStrikeAvailable()
                && player.getEnergy() >= CardType.UTILITY_WIND_STRIKE_1.getEnergyCost();
    }

    public static boolean usePhantomDancerAbility(Player player, Enemy target) {
        if (!canUsePhantomDancerAbility(player, target)) return false;

        player.spendEnergy(CardType.UTILITY_WIND_STRIKE_1.getEnergyCost());
        CardEffectResolver.resolve(player, CardType.UTILITY_WIND_STRIKE_1, target, List.of(target));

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