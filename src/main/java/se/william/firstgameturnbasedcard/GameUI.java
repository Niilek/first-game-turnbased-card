package se.william.firstgameturnbasedcard;

import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.PauseTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.util.Duration;
import javafx.scene.shape.Rectangle;
import se.william.firstgameturnbasedcard.model.*;

import java.io.InputStream;
import java.util.*;

public class GameUI extends BorderPane {

    private Player player;
    private EncounterLogic encounter;
    private Enemy selectedTarget;
    private int draftPicksLeft = 3;
    private boolean isEnemyTurnRunning = false;

    private final Map<Enemy, Integer> enemyMaxHpMap = new HashMap<>();
    private final Map<Enemy, Node> enemyVisualMap = new HashMap<>();
    private Node heroVisualNode;
    private Pane floatingTextLayer;
    private Label bannerLabel;

    public GameUI() {
        setStyle("-fx-background-color: #16161e; -fx-font-family: 'Segoe UI', sans-serif;");
        showStartScreen();
    }

    // ==================== 1. START SCREEN ====================
    private void showStartScreen() {
        VBox box = new VBox(22);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(40));
        box.setStyle(getActBackgroundStyle(1));

        Label title = new Label("EVOLUTION: CARD ROGUELIKE");
        title.setStyle("-fx-font-size: 36px; -fx-font-weight: bold; -fx-text-fill: #7dcfff;");
        title.setEffect(new DropShadow(15, Color.BLACK));

        Label subtitle = new Label("From the Deep Ocean to the Stars — Enter your name:");
        subtitle.setStyle("-fx-font-size: 16px; -fx-text-fill: #c0caf5;");

        TextField nameField = new TextField("Traveler");
        nameField.setMaxWidth(280);
        nameField.setAlignment(Pos.CENTER);
        nameField.setStyle("-fx-font-size: 16px; -fx-background-color: #1f2335; -fx-text-fill: white; -fx-border-color: #7aa2f7; -fx-border-radius: 6; -fx-background-radius: 6; -fx-padding: 10;");

        Button startBtn = createStyledButton("Begin Evolution", "#9ece6a");
        startBtn.setOnAction(e -> {
            String name = nameField.getText().trim().isEmpty() ? "Traveler" : nameField.getText().trim();
            player = new Player(name);
            encounter = new EncounterLogic();
            draftPicksLeft = 3;
            showCardDraftScreen(true);
        });

        box.getChildren().addAll(title, subtitle, nameField, startBtn);
        setCenter(box);
        setTop(null);
        setBottom(null);
    }

    // ==================== 2. CARD DRAFT / BOSS CARD REWARD ====================
    private void showCardDraftScreen(boolean isStartingDraft) {
        VBox layout = new VBox(24);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(30));
        layout.setStyle(getActBackgroundStyle(getCurrentAct()));

        String headerText = isStartingDraft
                ? "Evolution Draft: Choose a card (" + draftPicksLeft + " picks left)"
                : "Boss Defeated! Choose an Evolution Card:";

        Label header = new Label(headerText);
        header.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #e0af68;");
        header.setEffect(new DropShadow(10, Color.BLACK));

        HBox cardsBox = new HBox(24);
        cardsBox.setAlignment(Pos.CENTER);

        CardType.CardTier rewardTier = (!isStartingDraft && encounter.getLevel() >= 8)
                ? CardType.CardTier.TIER_2
                : CardType.CardTier.TIER_1;

        List<CardType> options = player.getDeck().offerCardReward(3, rewardTier);
        if (options.isEmpty()) {
            options = player.getDeck().offerCardReward(3, CardType.CardTier.TIER_1);
        }

        for (CardType card : options) {
            VBox cardVisual = createCardVisual(card, false);
            cardVisual.setOnMouseEntered(e -> {
                cardVisual.setScaleX(1.06);
                cardVisual.setScaleY(1.06);
            });
            cardVisual.setOnMouseExited(e -> {
                cardVisual.setScaleX(1.0);
                cardVisual.setScaleY(1.0);
            });
            cardVisual.setOnMouseClicked(e -> {
                player.getDeck().addCard(card);
                if (isStartingDraft) {
                    draftPicksLeft--;
                    if (draftPicksLeft > 0) {
                        showCardDraftScreen(true);
                    } else {
                        startNextBattle();
                    }
                } else {
                    showBossRelicRewardScreen();
                }
            });
            cardsBox.getChildren().add(cardVisual);
        }

        Button skipBtn = createStyledButton("Skip Card", "#565f89");
        skipBtn.setOnAction(e -> {
            if (isStartingDraft) {
                draftPicksLeft--;
                if (draftPicksLeft > 0) {
                    showCardDraftScreen(true);
                } else {
                    startNextBattle();
                }
            } else {
                showBossRelicRewardScreen();
            }
        });

        layout.getChildren().addAll(header, cardsBox, skipBtn);
        setTop(createTopStatusBar());
        setCenter(layout);
        setBottom(null);
    }

    // ==================== 2B. BOSS EVOLUTION REWARD ====================
    private void showBossRelicRewardScreen() {
        VBox box = new VBox(18);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(30));
        box.setStyle(getActBackgroundStyle(getCurrentAct()));

        Label title = new Label("★ Act " + getCurrentAct() + " Boss Evolution Reward ★");
        title.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: #e0af68;");

        Label sub = new Label("Choose one permanent evolution bonus before entering the next Act:");
        sub.setStyle("-fx-font-size: 16px; -fx-text-fill: #c0caf5;");

        box.getChildren().addAll(title, sub);

        if (player.getBaseEnergy() < player.getMaxEnergy()) {
            Button energyBtn = createStyledButton("⚡ +1 Permanent Base Energy (Now: " + player.getBaseEnergy() + "/" + player.getMaxEnergy() + ")", "#e0af68");
            energyBtn.setPrefWidth(430);
            energyBtn.setOnAction(e -> {
                player.increaseBaseEnergy(1);
                showPathChoiceScreen();
            });
            box.getChildren().add(energyBtn);
        }

        if (player.getBaseArmor() < player.getMaxArmor()) {
            Button armorBtn = createStyledButton("🛡️ +1 Permanent Base Armor (Now: " + player.getBaseArmor() + ")", "#7dcfff");
            armorBtn.setPrefWidth(430);
            armorBtn.setOnAction(e -> {
                player.increaseBaseArmor(1);
                showPathChoiceScreen();
            });
            box.getChildren().add(armorBtn);
        }

        Button healBtn = createStyledButton("❤️ Full Heal (" + player.getHp() + " -> " + player.getMaxHealth() + " HP) & +15 Credits", "#9ece6a");
        healBtn.setPrefWidth(430);
        healBtn.setOnAction(e -> {
            player.restoreHealth(player.getMaxHealth());
            player.gainCredits(15);
            showPathChoiceScreen();
        });
        box.getChildren().add(healBtn);

        setTop(createTopStatusBar());
        setCenter(box);
        setBottom(null);
    }

    // ==================== 3. COMBAT SCREEN ====================
    private void startNextBattle() {
        isEnemyTurnRunning = false;
        encounter.prepareNextBattle(player);
        enemyMaxHpMap.clear();
        for (Enemy e : encounter.getEnemies()) {
            enemyMaxHpMap.put(e, e.getHp());
        }
        player.startNewTurn();
        selectedTarget = getFirstLivingEnemy();

        boolean isBossLevel = (encounter.getLevel() % 4 == 0);
        String introText = isBossLevel
                ? "BOSS BATTLE (Level " + encounter.getLevel() + ") — Prepare Yourself!"
                : (encounter.isEliteBattle()
                ? "ELITE BATTLE (Level " + encounter.getLevel() + ") — High Danger!"
                : "Level " + encounter.getLevel() + " — Your Turn!");
        refreshCombatScreen(introText);
    }


    private void refreshCombatScreen(String statusBannerText) {
        if (!player.isAlive()) {
            showGameOverScreen();
            return;
        }
        if (!encounter.hasAliveEnemies()) {
            handleBattleVictory();
            return;
        }
        if (selectedTarget == null || !selectedTarget.isAlive()) {
            selectedTarget = getFirstLivingEnemy();
        }

        setTop(createTopStatusBar());

        // --- CENTER: 2D ARENA ---
        StackPane arenaStack = new StackPane();
        arenaStack.setStyle(getActBackgroundStyle(getCurrentAct()));

        ImageView bgView = loadActBackgroundImage(getCurrentAct());
        if (bgView != null) {
            bgView.fitWidthProperty().bind(arenaStack.widthProperty());
            bgView.fitHeightProperty().bind(arenaStack.heightProperty());
            bgView.setPreserveRatio(false);
            bgView.setOpacity(0.88);
            arenaStack.getChildren().add(bgView);
        }

        BorderPane arenaContent = new BorderPane();
        arenaContent.setPadding(new Insets(12, 25, 8, 25));

        boolean isBossBanner = statusBannerText != null && statusBannerText.contains("BOSS");
        String bannerColor = isBossBanner ? "#f7768e" : "#e0af68";
        bannerLabel = new Label(statusBannerText != null ? statusBannerText : "");
        bannerLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: " + bannerColor + "; -fx-background-color: rgba(22, 22, 30, 0.88); -fx-padding: 6 18; -fx-background-radius: 12;");
        HBox bannerBox = new HBox(bannerLabel);
        bannerBox.setAlignment(Pos.CENTER);
        arenaContent.setTop(bannerBox);

        HBox battlefield = new HBox(20);
        battlefield.setAlignment(Pos.CENTER);
        battlefield.setPadding(new Insets(0, 45, 0, 45));

        heroVisualNode = createHeroArenaNode();
        Region arenaGap = new Region();
        HBox.setHgrow(arenaGap, Priority.ALWAYS);

        HBox enemiesRow = new HBox(12);
        enemiesRow.setAlignment(Pos.CENTER);

        enemyVisualMap.clear();
        for (Enemy enemy : encounter.getEnemies()) {
            if (enemy.isAlive()) {
                VBox enemyNode = createEnemyArenaNode(enemy);
                enemyVisualMap.put(enemy, enemyNode);
                enemiesRow.getChildren().add(enemyNode);
            }
        }
        battlefield.getChildren().addAll(heroVisualNode, arenaGap, enemiesRow);
        arenaContent.setCenter(battlefield);

        floatingTextLayer = new Pane();
        floatingTextLayer.setMouseTransparent(true);

        arenaStack.getChildren().addAll(arenaContent, floatingTextLayer);
        setCenter(arenaStack);

        // --- BOTTOM: ENERGY + DRAW PILE + FAN HAND + CONTROLS ---
        BorderPane bottomBar = new BorderPane();
        bottomBar.setPadding(new Insets(10, 20, 16, 20));
        bottomBar.setStyle("-fx-background-color: rgba(22, 22, 30, 0.86); -fx-border-color: #292e42; -fx-border-width: 2 0 0 0;");
        bottomBar.setMaxWidth(Double.MAX_VALUE);
        setBottom(bottomBar);

        HBox leftBottomBox = new HBox(14);
        leftBottomBox.setAlignment(Pos.CENTER_LEFT);
        leftBottomBox.getChildren().addAll(createEnergyOrbNode(), createDrawPileNode());
        bottomBar.setLeft(leftBottomBox);

        Pane fanHand = createFanHandNode();
        fanHand.setDisable(isEnemyTurnRunning);
        BorderPane.setAlignment(fanHand, Pos.CENTER);
        bottomBar.setCenter(fanHand);

        VBox rightControls = new VBox(10);
        rightControls.setAlignment(Pos.CENTER_RIGHT);
        rightControls.getChildren().add(createCoinBadge());

        Button endTurnBtn = createStyledButton("End Turn ->", "#f7768e");
        endTurnBtn.setPrefWidth(155);
        endTurnBtn.setDisable(isEnemyTurnRunning);
        endTurnBtn.setOnAction(e -> handleEndTurn());

        Button invBtn = createStyledButton("Items (" + player.getInventory().size() + ")", "#7dcfff");
        invBtn.setPrefWidth(155);
        invBtn.setDisable(isEnemyTurnRunning);
        invBtn.setOnAction(e -> openInventoryDialog());

        rightControls.getChildren().addAll(endTurnBtn, invBtn);

        if (player.isHasDodgeBoost() && !player.isUsedDodgeBoost()) {
            Button dodgeBoostBtn = createStyledButton("2x Dodge Boost!", "#bb9af7");
            dodgeBoostBtn.setPrefWidth(155);
            dodgeBoostBtn.setDisable(isEnemyTurnRunning);
            dodgeBoostBtn.setOnAction(e -> {
                player.activateDodgeBoost();
                player.dodgeDoubleUsed();
                refreshCombatScreen("Dodge Boost Active! (" + player.getEffectiveDodge() + "%)");
                spawnFloatingText(heroVisualNode, "2x DODGE!", "#bb9af7");
            });
            rightControls.getChildren().add(dodgeBoostBtn);
        }

        bottomBar.setRight(rightControls);
        setBottom(bottomBar);
    }

    // ==================== VISUAL ARENA COMPONENTS ====================
    private VBox createEnergyOrbNode() {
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

    private VBox createHeroArenaNode() {
        VBox wrapper = new VBox(6);
        wrapper.setAlignment(Pos.CENTER);
        wrapper.setMaxHeight(Region.USE_PREF_SIZE);

        StackPane portraitCard = new StackPane();
        portraitCard.setEffect(new DropShadow(14, Color.BLACK));

        Node sprite = roundCorners(loadHeroSprite(getCurrentAct()), 195);


        Label nameLbl = new Label(player.getPlayerName());
        nameLbl.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: white;");
        nameLbl.setEffect(new DropShadow(6, Color.BLACK));

        portraitCard.getChildren().addAll(sprite);

        StackPane hpBar = createHpBar(player.getHp(), player.getMaxHealth(), "#9ece6a", 195);

        HBox defenseRow = new HBox(6);

        defenseRow.setAlignment(Pos.CENTER);
        defenseRow.getChildren().addAll(
                createDefenseBadge("» " + player.getEffectiveDodge() + "%", "#9ece6a"),
                createDefenseBadge("⛨ " + player.getArmor(), "#7dcfff"),
                createDefenseBadge("◈ " + player.getBlock(), "#7aa2f7")
        );

        wrapper.getChildren().addAll(nameLbl, portraitCard, hpBar, defenseRow);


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

    private VBox createEnemyArenaNode(Enemy enemy) {
        boolean isBoss = (encounter.getLevel() % 4 == 0);
        double imgSize = isBoss ? 185 : 138;
        VBox wrapper = new VBox(6);
        wrapper.setAlignment(Pos.CENTER);
        wrapper.setMaxHeight(Region.USE_PREF_SIZE);
        StackPane portraitCard = new StackPane();
        boolean isSelected = (enemy == selectedTarget);
        String rimHex = isSelected ? "#f7768e" : (isBoss ? "#e0af68" : "transparent");
        portraitCard.setStyle("-fx-border-color: " + rimHex + "; -fx-border-width: 3; -fx-border-radius: 16; -fx-cursor: hand;");
        portraitCard.setEffect(new DropShadow(isSelected ? 18 : 12, isSelected ? Color.web("#f7768e", 0.85) : Color.BLACK));
        Node art = roundCorners(loadEnemySprite(enemy.getEnemyName(), imgSize), imgSize);
        Label title = new Label(enemy.getEnemyName());
        title.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: white;");
        title.setEffect(new DropShadow(6, Color.BLACK));
        portraitCard.getChildren().addAll(art);


        int maxHp = enemyMaxHpMap.getOrDefault(enemy, Math.max(1, enemy.getHp()));
        StackPane hpBar = createHpBar(enemy.getHp(), maxHp, "#f7768e", imgSize);

        HBox statsRow = new HBox(6);
        statsRow.setAlignment(Pos.CENTER);
        statsRow.getChildren().add(createDefenseBadge("⚔ " + enemy.getAttackDamage(), "#f7768e"));
        if (enemy.getArmor() > 0) {
            statsRow.getChildren().add(createDefenseBadge("⛨ " + enemy.getArmor(), "#7dcfff"));
        }
        if (enemy.getBlock() > 0) {
            statsRow.getChildren().add(createDefenseBadge("◈ " + enemy.getBlock(), "#7aa2f7"));
        }
        if (enemy.getPoison() > 0) {
            statsRow.getChildren().add(createDefenseBadge("☠ " + enemy.getPoison(), "#9ece6a"));
        }
        if (enemy.getPoisonResistance() > 0) {
            int resPct = (int) Math.round(enemy.getPoisonResistance() * 100);
            statsRow.getChildren().add(createDefenseBadge("🛡☠ " + resPct + "%", "#bb9af7"));
        }


        wrapper.getChildren().addAll(title, portraitCard, hpBar, statsRow);
        wrapper.setOnMouseEntered(e -> {
            if (!isEnemyTurnRunning && !isSelected) {
                portraitCard.setStyle("-fx-border-color: #e0af68; -fx-border-width: 3; -fx-border-radius: 16; -fx-cursor: hand;");
                portraitCard.setScaleX(1.04);
                portraitCard.setScaleY(1.04);
            }
        });
        wrapper.setOnMouseExited(e -> {
            if (!isSelected) {
                portraitCard.setStyle("-fx-border-color: " + rimHex + "; -fx-border-width: 3; -fx-border-radius: 16; -fx-cursor: hand;");
                portraitCard.setScaleX(1.0);
                portraitCard.setScaleY(1.0);
            }
        });

        wrapper.setOnMouseClicked(e -> {
            if (!isEnemyTurnRunning) {
                selectedTarget = enemy;
                refreshCombatScreen("Target: " + enemy.getEnemyName());
            }
        });

        return wrapper;
    }

    // ==================== FAN HAND & DRAW PILE ====================
    private Pane createFanHandNode() {
        Pane handPane = new Pane();
        handPane.setPrefHeight(190);

        List<CardType> hand = player.getHand();
        int count = hand.size();
        if (count == 0) return handPane;

        // Wider spread and tighter angle so 6-10 cards remain easy to hover and select
        double cardWidth = 128;
        double maxSpan = 720.0;
        double spacing = count == 1 ? 0 : Math.min(132.0, (maxSpan - cardWidth) / (count - 1));
        double totalWidth = (count - 1) * spacing + cardWidth;
        double mid = (count - 1) / 2.0;

        handPane.setPrefWidth(totalWidth);
        handPane.setMinWidth(totalWidth);
        handPane.setMaxWidth(totalWidth);

        List<VBox> cardNodes = new ArrayList<>();
        double[] baseAngles = new double[count];
        double[] baseYs = new double[count];

        for (int i = 0; i < count; i++) {
            CardType card = hand.get(i);
            VBox cardNode = createCardVisual(card, true);

            double offsetFromCenter = i - mid;
            double angle = offsetFromCenter * Math.min(4.0, 22.0 / Math.max(1, count));
            double arcY = 18 + Math.abs(offsetFromCenter) * Math.min(5.5, 24.0 / Math.max(1, count));

            baseAngles[i] = angle;
            baseYs[i] = arcY;

            cardNode.setLayoutX(i * spacing);
            cardNode.setLayoutY(arcY);
            cardNode.setRotate(angle);
            cardNodes.add(cardNode);
        }

        // Add cards in display order; bring hovered card to front cleanly via child order
        handPane.getChildren().addAll(cardNodes);

        for (int i = 0; i < count; i++) {
            final int index = i;
            final VBox cardNode = cardNodes.get(i);

            cardNode.setOnMouseEntered(e -> {
                if (!isEnemyTurnRunning) {
                    cardNode.toFront();
                    cardNode.setRotate(0);
                    cardNode.setLayoutY(0);
                    cardNode.setScaleX(1.12);
                    cardNode.setScaleY(1.12);
                }
            });
            cardNode.setOnMouseExited(e -> {
                // Restore original stacking order so left-to-right overlap stays consistent
                handPane.getChildren().setAll(cardNodes);
                cardNode.setRotate(baseAngles[index]);
                cardNode.setLayoutY(baseYs[index]);
                cardNode.setScaleX(1.0);
                cardNode.setScaleY(1.0);
            });
            cardNode.setOnMouseClicked(e -> {
                if (!isEnemyTurnRunning) {
                    handlePlayCard(index);
                }
            });
        }

        return handPane;
    }

    private VBox createDrawPileNode() {
        StackPane back = new StackPane();
        back.setPrefSize(86, 120);
        back.setStyle("-fx-background-color: radial-gradient(center 50% 50%, radius 75%, #283048, #141722); -fx-border-color: #e0af68; -fx-border-width: 2; -fx-border-radius: 10; -fx-background-radius: 10; -fx-cursor: hand;");
        back.setEffect(new DropShadow(10, Color.BLACK));

        Region innerFrame = new Region();
        innerFrame.setStyle("-fx-border-color: rgba(122, 162, 247, 0.45); -fx-border-width: 1.5; -fx-border-radius: 6;");
        StackPane.setMargin(innerFrame, new Insets(5));

        Label bgGlyph = new Label("❖\n❖ ❖\n❖");
        bgGlyph.setStyle("-fx-font-size: 16px; -fx-text-fill: rgba(122, 162, 247, 0.14); -fx-text-alignment: center;");
        Label l1 = new Label("DECK");
        l1.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #7aa2f7;");
        Label l2 = new Label("" + player.getDeck().getCombatDeck().size());
        l2.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #e0af68;");
        Label l3 = new Label("/ " + player.getDeck().getPlayerDeck().size());
        l3.setStyle("-fx-font-size: 10px; -fx-text-fill: #a9b1d6;");
        VBox info = new VBox(1, l1, l2, l3);
        info.setAlignment(Pos.CENTER);
        back.getChildren().addAll(innerFrame, bgGlyph, info);
        back.setOnMouseClicked(e -> showDeckViewerDialog());

        VBox wrap = new VBox(back);
        wrap.setAlignment(Pos.CENTER);
        return wrap;
    }


    private VBox createCardVisual(CardType card, boolean checkEnergy) {
        VBox box = new VBox(6);
        box.setAlignment(Pos.TOP_CENTER);
        box.setPadding(new Insets(10));
        box.setPrefSize(128, 175);

        String catColor = switch (card.getCategory()) {
            case ATTACK -> "#f7768e";                   // Coral-red
            case BLOCK -> "#7aa2f7";                    // Blue
            case COMBO -> "#bb9af7";                    // Purple
            case POISON -> "#9ece6a";                   // Cyan
            case UTILITY, UTILITY_TARGET -> "#e0af68";  // Yellow
        };

        boolean affordable = !checkEnergy || player.canAfford(card);
        String opacity = affordable ? "1.0" : "0.55";

        box.setStyle("-fx-background-color: #1f2335; -fx-border-color: " + catColor + "; -fx-border-width: 2.5; -fx-border-radius: 10; -fx-background-radius: 10; -fx-cursor: hand; -fx-opacity: " + opacity + ";");
        box.setEffect(new DropShadow(10, Color.BLACK));

        HBox topRow = new HBox();
        topRow.setAlignment(Pos.CENTER_LEFT);
        StackPane energyOrb = new StackPane();
        Circle orb = new Circle(13, Color.web("#e0af68"));
        Label costLbl = new Label(String.valueOf(card.getEnergyCost()));
        costLbl.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #1a1b26;");
        energyOrb.getChildren().addAll(orb, costLbl);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label catLbl = new Label(card.getCategory().name());
        catLbl.setStyle("-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: " + catColor + ";");
        topRow.getChildren().addAll(energyOrb, spacer, catLbl);

        Label nameLbl = new Label(card.getCardName());
        nameLbl.setWrapText(true);
        nameLbl.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: white; -fx-text-alignment: center;");

        StackPane artFrame = new StackPane();
        artFrame.setPrefSize(124, 62);
        artFrame.setStyle("-fx-background-color: #16161e; -fx-border-color: " + catColor + "55; -fx-border-radius: 6; -fx-background-radius: 6;");
        Node cardArt = loadCardArt(card);
        artFrame.getChildren().add(cardArt);

        Label descLbl = new Label(buildCardEffectText(card));
        descLbl.setWrapText(true);
        descLbl.setStyle("-fx-font-size: 12px; -fx-text-fill: #c0caf5; -fx-text-alignment: center;");

        box.getChildren().addAll(topRow, nameLbl, artFrame, descLbl);
        return box;
    }

    private String buildCardEffectText(CardType card) {
        if (!card.getDescription().isEmpty()) {
            return card.getDescription();
        }
        List<String> parts = new ArrayList<>();
        if (card.getCategory() == CardType.CardCategory.POISON) {
            parts.add("Apply " + card.getDamage() + " Poison");
        } else if (card.getDamage() > 0) {
            parts.add("Deal " + card.getDamage() + " Damage");
        }
        if (card.getBlock() > 0) {
            parts.add("Gain " + card.getBlock() + " Block");
        }
        return String.join("\n", parts);
    }

    // ==================== COMBAT ACTIONS & SEQUENTIAL ENEMY TURN ====================
    private void handlePlayCard(int handIndex) {
        CardType card = player.getHand().get(handIndex);
        if (!player.canAfford(card)) {
            refreshCombatScreen("Not enough energy for " + card.getCardName() + "!");
            return;
        }
        if (card.requiresTarget() && (selectedTarget == null || !selectedTarget.isAlive())) {
            refreshCombatScreen("Click an enemy to target first!");
            return;
        }

        Enemy targetBefore = selectedTarget;
        int hpBefore = (targetBefore != null) ? targetBefore.getHp() : 0;
        int poisonBefore = (targetBefore != null) ? targetBefore.getPoison() : 0;

        if (player.playCard(handIndex, targetBefore)) {
            switch (card.getCategory()) {
                case ATTACK, COMBO -> SoundManager.play(SoundManager.SoundEffect.ATTACK);
                case BLOCK -> SoundManager.play(SoundManager.SoundEffect.BLOCK);
                case POISON -> SoundManager.play(SoundManager.SoundEffect.POISON);
                default -> SoundManager.play(SoundManager.SoundEffect.BLOCK);
            }

            String msg = "Played " + card.getCardName();
            Node targetNode = (targetBefore != null) ? enemyVisualMap.get(targetBefore) : null;

            refreshCombatScreen(msg);

            if (targetBefore != null && targetNode != null) {
                int dmgDealt = hpBefore - targetBefore.getHp();
                int poisonAdded = targetBefore.getPoison() - poisonBefore;
                if (dmgDealt > 0) {
                    playShakeAnimation(targetNode);
                    spawnFloatingText(targetNode, "-" + dmgDealt + " HP", "#f7768e");
                }
                if (poisonAdded > 0) {
                    spawnFloatingText(targetNode, "+" + poisonAdded + " Poison", "#9ece6a");
                } else if (card.getCategory() == CardType.CardCategory.POISON) {
                    spawnFloatingText(targetNode, "RESISTED!", "#bb9af7");
                }

            }
            if (card.getBlock() > 0 && heroVisualNode != null) {
                spawnFloatingText(heroVisualNode, "+" + card.getBlock() + " Block", "#7aa2f7");
            }
        }
    }

    private void handleEndTurn() {
        if (isEnemyTurnRunning) return;
        isEnemyTurnRunning = true;
        refreshCombatScreen("Enemies' Turn...");

        List<Enemy> livingEnemies = new ArrayList<>();
        for (Enemy e : encounter.getEnemies()) {
            if (e.isAlive()) livingEnemies.add(e);
        }

        SequentialTransition turnSequence = new SequentialTransition();

        for (Enemy enemy : livingEnemies) {
            PauseTransition preDelay = new PauseTransition(Duration.millis(550));
            preDelay.setOnFinished(e -> {
                if (!player.isAlive() || !enemy.isAlive()) return;

                Node enemyNode = enemyVisualMap.get(enemy);
                if (enemyNode != null) {
                    enemyNode.setStyle(enemyNode.getStyle() + "-fx-border-color: #e0af68; -fx-border-width: 4;");
                }

                if (enemy.getPoison() > 0) {
                    int pDmg = enemy.triggerPoison();
                    SoundManager.play(SoundManager.SoundEffect.POISON);
                    if (bannerLabel != null) {
                        bannerLabel.setText(enemy.getEnemyName() + " suffers " + pDmg + " poison damage!");
                    }
                    if (enemyNode != null) {
                        playShakeAnimation(enemyNode);
                        spawnFloatingText(enemyNode, "-" + pDmg + " Poison", "#9ece6a");
                    }
                }

                if (enemy.isAlive()) {
                    if (enemy.tryRestoreBlock() && enemyNode != null) {
                        spawnFloatingText(enemyNode, "+Block!", "#7aa2f7");
                    }
                    if (enemyNode != null) {
                        playLungeAnimation(enemyNode);
                    }
                    int dmgTaken = player.takeDamage(enemy.getAttackDamage());

                    if (dmgTaken == -1) {
                        SoundManager.play(SoundManager.SoundEffect.DODGE);
                        if (bannerLabel != null) bannerLabel.setText(enemy.getEnemyName() + " attacks — YOU DODGED!");
                        spawnFloatingText(heroVisualNode, "DODGE!", "#9ece6a");
                    } else if (dmgTaken == 0) {
                        SoundManager.play(SoundManager.SoundEffect.BLOCK);
                        if (bannerLabel != null) bannerLabel.setText(enemy.getEnemyName() + " attacks — BLOCKED / ARMORED!");
                        spawnFloatingText(heroVisualNode, "BLOCKED!", "#7aa2f7");
                    } else {
                        SoundManager.play(SoundManager.SoundEffect.HIT_TAKEN);
                        if (bannerLabel != null) {
                            bannerLabel.setText(enemy.getEnemyName() + " hits you for " + dmgTaken + " HP!");
                        }
                        playShakeAnimation(heroVisualNode);
                        spawnFloatingText(heroVisualNode, "-" + dmgTaken + " HP", "#f7768e");
                    }
                }
            });

            PauseTransition postDelay = new PauseTransition(Duration.millis(750));
            postDelay.setOnFinished(e -> {
                refreshCombatScreen(bannerLabel != null ? bannerLabel.getText() : "Enemies' Turn...");
            });

            turnSequence.getChildren().addAll(preDelay, postDelay);
        }

        turnSequence.setOnFinished(e -> {
            isEnemyTurnRunning = false;
            if (player.isAlive() && encounter.hasAliveEnemies()) {
                player.startNewTurn();
                refreshCombatScreen("Your Turn!");
            } else {
                refreshCombatScreen("");
            }
        });

        turnSequence.play();
    }


    private void playLungeAnimation(Node node) {
        TranslateTransition lunge = new TranslateTransition(Duration.millis(130), node);
        lunge.setFromX(0);
        lunge.setByX(-24);
        lunge.setCycleCount(2);
        lunge.setAutoReverse(true);
        lunge.play();
    }

    private void playShakeAnimation(Node node) {
        if (node == null) return;
        TranslateTransition shake = new TranslateTransition(Duration.millis(60), node);
        shake.setFromX(0);
        shake.setByX(10);
        shake.setCycleCount(4);
        shake.setAutoReverse(true);
        shake.play();
    }

    private void spawnFloatingText(Node targetNode, String text, String colorHex) {
        if (floatingTextLayer == null || targetNode == null) return;
        Label popup = new Label(text);
        popup.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: " + colorHex + ";");
        popup.setEffect(new DropShadow(8, Color.BLACK));

        var bounds = targetNode.localToScene(targetNode.getBoundsInLocal());
        var localPos = floatingTextLayer.sceneToLocal(bounds.getMinX() + bounds.getWidth() / 2 - 38, bounds.getMinY());
        popup.setLayoutX(Math.max(10, localPos.getX()));
        popup.setLayoutY(Math.max(10, localPos.getY()));

        floatingTextLayer.getChildren().add(popup);

        TranslateTransition floatUp = new TranslateTransition(Duration.millis(1750), popup);
        floatUp.setByY(-55);

        PauseTransition holdVisible = new PauseTransition(Duration.millis(950));
        FadeTransition fade = new FadeTransition(Duration.millis(800), popup);
        fade.setFromValue(1.0);
        fade.setToValue(0.0);
        SequentialTransition fadeSequence = new SequentialTransition(holdVisible, fade);

        ParallelTransition anim = new ParallelTransition(floatUp, fadeSequence);
        anim.setOnFinished(e -> floatingTextLayer.getChildren().remove(popup));
        anim.play();
    }

    // ==================== BETWEEN BATTLES ====================
    private void handleBattleVictory() {
        int earnedCredits = encounter.getBattleCreditReward();
        int gainedDodge = player.gainDodge(5);
        player.gainCredits(earnedCredits);
        player.prepareBattleFlags();

        if (player.getCurrentDodge() >= 15) {
            showDodgeCashInScreen(earnedCredits, gainedDodge);
        } else if (encounter.getLevel() % 4 == 0) {
            showCardDraftScreen(false);
        } else {
            showPathChoiceScreen();
        }
    }

    private void showDodgeCashInScreen(int earnedCredits, int gainedDodge) {
        VBox box = new VBox(15);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(30));
        box.setStyle(getActBackgroundStyle(getCurrentAct()));

        Label title = new Label("Victory! +" + earnedCredits + " Credits | +" + gainedDodge + "% Dodge");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #9ece6a;");
        Label sub = new Label("Current Dodge: " + player.getCurrentDodge() + "% — Trade Dodge for permanent evolution?");
        sub.setStyle("-fx-font-size: 16px; -fx-text-fill: #c0caf5;");

        box.getChildren().addAll(title, sub);

        Runnable nextStep = () -> {
            if (encounter.getLevel() % 4 == 0) showCardDraftScreen(false);
            else showPathChoiceScreen();
        };

        int dodge = player.getCurrentDodge();
        if (dodge >= 15 && player.getBaseDodge() < 15) {
            Button b1 = createStyledButton("Spend 15% Dodge -> +5% Base Dodge (Now: " + player.getBaseDodge() + "%)", "#7aa2f7");
            b1.setPrefWidth(480);
            b1.setOnAction(e -> {
                player.cashInDodge(15);
                player.increaseBaseDodge(5);
                nextStep.run();
            });
            box.getChildren().add(b1);
        }
        if (dodge >= 20) {
            Button b2 = createStyledButton("Spend 20% Dodge -> +5% Max Dodge Cap (Now: " + player.getMaxDodge() + "%)", "#7aa2f7");
            b2.setPrefWidth(480);
            b2.setOnAction(e -> {
                player.cashInDodge(20);
                player.increaseMaxDodge(5);
                nextStep.run();
            });
            box.getChildren().add(b2);
        }
        if (dodge >= 25 && !player.isHasDodgeBoost()) {
            Button b3 = createStyledButton("Spend 25% Dodge -> Unlock 2x Dodge Boost (1/battle)", "#bb9af7");
            b3.setPrefWidth(480);
            b3.setOnAction(e -> {
                player.cashInDodge(25);
                player.learnDodgeBoost();
                nextStep.run();
            });
            box.getChildren().add(b3);
        }
        if (dodge >= 25 && player.canUpgradeEnergyWithDodge()) {
            Button b4 = createStyledButton("Spend 25% Dodge -> +1 Base Energy (Now: " + player.getBaseEnergy() + "/" + player.getMaxEnergy() + ")", "#e0af68");
            b4.setPrefWidth(480);
            b4.setOnAction(e -> {
                player.cashInDodge(25);
                player.increaseBaseEnergy(1);
                player.incrementDodgeEnergyUpgrades();
                nextStep.run();
            });
            box.getChildren().add(b4);
        }

        Button keepBtn = createStyledButton("Keep Dodge & Move On", "#565f89");
        keepBtn.setOnAction(e -> nextStep.run());
        box.getChildren().add(keepBtn);

        setTop(createTopStatusBar());
        setCenter(box);
        setBottom(null);
    }

    private void showPathChoiceScreen() {
        encounter.resetEncounterFlags();

        VBox box = new VBox(22);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(25));
        box.setStyle(getActBackgroundStyle(getCurrentAct()));

        boolean justBeatBoss = (encounter.getLevel() % 4 == 0);
        String headerText = justBeatBoss
                ? "Act " + getCurrentAct() + " Boss Defeated! Evolve to Next Sector"
                : "Sector Cleared! Choose Your Path";
        boolean isBossNext = ((encounter.getLevel() + 1) % 4 == 0);
        Label title = new Label(headerText);
        title.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: #7dcfff;");
        title.setEffect(new DropShadow(10, Color.BLACK));

        HBox timelineBox = createActTimelineNode();

        HBox pathCardsRow = new HBox(20);
        pathCardsRow.setAlignment(Pos.CENTER);

        VBox standardCard = createPathCard(
                isBossNext ? "Boss Battle" : "Standard Battle",
                "/images/paths/path_battle.png",
                "Normal threat level.\nEarn credits & +5% Dodge.",
                "#f7768e",
                () -> {
                    encounter.setEliteBattle(false);
                    encounter.lvlIncrease();
                    startNextBattle();
                }
        );

        VBox eliteCard = createPathCard(
                "Elite Battle",
                "/images/paths/path_elite.png",
                "High danger (+2 CP).\nHigher credit payout!",
                "#e0af68",
                () -> {
                    encounter.setEliteBattle(true);
                    encounter.lvlIncrease();
                    startNextBattle();
                }
        );

        VBox restCard = createPathCard(
                "Rest at Outpost",
                "/images/paths/path_rest.png",
                "Heal +10 HP.\nOptional card burn (10c).",
                "#9ece6a",
                () -> {
                    player.restoreHealth(10);
                    showRestScreen();
                }
        );

        VBox shopCard = createPathCard(
                "Merchant Shop",
                "/images/paths/path_shop.png",
                "Buy potions & unique gear.\nBurn cards (15c).",
                "#7dcfff",
                this::showShopScreen
        );

        if (isBossNext) {
            pathCardsRow.getChildren().addAll(standardCard, restCard, shopCard);
        } else {
            pathCardsRow.getChildren().addAll(standardCard, eliteCard, restCard, shopCard);
        }

        HBox coinRow = new HBox(createCoinBadge());
        coinRow.setAlignment(Pos.CENTER);
        box.getChildren().addAll(coinRow, title, timelineBox, pathCardsRow);

        setTop(createTopStatusBar());
        setCenter(box);
        setBottom(null);
    }

    private HBox createActTimelineNode() {
        HBox timeline = new HBox(12);
        timeline.setAlignment(Pos.CENTER);
        timeline.setPadding(new Insets(10, 22, 10, 22));
        timeline.setMaxWidth(760);
        timeline.setStyle("-fx-background-color: rgba(22, 22, 30, 0.85); -fx-border-color: #414868; -fx-border-width: 2; -fx-border-radius: 12; -fx-background-radius: 12;");

        int nextLevel = encounter.getLevel() + 1;
        int nextAct = ((nextLevel - 1) / 4) + 1;
        int stepInAct = ((nextLevel - 1) % 4) + 1;

        for (int step = 1; step <= 4; step++) {
            boolean isBossStep = (step == 4);
            boolean isCompleted = (step < stepInAct);
            boolean isNext = (step == stepInAct);

            String stepText = isBossStep ? "★ ACT " + nextAct + " BOSS ★" : "Battle " + step;
            String bgColor = isNext ? (isBossStep ? "#f7768e" : "#7aa2f7") : (isCompleted ? "#24283b" : "#1a1b26");
            String textColor = isNext ? "#16161e" : (isCompleted ? "#9ece6a" : "#565f89");
            String borderColor = isNext ? "#e0af68" : (isCompleted ? "#9ece6a" : "#292e42");

            Label stepLbl = new Label(isCompleted ? "✓ " + stepText : stepText);
            stepLbl.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + textColor + ";"
                    + "-fx-background-color: " + bgColor + "; -fx-border-color: " + borderColor + ";"
                    + "-fx-border-width: 2; -fx-padding: 6 14; -fx-background-radius: 8; -fx-border-radius: 8;");

            timeline.getChildren().add(stepLbl);

            if (step < 4) {
                Label arrow = new Label("→");
                arrow.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #565f89;");
                timeline.getChildren().add(arrow);
            }
        }
        return timeline;
    }

    private VBox createPathCard(String titleText, String imagePath, String descText, String
            accentColor, Runnable
                                        onSelect) {
        VBox card = new VBox(12);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(16));
        card.setPrefSize(215, 275);
        card.setStyle("-fx-background-color: rgba(31, 35, 53, 0.94); -fx-border-color: " + accentColor + ";"
                + "-fx-border-width: 2.5; -fx-border-radius: 14; -fx-background-radius: 14; -fx-cursor: hand;");
        card.setEffect(new DropShadow(12, Color.BLACK));

        Label title = new Label(titleText);
        title.setStyle("-fx-font-size: 17px; -fx-font-weight: bold; -fx-text-fill: " + accentColor + ";");

        Node iconNode = loadImageView(imagePath, 115, 115);
        if (iconNode == null) {
            StackPane fallback = new StackPane();
            fallback.setPrefSize(115, 115);
            fallback.setStyle("-fx-background-color: #16161e; -fx-border-color: " + accentColor + "; -fx-border-radius: 10; -fx-background-radius: 10;");
            Label fallbackLbl = new Label(titleText.substring(0, 1));
            fallbackLbl.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: " + accentColor + ";");
            fallback.getChildren().add(fallbackLbl);
            iconNode = fallback;
        }

        Label desc = new Label(descText);
        desc.setWrapText(true);
        desc.setStyle("-fx-font-size: 12px; -fx-text-fill: #c0caf5; -fx-text-alignment: center;");

        card.getChildren().addAll(title, iconNode, desc);

        card.setOnMouseEntered(e -> {
            card.setScaleX(1.05);
            card.setScaleY(1.05);
        });
        card.setOnMouseExited(e -> {
            card.setScaleX(1.0);
            card.setScaleY(1.0);
        });
        card.setOnMouseClicked(e -> onSelect.run());

        return card;
    }


    private void showRestScreen() {
        HBox coinRow = new HBox(createCoinBadge());
        coinRow.setAlignment(Pos.CENTER);
        VBox box = new VBox(20);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(30));
        box.setStyle(getActBackgroundStyle(getCurrentAct()));

        Label title = new Label("Rested! Recovered up to 10 HP.");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #9ece6a;");

        Button burnBtn = createStyledButton("Burn a Card from Deck (10 Credits)", "#e0af68");
        burnBtn.setDisable(player.getCredits() < 10);
        burnBtn.setOnAction(e -> openRemoveCardDialog(10, () -> {
            encounter.lvlIncrease();
            startNextBattle();
        }));

        Button continueBtn = createStyledButton("Continue Journey", "#7aa2f7");
        continueBtn.setOnAction(e -> {
            encounter.lvlIncrease();
            startNextBattle();
        });

        box.getChildren().addAll(title, coinRow, burnBtn, continueBtn);
        setTop(createTopStatusBar());
        setCenter(box);
    }

    private void showShopScreen() {
        HBox coinRow = new HBox(createCoinBadge());
        coinRow.setAlignment(Pos.CENTER);
        VBox box = new VBox(16);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(25));
        box.setStyle(getActBackgroundStyle(getCurrentAct()));

        Label title = new Label("Merchant's Shop (Credits: " + player.getCredits() + ")");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #e0af68;");

        FlowPane itemsPane = new FlowPane(14, 14);
        itemsPane.setAlignment(Pos.CENTER);
        itemsPane.setMaxWidth(800);

        for (ItemType item : ItemType.values()) {
            if (player.hasUniqueItem(item)) continue;
            String durText = item.getDuration() > 1 ? " (" + item.getDuration() + " turns)" : "";
            Button itemBtn = createStyledButton(
                    item.getItemName() + " — " + item.getItemCost() + "c\n+" + item.getEffectPower() + " " + item.getCategory() + durText,
                    "#1f2335"
            );
            itemBtn.setStyle(itemBtn.getStyle() + "-fx-border-color: #e0af68; -fx-border-width: 2; -fx-text-fill: white;");
            itemBtn.setDisable(player.getCredits() < item.getItemCost());
            itemBtn.setOnAction(e -> {
                if (player.spendCredits(item.getItemCost())) {
                    if (item.isUnique()) player.addUniqueItem(item);
                    else player.addItem(item);
                    showShopScreen();
                }
            });
            itemsPane.getChildren().add(itemBtn);
        }

        Button burnBtn = createStyledButton("Burn a Card from Deck (15 Credits)", "#f7768e");
        burnBtn.setDisable(player.getCredits() < 15);
        burnBtn.setOnAction(e -> openRemoveCardDialog(15, this::showShopScreen));

        Button leaveBtn = createStyledButton("Leave Shop -> Next Battle", "#9ece6a");
        leaveBtn.setOnAction(e -> {
            encounter.lvlIncrease();
            startNextBattle();
        });

        box.getChildren().addAll(title, coinRow, itemsPane, burnBtn, leaveBtn);
        setTop(createTopStatusBar());
        setCenter(box);
    }

    private void showGameOverScreen() {
        VBox box = new VBox(20);
        box.setAlignment(Pos.CENTER);
        box.setStyle("-fx-background-color: #16161e;");

        Label title = new Label("EXTINCTION — YOU DIED!");
        title.setStyle("-fx-font-size: 36px; -fx-font-weight: bold; -fx-text-fill: #f7768e;");

        Label stats = new Label("Hero: " + player.getPlayerName() + " | Level Reached: " + encounter.getLevel());
        stats.setStyle("-fx-font-size: 18px; -fx-text-fill: #c0caf5;");

        Button restartBtn = createStyledButton("Evolve Again", "#9ece6a");
        restartBtn.setOnAction(e -> showStartScreen());

        box.getChildren().addAll(title, stats, restartBtn);
        setCenter(box);
        setBottom(null);
    }

    // ==================== DIALOGS & ASSET LOADING ====================
    private void openInventoryDialog() {
        if (player.getInventory().isEmpty()) {
            refreshCombatScreen("Inventory is empty!");
            return;
        }
        ChoiceDialog<ItemType> dialog = new ChoiceDialog<>(player.getInventory().get(0), player.getInventory());
        dialog.setTitle("Consumables");
        dialog.setHeaderText("Choose an item to use:");
        dialog.showAndWait().ifPresent(item -> {
            player.useItem(item);
            refreshCombatScreen("Used " + item.getItemName() + "!");
            if (heroVisualNode != null) {
                spawnFloatingText(heroVisualNode, "+" + item.getEffectPower() + " " + item.getCategory(), "#9ece6a");
            }
        });
    }

    private void openRemoveCardDialog(int cost, Runnable onComplete) {
        List<CardType> deck = new ArrayList<>(player.getDeck().getPlayerDeck());
        if (deck.isEmpty()) return;

        ChoiceDialog<CardType> dialog = new ChoiceDialog<>(deck.get(0), deck);
        dialog.setTitle("Burn Card");
        dialog.setHeaderText("Select a card to permanently remove (" + cost + " credits):");
        dialog.showAndWait().ifPresent(card -> {
            if (player.spendCredits(cost)) {
                player.getDeck().removeCard(card);
                onComplete.run();
            }
        });
    }

    private void showDeckViewerDialog() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Your Deck");
        alert.setHeaderText("Permanent Deck (" + player.getDeck().getPlayerDeck().size() + " cards) | Remaining in Draw Pile: " + player.getDeck().getCombatDeck().size());

        StringBuilder sb = new StringBuilder();
        for (CardType c : player.getDeck().getPlayerDeck()) {
            sb.append("• ").append(c.getCardName())
                    .append(" [Cost ").append(c.getEnergyCost()).append("] — ")
                    .append(buildCardEffectText(c).replace("\n", ", ")).append("\n");
        }
        alert.setContentText(sb.toString());
        alert.showAndWait();
    }

    // ==================== HELPERS & SPRITE LOADERS ====================
    private HBox createTopStatusBar() {
        HBox bar = new HBox(32);
        bar.setAlignment(Pos.CENTER);
        bar.setPadding(new Insets(10, 20, 10, 20));
        bar.setStyle("-fx-background-color: #16161e; -fx-border-color: #292e42; -fx-border-width: 0 0 2 0;");

        String actName = switch (getCurrentAct()) {
            case 1 -> "Act I: Deep Ocean";
            case 2 -> "Act II: The Wildlands";
            case 3 -> "Act III: High Mountains";
            default -> "Act IV: Outer Space";
        };

        bar.getChildren().addAll(
                createStatLabel(actName, "#7dcfff"),
                createStatLabel("Level: " + encounter.getLevel(), "#bb9af7")
        );
        return bar;
    }

    private int getCurrentAct() {
        if (encounter == null) return 1;
        return ((encounter.getLevel() - 1) / 4) + 1;
    }

    private String getActBackgroundStyle(int act) {
        return switch (act) {
            case 1 -> "-fx-background-color: linear-gradient(to bottom, #0f2027, #203a43, #16161e);";
            case 2 -> "-fx-background-color: linear-gradient(to bottom, #132a13, #1b3a2b, #16161e);";
            case 3 -> "-fx-background-color: linear-gradient(to bottom, #2b2d42, #3d405b, #16161e);";
            default -> "-fx-background-color: linear-gradient(to bottom, #0b091a, #1d1135, #16161e);";
        };
    }

    private ImageView loadActBackgroundImage(int act) {
        String filename = switch (act) {
            case 1 -> "/images/backgrounds/bg_ocean.png";
            case 2 -> "/images/backgrounds/bg_land.png";
            case 3 -> "/images/backgrounds/bg_mountain.png";
            default -> "/images/backgrounds/bg_space.png";
        };
        return loadImageView(filename, 0, 0);
    }

    private Node roundCorners(Node node, double size) {
        Rectangle clip = new Rectangle(size, size);
        clip.setArcWidth(28);
        clip.setArcHeight(28);
        node.setClip(clip);
        return node;
    }

    private Node loadHeroSprite(int act) {
        String path = switch (act) {
            case 1 -> "/images/hero/hero_act1.png";
            case 2 -> "/images/hero/hero_act2.png";
            case 3 -> "/images/hero/hero_act3.png";
            default -> "/images/hero/hero_act4.png";
        };


        ImageView iv = loadImageView(path, 195, 195);
        if (iv != null) {
            iv.setSmooth(true);
            return iv;
        }

        StackPane fallback = new StackPane();
        fallback.setPrefSize(195, 195);
        fallback.setStyle("-fx-background-color: #24283b; -fx-border-color: #7aa2f7; -fx-border-width: 2; -fx-border-radius: 16; -fx-background-radius: 16;");
        Label placeholder = new Label("HJÄLTE");
        placeholder.setStyle("-fx-text-fill: #a9b1d6; -fx-font-weight: bold;");
        fallback.getChildren().add(placeholder);
        return fallback;
    }


    private Node loadEnemySprite(String enemyName, double size) {
        String cleanName = enemyName.toLowerCase().replaceAll("[^a-z0-9]", "");
        ImageView img = loadImageView("/images/enemies/" + cleanName + ".png", size, size);
        if (img != null) return img;

        StackPane placeholder = new StackPane();
        placeholder.setPrefSize(size - 10, size - 10);
        placeholder.setStyle("-fx-background-color: #1f2335; -fx-border-color: #f7768e; -fx-border-radius: 12; -fx-background-radius: 12;");
        Label icon = new Label("FOE");
        icon.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #f7768e;");
        placeholder.getChildren().add(icon);
        return placeholder;
    }

    private Node loadCardArt(CardType card) {
        String cleanName = card.name().toLowerCase();
        ImageView img = loadImageView("/images/cards/" + cleanName + ".png", 120, 62);
        if (img != null) return img;

        String symbol = switch (card.getCategory()) {
            case ATTACK -> "⚔";
            case BLOCK -> "⛨";
            case COMBO -> "✦";
            case POISON -> "☠";
            case UTILITY, UTILITY_TARGET -> "⚡";
        };
        String glowHex = switch (card.getCategory()) {
            case ATTACK -> "#f7768e";
            case BLOCK -> "#7aa2f7";
            case COMBO -> "#bb9af7";
            case POISON -> "#9ece6a";
            case UTILITY, UTILITY_TARGET -> "#e0af68";
        };
        Label lbl = new Label(symbol);
        lbl.setStyle("-fx-font-size: 32px; -fx-text-fill: " + glowHex + ";");
        lbl.setEffect(new DropShadow(10, Color.web(glowHex, 0.7)));
        return lbl;
    }


    private ImageView loadImageView(String resourcePath, double width, double height) {
        try {
            InputStream is = getClass().getResourceAsStream(resourcePath);
            if (is != null) {
                ImageView iv = new ImageView(new Image(is));
                if (width > 0) iv.setFitWidth(width);
                if (height > 0) iv.setFitHeight(height);
                iv.setPreserveRatio(true);
                return iv;
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    private StackPane createHpBar(int current, int max, String barColor, double width) {
        StackPane stack = new StackPane();
        stack.setPrefHeight(19);
        stack.setMaxWidth(width);

        ProgressBar pb = new ProgressBar(Math.max(0, Math.min(1.0, (double) current / Math.max(1, max))));
        pb.setPrefWidth(width);
        pb.setPrefHeight(19);
        pb.setStyle("-fx-accent: " + barColor + "; -fx-control-inner-background: #16161e;");

        Label txt = new Label(current + " / " + max + " HP");
        txt.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: white;");
        txt.setEffect(new DropShadow(4, Color.BLACK));

        stack.getChildren().addAll(pb, txt);
        return stack;
    }


    private Label createDefenseBadge(String text, String colorHex) {
        Label l = new Label(text);
        l.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + colorHex + "; -fx-background-color: #16161e; -fx-padding: 4 9; -fx-background-radius: 6;");
        return l;
    }

    private Enemy getFirstLivingEnemy() {
        for (Enemy e : encounter.getEnemies()) {
            if (e.isAlive()) return e;
        }
        return null;
    }

    private Label createStatLabel(String text, String colorHex) {
        Label l = new Label(text);
        l.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: " + colorHex + ";");
        return l;
    }
    private HBox createCoinBadge() {
        Circle coinIcon = new Circle(8, Color.web("#e0af68"));
        coinIcon.setStroke(Color.web("#ff9e64"));
        coinIcon.setStrokeWidth(2);

        Label amountLbl = new Label(String.valueOf(player.getCredits()));
        amountLbl.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #e0af68;");

        HBox badge = new HBox(8, coinIcon, amountLbl);
        badge.setAlignment(Pos.CENTER);
        badge.setStyle("-fx-background-color: #1f2335; -fx-border-color: #e0af68; -fx-border-width: 1.5; -fx-border-radius: 12; -fx-background-radius: 12; -fx-padding: 5 14;");
        return badge;
    }

    private Button createStyledButton(String label, String accentHex) {
        Button b = new Button(label);
        String baseCss = "-fx-background-color: #1f2335; -fx-text-fill: " + accentHex + "; -fx-border-color: " + accentHex + "; -fx-border-width: 2; -fx-border-radius: 10; -fx-background-radius: 10; -fx-font-weight: bold; -fx-font-size: 13px; -fx-padding: 9 16; -fx-cursor: hand;";
        b.setStyle(baseCss);
        b.setEffect(new DropShadow(8, Color.web(accentHex, 0.4)));
        b.setOnMouseEntered(ev -> b.setStyle(baseCss.replace("#1f2335", "#292e42")));
        b.setOnMouseExited(ev -> b.setStyle(baseCss));
        return b;
    }

}
