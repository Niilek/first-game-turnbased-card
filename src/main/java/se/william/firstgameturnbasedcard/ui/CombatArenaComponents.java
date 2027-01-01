package se.william.firstgameturnbasedcard.ui;

import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.CacheHint;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.*;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;
import se.william.firstgameturnbasedcard.SoundManager;
import se.william.firstgameturnbasedcard.model.*;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

import static se.william.firstgameturnbasedcard.ui.CombatAnimator.activeHideTimer;

public class CombatArenaComponents {

    public static VBox createEnergyOrbNode(Player player) {
        int current = Math.max(0, player.getEnergy());
        int max = Math.max(1, player.getMaxEnergy());
        double fillRatio = Math.min(1.0, (double) current / max);
        boolean hasEnergy = current > 0;

        VBox box = new VBox(5);
        box.setAlignment(Pos.CENTER);

        double outerR = 38; // 76x76 px — matchar END TURN / ITEMS yttre ring exakt
        double innerR = 33; // 66x66 px — matchar innerringen exakt
        double diameter = innerR * 2;

        // 1. Yttre dekorring (matchar END TURN & ITEMS)
        Circle outerRing = new Circle(outerR);
        outerRing.setFill(Color.TRANSPARENT);
        outerRing.setStroke(hasEnergy ? Color.web("#fde047", 0.45) : Color.web("#94a3b8", 0.22));
        outerRing.setStrokeWidth(1.4);

        // 2. Mörk glasbotten inuti kristallkulan
        Circle glassBase = new Circle(innerR);
        glassBase.setFill(new RadialGradient(
                0, 0, 0.35, 0.30, 0.85, true, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#2a2218", 0.88)),
                new Stop(0.7, Color.web("#141118", 0.92)),
                new Stop(1.0, Color.web("#090b12", 0.96))
        ));

        // 3. Levande gyllene energivätska som stiger/sjunker med aktuell energi
        Pane liquidLayer = new Pane();
        liquidLayer.setPrefSize(diameter, diameter);
        liquidLayer.setMinSize(diameter, diameter);
        liquidLayer.setMaxSize(diameter, diameter);
        liquidLayer.setClip(new Circle(innerR, innerR, innerR - 1));

        double liquidHeight = diameter * fillRatio;
        Rectangle liquidFill = new Rectangle(0, diameter - liquidHeight, diameter, liquidHeight);
        liquidFill.setFill(new LinearGradient(
                0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#fef08a", 0.95)),
                new Stop(0.28, Color.web("#facc15", 0.92)),
                new Stop(0.75, Color.web("#d97706", 0.94)),
                new Stop(1.0, Color.web("#78350f", 0.98))
        ));
        liquidLayer.getChildren().add(liquidFill);

        // Ljus vågkant / yta på vätskan när kulan är delvis fylld
        if (fillRatio > 0.05 && fillRatio < 0.96) {
            Ellipse meniscus = new Ellipse(innerR, diameter - liquidHeight, innerR * 0.92, 4.2);
            meniscus.setFill(Color.web("#fef9c3", 0.65));
            meniscus.setEffect(new GaussianBlur(2.0));
            liquidLayer.getChildren().add(meniscus);
        }

        // Små stigande gyllene energibubblor inuti glaskulan (utan CPU-tung GaussianBlur)
        if (hasEnergy) {
            double[][] bubbleSpecs = {
                    {innerR - 11, diameter - 10, 2.6, 2.2},
                    {innerR + 8,  diameter - 14, 2.1, 2.8},
                    {innerR - 3,  diameter - 8,  3.0, 2.5},
                    {innerR + 13, diameter - 18, 1.8, 3.1},
                    {innerR - 15, diameter - 20, 1.9, 2.6}
            };
            for (int i = 0; i < bubbleSpecs.length; i++) {
                double[] spec = bubbleSpecs[i];
                Circle bubble = new Circle(spec[0], spec[1], spec[2]);
                bubble.setFill(Color.web("#fef9c3", 0.78));
                liquidLayer.getChildren().add(bubble);

                double riseDist = Math.max(14, liquidHeight * 0.72);
                TranslateTransition rise = new TranslateTransition(Duration.seconds(spec[3]), bubble);
                rise.setFromY(0);
                rise.setToY(-riseDist);
                rise.setDelay(Duration.seconds(i * 0.42));
                rise.setCycleCount(Animation.INDEFINITE);

                FadeTransition fade = new FadeTransition(Duration.seconds(spec[3]), bubble);
                fade.setFromValue(0.85);
                fade.setToValue(0.0);
                fade.setDelay(Duration.seconds(i * 0.42));
                fade.setCycleCount(Animation.INDEFINITE);

                rise.play();
                fade.play();
                CombatAnimator.registerIdleAnimation(rise);
                CombatAnimator.registerIdleAnimation(fade);
            }
        }

        // 4. Inre kristallglöd & glasreflexer
        Circle innerGlow = new Circle(innerR);
        innerGlow.setFill(new RadialGradient(
                0, 0, 0.5, 0.55, 0.75, true, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#fef08a", hasEnergy ? 0.35 : 0.0)),
                new Stop(0.65, Color.web("#f59e0b", hasEnergy ? 0.14 : 0.0)),
                new Stop(1.0, Color.rgb(0, 0, 0, 0.48))
        ));

        Ellipse mainHighlight = new Ellipse(11, 6);
        mainHighlight.setFill(Color.rgb(255, 255, 255, 0.58));
        mainHighlight.setRotate(-32);
        mainHighlight.setTranslateX(-12);
        mainHighlight.setTranslateY(-14);
        mainHighlight.setEffect(new GaussianBlur(1.2));

        Circle sparkDot = new Circle(2.4, Color.rgb(255, 255, 255, 0.85));
        sparkDot.setTranslateX(-18);
        sparkDot.setTranslateY(-6);

        Ellipse bottomRimHighlight = new Ellipse(14, 4);
        bottomRimHighlight.setFill(Color.web("#fde047", hasEnergy ? 0.36 : 0.10));
        bottomRimHighlight.setTranslateY(21);
        bottomRimHighlight.setEffect(new GaussianBlur(2.5));

        Circle crystalRim = new Circle(innerR);
        crystalRim.setFill(Color.TRANSPARENT);
        crystalRim.setStroke(hasEnergy ? Color.web("#fde047", 0.92) : Color.web("#64748b", 0.65));
        crystalRim.setStrokeWidth(2.2);

        DropShadow orbGlow = hasEnergy
                ? new DropShadow(18, Color.web("#f59e0b", 0.75))
                : new DropShadow(10, Color.BLACK);
        if (hasEnergy) orbGlow.setSpread(0.18);
        crystalRim.setEffect(orbGlow);

        // 5. Tydlig energisiffra med mörk kontrastskugga
        Label val = new Label(current + "/" + max);
        val.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; "
                + "-fx-text-fill: " + (hasEnergy ? "#ffffff" : "#94a3b8") + ";");
        DropShadow textOutline = new DropShadow(4, Color.rgb(10, 8, 4, 0.95));
        textOutline.setSpread(0.55);
        val.setEffect(textOutline);

        StackPane orb = new StackPane(
                outerRing,
                glassBase,
                liquidLayer,
                innerGlow,
                mainHighlight,
                sparkDot,
                bottomRimHighlight,
                crystalRim,
                val
        );

        Label lbl = new Label("ENERGY");
        lbl.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #fde047; -fx-letter-spacing: 0.6px;");
        lbl.setEffect(new DropShadow(6, Color.BLACK));

        box.getChildren().addAll(orb, lbl);
        UIUtils.attachRichTooltip(
                box,
                "Action Energy (" + current + "/" + max + ")",
                "COMBAT RESOURCE",
                "Spent to play cards from your hand.\nRefills completely at the start of every turn.",
                "#fde047"
        );
        return box;
    }
    public static VBox createHeroArenaNode(Player player, int currentAct) {
        return createHeroArenaNode(player, currentAct, List.of());
    }
    private static StackPane createHeroHpAndBlockBar(Player player, double width) {
        double height = 22;
        int hp = Math.max(0, player.getHp());
        int maxHp = Math.max(1, player.getMaxHealth());
        int block = Math.max(0, player.getBlock());
        double hpRatio = Math.min(1.0, (double) hp / maxHp);

        StackPane bar = new StackPane();
        bar.setPrefSize(width, height);
        bar.setMinSize(width, height);
        bar.setMaxSize(width, height);

        String borderHex = block > 0 ? "#7aa2f7" : "#9ece6a88";
        bar.setStyle("-fx-background-color: rgba(10, 13, 22, 0.92); "
                + "-fx-border-color: " + borderHex + "; -fx-border-width: " + (block > 0 ? "1.6" : "1.2") + "; "
                + "-fx-border-radius: 7; -fx-background-radius: 7;");
        if (block > 0) {
            DropShadow shieldGlow = new DropShadow(10, Color.web("#7aa2f7", 0.65));
            shieldGlow.setSpread(0.15);
            bar.setEffect(shieldGlow);
        }

        Pane fills = new Pane();
        fills.setPrefSize(width - 2, height - 2);
        fills.setMaxSize(width - 2, height - 2);
        Rectangle clip = new Rectangle(width - 2, height - 2);
        clip.setArcWidth(12);
        clip.setArcHeight(12);
        fills.setClip(clip);

        // Grön HP-fyllning
        Rectangle hpFill = new Rectangle(0, 0, (width - 2) * hpRatio, height - 2);
        hpFill.setFill(new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#9ece6a")),
                new Stop(1.0, Color.web("#4d7c2b"))));
        fills.getChildren().add(hpFill);

        // Blå Block-överlagring från höger
        if (block > 0) {
            double blockRatio = Math.min(1.0, (double) block / maxHp);
            double blockW = Math.max(38, (width - 2) * blockRatio);
            Rectangle blockOverlay = new Rectangle((width - 2) - blockW, 0, blockW, height - 2);
            blockOverlay.setFill(new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                    new Stop(0.0, Color.web("#7aa2f7", 0.78)),
                    new Stop(1.0, Color.web("#1d4ed8", 0.85))));
            fills.getChildren().add(blockOverlay);
        }

        // Skarp gemensam textstil & kontur
        // Skarp gemensam textstil & kontur (samma som i bottenpanelen)
        String sharedTextStyle = "-fx-font-family: 'Segoe UI', 'Inter', 'Helvetica Neue', Arial, sans-serif; "
                + "-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #ffffff;";
        DropShadow crispOutline = new DropShadow(5, Color.rgb(4, 6, 12, 0.98));
        crispOutline.setSpread(0.5);

        // Centrerad HP-text
        Label hpLbl = new Label(hp + "/" + maxHp + " HP");
        hpLbl.setStyle(sharedTextStyle);
        hpLbl.setEffect(crispOutline);
        StackPane.setAlignment(hpLbl, Pos.CENTER);

        bar.getChildren().addAll(fills, hpLbl);

        // Sköldikon + "+Block" dikt an i högerkanten (fast bredd 44px så ikonen aldrig flyttar sig)
        if (block > 0) {
            HBox blockTag = new HBox(3);
            blockTag.setAlignment(Pos.CENTER_LEFT);
            blockTag.setPrefWidth(44);
            blockTag.setMinWidth(44);
            blockTag.setMaxWidth(44);
            StackPane.setAlignment(blockTag, Pos.CENTER_RIGHT);
            StackPane.setMargin(blockTag, new Insets(0, 5, 0, 0));

            Node shieldIcon = UIUtils.loadImageView("/images/icons/icon_block.png", 16, 16);
            if (shieldIcon != null) {
                shieldIcon.setEffect(crispOutline);
                blockTag.getChildren().add(shieldIcon);
            }
            Label blkLbl = new Label("+" + block);
            blkLbl.setStyle("-fx-font-family: 'Segoe UI', 'Inter', 'Helvetica Neue', Arial, sans-serif; "
                    + "-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #bfdbfe;");
            blkLbl.setEffect(crispOutline);
            blockTag.getChildren().add(blkLbl);

            bar.getChildren().add(blockTag);
        }

        int baseBlockFloor = player.getPermanentTurnStartBlock();
        String sub = "BLOCK: " + block + (baseBlockFloor > 0 ? "  •  BASE FLOOR: " + baseBlockFloor : "");
        UIUtils.attachRichTooltip(
                bar,
                "Health: " + hp + "/" + maxHp + (block > 0 ? "  (+" + block + " Block)" : ""),
                sub,
                "Block absorbs incoming damage after it's reduced by armor, then resets to your base block floor.",
                block > 0 ? "#7aa2f7" : "#9ece6a"
        );
        return bar;
    }

    public static VBox createHeroArenaNode(Player player, int currentAct, List<Enemy> enemies) {
        double barWidth = 196;

        VBox wrapper = new VBox(4);
        wrapper.setAlignment(Pos.BOTTOM_CENTER);
        wrapper.setMaxHeight(Region.USE_PREF_SIZE);

        // 1. HJÄLTE-SPRITE + MARKSKUGGA
        StackPane figureStage = new StackPane();
        figureStage.setAlignment(Pos.BOTTOM_CENTER);
        figureStage.setPickOnBounds(false);
        figureStage.setPrefSize(240, 200);
        figureStage.setMinSize(240, 200);
        figureStage.setMaxSize(240, 200);

        Ellipse groundShadow = new Ellipse(74, 15);
        groundShadow.setFill(Color.rgb(0, 0, 0, 0.58));
        groundShadow.setEffect(new GaussianBlur(11));
        groundShadow.setMouseTransparent(true);
        StackPane.setMargin(groundShadow, new Insets(0, 0, -14, 0));

        Node heroSprite = SpriteLoader.loadHeroSprite(player.getPlayerClass(), currentAct, 195);
        CombatAnimator.registerCurrentHeroSprite(heroSprite);
        Color heroRimColor = UIUtils.getBiomeRimLightColor(Biome.getStandardBiomeForAct(currentAct));
        heroSprite.setEffect(UIUtils.createSpriteOutlineEffect(heroRimColor, 9, 0.08, 1.2, 0.12));
        StackPane.setMargin(heroSprite, new Insets(0, 0, -24, 0));

        CombatAnimator.startIdleAnimation(heroSprite, currentAct == 1);
        CombatAnimator.startShadowPulseAnimation(groundShadow);

        figureStage.getChildren().addAll(groundShadow, heroSprite);
        wrapper.setUserData(heroSprite);

        // 2. KOMPAKT FOTPLATTA (Combo-cirklar + Klassbonus | HP/Block-bar)
        VBox statsFooter = new VBox(4);
        statsFooter.setAlignment(Pos.CENTER);
        statsFooter.setPadding(new Insets(5, 7, 5, 7));
        statsFooter.setMaxWidth(Region.USE_PREF_SIZE);
        statsFooter.setStyle(UIUtils.getTranslucentPanelCss("#9ece6a73", 1.2, 9));

        HBox topResourceRow = createHeroComboPointsRow(player, enemies);
        if (topResourceRow != null) {
            statsFooter.getChildren().add(topResourceRow);
        }
        StackPane hpAndBlockBar = createHeroHpAndBlockBar(player, barWidth);
        statsFooter.getChildren().add(hpAndBlockBar);

        // 3. STATUSKOLUMN TILL HÖGER UTANFÖR FOTPLATTAN (Poison stacks nerifrån och upp)
        VBox statusStackCol = new VBox(4);
        statusStackCol.setAlignment(Pos.BOTTOM_LEFT);
        statusStackCol.setMaxHeight(Region.USE_PREF_SIZE);

        if (player.getPoison() > 0) {
            HBox poisonSideBadge = createSidePercentBadge(
                    "/images/icons/icon_poison.png",
                    "☠",
                    player.getPoison() + "/" + GameBalance.PLAYER_MAX_POISON_STACKS,
                    "#9ece6a"
            );
            poisonSideBadge.setStyle("-fx-background-color: rgba(20, 42, 24, 0.85); "
                    + "-fx-background-radius: 8; "
                    + "-fx-border-color: #9ece6a; "
                    + "-fx-border-width: 1.3; "
                    + "-fx-border-radius: 8;");
            UIUtils.attachRichTooltip(
                    poisonSideBadge,
                    "Poison: " + player.getPoison() + " / " + GameBalance.PLAYER_MAX_POISON_STACKS,
                    "TRUE DAMAGE OVER TIME",
                    "Takes " + player.getPoison() + " damage at END TURN (ignores Block & Armor), then decreases by 1.",
                    "#9ece6a"
            );
            statusStackCol.getChildren().add(poisonSideBadge);
        }

        StackPane footerAnchor = new StackPane();
        footerAnchor.setPickOnBounds(false);
        footerAnchor.setViewOrder(-1.0);
        footerAnchor.setMaxWidth(Region.USE_PREF_SIZE);

        if (!statusStackCol.getChildren().isEmpty()) {
            statusStackCol.setManaged(false);
            statusStackCol.setLayoutX(barWidth + 20);
            statusStackCol.layoutBoundsProperty().addListener((_, _, b) -> {
                double footerH = statsFooter.getHeight() > 0 ? statsFooter.getHeight() : 48.0;
                statusStackCol.setLayoutY(footerH - b.getHeight());
            });
            statsFooter.heightProperty().addListener((_, _, h) -> {
                double colH = statusStackCol.getLayoutBounds().getHeight();
                statusStackCol.setLayoutY(h.doubleValue() - colH);
            });
            footerAnchor.getChildren().addAll(statsFooter, statusStackCol);
        } else {
            footerAnchor.getChildren().add(statsFooter);
        }

        VBox.setMargin(figureStage, new Insets(0, 0, -6, 0));
        wrapper.getChildren().addAll(figureStage, footerAnchor);
        return wrapper;
    }


    public static VBox createEnemyArenaNode(Enemy enemy, boolean isBoss, Enemy selectedTarget,
                                            Map<Enemy, Integer> enemyMaxHpMap, boolean isEnemyTurnRunning,
                                            Consumer<Enemy> onSelectTarget) {
        return EnemyArenaNode.create(enemy, isBoss, selectedTarget, enemyMaxHpMap, isEnemyTurnRunning, 0, 0, 0, false, onSelectTarget);
    }

    public static Pane createFanHandNode(Player player, boolean isEnemyTurnRunning, IntConsumer onPlayCard) {
        return createFanHandNode(player, null, isEnemyTurnRunning, onPlayCard);
    }

    public static Pane createFanHandNode(Player player, Enemy selectedTarget, boolean isEnemyTurnRunning, IntConsumer onPlayCard) {
        Pane handPane = new Pane();
        handPane.setPrefHeight(165);
        handPane.setPickOnBounds(false);

        List<CardType> hand = player.getHand();
        int count = hand.size();
        if (count == 0) return handPane;

        double cardWidth = 128;
        double cardHeight = 178;
        double baseScale = 0.96;
        double maxSpan = 560.0;
        double spacing = count == 1 ? 0 : Math.min(104.0, (maxSpan - cardWidth) / (count - 1));
        double totalWidth = (count - 1) * spacing + cardWidth;
        double mid = (count - 1) / 2.0;

        handPane.setPrefWidth(totalWidth);
        handPane.setMinWidth(totalWidth);
        handPane.setMaxWidth(totalWidth);

        for (int i = 0; i < count; i++) {
            final int index = i;
            CardType card = hand.get(i);
            boolean canAfford = player.canAfford(card) && !isEnemyTurnRunning;

            int cardBonusDmg = player.getPermanentBonusDamage();
            if (card.isPoisonJabChainCard() && selectedTarget != null && selectedTarget.isAlive()) {
                int maxHybrid = switch (card) {
                    case POISON_JAB_1 -> 2;
                    case POISON_JAB_2 -> 3;
                    default -> 4;
                };
                cardBonusDmg += Math.min(maxHybrid, selectedTarget.getPoison() / 2);
            }

            CardView cardNode = new CardView(card, canAfford, player.hasUsedArmorCardThisBattle(), cardBonusDmg);
            cardNode.setMouseTransparent(true);
            cardNode.setCache(true);
            cardNode.setCacheHint(CacheHint.SPEED);

            double offsetFromCenter = i - mid;
            double angle = offsetFromCenter * Math.min(4.2, 22.0 / Math.max(1, count));
            double arcY = -12 + Math.abs(offsetFromCenter) * Math.min(3.2, 15.0 / Math.max(1, count));
            double baseX = i * spacing;

            cardNode.setLayoutX(baseX);
            cardNode.setLayoutY(arcY);
            cardNode.setRotate(angle);
            cardNode.setScaleX(baseScale);
            cardNode.setScaleY(baseScale);
            cardNode.setViewOrder(count - i);

            Region hitZone = new Region();
            hitZone.setPrefSize(cardWidth, cardHeight);
            hitZone.setLayoutX(baseX);
            hitZone.setLayoutY(arcY);
            hitZone.setRotate(angle);
            hitZone.setScaleX(baseScale);
            hitZone.setScaleY(baseScale);
            hitZone.setViewOrder(-(count + i));
            hitZone.setStyle("-fx-background-color: transparent; -fx-cursor: hand;");

            hitZone.setOnMouseEntered(_ -> {
                if (!isEnemyTurnRunning) {
                    SoundManager.play(SoundManager.SoundEffect.CARD_HOVER);
                    cardNode.setViewOrder(-50);
                    cardNode.setRotate(0);
                    cardNode.setLayoutY(-52);
                    cardNode.setScaleX(1.12);
                    cardNode.setScaleY(1.12);
                }
            });
            hitZone.setOnMouseExited(_ -> {
                cardNode.setViewOrder(count - index);
                cardNode.setRotate(angle);
                cardNode.setLayoutY(arcY);
                cardNode.setScaleX(baseScale);
                cardNode.setScaleY(baseScale);
            });
            hitZone.setOnMouseClicked(e -> {
                if (e.getButton() == javafx.scene.input.MouseButton.SECONDARY) {
                    e.consume();
                    CardDetailPopup.show(hitZone, card, player, selectedTarget);
                } else if (e.getButton() == javafx.scene.input.MouseButton.PRIMARY && !isEnemyTurnRunning) {
                    onPlayCard.accept(index);
                }
            });
            handPane.getChildren().addAll(cardNode, hitZone);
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
            iv.setCache(true);
            iv.setCacheHint(CacheHint.QUALITY);
            return iv;
        }
        Region fallback = new Region();
        fallback.setPrefSize(cardW, cardH);
        fallback.setMaxSize(cardW, cardH);
        fallback.setStyle("-fx-background-color: #1f2335; -fx-border-color: #e0af68; -fx-border-width: 1.5; -fx-border-radius: 8; -fx-background-radius: 8;");
        return fallback;
    }
    public static void cancelHeroHideTimer() {
        if (activeHideTimer != null) {
            activeHideTimer.stop();
            activeHideTimer = null;
        }
    }
private static HBox createHeroComboPointsRow(Player player, List<Enemy> enemies) {
    PlayerClass pClass = player.getPlayerClass();
    boolean showWind = pClass == PlayerClass.PHANTOM_DANCER || player.getWindCharges() > 0;
    boolean showVenom = pClass == PlayerClass.VENOMANCER || player.getVenomCharges() > 0;
    boolean showVanguard = pClass == PlayerClass.IRON_VANGUARD;

    if (!showWind && !showVenom && !showVanguard) return null;

    HBox container = new HBox(6);
    container.setAlignment(Pos.CENTER_LEFT);
    container.setPrefWidth(196);
    container.setMinWidth(196);
    container.setMaxWidth(196);
    container.setPadding(new Insets(1, 5, 2, 4));

    DropShadow crispShadow = new DropShadow(5, Color.rgb(4, 6, 12, 0.98));
    crispShadow.setSpread(0.5);

    Region spacer = new Region();
    HBox.setHgrow(spacer, Priority.ALWAYS);

    if (showVenom) {
        int current = player.getVenomCharges();
        int max = 6;
        HBox venomGroup = createComboCirclesGroup(
                "/images/icons/icon_poison.png", "☠", current, max, "#9ece6a"
        );
        UIUtils.attachRichTooltip(
                venomGroup,
                "Venom Charges (" + current + "/" + max + ")",
                "CLASS RESOURCE • +" + GameBalance.CRIT_PER_VENOM_CHARGE + "% CRIT EACH",
                "Grants +" + GameBalance.CRIT_PER_VENOM_CHARGE + "% Crit per charge. Consumed on direct hits to apply bonus Poison (2 on Crit).",
                "#9ece6a"
        );
        container.getChildren().addAll(venomGroup, spacer);

        if (enemies != null) {
            int totalBoardPoison = enemies.stream()
                    .filter(e -> e != null && e.isAlive())
                    .mapToInt(Enemy::getPoison)
                    .sum();
            int maxSiphon = GameBalance.VENOMANCER_TOXIC_SIPHON_MAX_BLOCK;
            int siphonBlock = Math.min(maxSiphon, totalBoardPoison / 2);
            if (siphonBlock > 0) {
                HBox siphonInline = new HBox(3);
                siphonInline.setAlignment(Pos.CENTER_LEFT);
                siphonInline.setPrefWidth(44);
                siphonInline.setMinWidth(44);
                siphonInline.setMaxWidth(44);
                Node shieldIcon = UIUtils.loadImageView("/images/icons/icon_block.png", 17, 17);
                if (shieldIcon != null) {
                    shieldIcon.setEffect(crispShadow);
                    siphonInline.getChildren().add(shieldIcon);
                }
                Label siphonLbl = new Label("+" + siphonBlock);
                siphonLbl.setStyle("-fx-font-family: 'Segoe UI', 'Inter', 'Helvetica Neue', Arial, sans-serif; -fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #7aa2f7;");
                siphonLbl.setEffect(crispShadow);
                siphonInline.getChildren().add(siphonLbl);

                int nextThreshold = (siphonBlock < maxSiphon) ? ((siphonBlock + 1) * 2) : (maxSiphon * 2);
                String nextInfo = (siphonBlock < maxSiphon)
                        ? "\nNext tier: +" + (siphonBlock + 1) + " Block at " + nextThreshold + " total Poison."
                        : "\nMaximum Siphon cap (+" + maxSiphon + " Block) reached!";
                UIUtils.attachRichTooltip(
                        siphonInline,
                        "Toxic Siphon (+" + siphonBlock + " Block)",
                        "END OF TURN PASSIVE • " + totalBoardPoison + " BOARD POISON",
                        "Grants +1 Block per 2 active Poison stacks across all enemies when you end your turn (max +" + maxSiphon + ")." + nextInfo,
                        "#7aa2f7"
                );
                container.getChildren().add(siphonInline);
            }
        }
    } else if (showWind) {
        int current = player.getWindCharges();
        int max = Player.MAX_WIND_CHARGES;
        HBox windGroup = createComboCirclesGroup(
                "/images/icons/wind_swirl.png", "🌪", current, max, "#bb9af7"
        );
        UIUtils.attachRichTooltip(
                windGroup,
                "Wind Charges (" + current + "/" + max + ")",
                "CLASS RESOURCE",
                "Built by attacks & Wind cards. Consumed by Wind Strike (max " + GameBalance.WIND_STRIKE_T1_MAX_CHARGES
                        + ") and Gale Tempest (max " + GameBalance.WIND_STRIKE_T2_MAX_CHARGES + ").",
                "#bb9af7"
        );

        int earnedDodge = player.getEarnedCombatDodge();
        int t1Steps = Math.min(earnedDodge, GameBalance.WIND_STRIKE_T1_MAX_CONSUME) / GameBalance.WIND_STRIKE_DODGE_PER_BONUS;
        int t2Steps = Math.min(earnedDodge, GameBalance.WIND_STRIKE_T2_MAX_CONSUME) / GameBalance.WIND_STRIKE_DODGE_PER_BONUS;

        int t1Weaken = Math.min(GameBalance.WIND_STRIKE_T1_MAX_WEAKEN_PCT,
                GameBalance.WIND_STRIKE_LOW_WEAKEN_PCT + (t1Steps * GameBalance.WIND_STRIKE_WEAKEN_PER_STEP));
        int t2Weaken = Math.min(GameBalance.WIND_STRIKE_T2_MAX_WEAKEN_PCT,
                GameBalance.WIND_STRIKE_MID_WEAKEN_PCT + (t2Steps * GameBalance.WIND_STRIKE_WEAKEN_PER_STEP));

        // StackPane: ikonen i bakgrunden och "12/18%" centrerat ovanpå
        StackPane weakenBadge = new StackPane();
        weakenBadge.setAlignment(Pos.CENTER);
        weakenBadge.setMinWidth(Region.USE_PREF_SIZE);
        weakenBadge.setStyle("-fx-cursor: hand;");

        Node weakenIcon = UIUtils.loadImageView("/images/icons/icon_weaken.png", 26, 26);
        if (weakenIcon != null) {
            weakenIcon.setOpacity(1.0);
            weakenIcon.setTranslateX(-30); // Justera finlir i sidled (t.ex. 1 till 3 px)
            weakenIcon.setTranslateY(0);
            weakenIcon.setEffect(crispShadow);
            weakenBadge.getChildren().add(weakenIcon);
        }

        Label weakenLbl = new Label(t1Weaken + "/" + t2Weaken + "%");
        weakenLbl.setMinWidth(Region.USE_PREF_SIZE);
        weakenLbl.setStyle("-fx-font-family: 'Segoe UI', 'Inter', 'Helvetica Neue', Arial, sans-serif; "
                + "-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #ff9e64;");
        DropShadow strongOutline = new DropShadow(4, Color.rgb(4, 6, 12, 1.0));
        strongOutline.setSpread(0.75);
        weakenLbl.setEffect(strongOutline);
        weakenBadge.getChildren().add(weakenLbl);

        UIUtils.attachRichTooltip(
                weakenBadge,
                "Wind Finisher Weaken: " + t1Weaken + "% (T1) / " + t2Weaken + "% (T2)",
                "EARNED COMBAT DODGE: +" + earnedDodge + "%",
                "Consumes up to " + GameBalance.WIND_STRIKE_T1_MAX_CONSUME + "% (T1) or "
                        + GameBalance.WIND_STRIKE_T2_MAX_CONSUME + "% (T2) Combat Dodge to boost Weaken.\n"
                        + "• Wind Strike (T1): " + t1Weaken + "% Weaken\n"
                        + "• Gale Tempest (T2): " + t2Weaken + "% Weaken",
                "#38bdf8"
        );

        Region leftSpacer = new Region();
        HBox.setHgrow(leftSpacer, Priority.ALWAYS);
        Region rightSpacer = new Region();
        HBox.setHgrow(rightSpacer, Priority.ALWAYS);

        container.getChildren().addAll(leftSpacer, windGroup, rightSpacer, weakenBadge);
    }


    else if (showVanguard) {
        int activeBlock = player.getBlock();
        int tierUnlocked = (activeBlock >= GameBalance.SHIELD_BASH_HIGH_BLOCK_THRESHOLD) ? 3
                : (activeBlock >= GameBalance.SHIELD_BASH_MID_BLOCK_THRESHOLD ? 2
                : (activeBlock > 0 ? 1 : 0));

        String accentHex = (tierUnlocked == 3) ? "#fde047" : "#7dcfff";

        HBox leftTag = new HBox(5);
        leftTag.setAlignment(Pos.CENTER_LEFT);
        Node shieldIcon = UIUtils.loadImageView("/images/icons/icon_block.png", 18, 18);
        if (shieldIcon != null) {
            shieldIcon.setEffect(crispShadow);
            leftTag.getChildren().add(shieldIcon);
        }
        Label titleLbl = new Label("SHIELD BASH");
        titleLbl.setStyle("-fx-font-family: 'Segoe UI', 'Inter', 'Helvetica Neue', Arial, sans-serif; "
                + "-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #ff9e64; -fx-letter-spacing: 0.4px;");
        titleLbl.setEffect(crispShadow);
        leftTag.getChildren().add(titleLbl);

        // Större 18x18 armor_break-ikon + 3 cirklar
        HBox pipsGroup = new HBox(5);
        pipsGroup.setAlignment(Pos.CENTER);
        Node breakIcon = UIUtils.loadImageView("/images/icons/armor_break.png", 18, 18);
        if (breakIcon != null) {
            breakIcon.setEffect(crispShadow);
            pipsGroup.getChildren().add(breakIcon);
        } else {
            Label fb = new Label("◈");
            fb.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + accentHex + ";");
            pipsGroup.getChildren().add(fb);
        }

        HBox pips = new HBox(5);
        pips.setAlignment(Pos.CENTER);
        for (int i = 0; i < 3; i++) {
            boolean filled = i < tierUnlocked;
            Circle pip = new Circle(5.2);
            if (filled) {
                pip.setFill(new RadialGradient(
                        0, 0, 0.35, 0.35, 0.85, true, CycleMethod.NO_CYCLE,
                        new Stop(0.0, Color.web("#ffffff", 0.92)),
                        new Stop(0.45, Color.web(accentHex)),
                        new Stop(1.0, Color.web(accentHex).darker())
                ));
                pip.setStroke(Color.web("#ffffff", 0.90));
                pip.setStrokeWidth(1.1);
                DropShadow glow = new DropShadow(7, Color.web(accentHex, 0.95));
                glow.setSpread(0.30);
                pip.setEffect(glow);
            } else {
                pip.setFill(Color.rgb(8, 11, 18, 0.92));
                pip.setStroke(Color.web(accentHex, 0.42));
                pip.setStrokeWidth(1.2);
                pip.setEffect(new DropShadow(3, Color.BLACK));
            }
            pips.getChildren().add(pip);
        }
        pipsGroup.getChildren().add(pips);

        String subTitle = switch (tierUnlocked) {
            case 3 -> "MAX THRESHOLD REACHED";
            case 2 -> "NEXT THRESHOLD AT " + GameBalance.SHIELD_BASH_HIGH_BLOCK_THRESHOLD + " BLOCK";
            case 1 -> "NEXT THRESHOLD AT " + GameBalance.SHIELD_BASH_MID_BLOCK_THRESHOLD + " BLOCK";
            default -> "NEXT THRESHOLD AT " + GameBalance.SHIELD_BASH_MID_BLOCK_THRESHOLD + " BLOCK";
        };

        VBox customTooltip = UIUtils.createShieldBashTooltipCard(activeBlock, subTitle, accentHex);
        UIUtils.attachCustomTooltip(container, customTooltip);

        container.getChildren().addAll(leftTag, spacer, pipsGroup);
    }
    return container;
}

private static HBox createCompactStatPill(String iconPath, String fallbackEmoji, String valueText, String accentHex) {
        HBox pill = new HBox(4);
        pill.setAlignment(Pos.CENTER);
        pill.setPadding(new Insets(1, 5, 1, 5));
        pill.setStyle("-fx-background-color: transparent; -fx-cursor: hand;");

        DropShadow crispShadow = new DropShadow(5, Color.rgb(4, 6, 12, 0.95));
        crispShadow.setSpread(0.45);

        Node iconNode = UIUtils.loadImageView(iconPath, 18, 18);
        if (iconNode != null) {
            iconNode.setEffect(crispShadow);
            pill.getChildren().add(iconNode);
        } else {
            Label emojiLbl = new Label(fallbackEmoji);
            emojiLbl.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + accentHex + ";");
            emojiLbl.setEffect(crispShadow);
            pill.getChildren().add(emojiLbl);
        }

        Label valLbl = new Label(valueText);
        valLbl.setStyle("-fx-font-family: 'Segoe UI', 'Inter', 'Helvetica Neue', Arial, sans-serif; "
                + "-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + accentHex + ";");
        valLbl.setEffect(crispShadow);
        pill.getChildren().add(valLbl);

        return pill;
    }

    private static HBox createComboCirclesGroup(String iconPath, String fallbackEmoji, int current, int max, String accentHex) {
        HBox row = new HBox(5);
        row.setAlignment(Pos.CENTER);

        Node iconNode = UIUtils.loadImageView(iconPath, 14, 14);
        if (iconNode != null) {
            iconNode.setEffect(new DropShadow(4, Color.BLACK));
            row.getChildren().add(iconNode);
        } else {
            Label fb = new Label(fallbackEmoji);
            fb.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + accentHex + ";");
            row.getChildren().add(fb);
        }

        HBox pips = new HBox(5);
        pips.setAlignment(Pos.CENTER);
        for (int i = 0; i < max; i++) {
            boolean filled = i < current;
            Circle pip = new Circle(5.2);
            if (filled) {
                pip.setFill(new RadialGradient(
                        0, 0, 0.35, 0.35, 0.85, true, CycleMethod.NO_CYCLE,
                        new Stop(0.0, Color.web("#ffffff", 0.92)),
                        new Stop(0.45, Color.web(accentHex)),
                        new Stop(1.0, Color.web(accentHex).darker())
                ));
                pip.setStroke(Color.web("#ffffff", 0.90));
                pip.setStrokeWidth(1.1);
                DropShadow glow = new DropShadow(7, Color.web(accentHex, 0.95));
                glow.setSpread(0.30);
                pip.setEffect(glow);
            } else {
                pip.setFill(Color.rgb(8, 11, 18, 0.92));
                pip.setStroke(Color.web(accentHex, 0.42));
                pip.setStrokeWidth(1.2);
                pip.setEffect(new DropShadow(3, Color.BLACK));
            }
            pips.getChildren().add(pip);
        }

        row.getChildren().add(pips);
        return row;
    }

    private static HBox createSidePercentBadge(String iconPath, String fallbackEmoji, String valueText, String accentHex) {
        HBox pill = new HBox(5);
        pill.setAlignment(Pos.CENTER_LEFT);
        pill.setPrefHeight(27);
        pill.setMinHeight(27);
        pill.setMaxHeight(27);
        pill.setMinWidth(68);
        pill.setPadding(new Insets(2, 8, 2, 7));
        pill.setStyle("-fx-background-color: rgba(12, 16, 28, 0.88); "
                + "-fx-background-radius: 8; "
                + "-fx-border-color: " + accentHex + "88; "
                + "-fx-border-width: 1.2; "
                + "-fx-border-radius: 8;");
        pill.setEffect(new DropShadow(6, Color.BLACK));

        Node iconNode = UIUtils.loadImageView(iconPath, 18, 18);
        if (iconNode != null) {
            pill.getChildren().add(iconNode);
        } else {
            Label emojiLbl = new Label(fallbackEmoji);
            emojiLbl.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + accentHex + ";");
            pill.getChildren().add(emojiLbl);
        }

        Label valLbl = new Label(valueText);
        valLbl.setStyle("-fx-font-family: 'Segoe UI', 'Inter', 'Helvetica Neue', Arial, sans-serif; "
                + "-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + accentHex + ";");
        pill.getChildren().add(valLbl);

        return pill;
    }

}