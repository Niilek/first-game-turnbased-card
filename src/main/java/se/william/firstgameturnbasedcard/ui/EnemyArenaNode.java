package se.william.firstgameturnbasedcard.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Effect;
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
                              Map<Enemy, Integer> enemyMaxHpMap, boolean isEnemyTurnRunning,
                              Consumer<Enemy> onSelectTarget) {
        boolean isBoss = enemy.isBoss();
        boolean isElite = !isBoss && enemy.getType().isElite();

        double spriteHeight = isBoss ? 282 : (isElite ? 244 : 218);
        double barWidth = isBoss ? 214 : 196;
        double shadowRadiusX = isBoss ? 76 : (isElite ? 62 : 54);
        double shadowRadiusY = isBoss ? 17 : 13;

        VBox wrapper = new VBox(3);
        wrapper.setAlignment(Pos.BOTTOM_CENTER);
        wrapper.setMaxHeight(Region.USE_PREF_SIZE);
        wrapper.setPickOnBounds(true);
        wrapper.setStyle("-fx-background-color: rgba(0, 0, 0, 0.004); -fx-cursor: hand;");

        boolean isSelected = (enemy == selectedTarget);
        String accentHex = isSelected ? "#f7768e" : (isBoss ? "#fde047" : (isElite ? "#bb9af7" : "#64748b"));

        // 1. SLIMMAD TOPP: Endast Intent-bricka
        VBox topHeader = new VBox(2);
        topHeader.setAlignment(Pos.CENTER);
        HBox intentBadge = createIntentBadge(enemy);
        UIUtils.attachRichTooltip(intentBadge, enemy.getEnemyName() + " — Intent", "NEXT ACTION", buildEnemyIntentDetails(enemy), accentHex);
        topHeader.getChildren().add(intentBadge);

        // 2. FIENDE-SPRITE + MARKSKUGGA
        StackPane figureStage = new StackPane();
        figureStage.setAlignment(Pos.BOTTOM_CENTER);
        figureStage.setPickOnBounds(false);

        Ellipse groundShadow = new Ellipse(shadowRadiusX, shadowRadiusY);
        groundShadow.setFill(Color.rgb(0, 0, 0, 0.58));
        groundShadow.setEffect(new GaussianBlur(11));
        groundShadow.setMouseTransparent(true);
        StackPane.setMargin(groundShadow, new Insets(0, 0, -4, 0));

        Node enemySprite = SpriteLoader.loadEnemySprite(enemy.getEnemyName(), spriteHeight);

        Effect baseOutline = isSelected
                ? UIUtils.createSpriteOutlineEffect(Color.web("#f7768e", 0.95), 22, 0.28)
                : UIUtils.createSpriteOutlineEffect(Color.rgb(0, 0, 0, 0.82), 18, 0.18);
        enemySprite.setEffect(baseOutline);

        boolean floating = shouldFloat(enemy);
        CombatAnimator.startIdleAnimation(enemySprite, floating);

        figureStage.getChildren().addAll(groundShadow, enemySprite);
        wrapper.setUserData(enemySprite);

        // 3. ENHETLIG FOTPLATTA: HP-bar + max 3 luftiga statuspiller (Armor/Shred, Block, Poison)
        double footerWidth = barWidth + 16;
        VBox statsFooter = new VBox(4);
        statsFooter.setAlignment(Pos.CENTER);
        statsFooter.setPadding(new Insets(4, 6, 4, 6));
        statsFooter.setMinWidth(footerWidth);
        statsFooter.setPrefWidth(footerWidth);
        statsFooter.setMaxWidth(footerWidth);

        String baseFooterStyle = UIUtils.getTranslucentPanelCss(
                accentHex + (isSelected ? "dd" : "66"),
                isSelected ? 1.6 : 1.2,
                9
        );
        statsFooter.setStyle(baseFooterStyle);

        int maxHp = enemyMaxHpMap.getOrDefault(enemy, Math.max(1, enemy.getHp()));
        StackPane hpBar = UIUtils.createHpBar(enemy.getHp(), maxHp, "#f7768e", barWidth);

        HBox activeStatusRow = new HBox(4);
        activeStatusRow.setAlignment(Pos.CENTER);
        activeStatusRow.setMinHeight(28);
        activeStatusRow.setPrefHeight(28);
        activeStatusRow.setMaxHeight(28);

        HBox armorPill;
        if (enemy.getArmorShredTurns() > 0) {
            armorPill = CombatArenaComponents.createCompactStatPill(
                    "/images/icons/icon_armor.png",
                    "💔",
                    enemy.getArmor() + " (-" + enemy.getArmorShred() + ")",
                    "#ff9e64"
            );
            UIUtils.attachRichTooltip(
                    armorPill,
                    "Armor Shredded: " + enemy.getArmor() + " (-" + enemy.getArmorShred() + ")",
                    "DEBUFF ACTIVE (" + enemy.getArmorShredTurns() + "t)",
                    "Armor is reduced by " + enemy.getArmorShred() + " for " + enemy.getArmorShredTurns() + " more turn(s).",
                    "#ff9e64"
            );
        } else {
            armorPill = CombatArenaComponents.createCompactStatPill(
                    "/images/icons/icon_armor.png",
                    "⛨",
                    String.valueOf(enemy.getArmor()),
                    "#7dcfff"
            );
            UIUtils.attachRichTooltip(
                    armorPill,
                    "Enemy Armor: " + enemy.getArmor(),
                    "PERMANENT DEFENSE",
                    "Reduces every incoming hit after Block.\nCan be reduced with Wind Strike / Gale Tempest.",
                    "#7dcfff"
            );
        }
        activeStatusRow.getChildren().add(armorPill);

        HBox blockPill = CombatArenaComponents.createCompactStatPill("/images/icons/icon_block.png", "◈", String.valueOf(enemy.getBlock()), "#7aa2f7");
        UIUtils.attachRichTooltip(
                blockPill,
                "Enemy Block: " + enemy.getBlock(),
                "TEMPORARY SHIELD",
                "Absorbs incoming damage before HP is reduced.",
                "#7aa2f7"
        );
        activeStatusRow.getChildren().add(blockPill);

        if (enemy.getPoison() > 0) {
            int poisonCap = enemy.getMaxPoisonCap();
            boolean atCap = enemy.getPoison() >= poisonCap;
            String poisonText = enemy.getPoison() + "/" + poisonCap;
            String poisonColor = atCap ? "#e0af68" : "#9ece6a";
            HBox poisonPill = CombatArenaComponents.createCompactStatPill("/images/icons/icon_poison.png", "☠", poisonText, poisonColor);
            UIUtils.attachRichTooltip(
                    poisonPill,
                    "Enemy Poison: " + poisonText,
                    "TRUE DAMAGE OVER TIME",
                    "Deals " + enemy.getPoison() + " damage at the start of this enemy's turn (ignores Block & Armor).",
                    poisonColor
            );
            activeStatusRow.getChildren().add(poisonPill);
        }

        statsFooter.getChildren().addAll(hpBar, activeStatusRow);
        wrapper.getChildren().addAll(topHeader, figureStage, statsFooter);

        String roleTag = enemy.isBoss() ? "ACT BOSS  •  " : (enemy.getType().isElite() ? "ELITE FOE  •  " : "");
        String subInfo = roleTag + "Base Dmg: " + enemy.getType().getMinDamage() + "–" + enemy.getType().getMaxDamage()
                + "  •  Poison: " + enemy.getPoison() + "/" + enemy.getMaxPoisonCap();
        UIUtils.attachRichTooltip(figureStage, enemy.getEnemyName(), subInfo, buildEnemyIntentDetails(enemy), accentHex);

        Effect hoverOutline = UIUtils.createSpriteOutlineEffect(Color.web("#e0af68", 0.90), 22, 0.25);
        wrapper.setOnMouseEntered(_ -> {
            if (!isEnemyTurnRunning && !isSelected) {
                enemySprite.setEffect(hoverOutline);
                statsFooter.setStyle(baseFooterStyle.replace(accentHex + "66", "#e0af68"));
            }
        });
        wrapper.setOnMouseExited(_ -> {
            if (!isSelected) {
                enemySprite.setEffect(baseOutline);
                statsFooter.setStyle(baseFooterStyle);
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
                    displayDmg = (enemy.getBlock() > 0) ? 15 : 6;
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
                text = "+" + enemy.getIntentValue() + (enemy.getIntentSecondary() > 0 ? " +" + enemy.getIntentSecondary() + "⛨" : "");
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
        badge.setStyle("-fx-background-color: rgba(12, 16, 28, 0.48); "
                + "-fx-border-color: " + accentHex + "cc; -fx-border-width: 1.2; "
                + "-fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 3 9;");
        badge.setEffect(new DropShadow(5, Color.BLACK));
        ImageView icon = UIUtils.loadImageView(iconPath, 14, 14);
        if (icon != null) {
            badge.getChildren().add(icon);
        } else {
            Label fallbackLbl = new Label(fallback);
            fallbackLbl.setStyle("-fx-font-size: 11.5px; -fx-font-weight: bold; -fx-text-fill: " + accentHex + ";");
            badge.getChildren().add(fallbackLbl);
        }
        Label valLbl = new Label(text);
        valLbl.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: " + accentHex + ";");
        badge.getChildren().add(valLbl);
        return badge;
    }
    static String buildEnemyIntentDetails(Enemy enemy) {
        Enemy.IntentType intent = resolveIntent(enemy);
        StringBuilder sb = new StringBuilder("Next Intent: ");
        switch (intent) {
            case ATTACK -> sb.append("Will attack for ").append(enemy.getIntentValue()).append(" damage.");
            case MULTI_STRIKE -> sb.append("Multi-strike: ").append(enemy.getIntentSecondary())
                    .append(" hits of ").append(enemy.getIntentValue()).append(" damage each (Armor applies per hit).");
            case HEAVY_STRIKE -> {
                if (enemy.getType().name().equals("ANKYLOSAURUS")) {
                    sb.append(enemy.getBlock() > 0
                            ? "Seismic Tail Club: 15 damage! (Break its Block to reduce to 6!)"
                            : "Guard Broken! Weakened strike for 6 damage.");
                } else if (enemy.getType().name().equals("ANGLERFISH")) {
                    sb.append("Abyssal Ambush: ").append(enemy.getIntentValue())
                            .append(" damage (+").append(enemy.getIntentSecondary()).append(" if you are Poisoned).");
                } else if (enemy.getType().name().equals("FORGE_COLOSSUS")) {
                    sb.append("Vent Steam: ").append(enemy.getIntentValue())
                            .append(" damage (loses ").append(enemy.getIntentSecondary()).append(" Armor afterwards).");
                } else {
                    sb.append("Devastating strike for ").append(enemy.getIntentValue()).append(" damage!");
                }
            }
            case POISON_ATTACK -> sb.append("Venom strike: ").append(enemy.getIntentValue())
                    .append(" damage + ").append(enemy.getIntentSecondary()).append(" poison.");
            case DEFEND -> {
                sb.append("Will raise guard to ").append(enemy.getIntentValue()).append(" Block.");
                if (enemy.getIntentSecondary() > 0) {
                    sb.append(" (+").append(enemy.getIntentSecondary()).append(" Armor)");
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