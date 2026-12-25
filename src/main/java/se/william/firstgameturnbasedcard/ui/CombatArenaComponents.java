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

                box.sceneProperty().addListener((_, _, newScene) -> {
                    if (newScene == null) {
                        rise.stop();
                        fade.stop();
                    }
                });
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
        double spriteHeight = 276;
        double barWidth = 196;

        VBox wrapper = new VBox(3);
        wrapper.setAlignment(Pos.BOTTOM_CENTER);
        wrapper.setMaxHeight(Region.USE_PREF_SIZE);

        // 1. TOPP: HeroBuffBar med aktiva stridsbuffar (ikoner, grön pil upp och antal rundor)
        VBox topHeader = new VBox(2);
        topHeader.setAlignment(Pos.CENTER);

        HBox buffRow = HeroBuffBar.create(player);
        if (!buffRow.getChildren().isEmpty()) {
            topHeader.getChildren().add(buffRow);
        }

        // 2. HJÄLTE-SPRITE + MARKSKUGGA
        StackPane figureStage = new StackPane();
        figureStage.setAlignment(Pos.BOTTOM_CENTER);
        figureStage.setPickOnBounds(false);

        Ellipse groundShadow = new Ellipse(74, 15);
        groundShadow.setFill(Color.rgb(0, 0, 0, 0.58));
        groundShadow.setEffect(new GaussianBlur(11));
        groundShadow.setMouseTransparent(true);
        StackPane.setMargin(groundShadow, new Insets(0, 0, -4, 0));

        Node heroSprite = SpriteLoader.loadHeroSprite(currentAct, 195);
        Color heroRimColor = switch (currentAct) {
            case 1 -> Color.web("#38bdf8", 0.45); // Ocean
            case 2 -> Color.web("#86efac", 0.40); // Forest
            case 3 -> Color.web("#fb923c", 0.52); // Forge lavasken
            default -> Color.web("#c084fc", 0.48); // Space
        };
        heroSprite.setEffect(UIUtils.createSpriteOutlineEffect(heroRimColor, 10, 0.10, 1.2, 0.12));
        heroSprite.setCache(true);
        heroSprite.setCacheHint(CacheHint.QUALITY);


        CombatAnimator.startIdleAnimation(heroSprite, currentAct == 1);
        CombatAnimator.startShadowPulseAnimation(groundShadow);

        figureStage.getChildren().addAll(groundShadow, heroSprite);
        wrapper.setUserData(heroSprite);

        // 3. SUPER-KOMPAKT FOTPLATTA: HP-bar + live-stridsvärden (Dodge, Armor, Block, Poison)
        VBox statsFooter = new VBox(4);
        statsFooter.setAlignment(Pos.CENTER);
        statsFooter.setPadding(new Insets(4, 7, 4, 7));
        statsFooter.setMaxWidth(Region.USE_PREF_SIZE);
        statsFooter.setStyle(UIUtils.getTranslucentPanelCss("#9ece6a73", 1.2, 9));

        StackPane hpBar = UIUtils.createHpBar(player.getHp(), player.getMaxHealth(), "#9ece6a", barWidth);

        HBox defenseRow = new HBox(6);
        defenseRow.setAlignment(Pos.CENTER);
        defenseRow.setMinHeight(27);
        defenseRow.setPrefHeight(27);
        defenseRow.setMaxHeight(27);

        HBox dodgeBadge = createCompactStatPill("/images/icons/icon_dodge.png", "»", player.getEffectiveDodge() + "%", "#9ece6a");
        int sacrificeable = Math.max(0, player.getEffectiveDodge() - player.getBaseDodge());
        UIUtils.attachRichTooltip(
                dodgeBadge,
                "Active Dodge: " + player.getEffectiveDodge() + "%  (Cap: " + player.getMaxDodge() + "%)",
                "Base Floor: " + player.getBaseDodge() + "%  •  Saved Run: " + player.getCurrentDodge() + "%",
                "Evades incoming hits & Poison.\nWind Strike Bonus Damage: +" + (sacrificeable / 2),
                "#9ece6a"
        );

        int effectiveArmor = player.getEffectiveArmor();
        boolean isArmorShredded = player.getArmorShredTurns() > 0 && player.getArmorShred() > 0;
        String armorColor = isArmorShredded ? "#ff9e64" : "#7dcfff";
        HBox armorBadge = createCompactStatPill("/images/icons/icon_armor.png", "⛨", String.valueOf(effectiveArmor), armorColor);
        String armorTooltipBody = "Reduces incoming damage after Block is broken (each hit).\n"
                + "Adds 1× Armor damage to Shield Bash.";
        if (isArmorShredded) {
            armorTooltipBody += "\n• Armor Shred: -" + player.getArmorShred() + " (" + player.getArmorShredTurns() + " turns left).";
        }
        UIUtils.attachRichTooltip(
                armorBadge,
                "Active Armor: " + effectiveArmor + "  (Base: " + player.getBaseArmor() + ")",
                isArmorShredded ? "ARMOR MELTED" : "COMBAT DEFENSE",
                armorTooltipBody,
                armorColor
        );

        HBox blockBadge = createCompactStatPill("/images/icons/icon_block.png", "◈", String.valueOf(player.getBlock()), "#7aa2f7");
        UIUtils.attachRichTooltip(
                blockBadge,
                "Block: " + player.getBlock(),
                "TEMPORARY SHIELD",
                "Absorbs incoming damage first, then resets to 0 at the start of your next turn.",
                "#7aa2f7"
        );

        defenseRow.getChildren().addAll(dodgeBadge, armorBadge, blockBadge);
        if (player.getArmorPenetration() > 0) {
            HBox penBadge = createCompactStatPill(
                    "/images/icons/armor_break.png",
                    "⚔",
                    String.valueOf(player.getArmorPenetration()),
                    "#ff9e64"
            );
            UIUtils.attachRichTooltip(
                    penBadge,
                    "Armor Penetration: " + player.getArmorPenetration(),
                    "PASSIVE OFFENSE",
                    "Physical attacks ignore up to " + player.getArmorPenetration() + " enemy Armor (down to 0).",
                    "#ff9e64"
            );
            defenseRow.getChildren().add(penBadge);
        }

        if (isArmorShredded) {
            HBox armorBreakBadge = createCompactStatPill(
                    "/images/icons/armor_break.png",
                    "⛨",
                    "-" + player.getArmorShred() + " (" + player.getArmorShredTurns() + "t)",
                    "#c084fc"
            );
            armorBreakBadge.setStyle("-fx-background-color: rgba(42, 20, 48, 0.90); -fx-padding: 2 5; "
                    + "-fx-background-radius: 6; -fx-border-color: #c084fc; -fx-border-width: 1.2; -fx-border-radius: 6;");
            UIUtils.attachRichTooltip(
                    armorBreakBadge,
                    "Armor Break: -" + player.getArmorShred(),
                    player.getArmorShredTurns() + " TURN(S) REMAINING",
                    "Your Armor is reduced (can go negative down to -5, making you take bonus damage).",
                    "#c084fc"
            );
            defenseRow.getChildren().add(armorBreakBadge);
        }

        if (player.getPoison() > 0) {
            HBox poisonBadge = createCompactStatPill(
                    "/images/icons/icon_poison.png",
                    "☠",
                    player.getPoison() + "/" + GameBalance.PLAYER_MAX_POISON_STACKS,
                    "#9ece6a"
            );
            poisonBadge.setStyle("-fx-background-color: rgba(20, 42, 24, 0.90); -fx-padding: 2 5; "
                    + "-fx-background-radius: 6; -fx-border-color: #9ece6a; -fx-border-width: 1.2; -fx-border-radius: 6;");
            UIUtils.attachRichTooltip(
                    poisonBadge,
                    "Poison: " + player.getPoison() + " / " + GameBalance.PLAYER_MAX_POISON_STACKS,
                    "TRUE DAMAGE OVER TIME",
                    "Takes " + player.getPoison() + " damage at END TURN (ignores Block & Armor), then decreases by 1.",
                    "#9ece6a"
            );
            defenseRow.getChildren().add(poisonBadge);
        }

        statsFooter.getChildren().addAll(hpBar, defenseRow);
        wrapper.getChildren().addAll(topHeader, figureStage, statsFooter);
        return wrapper;
    }

    static HBox createCompactStatPill(String iconPath, String fallback, String valueText, String accentHex) {
        HBox pill = new HBox(3);
        pill.setAlignment(Pos.CENTER);
        pill.setMinWidth(Region.USE_PREF_SIZE);
        pill.setStyle("-fx-background-color: rgba(12, 16, 28, 0.42); -fx-padding: 1 5 1 4; "
                + "-fx-background-radius: 6; -fx-border-color: " + accentHex + "66; "
                + "-fx-border-width: 1.1; -fx-border-radius: 6;");

        ImageView icon = UIUtils.loadImageView(iconPath, 18, 18);
        if (icon != null) {
            icon.setEffect(new DropShadow(4, Color.BLACK));
            pill.getChildren().add(icon);
        } else {
            Label fb = new Label(fallback);
            fb.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: " + accentHex + ";");
            pill.getChildren().add(fb);
        }

        Label val = new Label(valueText);
        val.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: " + accentHex + ";");
        val.setEffect(new DropShadow(3, Color.BLACK));
        pill.getChildren().add(val);
        return pill;
    }

    public static VBox createEnemyArenaNode(Enemy enemy, boolean isBoss, Enemy selectedTarget,
                                            Map<Enemy, Integer> enemyMaxHpMap, boolean isEnemyTurnRunning,
                                            Consumer<Enemy> onSelectTarget) {
        return EnemyArenaNode.create(enemy, isBoss, selectedTarget, enemyMaxHpMap, isEnemyTurnRunning, 0, 0, onSelectTarget);
    }

    public static Pane createFanHandNode(Player player, boolean isEnemyTurnRunning, IntConsumer onPlayCard) {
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
            CardView cardNode = new CardView(card, canAfford, player.hasUsedArmorCardThisBattle());
            cardNode.setMouseTransparent(true);
            cardNode.setCache(true);
            cardNode.setCacheHint(CacheHint.QUALITY);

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
            hitZone.setOnMouseClicked(_ -> {
                if (!isEnemyTurnRunning) {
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
}