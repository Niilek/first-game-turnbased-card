package se.william.firstgameturnbasedcard.ui;

import javafx.animation.PauseTransition;
import javafx.animation.SequentialTransition;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;
import se.william.firstgameturnbasedcard.SoundManager;
import se.william.firstgameturnbasedcard.model.*;

import java.util.*;

public class CombatController {

    private final BorderPane contentPane;
    private final Player player;
    private final EncounterLogic encounter;
    private final Runnable onUpdateTopBar;
    private final Runnable onVictory;
    private final Runnable onGameOver;

    private Enemy selectedTarget;
    private boolean isEnemyTurnRunning = false;
    private boolean victoryTriggered = false;

    private final Map<Enemy, Integer> enemyMaxHpMap = new HashMap<>();
    private final Map<Enemy, Node> enemyVisualMap = new HashMap<>();
    private Node heroVisualNode;
    private Pane floatingTextLayer;
    private Label bannerLabel;

    public CombatController(BorderPane contentPane, Player player, EncounterLogic encounter,
                            Runnable onUpdateTopBar, Runnable onVictory, Runnable onGameOver) {
        this.contentPane = contentPane;
        this.player = player;
        this.encounter = encounter;
        this.onUpdateTopBar = onUpdateTopBar;
        this.onVictory = onVictory;
        this.onGameOver = onGameOver;
    }

    public void startNextBattle() {
        isEnemyTurnRunning = false;
        victoryTriggered = false;
        encounter.prepareNextBattle(player);
        enemyMaxHpMap.clear();
        for (Enemy e : encounter.getEnemies()) {
            enemyMaxHpMap.put(e, e.getHp());
        }
        player.startNewTurn();
        selectedTarget = getFirstLivingEnemy();

        int currentAct = encounter.getCurrentAct();
        boolean isBossLevel = (encounter.getLevel() % 4 == 0);
        SoundManager.playActMusic(currentAct, isBossLevel);

        String introText = isBossLevel
                ? "BOSS BATTLE (Level " + encounter.getLevel() + ") — Prepare Yourself!"
                : (encounter.isEliteBattle()
                ? "ELITE BATTLE (Level " + encounter.getLevel() + ") — High Danger!"
                : "Level " + encounter.getLevel() + " — Your Turn!");
        refreshCombatScreen(introText);
    }

    public void refreshCombatScreen(String statusBannerText) {
        if (!player.isAlive()) {
            onGameOver.run();
            return;
        }
        if (!encounter.hasAliveEnemies()) {
            if (!victoryTriggered) {
                victoryTriggered = true;
                onVictory.run();
            }
            return;
        }
        if (selectedTarget == null || !selectedTarget.isAlive()) {
            selectedTarget = getFirstLivingEnemy();
        }

        onUpdateTopBar.run();
        int currentAct = encounter.getCurrentAct();

        // --- CENTER: 2D ARENA ---
        StackPane arenaStack = new StackPane();
        arenaStack.setMinSize(0, 0);
        Rectangle arenaClip = new Rectangle();
        arenaClip.widthProperty().bind(arenaStack.widthProperty());
        arenaClip.heightProperty().bind(arenaStack.heightProperty());
        arenaStack.setClip(arenaClip);

        arenaStack.setStyle(UIUtils.getActBackgroundStyle(currentAct));

        boolean isBossFight = (encounter.getLevel() % 4 == 0);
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
        bannerLabel = new Label(statusBannerText != null ? statusBannerText : "");
        bannerLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: " + bannerColor + "; "
                + "-fx-background-color: rgba(16, 18, 28, 0.94); -fx-border-color: " + bannerColor + "88; "
                + "-fx-border-width: 1.5; -fx-border-radius: 12; -fx-padding: 7 22; -fx-background-radius: 12;");
        HBox bannerBox = new HBox(bannerLabel);
        bannerBox.setAlignment(Pos.CENTER);

        arenaContent.setTop(bannerBox);

        HBox battlefield = new HBox(20);
        battlefield.setAlignment(Pos.BOTTOM_CENTER);
        battlefield.setPadding(new Insets(0, 28, 8, 28));

        heroVisualNode = CombatArenaComponents.createHeroArenaNode(player, currentAct);
        Region arenaGap = new Region();
        HBox.setHgrow(arenaGap, Priority.ALWAYS);

        HBox enemiesRow = new HBox(18);
        enemiesRow.setAlignment(Pos.BOTTOM_CENTER);
        enemiesRow.setMaxHeight(Region.USE_PREF_SIZE);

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
                CombatArenaComponents.createDrawPileNode(player, () -> GameDialogs.showDeckViewerDialog(player))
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
    }

    private Node getSpriteOrNode(Node container) {
        if (container != null && container.getUserData() instanceof Node sprite) {
            return sprite;
        }
        return container;
    }

    private void handlePlayCard(int handIndex) {
        CardType card = player.getHand().get(handIndex);
        if (!player.canAfford(card)) {refreshCombatScreen("Not enough energy for " + card.getCardName() + "!");
            return;
        }
        if (card.requiresTarget() && (selectedTarget == null || !selectedTarget.isAlive())) {
            refreshCombatScreen("Click an enemy to target first!");
            return;
        }
        Enemy targetBefore = selectedTarget;
        Node oldTargetNode = (targetBefore != null) ? enemyVisualMap.get(targetBefore) : null;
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
            Platform.runLater(() -> {
                Node newTargetNode = (targetBefore != null) ? enemyVisualMap.get(targetBefore) : null;
                Node targetSprite = getSpriteOrNode(newTargetNode);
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
                                    if (totalDmgDealt > 0 && actualBlockGained > 0) {
                                        CombatAnimator.playShakeAnimation(targetSprite);
                                        CombatAnimator.spawnComboText(floatingTextLayer, newTargetNode, actualBlockGained, totalDmgDealt);
                                    } else if (totalDmgDealt > 0) {
                                        CombatAnimator.playShakeAnimation(targetSprite);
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
                Node enemySprite = getSpriteOrNode(enemyNode);
                Node heroSprite = getSpriteOrNode(heroVisualNode);

                if (enemySprite != null) {
                    DropShadow attackGlow = new DropShadow(26, Color.web("#f7768e"));
                    attackGlow.setSpread(0.35);
                    enemySprite.setEffect(attackGlow);
                }
                if (enemy.getPoison() > 0) {
                    int pDmg = enemy.triggerPoison();
                    SoundManager.play(SoundManager.SoundEffect.POISON);
                    if (bannerLabel != null) {
                        bannerLabel.setText(enemy.getEnemyName() + " suffers " + pDmg + " poison damage!");
                    }
                    if (enemyNode != null) {
                        CombatAnimator.playShakeAnimation(enemySprite);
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
                        if (enemyNode != null) {
                            CombatAnimator.playLungeAnimation(enemyNode);
                        }
                        int hpBeforeHit = player.getHp();
                        int blockBeforeHit = player.getBlock();
                        int poisonBeforeHit = player.getPoison();
                        enemy.performTurn(player);
                        int hpLost = hpBeforeHit - player.getHp();
                        int poisonGained = player.getPoison() - poisonBeforeHit;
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
                            CombatAnimator.playShakeAnimation(heroSprite);
                            CombatAnimator.spawnFloatingText(floatingTextLayer, heroVisualNode, "-" + hpLost + " HP", "#f7768e");
                        }

                        if (!wasDodged && currentIntent == Enemy.IntentType.POISON_ATTACK) {
                            if (poisonGained > 0) {
                                CombatAnimator.spawnFloatingText(floatingTextLayer, heroVisualNode, "+" + poisonGained + " Poison", "#9ece6a");
                            } else {
                                CombatAnimator.spawnFloatingText(floatingTextLayer, heroVisualNode, "POISON RESISTED!", "#7dcfff");
                            }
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
                int poisonDmg = player.getPoison();
                player.startNewTurn();
                refreshCombatScreen(poisonDmg > 0
                        ? "Your Turn! (Took " + poisonDmg + " poison damage)"
                        : "Your Turn!");
                if (poisonDmg > 0 && heroVisualNode != null) {
                    SoundManager.play(SoundManager.SoundEffect.POISON);
                    CombatAnimator.spawnFloatingText(floatingTextLayer, heroVisualNode, "-" + poisonDmg + " Poison", "#9ece6a");
                }
            } else {
                refreshCombatScreen("");
            }
        });

        turnSequence.play();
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

    private Enemy getFirstLivingEnemy() {
        for (Enemy e : encounter.getEnemies()) {
            if (e.isAlive()) return e;
        }
        return null;
    }
}
