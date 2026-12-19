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
import se.william.firstgameturnbasedcard.model.EncounterLogic;
import se.william.firstgameturnbasedcard.model.Enemy;
import se.william.firstgameturnbasedcard.model.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

public class CombatViewBuilder {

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
        boolean isBossFight = (encounter.getLevel() % 4 == 0);

        // --- CENTER: 2D ARENA ---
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
            bgView.setOpacity(0.88);
            arenaStack.getChildren().add(bgView);
        }

        arenaStack.getChildren().add(ArenaAtmosphereEffect.createForAct(currentAct, isBossFight));

        BorderPane arenaContent = new BorderPane();
        arenaContent.setPadding(new Insets(4, 25, 10, 25));

        boolean isBossBanner = statusBannerText != null && statusBannerText.contains("BOSS");
        String bannerColor = isBossBanner ? "#f7768e" : "#e0af68";
        Label bannerLabel = new Label(statusBannerText != null ? statusBannerText : "");
        bannerLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: " + bannerColor + "; "
                + "-fx-background-color: rgba(16, 18, 28, 0.94); -fx-border-color: " + bannerColor + "88; "
                + "-fx-border-width: 1.5; -fx-border-radius: 12; -fx-padding: 7 22; -fx-background-radius: 12;");
        HBox bannerBox = new HBox(bannerLabel);
        bannerBox.setAlignment(Pos.CENTER);
        arenaContent.setTop(bannerBox);

        HBox battlefield = new HBox(20);
        battlefield.setAlignment(Pos.BOTTOM_CENTER);
        battlefield.setPadding(new Insets(0, 28, 8, 28));

        Node heroVisualNode = CombatArenaComponents.createHeroArenaNode(player, currentAct);
        Region arenaGap = new Region();
        HBox.setHgrow(arenaGap, Priority.ALWAYS);

        HBox enemiesRow = new HBox(18);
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

        Pane floatingTextLayer = new Pane();
        floatingTextLayer.setMouseTransparent(true);

        arenaStack.getChildren().addAll(arenaContent, floatingTextLayer);
        contentPane.setCenter(arenaStack);

        // --- BOTTOM: ENERGY + DRAW PILE + FAN HAND + HUD TILES ---
        BorderPane bottomBar = new BorderPane();
        bottomBar.setPrefHeight(168);
        bottomBar.setMaxHeight(168);
        bottomBar.setPadding(new Insets(4, 22, 4, 22));
        bottomBar.setMaxWidth(Double.MAX_VALUE);
        bottomBar.setStyle("-fx-background-color: linear-gradient(to bottom, rgba(26, 29, 44, 0.94), rgba(16, 17, 26, 0.98)); "
                + "-fx-border-color: #e0af6855; -fx-border-width: 2 0 0 0;");

        HBox leftBottomBox = new HBox(16);
        leftBottomBox.setAlignment(Pos.CENTER_LEFT);
        leftBottomBox.getChildren().addAll(
                CombatArenaComponents.createEnergyOrbNode(player),
                CombatArenaComponents.createDrawPileNode(player, () -> GameDialogs.showDeckViewerDialog(player))
        );
        bottomBar.setLeft(leftBottomBox);

        Pane fanHand = CombatArenaComponents.createFanHandNode(player, isEnemyTurnRunning, onPlayCard);
        fanHand.setDisable(isEnemyTurnRunning);
        BorderPane.setAlignment(fanHand, Pos.CENTER);
        bottomBar.setCenter(fanHand);

        HBox rightControls = new HBox(18);
        rightControls.setAlignment(Pos.CENTER_RIGHT);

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
                "#f87171",
                isEnemyTurnRunning,
                onEndTurn
        );

        rightControls.getChildren().addAll(endTurnNode, bagNode);

        if (player.isHasDodgeBoost() && !player.isUsedDodgeBoost()) {
            VBox dodgeNode = createHudActionTile(
                    "/images/icons/icon_dodge.png",
                    "»",
                    "2X DODGE",
                    "#c084fc",
                    isEnemyTurnRunning,
                    onActivateDodgeBoost
            );
            rightControls.getChildren().add(dodgeNode);
        }

        bottomBar.setRight(rightControls);
        contentPane.setBottom(bottomBar);

        return new CombatViewRefs(heroVisualNode, floatingTextLayer, bannerLabel, enemyVisualMap);
    }

    public static VBox createHudActionTile(String iconPath, String fallbackGlyph, String labelText,
                                           String accentHex, boolean disabled, Runnable onClick) {
        VBox tile = new VBox(5);
        tile.setAlignment(Pos.CENTER);
        tile.setPrefSize(112, 138);
        tile.setMinSize(112, 138);
        tile.setMaxSize(112, 138);
        String baseStyle = "-fx-background-color: radial-gradient(center 50% 45%, radius 75%, #24293e, #141722); "
                + "-fx-border-color: " + accentHex + "; -fx-border-width: 2; "
                + "-fx-border-radius: 12; -fx-background-radius: 12; "
                + "-fx-opacity: " + (disabled ? "0.42" : "1.0") + "; "
                + "-fx-cursor: " + (disabled ? "default" : "hand") + ";";
        String hoverStyle = baseStyle.replace("#24293e", "#323956")
                .replace(accentHex, "#fde047");
        tile.setStyle(baseStyle);
        tile.setEffect(new DropShadow(10, Color.BLACK));

        ImageView iconView = UIUtils.loadImageView(iconPath, 76, 76);
        if (iconView != null) {
            tile.getChildren().add(iconView);
        } else {
            Label glyph = new Label(fallbackGlyph);
            glyph.setStyle("-fx-font-size: 32px; -fx-text-fill: " + accentHex + ";");
            tile.getChildren().add(glyph);
        }

        Label lbl = new Label(labelText);
        lbl.setStyle("-fx-font-size: 10.5px; -fx-font-weight: bold; -fx-text-fill: " + accentHex + ";");
        tile.getChildren().add(lbl);

        if (!disabled) {
            tile.setOnMouseEntered(e -> {
                tile.setStyle(hoverStyle);
                tile.setScaleX(1.05);
                tile.setScaleY(1.05);
            });
            tile.setOnMouseExited(e -> {
                tile.setStyle(baseStyle);
                tile.setScaleX(1.0);
                tile.setScaleY(1.0);
            });
            tile.setOnMouseClicked(e -> onClick.run());
        }
        return tile;
    }
}
