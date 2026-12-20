package se.william.firstgameturnbasedcard.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import se.william.firstgameturnbasedcard.model.Biome;
import se.william.firstgameturnbasedcard.model.EncounterLogic;
import se.william.firstgameturnbasedcard.model.Enemy;
import se.william.firstgameturnbasedcard.model.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

public class CombatViewBuilder {

    private static final String FONT_STACK = "'Segoe UI', 'Inter', 'Helvetica Neue', Arial, sans-serif";

    public record CombatViewRefs(
            Node heroVisualNode,
            Pane floatingTextLayer,
            Label bannerLabel,
            Map<Enemy, Node> enemyVisualMap
    ) {}

    public static CombatViewRefs buildCombatLayout(
            BorderPane contentPane,
            Player player,
            EncounterLogic encounter,
            Enemy selectedTarget,
            Map<Enemy, Integer> enemyMaxHpMap,
            boolean isEnemyTurnRunning,
            String statusBannerText,
            Consumer<Enemy> onSelectTarget,
            IntConsumer onPlayCard,
            Runnable onOpenInventory,
            Runnable onEndTurn,
            Runnable onActivateDodgeBoost
    ) {
        int currentAct = encounter.getCurrentAct();
        Biome currentBiome = encounter.getCurrentBiome();
        boolean isBossFight = (encounter.getLevel() % 4 == 0);

        // --- FULL-BLEED 2D ARENA (sträcker sig ända ner till skärmens nederkant) ---
        StackPane arenaStack = new StackPane();
        arenaStack.setMinSize(0, 0);
        Rectangle arenaClip = new Rectangle();
        arenaClip.widthProperty().bind(arenaStack.widthProperty());
        arenaClip.heightProperty().bind(arenaStack.heightProperty());
        arenaStack.setClip(arenaClip);

        arenaStack.setStyle(UIUtils.getActBackgroundStyle(currentAct));

        ImageView bgView = SpriteLoader.loadActBackgroundImage(currentAct, isBossFight);
        if (bgView != null) {
            bgView.fitWidthProperty().bind(arenaStack.widthProperty());
            bgView.fitHeightProperty().bind(arenaStack.heightProperty());
            bgView.setPreserveRatio(false);
            bgView.setOpacity(0.92);
            arenaStack.getChildren().add(bgView);
        }

        arenaStack.getChildren().add(ArenaAtmosphereEffect.createForAct(currentAct, isBossFight));

        BorderPane arenaContent = new BorderPane();

        // 1. TOPP-BANNER
        boolean isBossBanner = statusBannerText != null && statusBannerText.contains("BOSS");
        String bannerColor = isBossBanner ? "#f7768e" : "#e0af68";
        Label bannerLabel = new Label(statusBannerText != null ? statusBannerText : "");
        bannerLabel.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 16px; -fx-font-weight: bold; "
                + "-fx-text-fill: " + bannerColor + "; -fx-letter-spacing: 0.6px; "
                + "-fx-background-color: linear-gradient(to bottom, rgba(22, 26, 42, 0.90), rgba(12, 14, 24, 0.94)); "
                + "-fx-border-color: " + bannerColor + "99; "
                + "-fx-border-width: 1.6; -fx-border-radius: 14; -fx-padding: 7 26; -fx-background-radius: 14;");
        bannerLabel.setEffect(new DropShadow(14, Color.color(0, 0, 0, 0.85)));

        HBox bannerBox = new HBox(bannerLabel);
        bannerBox.setAlignment(Pos.CENTER);
        bannerBox.setPadding(new Insets(60, 25, 0, 25));
        arenaContent.setTop(bannerBox);

        // 2. STRIDSFÄLT (Hjälte vs Fiender)
        HBox battlefield = new HBox(20);
        battlefield.setAlignment(Pos.BOTTOM_CENTER);
        battlefield.setPadding(new Insets(0, 75, 16, 175));

        Node heroVisualNode = CombatArenaComponents.createHeroArenaNode(player, currentAct);
        Region arenaGap = new Region();
        HBox.setHgrow(arenaGap, Priority.ALWAYS);

        HBox enemiesRow = new HBox(14);
        enemiesRow.setAlignment(Pos.BOTTOM_CENTER);
        enemiesRow.setMaxHeight(Region.USE_PREF_SIZE);

        Map<Enemy, Node> enemyVisualMap = new HashMap<>();
        for (Enemy enemy : encounter.getEnemies()) {
            if (enemy.isAlive()) {
                VBox enemyNode = CombatArenaComponents.createEnemyArenaNode(
                        enemy,
                        isBossFight,
                        selectedTarget,
                        enemyMaxHpMap,
                        isEnemyTurnRunning,
                        onSelectTarget
                );
                enemyVisualMap.put(enemy, enemyNode);
                enemiesRow.getChildren().add(enemyNode);
            }
        }

        battlefield.getChildren().addAll(heroVisualNode, arenaGap, enemiesRow);
        arenaContent.setCenter(battlefield);

        // 3. HALVGENOMSKINLIG BOTTENPANEL (lätt tonad över bakgrundsbilden)
        String accentBorder = getBiomeAccentHex(currentBiome);
        BorderPane bottomBar = new BorderPane();
        bottomBar.setPrefHeight(168);
        bottomBar.setMaxHeight(168);
        bottomBar.setPadding(new Insets(6, 20, 6, 20));
        bottomBar.setMaxWidth(Double.MAX_VALUE);
        bottomBar.setStyle("-fx-font-family: " + FONT_STACK + "; "
                + "-fx-background-color: linear-gradient(to bottom, rgba(11, 14, 24, 0.46), rgba(8, 10, 18, 0.74)); "
                + "-fx-border-color: " + accentBorder + "66; -fx-border-width: 1.5 0 0 0;");

        // Vänster sektion: Energy + Draw Pile i kompakt, halvgenomskinlig docka
        HBox leftBottomBox = new HBox(12);
        leftBottomBox.setAlignment(Pos.CENTER);
        leftBottomBox.setPadding(new Insets(5, 12, 5, 12));
        leftBottomBox.setMaxHeight(Region.USE_PREF_SIZE);
        leftBottomBox.setStyle("-fx-background-color: rgba(14, 17, 28, 0.68); "
                + "-fx-border-color: " + accentBorder + "44; -fx-border-width: 1.2; "
                + "-fx-border-radius: 14; -fx-background-radius: 14;");
        leftBottomBox.getChildren().addAll(
                CombatArenaComponents.createEnergyOrbNode(player),
                CombatArenaComponents.createDrawPileNode(player, () -> GameDialogs.showDeckViewerDialog(player))
        );
        BorderPane.setAlignment(leftBottomBox, Pos.CENTER_LEFT);
        bottomBar.setLeft(leftBottomBox);

        // Mitten: Kort-solfjäder
        Pane fanHand = CombatArenaComponents.createFanHandNode(player, isEnemyTurnRunning, onPlayCard);
        fanHand.setDisable(isEnemyTurnRunning);
        BorderPane.setAlignment(fanHand, Pos.CENTER);
        bottomBar.setCenter(fanHand);

        // Höger sektion: END TURN -> Stor guldikon + siffra -> ITEMS -> 2X DODGE
        HBox rightSection = new HBox(16);
        rightSection.setAlignment(Pos.CENTER_RIGHT);
        rightSection.setPadding(new Insets(0, 12, 0, 0));

        VBox goldColumn = new VBox(3);
        goldColumn.setAlignment(Pos.CENTER);

        ImageView goldIcon = UIUtils.loadImageView("/images/icons/icon_gold.png", 52, 52);
        Label goldValLbl = new Label(String.valueOf(player.getCredits()));
        goldValLbl.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #fde047;");
        goldValLbl.setEffect(new DropShadow(6, Color.BLACK));

        if (goldIcon != null) {
            goldIcon.setEffect(new DropShadow(10, Color.BLACK));
            goldColumn.getChildren().addAll(goldIcon, goldValLbl);
        } else {
            goldColumn.getChildren().add(goldValLbl);
        }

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

        rightSection.getChildren().add(goldColumn);
        bottomBar.setRight(rightSection);
        arenaContent.setBottom(bottomBar);



        Pane floatingTextLayer = new Pane();
        floatingTextLayer.setMouseTransparent(true);

        arenaStack.getChildren().addAll(arenaContent, floatingTextLayer);
        contentPane.setCenter(arenaStack);
        contentPane.setBottom(null);

        return new CombatViewRefs(heroVisualNode, floatingTextLayer, bannerLabel, enemyVisualMap);
    }

    private static String getBiomeAccentHex(Biome biome) {
        return switch (biome) {
            case OCEAN -> "#38bdf8";
            case FOREST -> "#4ade80";
            case FORGE -> "#fb923c";
            case TEMPLE -> "#facc15";
            case MOUNTAIN -> "#94a3b8";
            default -> "#e0af68";
        };
    }

    public static VBox createHudActionTile(String iconPath, String fallbackGlyph, String labelText,
                                           String accentHex, boolean disabled, Runnable onClick) {
        VBox tile = new VBox(5);
        tile.setAlignment(Pos.CENTER);
        tile.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        tile.setStyle("-fx-background-color: transparent; "
                + "-fx-opacity: " + (disabled ? "0.45" : "1.0") + "; "
                + "-fx-cursor: " + (disabled ? "default" : "hand") + ";");

        String borderColor = disabled ? "#475569" : accentHex;
        String baseCircleStyle = "-fx-background-color: radial-gradient(center 50% 45%, radius 65%, " + accentHex + "33, rgba(12, 15, 26, 0.94)); "
                + "-fx-border-color: " + borderColor + "; -fx-border-width: 2.2; "
                + "-fx-border-radius: 34; -fx-background-radius: 34;";
        String hoverCircleStyle = "-fx-background-color: radial-gradient(center 50% 45%, radius 65%, " + accentHex + "55, rgba(18, 22, 38, 0.98)); "
                + "-fx-border-color: #fde047; -fx-border-width: 2.6; "
                + "-fx-border-radius: 34; -fx-background-radius: 34;";
        DropShadow baseShadow = new DropShadow(12, Color.color(0, 0, 0, 0.85));
        DropShadow hoverShadow = new DropShadow(20, Color.web(accentHex, 0.78));
        hoverShadow.setSpread(0.22);
        StackPane iconCircle = new StackPane();
        iconCircle.setPrefSize(68, 68);
        iconCircle.setMinSize(68, 68);
        iconCircle.setMaxSize(68, 68);
        iconCircle.setStyle(baseCircleStyle);
        iconCircle.setEffect(baseShadow);
        ImageView iconView = UIUtils.loadImageView(iconPath, 42, 42);
        if (iconView != null) {
            iconView.setEffect(new DropShadow(8, Color.BLACK));
            iconCircle.getChildren().add(iconView);
        } else {
            Label glyph = new Label(fallbackGlyph);
            glyph.setStyle("-fx-font-size: 28px; -fx-text-fill: " + accentHex + ";");
            iconCircle.getChildren().add(glyph);
        }
        Label lbl = new Label(labelText);
        lbl.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 11px; -fx-font-weight: bold; "
                + "-fx-text-fill: " + (disabled ? "#94a3b8" : accentHex) + "; -fx-letter-spacing: 0.4px;");
        lbl.setEffect(new DropShadow(6, Color.BLACK));
        tile.getChildren().addAll(iconCircle, lbl);
        if (!disabled) {
            tile.setOnMouseEntered(_ -> {
                iconCircle.setStyle(hoverCircleStyle);
                iconCircle.setEffect(hoverShadow);
                tile.setScaleX(1.06);
                tile.setScaleY(1.06);
            });
            tile.setOnMouseExited(_ -> {
                iconCircle.setStyle(baseCircleStyle);
                iconCircle.setEffect(baseShadow);
                tile.setScaleX(1.0);
                tile.setScaleY(1.0);
            });
            tile.setOnMouseClicked(_ -> onClick.run());
        }
        return tile;
    }
}