package se.william.firstgameturnbasedcard;

import javafx.animation.PauseTransition;
import javafx.animation.SequentialTransition;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;

import javafx.scene.image.ImageView;
import javafx.scene.layout.*;

import javafx.util.Duration;

import se.william.firstgameturnbasedcard.model.*;
import se.william.firstgameturnbasedcard.ui.StartScreen;
import se.william.firstgameturnbasedcard.ui.*;

import java.util.*;

public class GameUI extends VBox {

    private final BorderPane contentPane = new BorderPane();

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
        VBox.setVgrow(contentPane, Priority.ALWAYS);
        getChildren().addAll(createTopStatusBar(), contentPane);
        showStartScreen();
    }

    private void updateTopBar() {
        if (!getChildren().isEmpty()) {
            getChildren().set(0, createTopStatusBar());
        }
    }

    // ==================== 1. START SCREEN ====================
    private void showStartScreen() {
        player = null;
        encounter = null;
        updateTopBar();
        StartScreen startScreen = new StartScreen(UIUtils.getActBackgroundStyle(1), playerName -> {
            player = new Player(playerName);
            encounter = new EncounterLogic();
            draftPicksLeft = 3;
            showTutorialScreen(playerName);
        });
        contentPane.setCenter(startScreen);
        contentPane.setBottom(null);
        SoundManager.playActMusic(1, false);
    }

    private void showTutorialScreen(String playerName) {
        updateTopBar();
        contentPane.setBottom(null);
        contentPane.setCenter(new TutorialScreen(playerName, () -> showCardDraftScreen(true)));
    }

    // ==================== 2. CARD DRAFT / BOSS CARD REWARD ====================
    private void showCardDraftScreen(boolean isStartingDraft) {
        updateTopBar();
        contentPane.setCenter(new CardDraftScreen(player, getCurrentAct(), encounter.getLevel(), isStartingDraft, draftPicksLeft, () -> {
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
        }));
        contentPane.setBottom(null);
    }

    // ==================== 2B. BOSS EVOLUTION REWARD ====================
    private void showBossRelicRewardScreen() {
        updateTopBar();
        contentPane.setCenter(new BossRelicRewardScreen(player, getCurrentAct(), this::showPathChoiceScreen));
        contentPane.setBottom(null);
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
        SoundManager.playActMusic(getCurrentAct(), isBossLevel);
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

        updateTopBar();

        // --- CENTER: 2D ARENA ---
        StackPane arenaStack = new StackPane();
        arenaStack.setMinSize(0, 0);
        javafx.scene.shape.Rectangle arenaClip = new javafx.scene.shape.Rectangle();
        arenaClip.widthProperty().bind(arenaStack.widthProperty());
        arenaClip.heightProperty().bind(arenaStack.heightProperty());
        arenaStack.setClip(arenaClip);

        arenaStack.setStyle(UIUtils.getActBackgroundStyle(getCurrentAct()));

        ImageView bgView = SpriteLoader.loadActBackgroundImage(getCurrentAct());
        if (bgView != null) {
            bgView.fitWidthProperty().bind(arenaStack.widthProperty());
            bgView.fitHeightProperty().bind(arenaStack.heightProperty());
            bgView.setPreserveRatio(false);
            bgView.setOpacity(0.88);
            arenaStack.getChildren().add(bgView);
        }

        BorderPane arenaContent = new BorderPane();
        arenaContent.setPadding(new Insets(4, 25, 4, 25));

        boolean isBossBanner = statusBannerText != null && statusBannerText.contains("BOSS");
        String bannerColor = isBossBanner ? "#f7768e" : "#e0af68";
        bannerLabel = new Label(statusBannerText != null ? statusBannerText : "");
        bannerLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: " + bannerColor + "; "
                + "-fx-background-color: rgba(16, 18, 28, 0.94); -fx-border-color: " + bannerColor + "88; "
                + "-fx-border-width: 1.5; -fx-border-radius: 12; -fx-padding: 7 22; -fx-background-radius: 12;");
        HBox bannerBox = new HBox(bannerLabel);
        bannerBox.setAlignment(Pos.CENTER);

        arenaContent.setTop(bannerBox);

        HBox battlefield = new HBox(20);
        battlefield.setAlignment(Pos.CENTER);
        battlefield.setPadding(new Insets(0, 20, 0, 20));

        heroVisualNode = CombatArenaComponents.createHeroArenaNode(player, getCurrentAct());
        Region arenaGap = new Region();
        HBox.setHgrow(arenaGap, Priority.ALWAYS);

        HBox enemiesRow = new HBox(12);
        enemiesRow.setAlignment(Pos.CENTER);

        enemyVisualMap.clear();
        boolean isBoss = (encounter.getLevel() % 4 == 0);
        for (Enemy enemy : encounter.getEnemies()) {
            if (enemy.isAlive()) {
                VBox enemyNode = CombatArenaComponents.createEnemyArenaNode(
                        enemy,
                        isBoss,
                        selectedTarget,
                        enemyMaxHpMap,
                        isEnemyTurnRunning,
                        target -> {
                            selectedTarget = target;
                            refreshCombatScreen("Target: " + target.getEnemyName());
                        }
                );
                enemyVisualMap.put(enemy, enemyNode);
                enemiesRow.getChildren().add(enemyNode);
            }
        }
        battlefield.getChildren().addAll(heroVisualNode, arenaGap, enemiesRow);
        arenaContent.setCenter(battlefield);

        floatingTextLayer = new Pane();
        floatingTextLayer.setMouseTransparent(true);

        arenaStack.getChildren().addAll(arenaContent, floatingTextLayer);
        contentPane.setCenter(arenaStack);

        // --- BOTTOM: ENERGY + DRAW PILE + FAN HAND + ICONS ---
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
                CombatArenaComponents.createDrawPileNode(player, this::showDeckViewerDialog)
        );
        bottomBar.setLeft(leftBottomBox);

        Pane fanHand = CombatArenaComponents.createFanHandNode(player, isEnemyTurnRunning, this::handlePlayCard);
        fanHand.setDisable(isEnemyTurnRunning);
        BorderPane.setAlignment(fanHand, Pos.CENTER);
        bottomBar.setCenter(fanHand);

        // --- HÖGERSIDAN: BACKPACK & END TURN IKONER ---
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
                this::openInventoryDialog
        );

        VBox endTurnNode = createHudActionTile(
                "/images/icons/icon_end_turn.png",
                "⏳",
                "END TURN",
                "#f87171",
                isEnemyTurnRunning,
                this::handleEndTurn
        );

        rightControls.getChildren().addAll(endTurnNode, bagNode);

        if (player.isHasDodgeBoost() && !player.isUsedDodgeBoost()) {
            VBox dodgeNode = createHudActionTile(
                    "/images/icons/icon_dodge.png",
                    "»",
                    "2X DODGE",
                    "#c084fc",
                    isEnemyTurnRunning,
                    () -> {
                        player.activateDodgeBoost();
                        player.dodgeDoubleUsed();
                        refreshCombatScreen("Dodge Boost Active! (" + player.getEffectiveDodge() + "%)");
                        CombatAnimator.spawnFloatingText(floatingTextLayer, heroVisualNode, "2x DODGE!", "#bb9af7");
                    }
            );
            rightControls.getChildren().add(dodgeNode);
        }
        bottomBar.setRight(rightControls);
        contentPane.setBottom(bottomBar);
    }    // ==================== COMBAT ACTIONS & SEQUENTIAL ENEMY TURN ====================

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
        Node oldTargetNode = (targetBefore != null) ? enemyVisualMap.get(targetBefore) : null;

        // Hämta det klickade kortets startposition i handen INNAN skärmen ritas om
        Double cardStartX = null;
        Double cardStartY = null;
        if (contentPane.getBottom() instanceof BorderPane bottomBar && bottomBar.getCenter() instanceof Pane handPane) {
            if (handIndex >= 0 && handIndex < handPane.getChildren().size()) {
                Node clickedCardNode = handPane.getChildren().get(handIndex);
                var cBounds = clickedCardNode.localToScene(clickedCardNode.getBoundsInLocal());
                cardStartX = cBounds.getMinX() + cBounds.getWidth() / 2.0;
                cardStartY = cBounds.getMinY() + cBounds.getHeight() / 2.0;
            }
        }

        // Spara fiendens position INNAN skärmen ritas om!
        Double targetSceneX = null;
        Double targetSceneY = null;
        if (oldTargetNode != null) {
            var bounds = oldTargetNode.localToScene(oldTargetNode.getBoundsInLocal());
            targetSceneX = bounds.getMinX() + bounds.getWidth() / 2.0;
            targetSceneY = bounds.getMinY() + bounds.getHeight() / 2.0;
        }

        int hpBefore = (targetBefore != null) ? targetBefore.getHp() : 0;
        int enemyBlockBefore = (targetBefore != null) ? targetBefore.getBlock() : 0;
        int poisonBefore = (targetBefore != null) ? targetBefore.getPoison() : 0;
        int playerBlockBefore = player.getBlock();
        int playerEnergyBefore = player.getEnergy() - card.getEnergyCost();
        int handSizeBefore = player.getHand().size() - 1;

        if (player.playCard(handIndex, selectedTarget, encounter.getEnemies())) {
            if (card == CardType.UTILITY_SHIELD_BASH_1 || card == CardType.UTILITY_SHIELD_BASH_2) {
                SoundManager.play(SoundManager.SoundEffect.SHIELD_BASH);
            } else if (card == CardType.POISON_DARTS_1) {
                SoundManager.play(SoundManager.SoundEffect.POISON);
            } else {
                switch (card.getCategory()) {
                    case ATTACK, COMBO -> SoundManager.play(SoundManager.SoundEffect.ATTACK);
                    case BLOCK -> SoundManager.play(SoundManager.SoundEffect.BLOCK);
                    case POISON -> SoundManager.play(SoundManager.SoundEffect.POISON);
                    default -> SoundManager.play(SoundManager.SoundEffect.CARD_PICK);
                }
            }

            int actualBlockGained = Math.max(0, player.getBlock() - playerBlockBefore);
            int actualEnergyGained = Math.max(0, player.getEnergy() - playerEnergyBefore);
            int actualCardsDrawn = Math.max(0, player.getHand().size() - handSizeBefore);

            refreshCombatScreen("Played " + card.getCardName());

            final Double finalCardStartX = cardStartX;
            final Double finalCardStartY = cardStartY;
            final Double finalTargetSceneX = targetSceneX;
            final Double finalTargetSceneY = targetSceneY;

            javafx.application.Platform.runLater(() -> {
                Node newTargetNode = (targetBefore != null) ? enemyVisualMap.get(targetBefore) : null;

                String centerResult = "";
                String centerColor = "#7aa2f7";
                if (actualBlockGained > 0) {
                    centerResult = "+" + actualBlockGained + " Block";
                    centerColor = "#7aa2f7";
                } else if (actualEnergyGained > 0) {
                    centerResult = "+" + actualEnergyGained + " Energy";
                    centerColor = "#e0af68";
                } else if (actualCardsDrawn > 0) {
                    centerResult = "+" + actualCardsDrawn + " Cards";
                    centerColor = "#e0af68";
                }

                CombatAnimator.playCardCastAnimation(
                        floatingTextLayer, card,
                        finalCardStartX, finalCardStartY,
                        finalTargetSceneX, finalTargetSceneY,
                        centerResult, centerColor,
                        () -> {
                            if (targetBefore != null) {
                                int hpDmgDealt = hpBefore - targetBefore.getHp();
                                int blockDmgDealt = Math.max(0, enemyBlockBefore - targetBefore.getBlock());
                                int totalDmgDealt = hpDmgDealt + blockDmgDealt;
                                int poisonAdded = targetBefore.getPoison() - poisonBefore;

                                if (card.getMaxDamage() > 0 || card == CardType.UTILITY_SHIELD_BASH_1 || card == CardType.UTILITY_SHIELD_BASH_2) {
                                    CombatAnimator.playHeroLungeAnimation(heroVisualNode);
                                }

                                if (newTargetNode != null) {
                                    if (totalDmgDealt > 0) {
                                        CombatAnimator.playShakeAnimation(newTargetNode);
                                        CombatAnimator.spawnFloatingText(floatingTextLayer, newTargetNode, "-" + totalDmgDealt + " HP", "#f7768e");
                                    }
                                    if (poisonAdded > 0) {
                                        CombatAnimator.spawnFloatingText(floatingTextLayer, newTargetNode, "+" + poisonAdded + " Poison", "#9ece6a");
                                    } else if (card.getCategory() == CardType.CardCategory.POISON) {
                                        CombatAnimator.spawnFloatingText(floatingTextLayer, newTargetNode, "RESISTED!", "#bb9af7");
                                    }
                                }
                            }
                        }
                );
            });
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
            PauseTransition preDelay = new PauseTransition(Duration.millis(350));
            preDelay.setOnFinished(e -> {
                if (!player.isAlive() || !enemy.isAlive()) return;
                Node enemyNode = enemyVisualMap.get(enemy);
                if (enemyNode != null) {
                    javafx.scene.effect.DropShadow attackGlow = new javafx.scene.effect.DropShadow(
                            26, javafx.scene.paint.Color.web("#f7768e")
                    );
                    attackGlow.setSpread(0.45);
                    enemyNode.setEffect(attackGlow);
                }
                if (enemy.getPoison() > 0) {
                    int pDmg = enemy.triggerPoison();
                    SoundManager.play(SoundManager.SoundEffect.POISON);
                    if (bannerLabel != null) {
                        bannerLabel.setText(enemy.getEnemyName() + " suffers " + pDmg + " poison damage!");
                    }
                    if (enemyNode != null) {
                        CombatAnimator.playShakeAnimation(enemyNode);
                        CombatAnimator.spawnFloatingText(floatingTextLayer, enemyNode, "-" + pDmg + " Poison", "#9ece6a");
                    }
                }
                if (enemy.isAlive()) {
                    Enemy.IntentType currentIntent = enemy.getNextIntent();

                    if (currentIntent == Enemy.IntentType.DEFEND) {
                        enemy.performTurn(player);
                        SoundManager.play(SoundManager.SoundEffect.BLOCK);
                        if (bannerLabel != null)
                            bannerLabel.setText(enemy.getEnemyName() + " raises its guard (+Block)!");
                        if (enemyNode != null)
                            CombatAnimator.spawnFloatingText(floatingTextLayer, enemyNode, "+" + enemy.getBlock() + " Block", "#7aa2f7");
                    } else if (currentIntent == Enemy.IntentType.BUFF_ARMOR) {
                        enemy.performTurn(player);
                        SoundManager.play(SoundManager.SoundEffect.BLOCK);
                        if (bannerLabel != null)
                            bannerLabel.setText(enemy.getEnemyName() + " hardens its armor (+1 Armor)!");
                        if (enemyNode != null)
                            CombatAnimator.spawnFloatingText(floatingTextLayer, enemyNode, "+1 Armor", "#7dcfff");
                    } else {
                        // ATTACK eller POISON_ATTACK
                        if (enemyNode != null) {
                            CombatAnimator.playLungeAnimation(enemyNode);
                        }
                        int hpBeforeHit = player.getHp();
                        int blockBeforeHit = player.getBlock();
                        enemy.performTurn(player);

                        int hpLost = hpBeforeHit - player.getHp();
                        boolean wasDodged = (hpLost == 0 && player.getBlock() == blockBeforeHit && enemy.getIntentValue() > 0);

                        if (wasDodged) {
                            SoundManager.play(SoundManager.SoundEffect.DODGE);
                            if (bannerLabel != null)
                                bannerLabel.setText(enemy.getEnemyName() + " attacks — YOU DODGED!");
                            CombatAnimator.spawnFloatingText(floatingTextLayer, heroVisualNode, "DODGE!", "#9ece6a");
                        } else if (hpLost == 0) {
                            SoundManager.play(SoundManager.SoundEffect.BLOCK);
                            if (bannerLabel != null)
                                bannerLabel.setText(enemy.getEnemyName() + " attacks — BLOCKED / ARMORED!");
                            CombatAnimator.spawnFloatingText(floatingTextLayer, heroVisualNode, "BLOCKED!", "#7aa2f7");
                        } else {
                            SoundManager.play(SoundManager.SoundEffect.HIT_TAKEN);
                            if (bannerLabel != null)
                                bannerLabel.setText(enemy.getEnemyName() + " hits you for " + hpLost + " HP!");
                            CombatAnimator.playShakeAnimation(heroVisualNode);
                            CombatAnimator.spawnFloatingText(floatingTextLayer, heroVisualNode, "-" + hpLost + " HP", "#f7768e");
                        }
                    }
                }

            });
            PauseTransition postDelay = new PauseTransition(Duration.millis(450));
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

    // ==================== BETWEEN BATTLES ====================
    private void handleBattleVictory() {
        SoundManager.play(SoundManager.SoundEffect.VICTORY);
        SoundManager.playActMusic(getCurrentAct(), false);
        int earnedGold = encounter.getBattleCreditReward();
        int gainedDodge = player.gainDodge(5);
        player.gainCredits(earnedGold);
        player.prepareBattleFlags();
        updateTopBar();
        VictoryOverlay overlay = new VictoryOverlay(player, encounter, earnedGold, gainedDodge, () -> {
            if (player.getCurrentDodge() >= 15) {
                showDodgeCashInScreen(earnedGold, gainedDodge);
            } else if (encounter.getLevel() % 4 == 0) {
                showCardDraftScreen(false);
            } else {
                showPathChoiceScreen();
            }
        });
        if (contentPane.getCenter() instanceof javafx.scene.layout.StackPane stack) {
            stack.getChildren().add(overlay);
        } else {
            contentPane.setCenter(new javafx.scene.layout.StackPane(contentPane.getCenter(), overlay));
        }
    }

    private void showDodgeCashInScreen(int earnedCredits, int gainedDodge) {
        Runnable nextStep = () -> {
            if (encounter.getLevel() % 4 == 0) showCardDraftScreen(false);
            else showPathChoiceScreen();
        };
        updateTopBar();
        contentPane.setCenter(new DodgeCashInScreen(player, getCurrentAct(), earnedCredits, gainedDodge, nextStep));
        contentPane.setBottom(null);
    }

    private void showPathChoiceScreen() {
        updateTopBar();
        contentPane.setCenter(new PathChoiceScreen(
                player,
                encounter,
                getCurrentAct(),
                this::startNextBattle,
                this::showRestScreen,
                this::showShopScreen
        ));
        contentPane.setBottom(null);
    }

    private void showRestScreen() {
        updateTopBar();
        contentPane.setCenter(new RestScreen(
                player,
                getCurrentAct(),
                this::openRemoveCardDialog,
                () -> {
                    encounter.lvlIncrease();
                    startNextBattle();
                }
        ));
        contentPane.setBottom(null);
    }

    private void showShopScreen() {
        updateTopBar();
        contentPane.setCenter(new ShopScreen(
                player,
                getCurrentAct(),
                this::openRemoveCardDialog,
                this::openUpgradeCardDialog,
                this::showShopScreen,
                () -> {
                    encounter.lvlIncrease();
                    startNextBattle();
                }
        ));
        contentPane.setBottom(null);
    }

    private void openUpgradeCardDialog(int cost, Runnable onComplete) {
        GameDialogs.openUpgradeCardDialog(player, cost, onComplete);
    }

    private void showGameOverScreen() {
        updateTopBar();
        contentPane.setCenter(new GameOverScreen(player.getPlayerName(), encounter.getLevel(), this::showStartScreen));
        contentPane.setBottom(null);
    }

    private void openInventoryDialog() {
        if (player.hasUsedItemThisBattle()) {
            refreshCombatScreen("You already used an item in this battle! (Max 1 per fight)");
            return;
        }
        GameDialogs.openInventoryDialog(
                player,
                () -> refreshCombatScreen("Inventory is empty!"),
                item -> {
                    refreshCombatScreen("Used " + item.getItemName() + "!");
                    if (heroVisualNode != null) {
                        CombatAnimator.spawnFloatingText(floatingTextLayer, heroVisualNode, "+" + item.getEffectPower() + " " + item.getCategory(), "#9ece6a");
                    }
                    if (item.getCategory() == ItemType.ItemCategory.POTION)
                        SoundManager.play(SoundManager.SoundEffect.HEAL);
                    else SoundManager.play(SoundManager.SoundEffect.ENERGY);
                }
        );
    }

    private void openRemoveCardDialog(int cost, Runnable onComplete) {
        GameDialogs.openRemoveCardDialog(player, cost, onComplete);
    }

    private void showDeckViewerDialog() {
        GameDialogs.showDeckViewerDialog(player);
    }

    // ==================== HELPERS & SPRITE LOADERS ====================
    private StackPane createTopStatusBar() {
        StackPane topBar = new StackPane();
        topBar.setPadding(new Insets(8, 20, 8, 20));
        topBar.setMinHeight(46);
        topBar.setPrefHeight(46);
        topBar.setMaxHeight(46);
        topBar.setMaxWidth(Double.MAX_VALUE);
        topBar.setStyle("-fx-background-color: #16161e; -fx-border-color: #292e42; -fx-border-width: 0 0 2 0;");

        HBox centerStats = new HBox(18);
        centerStats.setAlignment(Pos.CENTER);
        centerStats.setMaxWidth(Region.USE_PREF_SIZE);

        if (encounter != null) {
            String actName = switch (getCurrentAct()) {
                case 1 -> "Act I: Deep Ocean";
                case 2 -> "Act II: The Wildlands";
                case 3 -> "Act III: High Mountains";
                default -> "Act IV: Outer Space";
            };
            centerStats.getChildren().addAll(
                    UIUtils.createStatLabel(actName, "#7dcfff"),
                    UIUtils.createStatLabel("Level: " + encounter.getLevel(), "#bb9af7")
            );
            if (player != null) {
                centerStats.getChildren().add(UIUtils.createCoinBadge(player.getCredits()));
            }
        } else {
            centerStats.getChildren().add(UIUtils.createStatLabel("EVOLUTION ASCENDANT", "#e0af68"));
        }

        Slider volSlider = new Slider(0, 1, SoundManager.getMasterVolume());
        volSlider.setPrefWidth(95);
        volSlider.setMinWidth(75);
        volSlider.setStyle("-fx-cursor: hand;");
        volSlider.valueProperty().addListener((obs, oldVal, newVal) -> SoundManager.setMasterVolume(newVal.doubleValue()));

        Button muteBtn = UIUtils.createCosmicButton(
                SoundManager.isMuted() ? "🔇" : "🔊",
                "#292e42", "#1a1b26",
                SoundManager.isMuted() ? "#f7768e" : "#7aa2f7"
        );
        muteBtn.setStyle(muteBtn.getStyle() + " -fx-padding: 4 10; -fx-font-size: 14px;");
        muteBtn.setOnAction(e -> {
            boolean newMuted = !SoundManager.isMuted();
            SoundManager.setMuted(newMuted);
            muteBtn.setText(newMuted ? "🔇" : "🔊");
        });

        Button helpBtn = UIUtils.createCosmicButton("?", "#292e42", "#1a1b26", "#e0af68");
        helpBtn.setStyle(helpBtn.getStyle() + " -fx-padding: 4 12; -fx-font-size: 14px;");
        helpBtn.setOnAction(e -> MechanicsOverlay.show());

        HBox rightTopControls = new HBox(10, volSlider, muteBtn, helpBtn);
        rightTopControls.setAlignment(Pos.CENTER_RIGHT);
        rightTopControls.setMaxWidth(Region.USE_PREF_SIZE);

        StackPane.setAlignment(centerStats, Pos.CENTER);
        StackPane.setAlignment(rightTopControls, Pos.CENTER_RIGHT);

        topBar.getChildren().addAll(centerStats, rightTopControls);
        return topBar;
    }


    private VBox createHudActionTile(String iconPath, String fallbackGlyph, String labelText,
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
        tile.setEffect(new javafx.scene.effect.DropShadow(10, javafx.scene.paint.Color.BLACK));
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

    private int getCurrentAct() {
        if (encounter == null) return 1;
        return encounter.getCurrentAct();
    }

    private Enemy getFirstLivingEnemy() {
        for (Enemy e : encounter.getEnemies()) {
            if (e.isAlive()) return e;
        }
        return null;
    }


}
