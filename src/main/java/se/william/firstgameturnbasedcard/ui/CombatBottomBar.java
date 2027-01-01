package se.william.firstgameturnbasedcard.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import se.william.firstgameturnbasedcard.model.*;

import java.util.List;
import java.util.function.IntConsumer;

public final class CombatBottomBar {

    private static final String FONT_STACK = "'Segoe UI', 'Inter', 'Helvetica Neue', Arial, sans-serif";

    private CombatBottomBar() {}

    public static BorderPane build(
            Player player,
            Enemy selectedTarget,
            List<Enemy> enemies,
            boolean isEnemyTurnRunning,
            IntConsumer onPlayCard,
            Runnable onOpenInventory,
            Runnable onEndTurn,
            Runnable onActivateDodgeBoost,
            Runnable onUseClassAbility
    ) {
        BorderPane bottomBar = new BorderPane();
        bottomBar.setPrefHeight(192);
        bottomBar.setMaxHeight(192);
        bottomBar.setPadding(new Insets(6, 26, 6, 26));
        bottomBar.setMaxWidth(Double.MAX_VALUE);
        bottomBar.setStyle("-fx-font-family: " + FONT_STACK + "; "
                + "-fx-background-color: linear-gradient(to top, rgba(10, 14, 24, 0.86) 0%, rgba(10, 14, 24, 0.58) 88%, rgba(10, 14, 24, 0.0) 100%); "
                + "-fx-border-color: rgba(122, 162, 247, 0.38); "
                + "-fx-border-width: 1.5 0 0 0;");

        // 1. Vänster: Energi-orb & Draw Pile i egen HBox, och stats/buffar helt frikopplade från layout-beräkningen
        HBox orbsBox = new HBox(18);
        orbsBox.setAlignment(Pos.CENTER_LEFT);
        orbsBox.getChildren().addAll(
                CombatArenaComponents.createEnergyOrbNode(player),
                CombatArenaComponents.createDrawPileNode(player, () -> GameDialogs.showDeckViewerDialog(player))
        );

        VBox heroSubHud = createHeroBottomStatsAndBuffs(player, enemies);
        heroSubHud.setManaged(false); // Viktigt: buffarna kan aldrig knuffa på BorderPane eller flytta andra UI-delar!
        heroSubHud.setLayoutX(194);     // Precis till höger om Deck
        heroSubHud.setLayoutY(-18);     // Linjerat i överkant

        Pane leftBottomContainer = new Pane(orbsBox, heroSubHud);
        leftBottomContainer.setPrefWidth(210);
        leftBottomContainer.setMinWidth(210);
        leftBottomContainer.setMaxWidth(210);
        leftBottomContainer.setMaxHeight(Region.USE_PREF_SIZE);
        leftBottomContainer.setPadding(new Insets(12, 6, 0, 6));
        leftBottomContainer.setPickOnBounds(false);

        BorderPane.setAlignment(leftBottomContainer, Pos.CENTER_LEFT);
        bottomBar.setLeft(leftBottomContainer);

        // 2. Mitten: Handkort (Solfjäder)
        Pane fanHand = CombatArenaComponents.createFanHandNode(player, selectedTarget, isEnemyTurnRunning, onPlayCard);
        fanHand.setDisable(isEnemyTurnRunning);
        fanHand.setTranslateY(4);

        StackPane centerStack = new StackPane(fanHand);
        centerStack.setPickOnBounds(false);
        BorderPane.setAlignment(centerStack, Pos.CENTER);
        bottomBar.setCenter(centerStack);
        // 3. Höger: End Turn, Items, 2X Dodge, Class Ability & Guld
        HBox rightSection = new HBox(16);
        rightSection.setAlignment(Pos.CENTER_RIGHT);
        rightSection.setPadding(new Insets(0, 8, 0, 0));

        boolean itemUsed = player.hasUsedItemThisBattle();
        int itemCount = player.getInventory().size();
        boolean bagDisabled = isEnemyTurnRunning || itemUsed || itemCount == 0;

        VBox bagNode = createHudActionTile(
                "/images/icons/icon_backpack.png",
                "🎒",
                itemUsed ? "USED" : "ITEMS (" + itemCount + ")",
                "#38bdf8",
                bagDisabled,
                onOpenInventory
        );

        VBox endTurnNode = createHudActionTile(
                "/images/icons/icon_end_turn.png",
                "⏳",
                "END TURN",
                "#f7768e",
                isEnemyTurnRunning,
                onEndTurn
        );

        rightSection.getChildren().addAll(endTurnNode, bagNode);

        if (player.isHasDodgeBoost() && !player.isUsedDodgeBoost()) {
            VBox dodgeNode = createHudActionTile(
                    "/images/icons/icon_dodge.png",
                    "»",
                    "Mulligan",
                    "#bb9af7",
                    isEnemyTurnRunning,
                    onActivateDodgeBoost
            );
            rightSection.getChildren().add(dodgeNode);
        }

        VBox classAbilityNode = createClassAbilityTile(
                player,
                selectedTarget,
                enemies,
                isEnemyTurnRunning,
                onUseClassAbility
        );
        if (classAbilityNode != null) {
            rightSection.getChildren().add(classAbilityNode);
        }
        rightSection.getChildren().add(createGoldColumn(player));
        BorderPane.setAlignment(rightSection, Pos.CENTER_RIGHT);
        bottomBar.setRight(rightSection);
        return bottomBar;
    }

    private static VBox createGoldColumn(Player player) {
        VBox goldColumn = new VBox(5);
        goldColumn.setAlignment(Pos.CENTER);

        ImageView goldIcon = UIUtils.loadImageView("/images/icons/icon_gold.png", 74, 74);
        Label goldValLbl = new Label(String.valueOf(player.getCredits()));
        goldValLbl.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #fde047;");
        goldValLbl.setEffect(new DropShadow(6, Color.BLACK));

        if (goldIcon != null) {
            goldIcon.setEffect(new DropShadow(10, Color.BLACK));
            goldColumn.getChildren().addAll(goldIcon, goldValLbl);
        } else {
            goldColumn.getChildren().add(goldValLbl);
        }
        return goldColumn;
    }
    private static VBox createClassAbilityTile(
            Player player,
            Enemy selectedTarget,
            List<Enemy> allEnemies,
            boolean isEnemyTurnRunning,
            Runnable onUseClassAbility
    ) {
        PlayerClass pClass = player.getPlayerClass();
        var uiState = ClassAbilityResolver.getAbilityUIState(player, selectedTarget, allEnemies, isEnemyTurnRunning);
        if (pClass == null || uiState == null) return null;

        boolean disabled = !uiState.canUse();
        VBox tile = createHudActionTile(
                uiState.iconPath(),
                uiState.fallbackGlyph(),
                uiState.labelText(),
                pClass.getAccentColor(),
                disabled,
                onUseClassAbility
        );

        if (!tile.getChildren().isEmpty()) {
            tile.getChildren().set(
                    tile.getChildren().size() - 1,
                    buildClassAbilityLabelRow(player, uiState.labelText(), pClass.getAccentColor(), disabled)
            );
        }

        UIUtils.attachRichTooltip(
                tile,
                uiState.tooltipTitle(),
                uiState.tooltipSubtitle(),
                uiState.tooltipBody(),
                pClass.getAccentColor()
        );
        return tile;
    }

    private static HBox buildClassAbilityLabelRow(Player player, String labelText, String accentHex, boolean disabled) {
        HBox row = new HBox(3);
        row.setAlignment(Pos.CENTER);
        String textColor = disabled ? "#94a3b8" : accentHex;
        DropShadow shadow = new DropShadow(6, Color.BLACK);

        PlayerClass pClass = player.getPlayerClass();
        if (pClass == PlayerClass.PHANTOM_DANCER) {
            int cost = CardType.UTILITY_WIND_STRIKE_1.getEnergyCost();
            if (player.hasUsedClassAbilityThisBattle()) {
                row.getChildren().add(makeTileLabel("USED", textColor, shadow));
            } else {
                row.getChildren().addAll(
                        makeTileLabel(String.valueOf(cost), textColor, shadow),
                        makeTileIcon("/images/icons/icon_energy.png", "⚡", "#fde047", shadow),
                        makeTileLabel("WIND STRIKE", textColor, shadow)
                );
            }
            return row;
        }

        if (pClass == PlayerClass.IRON_VANGUARD) {
            var preview = ClassAbilityResolver.previewShieldBashCrit(player);
            if (!preview.canUse() && preview.blockCost() <= 0) {
                row.getChildren().add(makeTileLabel(labelText, textColor, shadow));
            } else {
                row.getChildren().addAll(
                        makeTileLabel("-" + preview.blockCost(), "#7aa2f7", shadow),
                        makeTileIcon("/images/icons/icon_block.png", "⛨", "#7aa2f7", shadow),
                        makeTileLabel("→ +" + preview.critGain() + "%", "#ff9e64", shadow),
                        makeTileIcon("/images/icons/icon_crit.png", "✦", "#ff9e64", shadow)
                );
            }
            return row;
        }

        if (pClass == PlayerClass.VENOMANCER) {
            if (player.hasUsedClassAbilityThisBattle()) {
                row.getChildren().add(makeTileLabel("USED", textColor, shadow));
            } else {
                row.getChildren().addAll(
                        makeTileIcon("/images/icons/icon_poison.png", "☠", "#9ece6a", shadow),
                        makeTileLabel("TOXIC SPLASH", textColor, shadow)
                );
            }
            return row;
        }

        row.getChildren().add(makeTileLabel(labelText, textColor, shadow));
        return row;
    }

    private static Label makeTileLabel(String text, String colorHex, DropShadow shadow) {
        Label lbl = new Label(text);
        lbl.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 11px; -fx-font-weight: bold; "
                + "-fx-text-fill: " + colorHex + "; -fx-letter-spacing: 0.4px;");
        lbl.setEffect(shadow);
        return lbl;
    }

    private static javafx.scene.Node makeTileIcon(String path, String fallback, String colorHex, DropShadow shadow) {
        ImageView iv = UIUtils.loadImageView(path, 13, 13);
        if (iv != null) {
            iv.setEffect(shadow);
            return iv;
        }
        Label fb = new Label(fallback);
        fb.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: " + colorHex + ";");
        fb.setEffect(shadow);
        return fb;
    }

    public static VBox createHudActionTile(String iconPath, String fallbackGlyph, String labelText,
                                           String accentHex, boolean disabled, Runnable onClick) {
        VBox tile = new VBox(5);
        tile.setAlignment(Pos.CENTER);
        tile.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        tile.setStyle("-fx-background-color: transparent; "
                + "-fx-opacity: " + (disabled ? "0.42" : "1.0") + "; "
                + "-fx-cursor: " + (disabled ? "default" : "hand") + ";");
        String borderColor = disabled ? "rgba(148, 163, 184, 0.35)" : accentHex;
        String baseCircleStyle = "-fx-background-color: rgba(14, 18, 30, 0.42); "
                + "-fx-border-color: " + borderColor + "; -fx-border-width: 1.8; "
                + "-fx-border-radius: 34; -fx-background-radius: 34;";
        String hoverCircleStyle = "-fx-background-color: rgba(20, 26, 42, 0.62); "
                + "-fx-border-color: #fde047; -fx-border-width: 2.2; "
                + "-fx-border-radius: 34; -fx-background-radius: 34;";
        DropShadow baseShadow = new DropShadow(10, Color.color(0, 0, 0, 0.75));
        DropShadow hoverShadow = new DropShadow(18, Color.web(accentHex, 0.72));
        hoverShadow.setSpread(0.18);
        Region outerRing = new Region();
        outerRing.setPrefSize(76, 76);
        outerRing.setMinSize(76, 76);
        outerRing.setMaxSize(76, 76);
        outerRing.setMouseTransparent(true);
        outerRing.setStyle("-fx-background-color: transparent; "
                + "-fx-border-color: " + (disabled ? "rgba(148, 163, 184, 0.18)" : accentHex + "55") + "; "
                + "-fx-border-width: 1.3; -fx-border-radius: 38;");
        StackPane iconCircle = new StackPane();
        iconCircle.setPrefSize(66, 66);
        iconCircle.setMinSize(66, 66);
        iconCircle.setMaxSize(66, 66);
        iconCircle.setStyle(baseCircleStyle);
        iconCircle.setEffect(baseShadow);
        Circle innerClip = new Circle(31, 31, 31);
        iconCircle.setClip(innerClip);
        ImageView iconView = UIUtils.loadImageView(iconPath, 52, 52);
        if (iconView != null) {
            iconView.setEffect(new DropShadow(6, Color.BLACK));
            iconCircle.getChildren().add(iconView);
        } else {
            Label glyph = new Label(fallbackGlyph);
            glyph.setStyle("-fx-font-size: 32px; -fx-text-fill: " + accentHex + ";");
            iconCircle.getChildren().add(glyph);
        }
        StackPane orbHolder = new StackPane(outerRing, iconCircle);
        Label lbl = new Label(labelText);
        lbl.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 11px; -fx-font-weight: bold; "
                + "-fx-text-fill: " + (disabled ? "#94a3b8" : accentHex) + "; -fx-letter-spacing: 0.6px;");
        lbl.setEffect(new DropShadow(6, Color.BLACK));
        tile.getChildren().addAll(orbHolder, lbl);
        if (!disabled) {
            tile.setOnMouseEntered(_ -> {
                iconCircle.setStyle(hoverCircleStyle);
                iconCircle.setEffect(hoverShadow);
                outerRing.setStyle("-fx-background-color: transparent; -fx-border-color: #fde04799; -fx-border-width: 1.5; -fx-border-radius: 38;");
                tile.setScaleX(1.06);
                tile.setScaleY(1.06);
            });
            tile.setOnMouseExited(_ -> {
                iconCircle.setStyle(baseCircleStyle);
                iconCircle.setEffect(baseShadow);
                outerRing.setStyle("-fx-background-color: transparent; -fx-border-color: " + accentHex + "55; -fx-border-width: 1.3; -fx-border-radius: 38;");
                tile.setScaleX(1.0);
                tile.setScaleY(1.0);
            });
            tile.setOnMouseClicked(_ -> onClick.run());
        }
        return tile;
    }

    public static VBox createHeroBottomStatsAndBuffs(Player player, List<Enemy> enemies) {
        VBox col = new VBox(5);
        col.setAlignment(Pos.TOP_LEFT);
        col.setPickOnBounds(false);

        DropShadow crispShadow = new DropShadow(5, Color.rgb(4, 6, 12, 0.98));
        crispShadow.setSpread(0.5);

        // Hämta aktiva buff-brickor från HeroBuffBar för att sortera dem bredvid rätt stat
        VBox rawBuffs = HeroBuffBar.create(player, enemies);
        List<HBox> blockBuffPills = new java.util.ArrayList<>();
        List<HBox> dodgeBuffPills = new java.util.ArrayList<>();
        List<HBox> otherBuffPills = new java.util.ArrayList<>();

        for (javafx.scene.Node rowNode : rawBuffs.getChildren()) {
            if (rowNode instanceof HBox rowBox) {
                for (javafx.scene.Node pillNode : rowBox.getChildren()) {
                    if (pillNode instanceof HBox pill) {
                        styleCompactBuffPill(pill, crispShadow);
                        String pillText = extractPillText(pill);
                        if (pillText.contains("%")) {
                            dodgeBuffPills.add(pill);
                        } else if (pillText.contains("+") && !pillText.contains("%")) {
                            blockBuffPills.add(pill);
                        } else {
                            otherBuffPills.add(pill);
                        }
                    }
                }
            }
        }

        double statColMinWidth = 58.0; // Fast bredd så buffarna linjerar rakt under varandra

        // RAD 1: Armor + Block-per-turn buffar bredvid
        int effectiveArmor = player.getEffectiveArmor();
        boolean isArmorShredded = player.getArmorShredTurns() > 0 && player.getArmorShred() > 0;
        String armorColor = isArmorShredded ? "#ff9e64" : "#7dcfff";
        HBox armorStat = createCleanIconStat("/images/icons/icon_armor.png", "⛨", String.valueOf(effectiveArmor), armorColor);
        armorStat.setMinWidth(statColMinWidth);
        String armorTooltipBody = "Reduces incoming physical damage before Block is consumed (each hit).\n"
                + "Adds 1× Armor damage to Shield Bash.";
        if (isArmorShredded) {
            armorTooltipBody += "\n• Armor Shred: -" + player.getArmorShred() + " (" + player.getArmorShredTurns() + " turns left).";
        }
        UIUtils.attachRichTooltip(
                armorStat,
                "Active Armor: " + effectiveArmor + "  (Base: " + player.getBaseArmor() + ")",
                isArmorShredded ? "ARMOR MELTED" : "COMBAT DEFENSE",
                armorTooltipBody,
                armorColor
        );

        HBox row1 = new HBox(8, armorStat);
        row1.setAlignment(Pos.CENTER_LEFT);
        row1.getChildren().addAll(blockBuffPills);
        col.getChildren().add(row1);

        // RAD 2: Dodge + tunn transparent progress bar mot Max Dodge + Dodge-buffar bredvid
        int liveDodgePct = player.getEffectiveDodge();
        int maxDodgePct = Math.max(1, player.getMaxDodge());
        boolean atCap = liveDodgePct >= maxDodgePct;
        String dodgeColor = atCap ? "#fde047" : "#9ece6a";

        HBox dodgeIconAndText = createCleanIconStat("/images/icons/icon_dodge.png", "»", liveDodgePct + "%", dodgeColor);
        StackPane dodgeBar = createDodgeCapProgressBar(liveDodgePct, maxDodgePct, 48, dodgeColor);

        VBox dodgeStatBox = new VBox(2, dodgeIconAndText, dodgeBar);
        dodgeStatBox.setAlignment(Pos.CENTER_LEFT);
        dodgeStatBox.setMinWidth(statColMinWidth);
        dodgeStatBox.setStyle("-fx-cursor: hand;");

        int earnedDodge = player.getAvailableDodgeAboveBase();
        int weakenSteps = Math.min(earnedDodge, GameBalance.WIND_STRIKE_T1_MAX_CONSUME) / GameBalance.WIND_STRIKE_DODGE_PER_BONUS;
        int bonusWeakenPct = weakenSteps * GameBalance.WIND_STRIKE_WEAKEN_PER_STEP;
        UIUtils.attachRichTooltip(
                dodgeStatBox,
                "Active Dodge: " + liveDodgePct + "% / " + maxDodgePct + "% Cap",
                "Base Floor: " + player.getBaseDodge() + "%  •  Saved Run: " + player.getCurrentDodge() + "%",
                "Bar shows progress toward your current Max Dodge Cap (" + maxDodgePct + "%).\n"
                        + "Combat Dodge earned: +" + earnedDodge + "% (Wind Strike Weaken bonus: +" + bonusWeakenPct + "%).",
                dodgeColor
        );

        HBox row2 = new HBox(8, dodgeStatBox);
        row2.setAlignment(Pos.CENTER_LEFT);
        row2.getChildren().addAll(dodgeBuffPills);
        col.getChildren().add(row2);

        // RAD 3: Crit (samt ev. övriga buffar bredvid)
        int liveCritPct = player.getEffectiveCritChance();
        int critMultPct = (int) Math.round(player.getEffectiveCritDamageMultiplier() * 100);
        HBox critStat = createCleanIconStat("/images/icons/icon_crit.png", "✦", liveCritPct + "%", "#ff9e64");
        critStat.setMinWidth(statColMinWidth);
        UIUtils.attachRichTooltip(
                critStat,
                "Active Crit Chance: " + liveCritPct + "%  (Cap: " + GameBalance.MAX_CRIT_CHANCE + "%)",
                "CRIT DAMAGE: " + critMultPct + "%",
                "Includes base Crit, Meta upgrades, Shield Charge, Sidestep, and active Venom Charges.",
                "#ff9e64"
        );

        HBox row3 = new HBox(8, critStat);
        row3.setAlignment(Pos.CENTER_LEFT);
        row3.getChildren().addAll(otherBuffPills);
        col.getChildren().add(row3);

        // RAD 4: Thorns längst ner (visas när aktiv)
        if (player.getThorns() > 0) {
            HBox thornsStat = createCleanIconStat("/images/icons/icon_thorns.png", "❖", String.valueOf(player.getThorns()), "#ff9e64");
            thornsStat.setMinWidth(statColMinWidth);
            UIUtils.attachRichTooltip(
                    thornsStat,
                    "Thorns: " + player.getThorns(),
                    "COMBAT RETALIATION",
                    "Deals " + player.getThorns() + " damage back to any enemy that hits you this turn.",
                    "#ff9e64"
            );
            HBox row4 = new HBox(8, thornsStat);
            row4.setAlignment(Pos.CENTER_LEFT);
            col.getChildren().add(row4);
        }

        return col;
    }

    private static StackPane createDodgeCapProgressBar(int currentDodge, int maxDodge, double totalWidth, String fillHex) {
        double ratio = Math.max(0.0, Math.min(1.0, (double) currentDodge / Math.max(1, maxDodge)));
        double fillWidth = Math.round(totalWidth * ratio);

        Region track = new Region();
        track.setPrefSize(totalWidth, 3.0);
        track.setMinSize(totalWidth, 3.0);
        track.setMaxSize(totalWidth, 3.0);
        track.setStyle("-fx-background-color: rgba(255, 255, 255, 0.14); "
                + "-fx-border-color: rgba(255, 255, 255, 0.28); -fx-border-width: 0.6; "
                + "-fx-background-radius: 2; -fx-border-radius: 2;");

        Region fill = new Region();
        fill.setPrefSize(fillWidth, 3.0);
        fill.setMinSize(fillWidth, 3.0);
        fill.setMaxSize(fillWidth, 3.0);
        fill.setStyle("-fx-background-color: " + fillHex + "; -fx-background-radius: 2;");

        StackPane bar = new StackPane(track, fill);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setMaxWidth(totalWidth);
        return bar;
    }

    private static void styleCompactBuffPill(HBox pill, DropShadow crispShadow) {
        pill.setMinWidth(Region.USE_PREF_SIZE);
        pill.setSpacing(4);
        pill.setPadding(new Insets(1, 0, 1, 2));
        pill.setStyle("-fx-background-color: transparent; -fx-border-color: transparent; -fx-cursor: hand;");
        for (javafx.scene.Node child : pill.getChildren()) {
            if (child instanceof ImageView iv) {
                iv.setFitWidth(17);
                iv.setFitHeight(17);
                iv.setEffect(crispShadow);
            } else if (child instanceof Label lbl) {
                lbl.setMinWidth(Region.USE_PREF_SIZE);
                String st = lbl.getStyle();
                if (st.contains("-fx-font-size:")) {
                    st = st.replaceAll("-fx-font-size:[^;]+;", "-fx-font-size: 12.5px;");
                } else {
                    st += " -fx-font-size: 12.5px;";
                }
                if (!st.contains("-fx-font-weight:")) {
                    st += " -fx-font-weight: bold;";
                }
                if (!st.contains("-fx-font-family:")) {
                    st += " -fx-font-family: " + FONT_STACK + ";";
                }
                lbl.setStyle(st);
                lbl.setEffect(crispShadow);
            }
        }
    }

    private static String extractPillText(HBox pill) {
        StringBuilder sb = new StringBuilder();
        for (javafx.scene.Node child : pill.getChildren()) {
            if (child instanceof Label lbl && lbl.getText() != null) {
                sb.append(lbl.getText()).append(" ");
            }
        }
        return sb.toString();
    }


    private static HBox createCleanIconStat(String iconPath, String fallbackGlyph, String valueText, String accentHex) {
        HBox row = new HBox(4);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setMinWidth(Region.USE_PREF_SIZE);
        row.setPadding(new Insets(1, 0, 1, 2));
        row.setStyle("-fx-background-color: transparent; -fx-cursor: hand;");

        DropShadow crispShadow = new DropShadow(5, Color.rgb(4, 6, 12, 0.98));
        crispShadow.setSpread(0.5);

        ImageView iv = UIUtils.loadImageView(iconPath, 18, 18);
        if (iv != null) {
            iv.setEffect(crispShadow);
            row.getChildren().add(iv);
        } else {
            Label fb = new Label(fallbackGlyph);
            fb.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + accentHex + ";");
            fb.setEffect(crispShadow);
            row.getChildren().add(fb);
        }

        Label valLbl = new Label(valueText);
        valLbl.setMinWidth(Region.USE_PREF_SIZE);
        valLbl.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + accentHex + ";");
        valLbl.setEffect(crispShadow);
        row.getChildren().add(valLbl);

        return row;
    }

}