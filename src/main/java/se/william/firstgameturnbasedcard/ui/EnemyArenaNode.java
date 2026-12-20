package se.william.firstgameturnbasedcard.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Ellipse;
import se.william.firstgameturnbasedcard.model.Biome;
import se.william.firstgameturnbasedcard.model.Enemy;

import java.util.Map;
import java.util.function.Consumer;

public class EnemyArenaNode {

    public static VBox create(Enemy enemy, Enemy selectedTarget,
                              Map< Enemy, Integer > enemyMaxHpMap, boolean isEnemyTurnRunning,
                              Consumer< Enemy > onSelectTarget) {
        boolean isBoss = enemy.isBoss();
        boolean isElite = !isBoss && enemy.getType().isElite();

        double spriteHeight = isBoss ? 282 : (isElite ? 244 : 218);
        double barWidth = isBoss ? 194 : 164;
        double shadowRadiusX = isBoss ? 76 : (isElite ? 62 : 54);
        double shadowRadiusY = isBoss ? 17 : 13;

        VBox wrapper = new VBox(5);
        wrapper.setAlignment(Pos.BOTTOM_CENTER);
        wrapper.setMaxHeight(Region.USE_PREF_SIZE);
        wrapper.setStyle("-fx-cursor: hand;");

        boolean isSelected = (enemy == selectedTarget);
        String accentHex = isSelected ? "#f7768e" : (isBoss ? "#fde047" : (isElite ? "#bb9af7" : "#64748b"));

        // 1. INTENT-BRICKA ÖVERST
        HBox intentBadge = createIntentBadge(enemy);

        // 2. HALVGENOMSKINLIG STATUSBOX OVANFÖR FIENDENS HUVUD (Namn + Statusbadges)
        VBox topStatusBox = new VBox(4);
        topStatusBox.setAlignment(Pos.CENTER);
        topStatusBox.setPadding(new Insets(5, 8, 5, 8));
        topStatusBox.setMaxWidth(barWidth + 16);
        String baseBoxStyle = "-fx-background-color: linear-gradient(to bottom, rgba(11, 14, 24, 0.56), rgba(8, 10, 18, 0.76)); "
                + "-fx-border-color: " + accentHex + (isSelected ? "dd" : "66") + "; "
                + "-fx-border-width: " + (isSelected ? "1.6" : "1.2") + "; "
                + "-fx-border-radius: 10; -fx-background-radius: 10;";
        topStatusBox.setStyle(baseBoxStyle);

        HBox nameRow = new HBox(5);
        nameRow.setAlignment(Pos.CENTER);
        Label nameLbl = new Label(enemy.getEnemyName());
        nameLbl.setStyle("-fx-font-size: " + (isBoss ? "13px" : "12px") + "; -fx-font-weight: bold; -fx-text-fill: #f8fafc;");
        nameLbl.setEffect(new DropShadow(5, Color.BLACK));
        nameRow.getChildren().add(nameLbl);

        String tierFile = isBoss ? "tier_elite_plus.png"
                : (isElite ? "tier_elite.png"
                : (enemy.getType().getCp() > enemy.getType().getAct() ? "tier_2.png" : "tier_1.png"));
        ImageView tierIcon = UIUtils.loadImageView("/images/icons/" + tierFile, 18, 18);
        if (tierIcon != null) {
            nameRow.getChildren().add(tierIcon);
        }

        FlowPane statusRow = new FlowPane(4, 4);
        statusRow.setAlignment(Pos.CENTER);
        statusRow.setPrefWrapLength(barWidth);
        String dmgRange = (enemy.getType().getMinDamage() == enemy.getType().getMaxDamage())
                ? String.valueOf(enemy.getType().getMinDamage())
                : enemy.getType().getMinDamage() + "-" + enemy.getType().getMaxDamage();
        statusRow.getChildren().add(
                UIUtils.createCompactIconBadge("/images/icons/icon_attack.png", "⚔", dmgRange, "#f7768e")
        );
        if (enemy.getArmor() > 0) {
            statusRow.getChildren().add(
                    UIUtils.createCompactIconBadge("/images/icons/icon_armor.png", "⛨", String.valueOf(enemy.getArmor()), "#7dcfff")
            );
        }
        if (enemy.getArmorShredTurns() > 0) {
            statusRow.getChildren().add(
                    UIUtils.createCompactIconBadge("/images/icons/icon_armor.png", "💔", "Shred " + enemy.getArmorShredTurns() + "t", "#ff9e64")
            );
        }
        if (enemy.getBlock() > 0) {
            statusRow.getChildren().add(
                    UIUtils.createCompactIconBadge("/images/icons/icon_block.png", "◈", String.valueOf(enemy.getBlock()), "#7aa2f7")
            );
        }
        if (enemy.getPoison() > 0) {
            int poisonCap = enemy.getMaxPoisonCap();
            boolean atCap = enemy.getPoison() >= poisonCap;
            String poisonText = enemy.getPoison() + "/" + poisonCap;
            String poisonColor = atCap ? "#e0af68" : "#9ece6a";
            statusRow.getChildren().add(
                    UIUtils.createCompactIconBadge("/images/icons/icon_poison.png", "☠", poisonText, poisonColor)
            );
        }
        if (enemy.getPoisonResistance() > 0) {
            int resPct = (int) Math.round(enemy.getPoisonResistance() * 100);
            statusRow.getChildren().add(
                    UIUtils.createCompactIconBadge("/images/icons/icon_poison_res.png", "🛡☠", resPct + "%", "#bb9af7")
            );
        }

        topStatusBox.getChildren().addAll(nameRow, statusRow);

        // 3. FRISTÅENDE FIENDE-SPRITE + MARKSKUGGA I MITTEN
        StackPane figureStage = new StackPane();
        figureStage.setAlignment(Pos.BOTTOM_CENTER);
        figureStage.setPickOnBounds(false);

        Ellipse groundShadow = new Ellipse(shadowRadiusX, shadowRadiusY);
        groundShadow.setFill(Color.rgb(0, 0, 0, 0.58));
        groundShadow.setEffect(new GaussianBlur(11));
        groundShadow.setMouseTransparent(true);
        StackPane.setMargin(groundShadow, new Insets(0, 0, -4, 0));

        Node enemySprite = SpriteLoader.loadEnemySprite(enemy.getEnemyName(), spriteHeight);

        DropShadow baseShadow = isSelected
                ? new DropShadow(22, Color.web("#f7768e", 0.92))
                : new DropShadow(14, Color.rgb(0, 0, 0, 0.70));
        if (isSelected) {
            baseShadow.setSpread(0.28);
        }
        enemySprite.setEffect(baseShadow);

        boolean floating = shouldFloat(enemy);
        CombatAnimator.startIdleAnimation(enemySprite, floating);

        figureStage.getChildren().addAll(groundShadow, enemySprite);
        wrapper.setUserData(enemySprite);

        // 4. HALVGENOMSKINLIG HP-FOTPLATTA UNDER FÖTTERNA (mellan fienden och bottenpanelen)
        StackPane hpFooter = new StackPane();
        hpFooter.setPadding(new Insets(4, 7, 4, 7));
        hpFooter.setMaxWidth(barWidth + 16);
        String baseHpFooterStyle = "-fx-background-color: linear-gradient(to bottom, rgba(11, 14, 24, 0.56), rgba(8, 10, 18, 0.76)); "
                + "-fx-border-color: " + accentHex + (isSelected ? "dd" : "66") + "; "
                + "-fx-border-width: " + (isSelected ? "1.6" : "1.2") + "; "
                + "-fx-border-radius: 9; -fx-background-radius: 9;";
        hpFooter.setStyle(baseHpFooterStyle);

        int maxHp = enemyMaxHpMap.getOrDefault(enemy, Math.max(1, enemy.getHp()));
        StackPane hpBar = UIUtils.createHpBar(enemy.getHp(), maxHp, "#f7768e", barWidth);
        hpFooter.getChildren().add(hpBar);

        wrapper.getChildren().addAll(intentBadge, topStatusBox, figureStage, hpFooter);

        String roleTag = enemy.isBoss() ? "ACT BOSS  •  " : (enemy.getType().isElite() ? "ELITE FOE  •  " : "");
        String subInfo = roleTag + "Dmg: " + enemy.getType().getMinDamage() + "–" + enemy.getType().getMaxDamage()
                + "  •  Poison: " + enemy.getPoison() + "/" + enemy.getMaxPoisonCap();
        UIUtils.attachRichTooltip(wrapper, enemy.getEnemyName(), subInfo, buildEnemyIntentDetails(enemy), accentHex);

        DropShadow hoverGlow = new DropShadow(22, Color.web("#e0af68", 0.85));
        hoverGlow.setSpread(0.25);
        wrapper.setOnMouseEntered(_ -> {
            if (!isEnemyTurnRunning && !isSelected) {
                enemySprite.setEffect(hoverGlow);
                topStatusBox.setStyle(baseBoxStyle.replace(accentHex + "66", "#e0af68"));
                hpFooter.setStyle(baseHpFooterStyle.replace(accentHex + "66", "#e0af68"));
            }
        });
        wrapper.setOnMouseExited(_ -> {
            if (!isSelected) {
                enemySprite.setEffect(baseShadow);
                topStatusBox.setStyle(baseBoxStyle);
                hpFooter.setStyle(baseHpFooterStyle);
            }
        });
        wrapper.setOnMouseClicked(_ -> {
            if (!isEnemyTurnRunning) {
                onSelectTarget.accept(enemy);
            }
        });

        return wrapper;
    }

    private static Enemy.IntentType resolveIntent(Enemy enemy) {
        Enemy.IntentType intent = enemy.getNextIntent();
        return (intent != null) ? intent : Enemy.IntentType.ATTACK;
    }

    private static boolean shouldFloat(Enemy enemy) {
        if (enemy.getType().getBiome() == Biome.OCEAN) return true;
        String lower = enemy.getEnemyName().toLowerCase();
        return lower.contains("jelly") || lower.contains("ray") || lower.contains("eel")
                || lower.contains("shark") || lower.contains("leviathan") || lower.contains("kraken")
                || lower.contains("spirit") || lower.contains("wraith") || lower.contains("ghost")
                || lower.contains("bat") || lower.contains("wasp") || lower.contains("dragon")
                || lower.contains("void") || lower.contains("astral") || lower.contains("star")
                || lower.contains("nebula") || lower.contains("cosmic");
    }

    private static HBox createIntentBadge(Enemy enemy) {
        Enemy.IntentType intent = resolveIntent(enemy);

        String iconPath;
        String fallback;
        String text;
        String accentHex;

        switch (intent) {
            case POISON_ATTACK -> {
                iconPath = "/images/icons/icon_poison.png";
                fallback = "☠";
                text = enemy.getIntentValue() + " + " + enemy.getIntentSecondary() + "☠";
                accentHex = "#9ece6a";
            }
            case MULTI_STRIKE -> {
                iconPath = "/images/icons/icon_attack.png";
                fallback = "⚔";
                text = enemy.getIntentSecondary() + "x" + enemy.getIntentValue();
                accentHex = "#ff9e64";
            }
            case HEAVY_STRIKE -> {
                iconPath = "/images/icons/icon_attack.png";
                fallback = "💥";
                int displayDmg = enemy.getIntentValue();
                if (enemy.getType().name().equals("ANKYLOSAURUS")) {
                    displayDmg = (enemy.getBlock() > 0) ? 13 : 6;
                } else if (enemy.getType().name().equals("ANGLERFISH")) {
                    text = displayDmg + " (+" + enemy.getIntentSecondary() + "☠)";
                    accentHex = "#f7768e";
                    return buildStyledIntentBox(iconPath, fallback, text, accentHex);
                }
                text = "💥 " + displayDmg;
                accentHex = "#f7768e";
            }
            case DEFEND -> {
                iconPath = "/images/icons/icon_block.png";
                fallback = "◈";
                text = "+" + enemy.getIntentValue() + (enemy.getIntentSecondary() > 0 ? " +1⛨" : "");
                accentHex = "#7aa2f7";
            }
            case BUFF_ARMOR -> {
                iconPath = "/images/icons/icon_armor.png";
                fallback = "⛨";
                text = "+" + enemy.getIntentValue();
                accentHex = "#7dcfff";
            }
            default -> {
                iconPath = "/images/icons/icon_attack.png";
                fallback = "⚔";
                text = enemy.getIntentValue() + (enemy.getIntentSecondary() > 0 ? " +1⛨" : "");
                accentHex = "#f7768e";
            }
        }
        return buildStyledIntentBox(iconPath, fallback, text, accentHex);
    }
    private static HBox buildStyledIntentBox(String iconPath, String fallback, String text, String accentHex) {
        HBox badge = new HBox(4);
        badge.setAlignment(Pos.CENTER);
        badge.setMaxWidth(Region.USE_PREF_SIZE);
        badge.setStyle("-fx-background-color: rgba(11, 14, 24, 0.78); "
                + "-fx-border-color: " + accentHex + "cc; -fx-border-width: 1.2; "
                + "-fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 2 8;");
        badge.setEffect(new DropShadow(5, Color.BLACK));
        ImageView icon = UIUtils.loadImageView(iconPath, 15, 15);
        if (icon != null) {
            badge.getChildren().add(icon);
        } else {
            Label fallbackLbl = new Label(fallback);
            fallbackLbl.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: " + accentHex + ";");
            badge.getChildren().add(fallbackLbl);
        }
        Label valLbl = new Label(text);
        valLbl.setStyle("-fx-font-size: 11.5px; -fx-font-weight: bold; -fx-text-fill: " + accentHex + ";");
        badge.getChildren().add(valLbl);
        return badge;
    }
    private static String buildEnemyIntentDetails(Enemy enemy) {
        Enemy.IntentType intent = resolveIntent(enemy);
        StringBuilder sb = new StringBuilder("Next Intent: ");
        switch (intent) {
            case ATTACK -> sb.append("Will attack for ").append(enemy.getIntentValue()).append(" damage.");
            case MULTI_STRIKE -> sb.append("Multi-strike: ").append(enemy.getIntentSecondary())
                    .append(" hits of ").append(enemy.getIntentValue()).append(" damage each (Armor applies per hit).");
            case HEAVY_STRIKE -> {
                if (enemy.getType().name().equals("ANKYLOSAURUS")) {
                    sb.append(enemy.getBlock() > 0
                            ? "Seismic Tail Club: 13 damage! (Break its Block to reduce to 6!)"
                            : "Guard Broken! Weakened strike for 6 damage.");
                } else if (enemy.getType().name().equals("ANGLERFISH")) {
                    sb.append("Abyssal Ambush: ").append(enemy.getIntentValue())
                            .append(" damage (+").append(enemy.getIntentSecondary()).append(" if you are Poisoned).");
                } else {
                    sb.append("Devastating strike for ").append(enemy.getIntentValue()).append(" damage!");
                }
            }
            case POISON_ATTACK -> sb.append("Venom strike: ").append(enemy.getIntentValue())
                    .append(" damage + ").append(enemy.getIntentSecondary()).append(" poison.");
            case DEFEND -> {
                sb.append("Will raise guard to ").append(enemy.getIntentValue()).append(" Block.");
                if (enemy.isBoss()) {
                    sb.append("\nBoss Purge: Cleanses 2 Poison.");
                }
            }
            case BUFF_ARMOR -> sb.append("Will reinforce Armor by +").append(enemy.getIntentValue()).append(".");
        }
        if (enemy.getArmorShredTurns() > 0) {
            sb.append("\nDebuff: Armor Shredded for ").append(enemy.getArmorShredTurns()).append(" turn(s).");
        }
        if (enemy.getPoisonResistance() > 0) {
            int resPct = (int) Math.round(enemy.getPoisonResistance() * 100);
            sb.append("\nAbility: ").append(resPct).append("% Poison Resistance.");
        }
        return sb.toString();
    }
}