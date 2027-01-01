package se.william.firstgameturnbasedcard.ui;

import javafx.animation.PauseTransition;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.util.Duration;
import se.william.firstgameturnbasedcard.SoundManager;
import se.william.firstgameturnbasedcard.model.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CombatController {

    private final BorderPane contentPane;
    private final Player player;
    private final EncounterLogic encounter;
    private final Runnable onTopBarUpdate;
    private final Runnable onBattleVictory;
    private final Runnable onPlayerDefeat;

    private Enemy selectedTarget;
    private final Map<Enemy, Integer> enemyMaxHpMap = new HashMap<>();
    private boolean isEnemyTurnRunning = false;
    private boolean isCardAnimationRunning = false;
    private String statusBannerText = "Your Turn — Select a card to play!";
    private CombatViewBuilder.CombatViewRefs currentRefs;
    private CombatViewBuilder.ArenaBackdropCache backdropCache;

    public CombatController(
            BorderPane contentPane,
            Player player,
            EncounterLogic encounter,
            Runnable onTopBarUpdate,
            Runnable onBattleVictory,
            Runnable onPlayerDefeat
    ) {
        this.contentPane = contentPane;
        this.player = player;
        this.encounter = encounter;
        this.onTopBarUpdate = onTopBarUpdate;
        this.onBattleVictory = onBattleVictory;
        this.onPlayerDefeat = onPlayerDefeat;
    }


    public void startNextBattle() {
        List<Enemy> enemies = encounter.prepareNextBattle(player);
        enemyMaxHpMap.clear();
        for (Enemy e : enemies) {
            enemyMaxHpMap.put(e, e.getHp());
        }
        selectedTarget = enemies.isEmpty() ? null : enemies.get(0);
        isEnemyTurnRunning = false;
        isCardAnimationRunning = false;
        player.startNewTurn();
        if (onTopBarUpdate != null) onTopBarUpdate.run();
        statusBannerText = "Turn 1 — Choose your action!";
        boolean isBossBattle = (encounter.getLevel() % 4 == 0);
        SoundManager.playActMusic(encounter.getCurrentAct(), isBossBattle);

        // Städa gamla stridens partikelanimationer och skapa 1 ny cache för hela denna strid
        if (this.backdropCache != null) {
            ArenaAtmosphereEffect.stopLayerAnimations(this.backdropCache.atmosphereParticles());
            ArenaAtmosphereEffect.stopLayerAnimations(this.backdropCache.depthLighting());
            ArenaAtmosphereEffect.stopLayerAnimations(this.backdropCache.fgProps());
        }
        this.backdropCache = CombatViewBuilder.createBackdropCache(
                encounter.getCurrentAct(),
                encounter.getCurrentBiome(),
                isBossBattle
        );

        refreshScreen(statusBannerText);
    }

    public void refreshScreen(String bannerText) {
        CombatAnimator.stopAllIdleAnimations();
        UIUtils.hideAndClearAllTooltips();
        this.statusBannerText = bannerText;
        for (Enemy e : encounter.getEnemies()) {
            enemyMaxHpMap.putIfAbsent(e, e.getHp());
        }
        ensureValidTarget();

        List<Node> activeFloatingBadges = (currentRefs != null && currentRefs.floatingTextLayer() != null)
                ? currentRefs.floatingTextLayer().getChildren().stream()
                .filter(n -> !(n instanceof CardView))
                .toList()
                : List.of();

        currentRefs = CombatViewBuilder.buildCombatLayout(
                contentPane,
                player,
                encounter,
                selectedTarget,
                enemyMaxHpMap,
                isEnemyTurnRunning || isCardAnimationRunning,
                statusBannerText,
                backdropCache,
                this::handleSelectTarget,
                this::handlePlayCard,
                this::handleOpenInventory,
                this::handleEndTurn,
                this::handleActivateDodgeBoost,
                this::handleUseClassAbility
        );

        if (currentRefs != null && currentRefs.floatingTextLayer() != null && !activeFloatingBadges.isEmpty()) {
            currentRefs.floatingTextLayer().getChildren().addAll(activeFloatingBadges);
        }
    }

    public void disposeBattleBackdrop() {
        CombatAnimator.stopAllIdleAnimations();
        UIUtils.hideAndClearAllTooltips();
        if (this.backdropCache != null) {
            ArenaAtmosphereEffect.stopLayerAnimations(this.backdropCache.atmosphereParticles());
            ArenaAtmosphereEffect.stopLayerAnimations(this.backdropCache.depthLighting());
            ArenaAtmosphereEffect.stopLayerAnimations(this.backdropCache.fgProps());
            this.backdropCache = null;
        }
    }

    private void handleUseClassAbility() {
        if (isEnemyTurnRunning || isCardAnimationRunning) return;
        PlayerClass pClass = player.getPlayerClass();
        if (pClass == null) return;

        ensureValidTarget();

        switch (pClass) {
            case IRON_VANGUARD -> {
                var preview = ClassAbilityResolver.previewShieldBashCrit(player);
                if (!preview.canUse()) return;
                int blockSpent = preview.blockCost();
                int critGain = preview.critGain();
                if (ClassAbilityResolver.useIronVanguardAbility(player)) {
                    SoundManager.play(SoundManager.SoundEffect.SHIELD_BUFF);
                    refreshScreen("Spent " + blockSpent + " Block → +" + critGain + "% Shield Bash Crit!");
                    if (currentRefs != null && currentRefs.heroVisualNode() != null) {
                        CombatAnimator.spawnFloatingText(
                                currentRefs.floatingTextLayer(),
                                currentRefs.heroVisualNode(),
                                "+" + critGain + "% Bash Crit",
                                "#fde047"
                        );
                    }
                }
            }

            case PHANTOM_DANCER -> {
                if (ClassAbilityResolver.usePhantomDancerAbility(player, selectedTarget)) {
                    SoundManager.play(SoundManager.SoundEffect.ATTACK);
                    refreshScreen("Preparation! Applied 20% Weaken.");
                    if (currentRefs != null && selectedTarget != null) {
                        Node targetNode = currentRefs.enemyVisualMap().get(selectedTarget);
                        if (targetNode != null) {
                            CombatAnimator.playShakeAnimation(targetNode);
                            CombatAnimator.spawnFloatingText(
                                    currentRefs.floatingTextLayer(),
                                    targetNode,
                                    "-" + GameBalance.WIND_STRIKE_T1_BASE_DMG + " HP • 20% WEAKEN",
                                    "#bb9af7"
                            );
                        }
                    }
                    if (!encounter.hasAliveEnemies()) {
                        PauseTransition winPause = new PauseTransition(Duration.millis(400));
                        winPause.setOnFinished(_ -> {
                            CombatAnimator.stopAllIdleAnimations();
                            triggerVictoryOverlay();
                        });
                        winPause.play();
                    }
                }
            }
            case VENOMANCER -> {
                if (ClassAbilityResolver.useVenomancerAbility(player, selectedTarget, encounter.getEnemies())) {
                    SoundManager.play(SoundManager.SoundEffect.POISON);
                    refreshScreen("Toxic Splash active! Direct attacks apply Poison equal to Energy cost to all other enemies!");
                    if (currentRefs != null && currentRefs.heroVisualNode() != null) {
                        CombatAnimator.spawnFloatingText(
                                currentRefs.floatingTextLayer(),
                                currentRefs.heroVisualNode(),
                                "TOXIC SPLASH ACTIVE!",
                                "#9ece6a"
                        );
                    }
                }
            }
        }
    }


    private int getFirstTauntBlockingIndex() {
        List<Enemy> enemies = encounter.getEnemies();
        for (int i = 0; i < enemies.size(); i++) {
            Enemy e = enemies.get(i);
            if (e != null && e.isAlive() && e.hasActiveTaunt()) {
                return i;
            }
        }
        return -1;
    }

    private boolean isTargetBlockedByTaunt(Enemy candidate) {
        if (candidate == null || !candidate.isAlive()) return true;
        int tauntIdx = getFirstTauntBlockingIndex();
        if (tauntIdx == -1) return false;
        int targetIdx = encounter.getEnemies().indexOf(candidate);
        // Endast fiender som står BAKOM (högre index än) den första aktiva Tanken är blockerade
        return targetIdx > tauntIdx;
    }

    private void ensureValidTarget() {
        if (selectedTarget != null && selectedTarget.isAlive() && !isTargetBlockedByTaunt(selectedTarget)) {
            return;
        }
        selectedTarget = null;
        for (Enemy e : encounter.getEnemies()) {
            if (e != null && e.isAlive() && !isTargetBlockedByTaunt(e)) {
                selectedTarget = e;
                return;
            }
        }
    }

    private void handleSelectTarget(Enemy enemy) {
        if (isEnemyTurnRunning || isCardAnimationRunning || enemy == null || !enemy.isAlive()) return;
        if (isTargetBlockedByTaunt(enemy)) {
            int tauntIdx = getFirstTauntBlockingIndex();
            Enemy blocker = encounter.getEnemies().get(tauntIdx);
            SoundManager.play(SoundManager.SoundEffect.BLOCK);
            if (currentRefs != null && currentRefs.floatingTextLayer() != null) {
                Node blockerNode = currentRefs.enemyVisualMap().get(blocker);
                if (blockerNode != null) {
                    CombatAnimator.playShakeAnimation(blockerNode);
                    CombatAnimator.spawnFloatingText(currentRefs.floatingTextLayer(), blockerNode, "TAUNT!", "#38bdf8");
                }
            }
            return;
        }
        if (this.selectedTarget == enemy) return;
        this.selectedTarget = enemy;
        SoundManager.play(SoundManager.SoundEffect.CARD_PICK);
        updateTargetSelectionUI();
    }

    private void updateTargetSelectionUI() {
        if (currentRefs == null) return;
        UIUtils.hideAndClearAllTooltips();

        // 1. Uppdatera fotplattornas ramfärg på plats utan att stoppa fiendernas idle-animationer
        for (Map.Entry<Enemy, Node> entry : currentRefs.enemyVisualMap().entrySet()) {
            Enemy e = entry.getKey();
            Node root = entry.getValue();
            if (!(root instanceof javafx.scene.Parent parent)) continue;
            boolean isSel = (e == selectedTarget);
            String borderColor = e.isSubmerged() ? "#38bdf8"
                    : (isSel ? "#f7768e"
                    : (e.hasActiveTaunt() ? "#38bdf8" : "rgba(255, 255, 255, 0.16)"));
            double borderWidth = (isSel || e.isSubmerged() || e.hasActiveTaunt()) ? 1.8 : 1.0;

            for (Node child : parent.getChildrenUnmodifiable()) {
                if ("PEDESTAL_PLATE".equals(child.getUserData())) {
                    child.setStyle("-fx-background-color: rgba(12, 16, 28, 0.45); "
                            + "-fx-border-color: " + borderColor + "; "
                            + "-fx-border-width: " + borderWidth + "; "
                            + "-fx-border-radius: 9; -fx-background-radius: 9;");
                }
            }
        }

        // 2. Uppdatera bara bottenbaren (så Toxic Jab / Viper Strike visar uppdaterad hybridskada & Preparation rätt mål)
        if (currentRefs.arenaContent() != null) {
            BorderPane newBottomBar = CombatBottomBar.build(
                    player,
                    selectedTarget,
                    encounter.getEnemies(),
                    isEnemyTurnRunning || isCardAnimationRunning,
                    this::handlePlayCard,
                    this::handleOpenInventory,
                    this::handleEndTurn,
                    this::handleActivateDodgeBoost,
                    this::handleUseClassAbility
            );
            newBottomBar.minWidthProperty().bind(currentRefs.arenaContent().widthProperty());
            newBottomBar.prefWidthProperty().bind(currentRefs.arenaContent().widthProperty());
            newBottomBar.maxWidthProperty().bind(currentRefs.arenaContent().widthProperty());
            currentRefs.arenaContent().setBottom(newBottomBar);
        }
    }

    private void handlePlayCard(int handIndex) {
        if (isEnemyTurnRunning || isCardAnimationRunning) return;
        if (handIndex < 0 || handIndex >= player.getHand().size()) return;

        CardType card = player.getHand().get(handIndex);
        if (!player.canAfford(card)) {
            SoundManager.play(SoundManager.SoundEffect.HIT_TAKEN);
            if (currentRefs != null && currentRefs.heroVisualNode() != null) {
                CombatAnimator.spawnFloatingText(currentRefs.floatingTextLayer(), currentRefs.heroVisualNode(), "NOT ENOUGH ENERGY!", "#f7768e");
            }
            return;
        }

        ensureValidTarget();
        Enemy targetBefore = card.requiresTarget() ? selectedTarget : null;
        if (card.requiresTarget() && (targetBefore == null || !targetBefore.isAlive())) {
            return;
        }

        // Hämta koordinater för hjälte och mål INNAN skärmen ritas om
        Pane vfxLayer = (currentRefs != null) ? currentRefs.floatingTextLayer() : null;
        Node heroNode = (currentRefs != null) ? currentRefs.heroVisualNode() : null;
        Node targetNode = (currentRefs != null && targetBefore != null) ? currentRefs.enemyVisualMap().get(targetBefore) : null;

        Double heroSceneX = null, heroSceneY = null;
        if (heroNode != null) {
            Bounds hb = heroNode.localToScene(heroNode.getBoundsInLocal());
            heroSceneX = hb.getMinX() + hb.getWidth() / 2.0;
            heroSceneY = hb.getMinY() + hb.getHeight() / 2.0;
        }

        Double targetSceneX = null, targetSceneY = null, targetSceneTopY = null;
        if (targetNode != null) {
            Bounds tb = targetNode.localToScene(targetNode.getBoundsInLocal());
            targetSceneX = tb.getMinX() + tb.getWidth() / 2.0;
            targetSceneY = tb.getMinY() + tb.getHeight() / 2.0;
            targetSceneTopY = tb.getMinY();
        }

        final Double savedTargetX = targetSceneX;
        final Double savedTargetTopY = targetSceneTopY;

        isCardAnimationRunning = true;

        CombatVfxEngine.playCardActionVfx(
                vfxLayer,
                card,
                player.getPlayerClass(),
                null,
                null,
                heroSceneX,
                heroSceneY,
                targetSceneX,
                targetSceneY,

                // onLaunch: hjälten gör ett utfall med dammoln längs marken när attacken avfyras
                () -> {
                    if (heroNode != null) {
                        boolean isShieldBash = card.isShieldBashChainCard();
                        if (card.requiresTarget()) {
                            CombatAnimator.playHeroHeavyAttackAnimation(
                                    vfxLayer,
                                    heroNode,
                                    targetNode,
                                    player.getPlayerClass(),
                                    encounter.getCurrentAct(),
                                    encounter.getCurrentBiome(),
                                    isShieldBash
                            );
                        } else {
                            CombatAnimator.playHeroLungeAnimation(heroNode);
                        }
                    }
                },

                // onImpact: själva kortets effekt och siffror triggas när projektilen/svärdet träffar
                () -> {
                    int blockBefore = player.getBlock();
                    int dodgeBefore = player.getEffectiveDodge();
                    int enemyHpBefore = (targetBefore != null) ? targetBefore.getHp() : 0;
                    int enemyLureHpBefore = (targetBefore != null) ? targetBefore.getLureHp() : 0;
                    boolean wasSubmergedBefore = (targetBefore != null && targetBefore.isSubmerged());
                    int enemyBlockBefore = (targetBefore != null) ? targetBefore.getBlock() : 0;
                    int poisonBefore = (targetBefore != null) ? targetBefore.getPoison() : 0;

                    // Spara Poison före kortet på alla levande fiender (för Toxic Splash & Poison Darts)
                    Map<Enemy, Integer> allPoisonBefore = new HashMap<>();
                    for (Enemy e : encounter.getEnemies()) {
                        if (e != null && e.isAlive()) {
                            allPoisonBefore.put(e, e.getPoison());
                        }
                    }

                    boolean played = player.playCard(handIndex, targetBefore, encounter.getEnemies());
                    if (targetBefore != null && targetBefore.getType() == EnemyType.FORGE_COLOSSUS
                            && targetBefore.consumeSteamVentPendingFlag()) {
                        encounter.spawnForgeColossusVentAdd();
                    }
                    if (!played) return;

                    playCardSound(card);
                    refreshScreen("Played " + card.getCardName());
                    // shieldbash refund
                    final int blockGained;
                    if (card.isShieldBashChainCard() && !targetBefore.isAlive()) {
                        int consumed = (int) Math.ceil(blockBefore * GameBalance.SHIELD_BASH_BLOCK_CONSUME_RATIO);
                        double refundRatio = (card == CardType.UTILITY_SHIELD_BASH_1)
                                ? GameBalance.SHIELD_BASH_T1_KILL_REFUND
                                : GameBalance.SHIELD_BASH_T2_KILL_REFUND;
                        blockGained = (int) Math.ceil(consumed * refundRatio);
                    } else {
                        blockGained = player.getBlock() - blockBefore;
                    }
                    int dodgeGained = player.getEffectiveDodge() - dodgeBefore;
                    javafx.application.Platform.runLater(() -> {
                        Pane fxLayer = (currentRefs != null) ? currentRefs.floatingTextLayer() : null;
                        Node fxHero = (currentRefs != null) ? currentRefs.heroVisualNode() : null;
                        Node fxTarget = (currentRefs != null && targetBefore != null)
                                ? currentRefs.enemyVisualMap().get(targetBefore)
                                : null;

                        if (targetBefore != null && fxLayer != null && (fxTarget != null || (savedTargetX != null && savedTargetTopY != null))) {
                            int hpLost = wasSubmergedBefore
                                    ? (enemyLureHpBefore - targetBefore.getLureHp())
                                    : (enemyHpBefore - targetBefore.getHp());
                            int blockLost = Math.max(0, enemyBlockBefore - targetBefore.getBlock());
                            int totalDmg = hpLost + blockLost;

                            if (totalDmg > 0) {
                                boolean wasCrit = player.consumeLastAttackWasCrit();
                                if (fxTarget != null) {
                                    CombatAnimator.playShakeAnimation(fxTarget);
                                }

                                if (wasCrit && savedTargetX != null && savedTargetTopY != null) {
                                    var ringLocal = fxLayer.sceneToLocal(savedTargetX, savedTargetTopY + 70);
                                    CombatVfxEngine.playShockwaveRing(fxLayer, ringLocal.getX(), ringLocal.getY(), "#fde047", 3.4, 4.5);
                                }

                                if (blockGained > 0 && card.getCategory() == CardType.CardCategory.COMBO && fxTarget != null) {
                                    CombatAnimator.spawnComboText(fxLayer, fxTarget, blockGained, totalDmg);
                                    if (wasCrit) {
                                        CombatAnimator.spawnFloatingText(fxLayer, fxTarget, "CRITICAL HIT!", "#fde047");
                                    }
                                } else {
                                    String dmgTag = wasSubmergedBefore
                                            ? "-" + totalDmg + (wasCrit ? " Shield CRIT!" : " Shield")
                                            : "-" + totalDmg + (wasCrit ? " HP CRIT!" : " HP");
                                    if (fxTarget != null) {
                                        CombatAnimator.spawnFloatingText(fxLayer, fxTarget, dmgTag, wasCrit ? "#fde047" : "#f7768e");
                                    } else {
                                        CombatAnimator.spawnFloatingTextAtScene(fxLayer, savedTargetX, savedTargetTopY, dmgTag, wasCrit ? "#fde047" : "#f7768e");
                                    }
                                }

                                // Fiendens Thorns slår tillbaka på spelaren (inkl. Toxic Jab-kedjan)
                                boolean isDirectPhysicalHit = (card.getCategory() == CardType.CardCategory.ATTACK
                                        || card.getCategory() == CardType.CardCategory.COMBO
                                        || card.getCategory() == CardType.CardCategory.UTILITY_TARGET
                                        || card.isPoisonJabChainCard());
                                if (isDirectPhysicalHit && targetBefore.getThorns() > 0 && fxHero != null) {
                                    int enemyThornsDmg = targetBefore.getThorns();
                                    int playerDmgTaken = player.takeDamage(enemyThornsDmg);
                                    if (playerDmgTaken > 0) {
                                        CombatAnimator.playShakeAnimation(fxHero);
                                        CombatAnimator.spawnFloatingText(fxLayer, fxHero, "-" + playerDmgTaken + " Thorns", "#ff9e64");
                                    } else if (playerDmgTaken == 0) {
                                        CombatAnimator.spawnFloatingText(fxLayer, fxHero, "Blocked Thorns", "#7aa2f7");
                                    }
                                    refreshScreen("Hit by " + targetBefore.getDisplayName() + "'s Thorns!");
                                }
                            }

                            if (card.getCategory() == CardType.CardCategory.POISON && targetBefore.isAlive() && fxTarget != null) {
                                int poisonAdded = targetBefore.getPoison() - poisonBefore;
                                if (poisonAdded > 0) {
                                    int resistedCount = targetBefore.getLastPoisonResistedCount();
                                    String poisonLabel = (resistedCount > 0)
                                            ? "+" + poisonAdded + " Poison (" + resistedCount + " resisted)"
                                            : "+" + poisonAdded + " Poison";
                                    CombatAnimator.spawnFloatingText(fxLayer, fxTarget, poisonLabel, "#9ece6a");
                                } else {
                                    String failLabel = (poisonBefore >= targetBefore.getMaxPoisonCap())
                                            ? "MAX POISON CAP!"
                                            : "POISON RESISTED!";
                                    CombatAnimator.spawnFloatingText(fxLayer, fxTarget, failLabel, "#bb9af7");
                                }
                            }
                            if (wasSubmergedBefore && !targetBefore.isSubmerged() && fxTarget != null) {
                                String breakTag = (targetBefore.getType() == EnemyType.ANKYLOSAURUS)
                                        ? "SHELL BROKEN!"
                                        : "LURE BROKEN! SURFACING!";
                                CombatAnimator.spawnFloatingText(fxLayer, fxTarget, breakTag, "#fde047");
                            }
                        }

                        // Visa flytande "+X Poison" på sekundära mål (Toxic Splash / Poison Darts)
                        if (fxLayer != null) {
                            for (Map.Entry<Enemy, Integer> entry : allPoisonBefore.entrySet()) {
                                Enemy other = entry.getKey();
                                if (other == targetBefore || !other.isAlive()) continue;
                                int splashAdded = other.getPoison() - entry.getValue();
                                if (splashAdded > 0) {
                                    Node otherNode = currentRefs.enemyVisualMap().get(other);
                                    if (otherNode != null) {
                                        CombatAnimator.spawnFloatingText(fxLayer, otherNode, "+" + splashAdded + " Poison", "#9ece6a");
                                    }
                                }
                            }
                        }

                        if (fxHero != null && fxLayer != null) {
                            if (blockGained > 0 && card.getCategory() != CardType.CardCategory.COMBO) {
                                CombatAnimator.playHeroBlockAnimation(fxLayer, fxHero);
                                CombatAnimator.spawnHeroShieldZoneText(fxLayer, fxHero, "+" + blockGained + " Block", "#7aa2f7");
                            }
                            if (dodgeGained > 0) {
                                var heroCenter = fxLayer.sceneToLocal(fxHero.localToScene(fxHero.getBoundsInLocal()));
                                CombatVfxEngine.playShockwaveRing(fxLayer, heroCenter.getCenterX(), heroCenter.getCenterY(), "#9ece6a", 2.0, 2.5);
                                CombatAnimator.spawnFloatingText(fxLayer, fxHero, "+" + dodgeGained + "% Dodge", "#9ece6a");
                            }
                        }
                    });
                },

                () -> {
                    isCardAnimationRunning = false;
                    if (!player.isAlive()) {
                        CombatAnimator.stopAllIdleAnimations();
                        onPlayerDefeat.run();
                        return;
                    }
                    if (encounter.checkAndReturnStarfireDragon()) {
                        statusBannerText = "All portals shattered! Starfire Dragon returns to the battlefield!";
                        SoundManager.play(SoundManager.SoundEffect.ATTACK);
                    }
                    if (!encounter.hasAliveEnemies()) {
                        PauseTransition winPause = new PauseTransition(Duration.millis(950));
                        winPause.setOnFinished(_ -> {
                            CombatAnimator.stopAllIdleAnimations();
                            triggerVictoryOverlay();
                        });
                        winPause.play();
                    } else {
                        refreshScreen(statusBannerText);
                    }
                }
        );
    }
                                    private void playCardSound (CardType card){
            boolean isMeleeHeavyCharge = card.requiresTarget()
                    && player.getPlayerClass() != PlayerClass.VENOMANCER;

            switch (card.getCategory()) {
                case ATTACK, COMBO -> {
                    if (!isMeleeHeavyCharge) {
                        SoundManager.play(SoundManager.SoundEffect.ATTACK);
                    }
                }
                case BLOCK -> SoundManager.play(SoundManager.SoundEffect.SHIELD_BUFF);
                case POISON -> SoundManager.play(SoundManager.SoundEffect.POISON);
                default -> {
                    if (!isMeleeHeavyCharge) {
                        SoundManager.play(SoundManager.SoundEffect.CARD_PICK);
                    }
                }
            }
        }

        private void handleOpenInventory () {
            if (isEnemyTurnRunning || isCardAnimationRunning || player.hasUsedItemThisBattle() || player.getInventory().isEmpty())
                return;
            GameDialogs.openInventoryDialog(
                    player,
                    () -> refreshScreen("Your inventory is empty!"),
                    usedItem -> {
                        SoundManager.play(SoundManager.SoundEffect.HEAL);
                        refreshScreen("Used " + usedItem.getItemName() + "!");
                    }
            );
        }

    private void handleActivateDodgeBoost () {
        if (isEnemyTurnRunning || isCardAnimationRunning || !player.isHasDodgeBoost() || player.isUsedDodgeBoost())
            return;
        player.activateHandMulligan();
        SoundManager.play(SoundManager.SoundEffect.CARD_PICK);
        refreshScreen("Tactical Mulligan! Drew a fresh hand!");
        if (currentRefs != null && currentRefs.heroVisualNode() != null) {
            CombatAnimator.spawnFloatingText(currentRefs.floatingTextLayer(), currentRefs.heroVisualNode(), "NEW HAND!", "#bb9af7");
        }
    }

    private void handleEndTurn () {
            if (isEnemyTurnRunning || isCardAnimationRunning) return;
            isEnemyTurnRunning = true;
            int playerPoisonDmg = player.endTurn();
            if (player.getPlayerClass() == PlayerClass.VENOMANCER) {
                int totalBoardPoison = encounter.getEnemies().stream()
                        .filter(Enemy::isAlive)
                        .mapToInt(Enemy::getPoison)
                        .sum();
                int siphonBlock = Math.min(GameBalance.VENOMANCER_TOXIC_SIPHON_MAX_BLOCK, totalBoardPoison / 2);
                if (siphonBlock > 0) {
                    player.addBlock(siphonBlock);
                    if (currentRefs != null && currentRefs.heroVisualNode() != null) {
                        CombatAnimator.playHeroBlockAnimation(currentRefs.floatingTextLayer(), currentRefs.heroVisualNode());
                        CombatAnimator.spawnHeroShieldZoneText(
                                currentRefs.floatingTextLayer(),
                                currentRefs.heroVisualNode(),
                                "+" + siphonBlock + " Toxic Siphon",
                                "#7aa2f7"
                        );
                    }
                }
            }

            if (playerPoisonDmg > 0) {
                SoundManager.play(SoundManager.SoundEffect.POISON);
            }
            refreshScreen("Enemies' Turn...");
            if (playerPoisonDmg > 0 && currentRefs != null && currentRefs.heroVisualNode() != null) {
                CombatAnimator.playShakeAnimation(currentRefs.heroVisualNode());
                CombatAnimator.spawnFloatingText(currentRefs.floatingTextLayer(), currentRefs.heroVisualNode(), "-" + playerPoisonDmg + " Poison", "#9ece6a");
            }
            if (!player.isAlive()) {
                PauseTransition defeatPause = new PauseTransition(Duration.millis(650));
                defeatPause.setOnFinished(_ -> onPlayerDefeat.run());
                defeatPause.play();
                return;
            }
            EnemyTurnExecutor.executeEnemyTurn(
                    player,
                    encounter,
                    () -> currentRefs != null ? currentRefs.heroVisualNode() : null,
                    () -> currentRefs != null ? currentRefs.floatingTextLayer() : null,
                    () -> currentRefs != null ? currentRefs.enemyVisualMap() : Map.of(),
                    () -> currentRefs != null ? currentRefs.bannerLabel() : null,
                    this::refreshScreen,
                    () -> {
                        if (!player.isAlive()) {
                            onPlayerDefeat.run();
                            return;
                        }
                        if (!encounter.hasAliveEnemies()) {
                            triggerVictoryOverlay();
                            return;
                        }

                        // Räkna rundor i Astral Rift om draken är borta
                        if (encounter.isInAstralRift()) {
                            encounter.incrementAstralRiftTurn();
                        }

                        // Trigga Boss Fas 2 inför spelarens nya runda (full energi & ny hand)
                        String phaseBanner = null;
                        for (Enemy enemy : encounter.getEnemies()) {
                            if (enemy.shouldTriggerSubmergePhase()) {
                                enemy.enterSubmergePhase();
                                List<Enemy> spawnedAdds = encounter.spawnBossPhase2Adds(enemy);
                                for (Enemy add : spawnedAdds) {
                                    enemyMaxHpMap.put(add, add.getHp());
                                }
                                if (enemy.getType() == EnemyType.ANKYLOSAURUS) {
                                    phaseBanner = "Ankylosaurus locks its shell! Break the armor or clear the forest adds!";
                                } else {
                                    phaseBanner = "Anglerfish dives into the abyss! Destroy its lure or clear the depths!";
                                }
                                break;
                            }
                            if (enemy.getType() == EnemyType.STARFIRE_DRAGON
                                    && !encounter.hasTriggeredAstralRift()
                                    && !encounter.isInAstralRift()
                                    && enemy.isAlive()
                                    && enemy.getHp() <= (enemy.getType().getMaxHp() / 2)) {
                                encounter.enterAstralRift(enemy);
                                for (Enemy portal : encounter.getEnemies()) {
                                    enemyMaxHpMap.putIfAbsent(portal, portal.getHp());
                                }
                                phaseBanner = "Starfire Dragon vanishes into the Astral Rift! Shatter the 3 portals!";
                                break;
                            }
                        }
                        encounter.preventSimultaneousGroupBuffs();
                        isEnemyTurnRunning = false;
                        player.startNewTurn();
                        refreshScreen(phaseBanner != null ? phaseBanner : "Your Turn — Choose your action!");
                    }
            );
        }
    private void triggerVictoryOverlay() {
        CombatAnimator.stopAllIdleAnimations();
        if (currentRefs != null && currentRefs.enemyVisualMap() != null) {
            for (Node enemyNode : currentRefs.enemyVisualMap().values()) {
                if (enemyNode != null) {
                    enemyNode.setVisible(false);
                    enemyNode.setMouseTransparent(true);
                }
            }
        }
        onBattleVictory.run();
    }

}