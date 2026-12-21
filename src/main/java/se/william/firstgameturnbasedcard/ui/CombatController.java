package se.william.firstgameturnbasedcard.ui;

import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.util.Duration;
import se.william.firstgameturnbasedcard.SoundManager;
import se.william.firstgameturnbasedcard.model.*;

import java.util.HashMap;
import java.util.Map;

public class CombatController {

    private final BorderPane contentPane;
    private final Player player;
    private final EncounterLogic encounter;
    private final Runnable onUpdateTopBar;
    private final Runnable onVictory;
    private final Runnable onGameOver;

    private Enemy selectedTarget;
    private boolean isEnemyTurnRunning = false;
    private boolean isCardAnimationRunning = false;
    private boolean victoryTriggered = false;

    private final Map<Enemy, Integer> enemyMaxHpMap = new HashMap<>();
    private Map<Enemy, Node> enemyVisualMap = new HashMap<>();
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
        isCardAnimationRunning = false;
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
            isEnemyTurnRunning = false;
            isCardAnimationRunning = false;
            onGameOver.run();
            return;
        }
        if (!encounter.hasAliveEnemies()) {
            isEnemyTurnRunning = false;
            isCardAnimationRunning = false;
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

        CombatViewBuilder.CombatViewRefs refs = CombatViewBuilder.buildCombatLayout(
                contentPane,
                player,
                encounter,
                selectedTarget,
                enemyMaxHpMap,
                isEnemyTurnRunning,
                statusBannerText,
                target -> {
                    if (isCardAnimationRunning) return;
                    selectedTarget = target;
                    refreshCombatScreen("Target: " + target.getEnemyName());
                },
                this::handlePlayCard,
                this::openInventoryDialog,
                this::handleEndTurn,
                () -> {
                    if (isCardAnimationRunning || isEnemyTurnRunning) return;
                    player.activateDodgeBoost();
                    player.dodgeDoubleUsed();
                    refreshCombatScreen("Dodge Boost Active! (" + player.getEffectiveDodge() + "%)");
                    Platform.runLater(() -> CombatAnimator.spawnPlayerCenterText(floatingTextLayer, "2x DODGE ACTIVE!", "#bb9af7"));
                }
        );

        this.heroVisualNode = refs.heroVisualNode();
        this.floatingTextLayer = refs.floatingTextLayer();
        this.bannerLabel = refs.bannerLabel();
        this.enemyVisualMap = refs.enemyVisualMap();
        setHandDimmed(isCardAnimationRunning);
    }

    private void handlePlayCard(int handIndex) {
        if (isEnemyTurnRunning || isCardAnimationRunning) return;
        if (handIndex < 0 || handIndex >= player.getHand().size()) return;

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

        Double heroSceneX = null;
        Double heroSceneY = null;
        if (heroVisualNode != null) {
            var hBounds = heroVisualNode.localToScene(heroVisualNode.getBoundsInLocal());
            heroSceneX = hBounds.getMinX() + hBounds.getWidth() / 2.0;
            heroSceneY = hBounds.getMinY() + hBounds.getHeight() / 2.0;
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
        int playerArmorBefore = player.getArmor();
        int playerEnergyBefore = player.getEnergy() - card.getEnergyCost();
        int handSizeBefore = player.getHand().size() - 1;

        if (player.playCard(handIndex, selectedTarget, encounter.getEnemies())) {
            isCardAnimationRunning = true;
            SoundManager.play(SoundManager.SoundEffect.CARD_PICK);
            setHandDimmed(true);

            // Säkerhetsnät: återställ animationslåset efter max 1.1s även om en VFX-callback avbryts
            PauseTransition unlockWatchdog = new PauseTransition(Duration.millis(1100));
            unlockWatchdog.setOnFinished(_ -> {
                if (isCardAnimationRunning) {
                    isCardAnimationRunning = false;
                    setHandDimmed(false);
                }
            });
            unlockWatchdog.play();

            int actualBlockGained = Math.max(0, player.getBlock() - playerBlockBefore);
            int actualArmorGained = Math.max(0, player.getArmor() - playerArmorBefore);
            int actualEnergyGained = Math.max(0, player.getEnergy() - playerEnergyBefore);
            int actualCardsDrawn = Math.max(0, player.getHand().size() - handSizeBefore);

            final Double finalCardStartX = cardStartX;
            final Double finalCardStartY = cardStartY;
            final Double finalHeroSceneX = heroSceneX;
            final Double finalHeroSceneY = heroSceneY;
            final Double finalTargetSceneX = targetSceneX;
            final Double finalTargetSceneY = targetSceneY;

            Platform.runLater(() -> CombatVfxEngine.playCardActionVfx(
                    floatingTextLayer, card,
                    finalCardStartX, finalCardStartY,
                    finalHeroSceneX, finalHeroSceneY,
                    finalTargetSceneX, finalTargetSceneY,
                    () -> {
                        if (card.getMaxDamage() > 0
                                || card == CardType.UTILITY_SHIELD_BASH_1
                                || card == CardType.UTILITY_SHIELD_BASH_2
                                || card == CardType.UTILITY_JUGGERNAUT) {
                            CombatAnimator.playHeroLungeAnimation(heroVisualNode);
                        }
                    },
                    () -> {
                        playCardImpactSound(card);
                        refreshCombatScreen("Played " + card.getCardName());

                        if (!player.isAlive() || !encounter.hasAliveEnemies()) {
                            isCardAnimationRunning = false;
                            return;
                        }

                        Platform.runLater(() -> {
                            Node newTargetNode = (targetBefore != null) ? enemyVisualMap.get(targetBefore) : null;
                            Node targetSprite = getSpriteOrNode(newTargetNode);

                            if (actualBlockGained > 0 && (targetBefore == null || (hpBefore - targetBefore.getHp()) == 0)) {
                                CombatAnimator.spawnPlayerCenterText(floatingTextLayer, "+" + actualBlockGained + " Block", "#7aa2f7");
                            }
                            if (actualArmorGained > 0) {
                                CombatAnimator.spawnPlayerCenterText(floatingTextLayer, "+" + actualArmorGained + " Armor", "#7dcfff");
                            }
                            if (actualEnergyGained > 0) {
                                CombatAnimator.spawnPlayerCenterText(floatingTextLayer, "+" + actualEnergyGained + " Energy", "#e0af68");
                            }
                            if (actualCardsDrawn > 0) {
                                CombatAnimator.spawnPlayerCenterText(floatingTextLayer, "+" + actualCardsDrawn + " Cards", "#7dcfff");
                            }
                            if (targetBefore != null && newTargetNode != null) {
                                int hpDmgDealt = hpBefore - targetBefore.getHp();
                                int blockDmgDealt = Math.max(0, enemyBlockBefore - targetBefore.getBlock());
                                int totalDmgDealt = hpDmgDealt + blockDmgDealt;
                                int poisonAdded = targetBefore.getPoison() - poisonBefore;
                                if (totalDmgDealt > 0 && actualBlockGained > 0) {
                                    CombatAnimator.playShakeAnimation(targetSprite);
                                    CombatAnimator.spawnComboText(floatingTextLayer, newTargetNode, actualBlockGained, totalDmgDealt);
                                } else if (totalDmgDealt > 0) {
                                    CombatAnimator.playShakeAnimation(targetSprite);
                                    CombatAnimator.spawnFloatingText(floatingTextLayer, newTargetNode, "-" + totalDmgDealt + " HP", "#f7768e");
                                }
                                if (poisonAdded > 0) {
                                    int intendedPoison = Math.max(0, card.getMaxDamage());
                                    int spaceLeft = Math.max(0, targetBefore.getMaxPoisonCap() - poisonBefore);
                                    int expectedBeforeResist = Math.min(intendedPoison, spaceLeft);
                                    int resistedCount = Math.max(0, expectedBeforeResist - poisonAdded);

                                    String poisonLabel = (resistedCount > 0)
                                            ? "+" + poisonAdded + " Poison (" + resistedCount + " resisted)"
                                            : "+" + poisonAdded + " Poison";
                                    CombatAnimator.spawnFloatingText(floatingTextLayer, newTargetNode, poisonLabel, "#9ece6a");
                                } else if (card.getCategory() == CardType.CardCategory.POISON) {
                                    String failLabel = (poisonBefore >= targetBefore.getMaxPoisonCap())
                                            ? "MAX POISON CAP!"
                                            : "RESISTED!";
                                    CombatAnimator.spawnFloatingText(floatingTextLayer, newTargetNode, failLabel, "#bb9af7");
                                }

                            }
                        });
                    },
                    () -> {
                        unlockWatchdog.stop();
                        isCardAnimationRunning = false;
                        setHandDimmed(false);
                    }
            ));
        }
    }
    private void setHandDimmed(boolean dimmed) {
        if (contentPane.getBottom() instanceof BorderPane bottomBar && bottomBar.getCenter() instanceof Pane handPane) {
            handPane.setOpacity(dimmed ? 0.52 : 1.0);
        }
    }
    private void playCardImpactSound(CardType card) {
        if (card == CardType.UTILITY_SHIELD_BASH_1 || card == CardType.UTILITY_SHIELD_BASH_2 || card == CardType.UTILITY_JUGGERNAUT) {
            SoundManager.play(SoundManager.SoundEffect.SHIELD_BASH);
        } else if (card == CardType.POISON_DARTS_1 || card == CardType.POISON_CATALYST) {
            SoundManager.play(SoundManager.SoundEffect.POISON);
        } else {
            switch (card.getCategory()) {
                case ATTACK, COMBO -> SoundManager.play(SoundManager.SoundEffect.ATTACK);
                case BLOCK -> SoundManager.play(SoundManager.SoundEffect.BLOCK);
                case POISON -> SoundManager.play(SoundManager.SoundEffect.POISON);
                default -> SoundManager.play(SoundManager.SoundEffect.ENERGY);
            }
        }
    }
    private void handleEndTurn() {
        if (isEnemyTurnRunning || isCardAnimationRunning) return;
        isEnemyTurnRunning = true;
        int poisonDmg = player.endTurn();
        if (poisonDmg > 0) {
            SoundManager.play(SoundManager.SoundEffect.POISON);
            refreshCombatScreen("Took " + poisonDmg + " poison damage at end of turn!");
            Platform.runLater(() -> {
                if (heroVisualNode != null && floatingTextLayer != null) {
                    CombatAnimator.spawnFloatingText(floatingTextLayer, heroVisualNode, "-" + poisonDmg + " Poison", "#9ece6a");
                }
            });
            if (!player.isAlive()) {
                isEnemyTurnRunning = false;
                return;
            }
        } else {
            refreshCombatScreen("Enemies' Turn...");
        }
        EnemyTurnExecutor.executeEnemyTurn(
                player,
                encounter,
                () -> enemyVisualMap,
                () -> heroVisualNode,
                () -> floatingTextLayer,
                () -> bannerLabel,
                this::refreshCombatScreen,
                () -> isEnemyTurnRunning = false
        );
    }
    private void openInventoryDialog() {
        if (isEnemyTurnRunning || isCardAnimationRunning) return;
        if (player.hasUsedItemThisBattle()) {
            refreshCombatScreen("You already used an item in this battle! (Max 1 per fight)");
            return;
        }
        GameDialogs.openInventoryDialog(
                player,
                () -> refreshCombatScreen("Inventory is empty!"),
                item -> {
                    refreshCombatScreen("Used " + item.getItemName() + "!");
                    Platform.runLater(() -> CombatAnimator.spawnPlayerCenterText(
                            floatingTextLayer, "+" + item.getEffectPower() + " " + item.getCategory(), "#9ece6a"
                    ));
                    if (item.getCategory() == ItemType.ItemCategory.POTION) {
                        SoundManager.play(SoundManager.SoundEffect.HEAL);
                    } else {
                        SoundManager.play(SoundManager.SoundEffect.ENERGY);
                    }
                }
        );
    }
    private Node getSpriteOrNode(Node container) {
        if (container != null && container.getUserData() instanceof Node sprite) {
            return sprite;
        }
        return container;
    }
    private Enemy getFirstLivingEnemy() {
        for (Enemy e : encounter.getEnemies()) {
            if (e.isAlive()) return e;
        }
        return null;
    }
}