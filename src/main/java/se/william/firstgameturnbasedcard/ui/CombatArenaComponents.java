package se.william.firstgameturnbasedcard.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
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

    public static VBox createHeroArenaNode(Player player, int currentAct) {
        double cardW = 174;
        double cardH = 216;

        VBox wrapper = new VBox(6);
        wrapper.setAlignment(Pos.CENTER);
        wrapper.setMaxHeight(Region.USE_PREF_SIZE);

        // 1. HJÄLTEKORTET (Samma kortstil som fiendekorten)
        StackPane heroCard = new StackPane();
        heroCard.setPrefSize(cardW, cardH);
        heroCard.setMinSize(cardW, cardH);
        heroCard.setMaxSize(cardW, cardH);

        String borderHex = "#7dcfff";
        heroCard.setStyle("-fx-background-color: #16161e; "
                + "-fx-border-color: " + borderHex + "; "
                + "-fx-border-width: 2.5; "
                + "-fx-border-radius: 12; -fx-background-radius: 12;");
        heroCard.setEffect(new DropShadow(16, Color.web(borderHex, 0.45)));

        // Hjältebilden fyller hela kortet kant-i-kant (inga mörka sidokanter!)
        Node sprite = SpriteLoader.roundCorners(
                SpriteLoader.loadHeroSprite(currentAct),
                cardH
        );
        if (sprite instanceof ImageView iv) {
            iv.setPreserveRatio(false);
            iv.setFitWidth(cardW);
            iv.setFitHeight(cardH);
        }

        Rectangle cardClip = new Rectangle(cardW, cardH);
        cardClip.setArcWidth(24);
        cardClip.setArcHeight(24);
        heroCard.setClip(cardClip);

        // Mörk vinjett uppe och nere så namnet syns knivskarpt
        Region vignette = new Region();
        vignette.setPrefSize(cardW - 4, cardH - 4);
        vignette.setStyle("-fx-background-color: linear-gradient(to bottom, rgba(16,18,28,0.88) 0%, rgba(16,18,28,0.02) 32%, rgba(16,18,28,0.05) 72%, rgba(16,18,28,0.75) 100%); -fx-background-radius: 10;");

        VBox cardOverlay = new VBox();
        cardOverlay.setPadding(new Insets(6));
        cardOverlay.setAlignment(Pos.TOP_CENTER);

        // Topp-plåt med Namn + Akt-bricka inuti kortet
        HBox headerPlate = new HBox(6);
        headerPlate.setAlignment(Pos.CENTER);
        headerPlate.setPadding(new Insets(3, 8, 3, 8));
        headerPlate.setStyle("-fx-background-color: rgba(16, 18, 28, 0.88); "
                + "-fx-border-color: " + borderHex + "88; -fx-border-width: 1; "
                + "-fx-border-radius: 7; -fx-background-radius: 7;");

        Label nameLbl = new Label(player.getPlayerName());
        nameLbl.setMinWidth(Region.USE_PREF_SIZE);
        nameLbl.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #f8fafc;");

        Label actLbl = new Label("ACT " + currentAct);
        actLbl.setMinWidth(Region.USE_PREF_SIZE);
        actLbl.setStyle("-fx-font-size: 9.5px; -fx-font-weight: bold; -fx-text-fill: #7dcfff; "
                + "-fx-background-color: #1a1b26; -fx-padding: 1 5; -fx-background-radius: 5;");

        headerPlate.getChildren().addAll(nameLbl, actLbl);
        cardOverlay.getChildren().add(headerPlate);

        heroCard.getChildren().addAll(sprite, vignette, cardOverlay);

        // 2. HP-BAR & AKTIVA FÖRSVARS-/STATUSBRICKOR UNDER KORTET
        StackPane hpBar = UIUtils.createHpBar(player.getHp(), player.getMaxHealth(), "#9ece6a", cardW);

        HBox defenseRow = new HBox(6);
        defenseRow.setAlignment(Pos.CENTER);
        defenseRow.getChildren().addAll(
                UIUtils.createIconBadge("/images/icons/icon_dodge.png", "»", player.getEffectiveDodge() + "%", "#9ece6a"),
                UIUtils.createIconBadge("/images/icons/icon_armor.png", "⛨", String.valueOf(player.getArmor()), "#7dcfff"),
                UIUtils.createIconBadge("/images/icons/icon_block.png", "◈", String.valueOf(player.getBlock()), "#7aa2f7")
        );
        if (player.getPoison() > 0) {
            defenseRow.getChildren().add(
                    UIUtils.createIconBadge("/images/icons/icon_poison.png", "☠", String.valueOf(player.getPoison()), "#9ece6a")
            );
        }

        wrapper.getChildren().addAll(heroCard, hpBar, defenseRow);

        // 3. AKTIVA BUFFS & UNIKA FÖREMÅL
        List<ActiveBuff> buffs = player.getActiveBuffs();
        if (!buffs.isEmpty() || !player.getUniqueItems().isEmpty()) {
            VBox buffList = new VBox(4);
            buffList.setAlignment(Pos.CENTER);
            buffList.setPadding(new Insets(4, 0, 0, 0));

            for (ItemType unique : player.getUniqueItems()) {
                Label uLbl = new Label("* " + unique.getItemName() + " (+" + unique.getEffectPower() + " " + unique.getCategory() + ")");
                uLbl.setStyle("-fx-font-size: 12px; -fx-text-fill: #e0af68; -fx-font-weight: bold;");
                buffList.getChildren().add(uLbl);
            }
            for (ActiveBuff buff : buffs) {
                Label bLbl = new Label("Buff: +" + buff.getPower() + " " + buff.getType() + " (" + buff.getTurnsRemaining() + " turns)");
                bLbl.setStyle("-fx-font-size: 12px; -fx-text-fill: #7dcfff;");
                buffList.getChildren().add(bLbl);
            }
            wrapper.getChildren().add(buffList);
        }

        return wrapper;
    }


    public static VBox createEnemyArenaNode(Enemy enemy, boolean isBoss, Enemy selectedTarget,
                                            Map<Enemy, Integer> enemyMaxHpMap, boolean isEnemyTurnRunning,
                                            Consumer<Enemy> onSelectTarget) {
        isBoss = enemy.isBoss();
        boolean isElite = !isBoss && enemy.getType().isElite();

        double cardW = isBoss ? 196 : 164;
        double cardH = isBoss ? 244 : 204;

        VBox wrapper = new VBox(6);
        wrapper.setAlignment(Pos.CENTER);
        wrapper.setMaxHeight(Region.USE_PREF_SIZE);

        // 1. OVANFÖR KORTET: ENEMY INTENT
        HBox intentBadge = createEnemyIntentBadge(enemy);

        // 2. SJÄLVA FIENDEKORTET (Identitet, Tier-ikon, Attackspann & Passiva egenskaper)
        StackPane enemyCard = new StackPane();
        enemyCard.setPrefSize(cardW, cardH);
        enemyCard.setMinSize(cardW, cardH);
        enemyCard.setMaxSize(cardW, cardH);

        boolean isSelected = (enemy == selectedTarget);
        String borderHex = isSelected ? "#f7768e" : (isBoss ? "#fde047" : (isElite ? "#bb9af7" : "#64748b"));
        String baseCardStyle = "-fx-background-color: #16161e; "
                + "-fx-border-color: " + borderHex + "; "
                + "-fx-border-width: " + (isSelected || isBoss ? "3" : "2") + "; "
                + "-fx-border-radius: 12; -fx-background-radius: 12; -fx-cursor: hand;";
        enemyCard.setStyle(baseCardStyle);
        enemyCard.setEffect(new DropShadow(isSelected ? 20 : 12, isSelected ? Color.web("#f7768e", 0.9) : Color.BLACK));

        // Behåll originalproportioner och klipp bort bildens yttre kant
        double artScaleOffset = 22;
        Node art = SpriteLoader.roundCorners(
                SpriteLoader.loadEnemySprite(enemy.getEnemyName(), cardH),
                cardH
        );
        if (art instanceof ImageView iv) {
            iv.setPreserveRatio(false);
            iv.setFitWidth(cardW);
            iv.setFitHeight(cardH);
        }

        Rectangle cardClip = new Rectangle(cardW, cardH);
        cardClip.setArcWidth(24);
        cardClip.setArcHeight(24);
        enemyCard.setClip(cardClip);

        // Mörk vinjett uppe och nere så text och ikoner syns knivskarpt
        Region vignette = new Region();
        vignette.setPrefSize(cardW - 4, cardH - 4);
        vignette.setStyle("-fx-background-color: linear-gradient(to bottom, rgba(16,18,28,0.88) 0%, rgba(16,18,28,0.02) 32%, rgba(16,18,28,0.05) 68%, rgba(16,18,28,0.90) 100%); -fx-background-radius: 10;");

        VBox cardOverlay = new VBox();
        cardOverlay.setPadding(new Insets(6));
        cardOverlay.setAlignment(Pos.TOP_CENTER);

        // Ren topp-plåt med enbart fiendens namn
        HBox headerPlate = new HBox();
        headerPlate.setAlignment(Pos.CENTER);
        headerPlate.setPadding(new Insets(3, 8, 3, 8));
        headerPlate.setStyle("-fx-background-color: rgba(16, 18, 28, 0.88); "
                + "-fx-border-color: " + borderHex + "88; -fx-border-width: 1; "
                + "-fx-border-radius: 7; -fx-background-radius: 7;");

        Label nameLbl = new Label(enemy.getEnemyName());
        nameLbl.setMinWidth(Region.USE_PREF_SIZE);
        nameLbl.setStyle("-fx-font-size: " + (isBoss ? "13.5px" : "12px") + "; -fx-font-weight: bold; -fx-text-fill: #f8fafc;");
        headerPlate.getChildren().add(nameLbl);

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        // Bottenrad: Stats till vänster/mitten + stor Tier-ikon nere till höger!
        HBox bottomRow = new HBox(4);
        bottomRow.setAlignment(Pos.BOTTOM_CENTER);

        HBox cardStatsRow = new HBox(4);
        cardStatsRow.setAlignment(Pos.CENTER_LEFT);

        String dmgRange = (enemy.getType().getMinDamage() == enemy.getType().getMaxDamage())
                ? String.valueOf(enemy.getType().getMinDamage())
                : enemy.getType().getMinDamage() + "-" + enemy.getType().getMaxDamage();
        cardStatsRow.getChildren().add(
                UIUtils.createCompactIconBadge("/images/icons/icon_attack.png", "⚔", dmgRange, "#f7768e")
        );

        if (enemy.getPoisonResistance() > 0) {
            int resPct = (int) Math.round(enemy.getPoisonResistance() * 100);
            cardStatsRow.getChildren().add(
                    UIUtils.createCompactIconBadge("/images/icons/icon_poison_res.png", "🛡☠", resPct + "%", "#bb9af7")
            );
        }

        Region bottomSpacer = new Region();
        HBox.setHgrow(bottomSpacer, Priority.ALWAYS);

        // Välj rätt Tier-bildfil från /images/icons/
        String tierFile = isBoss ? "tier_elite_plus.png"
                : (isElite ? "tier_elite.png"
                : (enemy.getType().getCp() > enemy.getType().getAct() ? "tier_2.png" : "tier_1.png"));

        ImageView tierIcon = UIUtils.loadImageView("/images/icons/" + tierFile, 24, 24);
        if (tierIcon != null) {
            tierIcon.setEffect(new DropShadow(6, Color.BLACK));
            bottomRow.getChildren().addAll(cardStatsRow, bottomSpacer, tierIcon);
        } else {
            bottomRow.getChildren().add(cardStatsRow);
        }

        cardOverlay.getChildren().addAll(headerPlate, spacer, bottomRow);
        enemyCard.getChildren().addAll(art, vignette, cardOverlay);


        // 3. UNDER KORTET: HP-BAR & AKTIVA STRIDSSTATUSAR (Armor, Block, Poison)
        int maxHp = enemyMaxHpMap.getOrDefault(enemy, Math.max(1, enemy.getHp()));
        StackPane hpBar = UIUtils.createHpBar(enemy.getHp(), maxHp, "#f7768e", cardW);

        HBox activeStatusRow = new HBox(6);
        activeStatusRow.setMinHeight(36);
        activeStatusRow.setPrefHeight(36);

        activeStatusRow.setAlignment(Pos.CENTER);
        if (enemy.getArmor() > 0) {
            activeStatusRow.getChildren().add(
                    UIUtils.createIconBadge("/images/icons/icon_armor.png", "⛨", String.valueOf(enemy.getArmor()), "#7dcfff")
            );
        }
        if (enemy.getBlock() > 0) {
            activeStatusRow.getChildren().add(
                    UIUtils.createIconBadge("/images/icons/icon_block.png", "◈", String.valueOf(enemy.getBlock()), "#7aa2f7")
            );
        }
        if (enemy.getPoison() > 0) {
            activeStatusRow.getChildren().add(
                    UIUtils.createIconBadge("/images/icons/icon_poison.png", "☠", String.valueOf(enemy.getPoison()), "#9ece6a")
            );
        }

        wrapper.getChildren().addAll(intentBadge, enemyCard, hpBar);
        if (!activeStatusRow.getChildren().isEmpty()) {
            wrapper.getChildren().add(activeStatusRow);
        }

        // Tooltip & Hover
        Tooltip infoTip = new Tooltip(buildEnemyTooltipText(enemy));
        infoTip.setShowDelay(Duration.millis(250));
        infoTip.setStyle("-fx-font-size: 12px; -fx-background-color: #16161e; -fx-text-fill: #e2e8f0; -fx-border-color: #e0af68; -fx-border-width: 1.2;");
        Tooltip.install(wrapper, infoTip);

        wrapper.setOnMouseEntered(e -> {
            if (!isEnemyTurnRunning && !isSelected) {
                enemyCard.setStyle(baseCardStyle.replace(borderHex, "#e0af68"));
                enemyCard.setScaleX(1.04);
                enemyCard.setScaleY(1.04);
            }
        });
        wrapper.setOnMouseExited(e -> {
            if (!isSelected) {
                enemyCard.setStyle(baseCardStyle);
                enemyCard.setScaleX(1.0);
                enemyCard.setScaleY(1.0);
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
    }


    public static Pane createFanHandNode(Player player, boolean isEnemyTurnRunning, IntConsumer onPlayCard) {
        Pane handPane = new Pane();
        handPane.setPrefHeight(165);
        handPane.setPickOnBounds(false);

        List<CardType> hand = player.getHand();
        int count = hand.size();
        if (count == 0) return handPane;

        double cardWidth = 128;
        double baseScale = 0.90; // Gör korten något mindre i viloläge så de ryms fint i nederkanten
        double maxSpan = 560.0;  // Tajtare solfjäder!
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

        // Stapla 1, 2 eller 3 kort beroende på antal kvar i leken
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

        // Hover-effekt på hela korthögen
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

        // Ren och tydlig textrad under korten (ingen box ovanpå bilden!)
        Label deckLbl = new Label("DECK " + remaining + "/" + total);
        deckLbl.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #e0af68; -fx-letter-spacing: 0.5px;");

        VBox wrap = new VBox(5, pileStack, deckLbl);
        wrap.setAlignment(Pos.CENTER);
        return wrap;
    }


}