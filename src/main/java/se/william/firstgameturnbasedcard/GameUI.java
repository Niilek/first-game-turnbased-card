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
        StartScreen startScreen = new StartScreen(UIUtils.getActBackgroundStyle(1), playerName -> {
            player = new Player(playerName);
            encounter = new EncounterLogic();
            draftPicksLeft = 3;
            showCardDraftScreen(true);
        });
        setCenter(startScreen);
        setTop(null);
        setBottom(null);
    }

    // ==================== 2. CARD DRAFT / BOSS CARD REWARD ====================
    private void showCardDraftScreen(boolean isStartingDraft) {
        setTop(createTopStatusBar());
        setCenter(new CardDraftScreen(player, getCurrentAct(), encounter.getLevel(), isStartingDraft, draftPicksLeft, () -> {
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
        setBottom(null);
    }

    // ==================== 2B. BOSS EVOLUTION REWARD ====================
    private void showBossRelicRewardScreen() {
        setTop(createTopStatusBar());
        setCenter(new BossRelicRewardScreen(player, getCurrentAct(), this::showPathChoiceScreen));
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
        setCenter(arenaStack);

        // --- BOTTOM: ENERGY + DRAW PILE + FAN HAND + CONTROLS ---
        BorderPane bottomBar = new BorderPane();
        bottomBar.setPadding(new Insets(10, 20, 16, 20));
        bottomBar.setStyle("-fx-background-color: rgba(22, 22, 30, 0.86); -fx-border-color: #292e42; -fx-border-width: 2 0 0 0;");
        bottomBar.setMaxWidth(Double.MAX_VALUE);

        HBox leftBottomBox = new HBox(14);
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

        VBox rightControls = new VBox(10);
        rightControls.setAlignment(Pos.CENTER_RIGHT);
        rightControls.getChildren().add(UIUtils.createCoinBadge(player.getCredits()));

        Button endTurnBtn = UIUtils.createCosmicButton("⚔ End Turn ->", "#991b1b", "#450a0a", "#f87171");
        endTurnBtn.setPrefWidth(165);
        endTurnBtn.setDisable(isEnemyTurnRunning);
        endTurnBtn.setOnAction(e -> handleEndTurn());

        boolean itemUsed = player.hasUsedItemThisBattle();
        String invText = itemUsed ? "🧪 Items (Used)" : "🧪 Items (" + player.getInventory().size() + ")";
        Button invBtn = UIUtils.createCosmicButton(invText, "#0369a1", "#0c4a6e", "#38bdf8");
        invBtn.setPrefWidth(165);
        invBtn.setDisable(isEnemyTurnRunning || itemUsed || player.getInventory().isEmpty());
        invBtn.setOnAction(e -> openInventoryDialog());

        rightControls.getChildren().addAll(endTurnBtn, invBtn);

        if (player.isHasDodgeBoost() && !player.isUsedDodgeBoost()) {
            Button dodgeBoostBtn = UIUtils.createCosmicButton("✨ 2x Dodge Boost!", "#6b21a8", "#3b0764", "#c084fc");
            dodgeBoostBtn.setPrefWidth(165);
            dodgeBoostBtn.setDisable(isEnemyTurnRunning);
            dodgeBoostBtn.setOnAction(e -> {
                player.activateDodgeBoost();
                player.dodgeDoubleUsed();
                refreshCombatScreen("Dodge Boost Active! (" + player.getEffectiveDodge() + "%)");
                CombatAnimator.spawnFloatingText(floatingTextLayer, heroVisualNode, "2x DODGE!", "#bb9af7");
            });
            rightControls.getChildren().add(dodgeBoostBtn);
        }
        bottomBar.setRight(rightControls);
        setBottom(bottomBar);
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

        if (player.playCard(handIndex, selectedTarget, encounter.getEnemies())) {
            // Spela rätt ljud baserat på både korttyp och kategori
            if (card == CardType.UTILITY_SHIELD_BASH_1 || card == CardType.UTILITY_SHIELD_BASH_2) {
                SoundManager.play(SoundManager.SoundEffect.SHIELD_BASH);
            } else if (card == CardType.POISON_DARTS_1) {
                SoundManager.play(SoundManager.SoundEffect.POISON);
            } else {
                switch (card.getCategory()) {
                    case ATTACK, COMBO -> SoundManager.play(SoundManager.SoundEffect.ATTACK);
                    case BLOCK -> SoundManager.play(SoundManager.SoundEffect.BLOCK);
                    case POISON -> SoundManager.play(SoundManager.SoundEffect.POISON);
                    case UTILITY -> SoundManager.play(SoundManager.SoundEffect.ENERGY);
                    default -> SoundManager.play(SoundManager.SoundEffect.BLOCK);
                }
            }

            String msg = "Played " + card.getCardName();
            Node targetNode = (targetBefore != null) ? enemyVisualMap.get(targetBefore) : null;

            refreshCombatScreen(msg);

            if (targetBefore != null && targetNode != null) {
                int dmgDealt = hpBefore - targetBefore.getHp();
                int poisonAdded = targetBefore.getPoison() - poisonBefore;
                if (dmgDealt > 0) {
                    CombatAnimator.playShakeAnimation(targetNode);
                    CombatAnimator.spawnFloatingText(floatingTextLayer, targetNode, "-" + dmgDealt + " HP", "#f7768e");
                }
                if (poisonAdded > 0) {
                    CombatAnimator.spawnFloatingText(floatingTextLayer, targetNode, "+" + poisonAdded + " Poison", "#9ece6a");
                } else if (card.getCategory() == CardType.CardCategory.POISON) {
                    CombatAnimator.spawnFloatingText(floatingTextLayer, targetNode, "RESISTED!", "#bb9af7");
                }
            }
            if (card.getBlock() > 0 && heroVisualNode != null) {
                CombatAnimator.spawnFloatingText(floatingTextLayer, heroVisualNode, "+" + card.getBlock() + " Block", "#7aa2f7");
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
                        CombatAnimator.playShakeAnimation(enemyNode);
                        CombatAnimator.spawnFloatingText(floatingTextLayer, enemyNode, "-" + pDmg + " Poison", "#9ece6a");
                    }
                }

                if (enemy.isAlive()) {
                    if (enemy.tryRestoreBlock() && enemyNode != null) {
                        CombatAnimator.spawnFloatingText(floatingTextLayer, enemyNode, "+Block!", "#7aa2f7");
                    }
                    if (enemyNode != null) {
                        CombatAnimator.playLungeAnimation((enemyNode));
                    }
                    int dmgTaken = player.takeDamage(enemy.getAttackDamage());

                    if (dmgTaken == -1) {
                        SoundManager.play(SoundManager.SoundEffect.DODGE);
                        if (bannerLabel != null) bannerLabel.setText(enemy.getEnemyName() + " attacks — YOU DODGED!");
                        CombatAnimator.spawnFloatingText(floatingTextLayer, heroVisualNode, "DODGE!", "#9ece6a");
                    } else if (dmgTaken == 0) {
                        SoundManager.play(SoundManager.SoundEffect.BLOCK);
                        if (bannerLabel != null)
                            bannerLabel.setText(enemy.getEnemyName() + " attacks — BLOCKED / ARMORED!");
                        CombatAnimator.spawnFloatingText(floatingTextLayer, heroVisualNode, "BLOCKED!", "#7aa2f7");
                    } else {
                        SoundManager.play(SoundManager.SoundEffect.HIT_TAKEN);
                        if (bannerLabel != null) {
                            bannerLabel.setText(enemy.getEnemyName() + " hits you for " + dmgTaken + " HP!");
                        }
                        CombatAnimator.playShakeAnimation(heroVisualNode);
                        CombatAnimator.spawnFloatingText(floatingTextLayer, heroVisualNode, "-" + dmgTaken + " HP", "#f7768e");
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

    // ==================== BETWEEN BATTLES ====================
    private void handleBattleVictory() {
        SoundManager.play(SoundManager.SoundEffect.VICTORY);
        int earnedGold = encounter.getBattleCreditReward();
        int gainedDodge = player.gainDodge(5);
        player.gainCredits(earnedGold);
        player.prepareBattleFlags();
        setTop(createTopStatusBar());

        VictoryOverlay overlay = new VictoryOverlay(player, earnedGold, gainedDodge, () -> {
            if (player.getCurrentDodge() >= 15) {
                showDodgeCashInScreen(earnedGold, gainedDodge);
            } else if (encounter.getLevel() % 4 == 0) {
                showCardDraftScreen(false);
            } else {
                showPathChoiceScreen();
            }
        });

        if (getCenter() instanceof javafx.scene.layout.StackPane stack) {
            stack.getChildren().add(overlay);
        } else {
            setCenter(new javafx.scene.layout.StackPane(getCenter(), overlay));
        }
    }


    private void showDodgeCashInScreen(int earnedCredits, int gainedDodge) {
        Runnable nextStep = () -> {
            if (encounter.getLevel() % 4 == 0) showCardDraftScreen(false);
            else showPathChoiceScreen();
        };
        setTop(createTopStatusBar());
        setCenter(new DodgeCashInScreen(player, getCurrentAct(), earnedCredits, gainedDodge, nextStep));
        setBottom(null);
    }


    private void showPathChoiceScreen() {
        setTop(createTopStatusBar());
        setCenter(new PathChoiceScreen(
                player,
                encounter,
                getCurrentAct(),
                this::startNextBattle,
                this::showRestScreen,
                this::showShopScreen
        ));
        setBottom(null);
    }

    private void showRestScreen() {
        setTop(createTopStatusBar());
        setCenter(new RestScreen(
                player,
                getCurrentAct(),
                this::openRemoveCardDialog,
                () -> {
                    encounter.lvlIncrease();
                    startNextBattle();
                }
        ));
    }

    private void showShopScreen() {
        setTop(createTopStatusBar());
        setCenter(new ShopScreen(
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
    }

    private void openUpgradeCardDialog(int cost, Runnable onComplete) {
        GameDialogs.openUpgradeCardDialog(player, cost, onComplete);
    }

    private void showGameOverScreen() {
        setCenter(new GameOverScreen(player.getPlayerName(), encounter.getLevel(), this::showStartScreen));
        setBottom(null);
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
                UIUtils.createStatLabel(actName, "#7dcfff"),
                UIUtils.createStatLabel("Level: " + encounter.getLevel(), "#bb9af7")
        );
        return bar;
    }

    private int getCurrentAct() {
        if (encounter == null) return 1;
        return ((encounter.getLevel() - 1) / 4) + 1;
    }

    private Enemy getFirstLivingEnemy() {
        for (Enemy e : encounter.getEnemies()) {
            if (e.isAlive()) return e;
        }
        return null;
    }
}
