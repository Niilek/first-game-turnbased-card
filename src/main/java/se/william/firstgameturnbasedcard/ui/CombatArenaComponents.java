package se.william.firstgameturnbasedcard.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;
import se.william.firstgameturnbasedcard.SoundManager;
import se.william.firstgameturnbasedcard.model.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.Supplier;

public class CombatArenaComponents {

    public static VBox createEnergyOrbNode(Player player) {
        VBox box = new VBox(5);
        box.setAlignment(Pos.CENTER);

        RadialGradient grad = new RadialGradient(0, 0, 0.35, 0.35, 0.65, true, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#fff3b0")), new Stop(0.6, Color.web("#e0af68")), new Stop(1.0, Color.web("#9a6b26")));
        Circle core = new Circle(34, grad);
        core.setStroke(Color.web("#fff3b0"));
        core.setStrokeWidth(2);
        core.setEffect(new DropShadow(16, Color.web("#e0af68", 0.85)));

        Circle ring = new Circle(41, Color.TRANSPARENT);
        ring.setStroke(Color.web("#e0af68", 0.45));
        ring.setStrokeWidth(1.5);

        Label val = new Label(player.getEnergy() + "/" + player.getBaseEnergy());
        val.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #16161e;");

        StackPane orb = new StackPane(ring, core, val);
        Label cap = new Label("ENERGY");
        cap.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #e0af68; -fx-letter-spacing: 1px;");
        box.getChildren().addAll(orb, cap);
        return box;
    }

    public static VBox createHeroArenaNode(Player player, int currentAct) {
        double spriteHeight = 275;
        double barWidth = 186;

        VBox wrapper = new VBox(4);
        wrapper.setAlignment(Pos.BOTTOM_CENTER);
        wrapper.setMaxHeight(Region.USE_PREF_SIZE);

        StackPane figureStage = new StackPane();
        figureStage.setAlignment(Pos.BOTTOM_CENTER);
        figureStage.setPickOnBounds(false);

        Ellipse groundShadow = new Ellipse(72, 16);
        groundShadow.setFill(Color.rgb(0, 0, 0, 0.58));
        groundShadow.setEffect(new GaussianBlur(11));
        groundShadow.setMouseTransparent(true);
        StackPane.setMargin(groundShadow, new Insets(0, 0, -4, 0));

        Node heroSprite = SpriteLoader.loadHeroSprite(currentAct, spriteHeight);
        heroSprite.setEffect(new DropShadow(14, Color.rgb(0, 0, 0, 0.65)));

        CombatAnimator.startIdleAnimation(heroSprite, currentAct == 1);

        figureStage.getChildren().addAll(groundShadow, heroSprite);
        wrapper.setUserData(heroSprite);

        VBox infoBar = new VBox(5);
        infoBar.setAlignment(Pos.CENTER);
        infoBar.setPadding(new Insets(6, 10, 6, 10));
        infoBar.setMaxWidth(barWidth + 24);
        infoBar.setStyle("-fx-background-color: rgba(16, 18, 28, 0.86); "
                + "-fx-border-color: #7dcfff55; -fx-border-width: 1.2; "
                + "-fx-border-radius: 10; -fx-background-radius: 10;");

        HBox nameRow = new HBox(6);
        nameRow.setAlignment(Pos.CENTER);
        Label nameLbl = new Label(player.getPlayerName());
        nameLbl.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #f8fafc;");

        Label actLbl = new Label("ACT " + currentAct);
        actLbl.setStyle("-fx-font-size: 9.5px; -fx-font-weight: bold; -fx-text-fill: #7dcfff; "
                + "-fx-background-color: #1a1b26; -fx-padding: 1 5; -fx-background-radius: 5;");
        nameRow.getChildren().addAll(nameLbl, actLbl);

        StackPane hpBar = UIUtils.createHpBar(player.getHp(), player.getMaxHealth(), "#9ece6a", barWidth);

        FlowPane defenseRow = new FlowPane(4, 4);
        defenseRow.setAlignment(Pos.CENTER);
        defenseRow.setPrefWrapLength(barWidth + 10);

        HBox dodgeBadge = UIUtils.createCompactIconBadge(
                "/images/icons/icon_dodge.png", "»", player.getEffectiveDodge() + "%", "#9ece6a"
        );
        int sacrificeable = Math.max(0, player.getEffectiveDodge() - player.getBaseDodge());
        Tooltip dodgeTip = new Tooltip(
                "Combat Dodge: " + player.getEffectiveDodge() + "% (Cap: " + player.getMaxDodge() + "%)\n"
                        + "Base Dodge Floor: " + player.getBaseDodge() + "%\n"
                        + "Saved Run Dodge (for Cash-In): " + player.getCurrentDodge() + "%\n"
                        + "Wind Strike Bonus Damage: +" + (sacrificeable / 2)
        );
        dodgeTip.setShowDelay(Duration.millis(150));
        dodgeTip.setStyle("-fx-font-size: 12px; -fx-background-color: #16161e; -fx-text-fill: #f8fafc; -fx-border-color: #9ece6a; -fx-border-width: 1;");
        Tooltip.install(dodgeBadge, dodgeTip);

        defenseRow.getChildren().addAll(
                dodgeBadge,
                UIUtils.createCompactIconBadge("/images/icons/icon_armor.png", "⛨", String.valueOf(player.getArmor()), "#7dcfff"),
                UIUtils.createCompactIconBadge("/images/icons/icon_block.png", "◈", String.valueOf(player.getBlock()), "#7aa2f7")
        );
        if (player.getPoison() > 0) {
            HBox poisonBadge = UIUtils.createCompactIconBadge(
                    "/images/icons/icon_poison.png",
                    "☠",
                    player.getPoison() + "/" + GameBalance.PLAYER_MAX_POISON_STACKS,
                    "#9ece6a"
            );
            poisonBadge.setStyle("-fx-background-color: rgba(20, 42, 24, 0.94); -fx-padding: 2 6; "
                    + "-fx-background-radius: 6; -fx-border-color: #9ece6a; -fx-border-width: 1.3; -fx-border-radius: 6;");
            Tooltip poisonTip = new Tooltip(
                    "Poison (" + player.getPoison() + "/" + GameBalance.PLAYER_MAX_POISON_STACKS + "): Takes " + player.getPoison()
                            + " damage at END TURN (ignores Block & Armor), then decreases by 1."
            );
            poisonTip.setShowDelay(Duration.millis(150));
            poisonTip.setStyle("-fx-font-size: 12px; -fx-background-color: #16161e; -fx-text-fill: #f8fafc; -fx-border-color: #9ece6a; -fx-border-width: 1;");
            Tooltip.install(poisonBadge, poisonTip);
            defenseRow.getChildren().add(poisonBadge);
        }
        if (player.getPoisonResistancePercent() > 0) {
            defenseRow.getChildren().add(
                    UIUtils.createCompactIconBadge("/images/icons/icon_poison_res.png", "🛡☠", player.getPoisonResistancePercent() + "%", "#bb9af7")
            );
        }

        infoBar.getChildren().addAll(nameRow, hpBar, defenseRow);

        List< ActiveBuff > buffs = player.getActiveBuffs();
        if (!buffs.isEmpty() || !player.getUniqueItems().isEmpty()) {
            VBox buffList = new VBox(2);
            buffList.setAlignment(Pos.CENTER);
            for (ItemType unique : player.getUniqueItems()) {
                Label uLbl = new Label("★ " + unique.getItemName() + " (+" + unique.getEffectPower() + ")");
                uLbl.setStyle("-fx-font-size: 10.5px; -fx-text-fill: #e0af68; -fx-font-weight: bold;");
                buffList.getChildren().add(uLbl);
            }
            for (ActiveBuff buff : buffs) {
                Label bLbl = new Label("+" + buff.getPower() + " " + buff.getType() + " (" + buff.getTurnsRemaining() + "t)");
                bLbl.setStyle("-fx-font-size: 10.5px; -fx-text-fill: #7dcfff;");
                buffList.getChildren().add(bLbl);
            }
            infoBar.getChildren().add(buffList);
        }

        wrapper.getChildren().addAll(figureStage, infoBar);
        return wrapper;
    }

    public static VBox createEnemyArenaNode(Enemy enemy, boolean isBoss, Enemy selectedTarget,
                                            Map<Enemy, Integer> enemyMaxHpMap, boolean isEnemyTurnRunning,
                                            Consumer<Enemy> onSelectTarget) {
        return EnemyArenaNode.create(enemy, selectedTarget, enemyMaxHpMap, isEnemyTurnRunning, onSelectTarget);
    }

    public static Pane createFanHandNode(Player player, boolean isEnemyTurnRunning, IntConsumer onPlayCard) {
        Pane handPane = new Pane();
        handPane.setPrefHeight(165);
        handPane.setPickOnBounds(false);

        List<CardType> hand = player.getHand();
        int count = hand.size();
        if (count == 0) return handPane;

        double cardWidth = 128;
        double baseScale = 0.90;
        double maxSpan = 560.0;
        double spacing = count == 1 ? 0 : Math.min(104.0, (maxSpan - cardWidth) / (count - 1));
        double totalWidth = (count - 1) * spacing + cardWidth;
        double mid = (count - 1) / 2.0;

        handPane.setPrefWidth(totalWidth);
        handPane.setMinWidth(totalWidth);
        handPane.setMaxWidth(totalWidth);

        List<CardView> cardNodes = new ArrayList<>();
        double[] baseAngles = new double[count];
        double[] baseYs = new double[count];

        for (int i = 0; i < count; i++) {
            CardType card = hand.get(i);
            CardView cardNode = new CardView(card, player.canAfford(card));

            double offsetFromCenter = i - mid;
            double angle = offsetFromCenter * Math.min(4.2, 22.0 / Math.max(1, count));
            double arcY = -12 + Math.abs(offsetFromCenter) * Math.min(3.2, 15.0 / Math.max(1, count));

            baseAngles[i] = angle;
            baseYs[i] = arcY;

            cardNode.setLayoutX(i * spacing);
            cardNode.setLayoutY(arcY);
            cardNode.setRotate(angle);
            cardNode.setScaleX(baseScale);
            cardNode.setScaleY(baseScale);
            cardNodes.add(cardNode);
        }

        handPane.getChildren().addAll(cardNodes);

        for (int i = 0; i < count; i++) {
            final int index = i;
            final CardView cardNode = cardNodes.get(i);

            cardNode.setOnMouseEntered(e -> {
                if (!isEnemyTurnRunning) {
                    SoundManager.play(SoundManager.SoundEffect.CARD_HOVER);
                    cardNode.toFront();
                    cardNode.setRotate(0);
                    cardNode.setLayoutY(-52);
                    cardNode.setScaleX(1.12);
                    cardNode.setScaleY(1.12);
                }
            });
            cardNode.setOnMouseExited(e -> {
                handPane.getChildren().setAll(cardNodes);
                cardNode.setRotate(baseAngles[index]);
                cardNode.setLayoutY(baseYs[index]);
                cardNode.setScaleX(baseScale);
                cardNode.setScaleY(baseScale);
            });
            cardNode.setOnMouseClicked(e -> {
                if (!isEnemyTurnRunning) {
                    onPlayCard.accept(index);
                }
            });
        }
        return handPane;
    }
    public static VBox createDrawPileNode(Player player, Runnable onShowDeckViewer) {
        int remaining = player.getDeck().getCombatDeck().size();
        int total = player.getDeck().getPlayerDeck().size();

        double cardW = 84;
        double cardH = 114;

        StackPane pileStack = new StackPane();
        pileStack.setPrefSize(cardW + 14, cardH + 10);
        pileStack.setMaxSize(cardW + 14, cardH + 10);
        pileStack.setStyle("-fx-cursor: hand;");

        if (remaining >= 5) {
            Node bottomCard = createCardLayer(cardW, cardH);
            bottomCard.setTranslateX(-5);
            bottomCard.setTranslateY(3);
            bottomCard.setRotate(-5);
            pileStack.getChildren().add(bottomCard);
        }
        if (remaining >= 2) {
            Node middleCard = createCardLayer(cardW, cardH);
            middleCard.setTranslateX(4);
            middleCard.setTranslateY(2);
            middleCard.setRotate(3.5);
            pileStack.getChildren().add(middleCard);
        }
        Node topCard = createCardLayer(cardW, cardH);
        if (remaining == 0) {
            topCard.setOpacity(0.30);
        }
        pileStack.getChildren().add(topCard);

        pileStack.setOnMouseEntered(e -> {
            SoundManager.play(SoundManager.SoundEffect.CARD_HOVER);
            pileStack.setScaleX(1.07);
            pileStack.setScaleY(1.07);
        });
        pileStack.setOnMouseExited(e -> {
            pileStack.setScaleX(1.0);
            pileStack.setScaleY(1.0);
        });
        pileStack.setOnMouseClicked(e -> onShowDeckViewer.run());

        Label deckLbl = new Label("DECK " + remaining + "/" + total);
        deckLbl.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #e0af68; -fx-letter-spacing: 0.5px;");
        VBox wrap = new VBox(5, pileStack, deckLbl);
        wrap.setAlignment(Pos.CENTER);
        return wrap;
    }

    private static Node createCardLayer(double cardW, double cardH) {
        ImageView iv = UIUtils.loadImageView("/images/cards/card_back.png", cardW, cardH);
        if (iv != null) {
            iv.setPreserveRatio(false);
            iv.setFitWidth(cardW);
            iv.setFitHeight(cardH);

            Rectangle clip = new Rectangle(cardW, cardH);
            clip.setArcWidth(14);
            clip.setArcHeight(14);
            iv.setClip(clip);
            iv.setEffect(new DropShadow(10, Color.BLACK));
            return iv;
        }
        Region fallback = new Region();
        fallback.setPrefSize(cardW, cardH);
        fallback.setMaxSize(cardW, cardH);
        fallback.setStyle("-fx-background-color: #1f2335; -fx-border-color: #e0af68; -fx-border-width: 1.5; -fx-border-radius: 8; -fx-background-radius: 8;");
        return fallback;
    }
}