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

    /**
     * Skapar en mörk, blurrad oval markskugga under karaktärens fötter för 3D-djup.
     */
    private static Ellipse createGroundShadow(double radiusX, double radiusY) {
        Ellipse shadow = new Ellipse(radiusX, radiusY);
        shadow.setFill(Color.rgb(0, 0, 0, 0.58));
        shadow.setEffect(new GaussianBlur(11));
        shadow.setMouseTransparent(true);
        return shadow;
    }

    /**
     * Avgör om en varelse bör ha en mjuk svävande/simmande rörelse i höjdled.
     */
    private static boolean shouldFloat(String name, int act) {
        if (act == 1) return true; // Undervattensmiljö (Act 1)
        String lower = name.toLowerCase();
        return lower.contains("jelly") || lower.contains("ray") || lower.contains("eel")
                || lower.contains("shark") || lower.contains("leviathan") || lower.contains("kraken")
                || lower.contains("spirit") || lower.contains("wraith") || lower.contains("ghost")
                || lower.contains("bat") || lower.contains("wasp") || lower.contains("dragon")
                || lower.contains("void") || lower.contains("astral") || lower.contains("star")
                || lower.contains("nebula") || lower.contains("cosmic");
    }

    public static VBox createHeroArenaNode(Player player, int currentAct) {
        double spriteHeight = 275;
        double barWidth = 186;

        VBox wrapper = new VBox(4);
        wrapper.setAlignment(Pos.BOTTOM_CENTER);
        wrapper.setMaxHeight(Region.USE_PREF_SIZE);

        // 1. FRISTÅENDE HJÄLTE + MARKSKUGGA
        StackPane figureStage = new StackPane();
        figureStage.setAlignment(Pos.BOTTOM_CENTER);
        figureStage.setPickOnBounds(false);

        Ellipse groundShadow = createGroundShadow(72, 16);
        StackPane.setMargin(groundShadow, new Insets(0, 0, -4, 0));

        Node heroSprite = SpriteLoader.loadHeroSprite(currentAct, spriteHeight);
        heroSprite.setEffect(new DropShadow(14, Color.rgb(0, 0, 0, 0.65)));

        // Starta evig andningsanimation (och simmande svävning i Act 1)
        CombatAnimator.startIdleAnimation(heroSprite, currentAct == 1);

        figureStage.getChildren().addAll(groundShadow, heroSprite);
        // Spara sprite-referensen i wrapperns userData så utfall/skakningar animerar själva figuren
        wrapper.setUserData(heroSprite);

        // 2. KOMPAKT HUD-BAR RAKT UNDER MARKSKUGGAN
        VBox infoBar = new VBox(5);
        infoBar.setAlignment(Pos.CENTER);
        infoBar.setPadding(new Insets(6, 10, 6, 10));
        infoBar.setMaxWidth(barWidth + 16);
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

        HBox defenseRow = new HBox(5);
        defenseRow.setAlignment(Pos.CENTER);
        defenseRow.getChildren().addAll(
                UIUtils.createCompactIconBadge("/images/icons/icon_dodge.png", "»", player.getEffectiveDodge() + "%", "#9ece6a"),
                UIUtils.createCompactIconBadge("/images/icons/icon_armor.png", "⛨", String.valueOf(player.getArmor()), "#7dcfff"),
                UIUtils.createCompactIconBadge("/images/icons/icon_block.png", "◈", String.valueOf(player.getBlock()), "#7aa2f7")
        );
        if (player.getPoisonResistancePercent() > 0) {
            defenseRow.getChildren().add(
                    UIUtils.createCompactIconBadge("/images/icons/icon_poison_res.png", "🛡☠", player.getPoisonResistancePercent() + "%", "#bb9af7")
            );
        }

        infoBar.getChildren().addAll(nameRow, hpBar, defenseRow);

        // Aktiva buffs & unika föremål i samma kompakta panel
        List<ActiveBuff> buffs = player.getActiveBuffs();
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
        isBoss = enemy.isBoss();
        boolean isElite = !isBoss && enemy.getType().isElite();

        // Bossar är tydligt större (~30 % högre) och eliter ~12 % högre än vanliga fiender
        double spriteHeight = isBoss ? 286 : (isElite ? 246 : 220);
        double barWidth = isBoss ? 196 : 166;
        double shadowRadiusX = isBoss ? 78 : (isElite ? 64 : 56);
        double shadowRadiusY = isBoss ? 18 : 14;

        VBox wrapper = new VBox(4);
        wrapper.setAlignment(Pos.BOTTOM_CENTER);
        wrapper.setMaxHeight(Region.USE_PREF_SIZE);
        wrapper.setStyle("-fx-cursor: hand;");

        // 1. SVÄVANDE INTENT OVANFÖR FIENDENS HUVUD
        HBox intentBadge = createEnemyIntentBadge(enemy);
        VBox.setMargin(intentBadge, new Insets(0, 0, 2, 0));

        // 2. FRISTÅENDE FIENDE-SPRITE + MARKSKUGGA
        StackPane figureStage = new StackPane();
        figureStage.setAlignment(Pos.BOTTOM_CENTER);
        figureStage.setPickOnBounds(false);

        Ellipse groundShadow = createGroundShadow(shadowRadiusX, shadowRadiusY);
        StackPane.setMargin(groundShadow, new Insets(0, 0, -4, 0));

        Node enemySprite = SpriteLoader.loadEnemySprite(enemy.getEnemyName(), spriteHeight);

        boolean isSelected = (enemy == selectedTarget);
        String accentHex = isSelected ? "#f7768e" : (isBoss ? "#fde047" : (isElite ? "#bb9af7" : "#64748b"));

        DropShadow baseShadow = isSelected
                ? new DropShadow(22, Color.web("#f7768e", 0.92))
                : new DropShadow(14, Color.rgb(0, 0, 0, 0.70));
        if (isSelected) {
            baseShadow.setSpread(0.28);
        }
        enemySprite.setEffect(baseShadow);

        // Starta evig andningsanimation (+ mjuk svävning för flygande/simmande fiender)
        boolean floating = shouldFloat(enemy.getEnemyName(), enemy.getType().getAct());
        CombatAnimator.startIdleAnimation(enemySprite, floating);

        figureStage.getChildren().addAll(groundShadow, enemySprite);
        wrapper.setUserData(enemySprite);

        // 3. KOMPAKT NAMN-, HP- & STATUS-BAR RAKT UNDER MARKSKUGGAN
        VBox infoBar = new VBox(5);
        infoBar.setAlignment(Pos.CENTER);infoBar.setPadding(new Insets(6, 8, 6, 8));
        infoBar.setMaxWidth(barWidth + 16);
        String baseBarStyle = "-fx-background-color: rgba(16, 18, 28, 0.88); "
                + "-fx-border-color: " + accentHex + (isSelected ? "" : "88") + "; "
                + "-fx-border-width: " + (isSelected ? "1.8" : "1.2") + "; "
                + "-fx-border-radius: 10; -fx-background-radius: 10;";
        infoBar.setStyle(baseBarStyle);
// Topprad i baren: Namn + Tier-ikon
        HBox nameRow = new HBox(5);
        nameRow.setAlignment(Pos.CENTER);
        Label nameLbl = new Label(enemy.getEnemyName());
        nameLbl.setStyle("-fx-font-size: " + (isBoss ? "13px" : "12px") + "; -fx-font-weight: bold; -fx-text-fill: #f8fafc;");
        nameRow.getChildren().add(nameLbl);
        String tierFile = isBoss ? "tier_elite_plus.png"
                : (isElite ? "tier_elite.png"
                : (enemy.getType().getCp() > enemy.getType().getAct() ? "tier_2.png" : "tier_1.png"));
        ImageView tierIcon = UIUtils.loadImageView("/images/icons/" + tierFile, 18, 18);
        if (tierIcon != null) {
            nameRow.getChildren().add(tierIcon);
        }
// HP-mätare
        int maxHp = enemyMaxHpMap.getOrDefault(enemy, Math.max(1, enemy.getHp()));
        StackPane hpBar = UIUtils.createHpBar(enemy.getHp(), maxHp, "#f7768e", barWidth);
// Kompakt rad för attackspann, block, armor, poison & resistans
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
        if (enemy.getBlock() > 0) {
            statusRow.getChildren().add(
                    UIUtils.createCompactIconBadge("/images/icons/icon_block.png", "◈", String.valueOf(enemy.getBlock()), "#7aa2f7")
            );
        }
        if (enemy.getPoison() > 0) {
            statusRow.getChildren().add(
                    UIUtils.createCompactIconBadge("/images/icons/icon_poison.png", "☠", String.valueOf(enemy.getPoison()), "#9ece6a")
            );
        }
        if (enemy.getPoisonResistance() > 0) {
            int resPct = (int) Math.round(enemy.getPoisonResistance() * 100);
            statusRow.getChildren().add(
                    UIUtils.createCompactIconBadge("/images/icons/icon_poison_res.png", "🛡☠", resPct + "%", "#bb9af7")
            );
        }
        infoBar.getChildren().addAll(nameRow, hpBar, statusRow);
        wrapper.getChildren().addAll(intentBadge, figureStage, infoBar);
// Tooltip & Hover
        Tooltip infoTip = new Tooltip(buildEnemyTooltipText(enemy));
        infoTip.setShowDelay(Duration.millis(250));
        infoTip.setStyle("-fx-font-size: 12px; -fx-background-color: #16161e; -fx-text-fill: #e2e8f0; -fx-border-color: #e0af68; -fx-border-width: 1.2;");
        Tooltip.install(wrapper, infoTip);
        DropShadow hoverGlow = new DropShadow(22, Color.web("#e0af68", 0.85));
        hoverGlow.setSpread(0.25);
        wrapper.setOnMouseEntered(e -> {
            if (!isEnemyTurnRunning && !isSelected) {
                enemySprite.setEffect(hoverGlow);
                infoBar.setStyle(baseBarStyle.replace(accentHex + "88", "#e0af68"));
            }
        });
        wrapper.setOnMouseExited(e -> {
            if (!isSelected) {
                enemySprite.setEffect(baseShadow);
                infoBar.setStyle(baseBarStyle);
            }
        });
        wrapper.setOnMouseClicked(e -> {
            if (!isEnemyTurnRunning) {
                onSelectTarget.accept(enemy);
            }
        });
        return wrapper;
    }
    private static HBox createEnemyIntentBadge(Enemy enemy) {
        Enemy.IntentType intent = enemy.getNextIntent();
        String iconPath;
        String fallback;
        String text;
        String accentHex;
        if (intent == null) {
            intent = Enemy.IntentType.ATTACK;
        }
        switch (intent) {
            case POISON_ATTACK -> {
                iconPath = "/images/icons/icon_poison.png";
                fallback = "☠";
                text = enemy.getIntentValue() + " + " + enemy.getIntentSecondary() + " poison";
                accentHex = "#9ece6a";
            }
            case DEFEND -> {
                iconPath = "/images/icons/icon_block.png";
                fallback = "◈";
                text = "+" + enemy.getIntentValue() + " Block";
                accentHex = "#7aa2f7";
            }
            case BUFF_ARMOR -> {
                iconPath = "/images/icons/icon_armor.png";
                fallback = "⛨";
                text = "+" + enemy.getIntentValue() + " Armor";
                accentHex = "#7dcfff";
            }
            default -> {
                iconPath = "/images/icons/icon_attack.png";
                fallback = "⚔";
                text = String.valueOf(enemy.getIntentValue());
                accentHex = "#f7768e";
            }
        }
        HBox badge = UIUtils.createIconBadge(iconPath, fallback, text, accentHex);
        badge.setStyle("-fx-background-color: rgba(16, 18, 28, 0.92); "
                + "-fx-border-color: " + accentHex + "; -fx-border-width: 1.5; "
                + "-fx-border-radius: 10; -fx-background-radius: 10; -fx-padding: 3 10;");
        badge.setEffect(new DropShadow(8, Color.BLACK));
        return badge;
    }
    private static String buildEnemyTooltipText(Enemy enemy) {
        StringBuilder sb = new StringBuilder();
        sb.append(enemy.getEnemyName());
        if (enemy.isBoss()) sb.append(" (BOSS)");
        sb.append("\nDamage range: ").append(enemy.getType().getMinDamage())
                .append("–").append(enemy.getType().getMaxDamage());
        sb.append("\n\nNext Intent: ");
        switch (enemy.getNextIntent()) {
            case ATTACK -> sb.append("Will attack for ").append(enemy.getIntentValue()).append(" damage.");
            case POISON_ATTACK -> sb.append("Venom strike: ").append(enemy.getIntentValue())
                    .append(" damage + ").append(enemy.getIntentSecondary()).append(" poison.");
            case DEFEND -> sb.append("Will raise guard to ").append(enemy.getIntentValue()).append(" Block.");
            case BUFF_ARMOR -> sb.append("Will reinforce Armor by +").append(enemy.getIntentValue()).append(".");
        }
        if (enemy.getPoisonResistance() > 0) {
            int resPct = (int) Math.round(enemy.getPoisonResistance() * 100);
            sb.append("\nAbility: ").append(resPct).append("% Poison Resistance.");
        }
        return sb.toString();
    }    public static Pane createFanHandNode(Player player, boolean isEnemyTurnRunning, IntConsumer onPlayCard) {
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

        java.util.function.Supplier<Node> createCardLayer = () -> {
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
        };

        if (remaining >= 5) {
            Node bottomCard = createCardLayer.get();
            bottomCard.setTranslateX(-5);
            bottomCard.setTranslateY(3);
            bottomCard.setRotate(-5);
            pileStack.getChildren().add(bottomCard);
        }
        if (remaining >= 2) {
            Node middleCard = createCardLayer.get();
            middleCard.setTranslateX(4);
            middleCard.setTranslateY(2);
            middleCard.setRotate(3.5);
            pileStack.getChildren().add(middleCard);
        }

        Node topCard = createCardLayer.get();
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

}