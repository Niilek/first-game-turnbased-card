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

        // 1. Vänster: Energi-orb & Draw Pile
        HBox leftBottomBox = new HBox(18);
        leftBottomBox.setAlignment(Pos.CENTER);
        leftBottomBox.setPadding(new Insets(0, 6, 0, 6));
        leftBottomBox.setMaxHeight(Region.USE_PREF_SIZE);
        leftBottomBox.getChildren().addAll(
                CombatArenaComponents.createEnergyOrbNode(player),
                CombatArenaComponents.createDrawPileNode(player, () -> GameDialogs.showDeckViewerDialog(player))
        );
        BorderPane.setAlignment(leftBottomBox, Pos.CENTER_LEFT);
        bottomBar.setLeft(leftBottomBox);

        // 2. Mitten: Handkort (Solfjäder)
        Pane fanHand = CombatArenaComponents.createFanHandNode(player, isEnemyTurnRunning, onPlayCard);
        fanHand.setDisable(isEnemyTurnRunning);
        fanHand.setTranslateY(4);
        BorderPane.setAlignment(fanHand, Pos.CENTER);
        bottomBar.setCenter(fanHand);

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
                    "2X DODGE",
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

        VBox tile = createHudActionTile(
                uiState.iconPath(),
                uiState.fallbackGlyph(),
                uiState.labelText(),
                pClass.getAccentColor(),
                !uiState.canUse(),
                onUseClassAbility
        );
        UIUtils.attachRichTooltip(
                tile,
                uiState.tooltipTitle(),
                uiState.tooltipSubtitle(),
                uiState.tooltipBody(),
                pClass.getAccentColor()
        );
        return tile;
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
}