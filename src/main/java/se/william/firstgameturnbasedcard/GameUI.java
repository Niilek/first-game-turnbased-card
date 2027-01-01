package se.william.firstgameturnbasedcard;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import se.william.firstgameturnbasedcard.model.ActTheme;
import se.william.firstgameturnbasedcard.model.Biome;
import se.william.firstgameturnbasedcard.model.EncounterLogic;
import se.william.firstgameturnbasedcard.model.GameBalance;
import se.william.firstgameturnbasedcard.model.Player;
import se.william.firstgameturnbasedcard.ui.*;

import java.util.List;import se.william.firstgameturnbasedcard.model.MetaProgression;


public class GameUI extends StackPane {

    private boolean visitedPreElitePrep = false;
    private static final String FONT_STACK = "'Segoe UI', 'Inter', 'Helvetica Neue', Arial, sans-serif";
    private final BorderPane contentPane = new BorderPane();
    private StackPane topBarContainer;
    private boolean inPathChoiceScreen = false;
    private boolean inTutorialScreen = false;
    private boolean dismissedHelpHint = false;
    private boolean dismissedTrackHint = false;

    private Player player;
    private EncounterLogic encounter;
    private CombatController combatController;
    private int draftPicksLeft = 3;

    public GameUI() {
        setStyle("-fx-background-color: #11131d; -fx-font-family: " + FONT_STACK + ";");
        topBarContainer = createTopStatusBar();
        StackPane.setAlignment(topBarContainer, Pos.TOP_CENTER);

        getChildren().addAll(contentPane, topBarContainer);

        if (DevLauncherConfig.isDevJumpActive()) {
            beginRun("Traveler");
        } else {
            showStartScreen();
        }
    }

    private void beginRun(String playerName) {
        player = new Player(playerName);
        if (DevLauncherConfig.isDevJumpActive()) {
            DevLauncherConfig.applyMetaPreset();
        }
        MetaProgression.getInstance().applyToNewRun(player);
        encounter = new EncounterLogic();

        combatController = new CombatController(
                contentPane,
                player,
                encounter,
                this::updateTopBar,
                this::handleBattleVictory,
                this::showGameOverScreen
        );
        draftPicksLeft = 1;
        visitedPreElitePrep = false;

        if (DevLauncherConfig.isDevJumpActive()) {
            DevLauncherConfig.applyJump(player, encounter);
            switch (DevLauncherConfig.START_SCREEN) {
                case SHOP -> showShopScreen();
                case PATH_CHOICE -> showPathChoiceScreen();
                case REST -> showRestScreen();
                case CARD_DRAFT -> showCardDraftScreen(false);
                case DODGE_CASH_IN -> showDodgeCashInScreen(25, 5);
                case BOSS_RELIC -> showBossRelicRewardScreen();
                default -> startNextBattle();
            }
        } else {
            showTutorialScreen(playerName);
        }
    }

    private void updateTopBar() {
        int topIdx = getChildren().indexOf(topBarContainer);
        if (topIdx >= 0) {
            topBarContainer = createTopStatusBar();
            StackPane.setAlignment(topBarContainer, Pos.TOP_CENTER);
            getChildren().set(topIdx, topBarContainer);
        }
    }
    private void cleanupActiveCombatIfAny() {
        CombatAnimator.stopAllIdleAnimations();
        UIUtils.hideAndClearAllTooltips();
        if (combatController != null) {
            combatController.disposeBattleBackdrop();
        }
    }
    // ==================== 1. START SCREEN ====================
    private void showStartScreen() {
        cleanupActiveCombatIfAny();
        inPathChoiceScreen = false;
        inTutorialScreen = false;
        player = null;
        encounter = null;
        combatController = null;
        updateTopBar();
        StartScreen startScreen = new StartScreen(UIUtils.getActBackgroundStyle(1), this::beginRun);
        contentPane.setCenter(startScreen);
        contentPane.setBottom(null);
        SoundManager.playTitleMusic();
    }

    private void showTutorialScreen(String playerName) {
        inPathChoiceScreen = false;
        inTutorialScreen = true;
        updateTopBar();
        contentPane.setBottom(null);
        contentPane.setCenter(new TutorialScreen(playerName, () -> showCardDraftScreen(true)));
    }

    // ==================== 2. CARD DRAFT / BATTLE CARD REWARD ====================
    private void showCardDraftScreen(boolean isStartingDraft) {
        inPathChoiceScreen = false;
        inTutorialScreen = false;
        SoundManager.playTitleMusic();
        updateTopBar();

        int lvl = (encounter != null) ? encounter.getLevel() : 1;
        contentPane.setCenter(new CardDraftScreen(player, encounter, getCurrentAct(), lvl, isStartingDraft, draftPicksLeft, () -> {
            if (isStartingDraft) {
                draftPicksLeft--;
                if (draftPicksLeft > 0) {
                    showCardDraftScreen(true);
                } else {
                    startNextBattle();
                }
            } else if (encounter.getLevel() % 4 == 0) {
                showBossRelicRewardScreen();
            } else {
                showPathChoiceScreen();
            }
        }));
        contentPane.setBottom(null);
    }

    // ==================== 2B. BOSS EVOLUTION REWARD ====================
    // ==================== 2B. BOSS EVOLUTION REWARD ====================
    private void showBossRelicRewardScreen() {
        inPathChoiceScreen = false;
        inTutorialScreen = false;
        updateTopBar();
        int currentAct = getCurrentAct();
        boolean campaignFinished = encounter.getLevel() >= EncounterLogic.MAX_ACTS * 4;

        if (campaignFinished) {
            MetaProgression.getInstance().awardRunShards(encounter.getLevel(), EncounterLogic.MAX_ACTS, true);
            contentPane.setCenter(new CampaignVictoryScreen(
                    player,
                    () -> beginRun(player.getPlayerName()),
                    this::showStartScreen
            ));
            contentPane.setBottom(null);
            return;
        }

        // Går vidare till nästa akts första vägval (eftersom du precis besökte Rest/Shop före bossen)
        Runnable afterBossRelic = this::showPathChoiceScreen;
        contentPane.setCenter(new BossRelicRewardScreen(player, currentAct, currentAct + 1, afterBossRelic));
        contentPane.setBottom(null);
    }

    private void showPostBossShopScreen(int completedAct) {
        inPathChoiceScreen = false;
        inTutorialScreen = false;
        SoundManager.playBgm("shop.wav");
        updateTopBar();
        contentPane.setCenter(new ShopScreen(
                player,
                completedAct,
                this::openRemoveCardDialog,
                this::openUpgradeCardDialog,
                () -> showPostBossShopScreen(completedAct),
                this::showPathChoiceScreen
        ));
        contentPane.setBottom(null);
    }

    // ==================== 3. COMBAT SCREEN ====================
    private void startNextBattle() {
        inPathChoiceScreen = false;
        inTutorialScreen = false;
        updateTopBar();
        combatController.startNextBattle();
    }

    // ==================== BETWEEN BATTLES ====================
    private void handleBattleVictory() {
        SoundManager.play(SoundManager.SoundEffect.VICTORY);
        SoundManager.playActMusic(getCurrentAct(), false);
        if (encounter.getLevel() % 4 == 0) {
            player.increaseMaxHealth(GameBalance.BOSS_EVO_HP_BONUS);
        }
        int earnedGold = encounter.getBattleCreditReward();
        int gainedDodge = player.gainDodge(GameBalance.BATTLE_VICTORY_DODGE_GAIN);
        player.gainCredits(earnedGold);
        player.prepareBattleFlags();
        updateTopBar();
        VictoryOverlay overlay = new VictoryOverlay(player, encounter, earnedGold, gainedDodge, () -> {
            if (player.getCurrentDodge() >= GameBalance.CASH_IN_DODGE_EVOLUTION_COST) {
                showDodgeCashInScreen(earnedGold, gainedDodge);
            } else {
                proceedAfterBattle();
            }
        });overlay.setViewOrder(-10.0);
        if (contentPane.getCenter() instanceof StackPane stack) {
            stack.getChildren().add(overlay);
        } else {
            contentPane.setCenter(new StackPane(contentPane.getCenter(), overlay));
        }
    }

    private void showDodgeCashInScreen(int earnedCredits, int gainedDodge) {
        cleanupActiveCombatIfAny();
        inPathChoiceScreen = false;
        inTutorialScreen = false;
        Runnable nextStep = this::proceedAfterBattle;
        updateTopBar();
        contentPane.setCenter(new DodgeCashInScreen(player, getCurrentAct(), earnedCredits, gainedDodge, nextStep));
        contentPane.setBottom(null);
    }

    private void showPathChoiceScreen() {
        inPathChoiceScreen = true;
        inTutorialScreen = false;
        SoundManager.playTitleMusic();
        updateTopBar();

        int nextLevel = encounter.getLevel() + 1;
        int nextAct = ((nextLevel - 1) / 4) + 1;
        boolean showPreElitePrep = (nextAct >= 2 && nextLevel % 4 == 2 && !visitedPreElitePrep);

        contentPane.setCenter(new PathChoiceScreen(
                player,
                encounter,
                getCurrentAct(),
                showPreElitePrep,
                this::startNextBattle,
                () -> showRestScreen(showPreElitePrep),
                () -> showShopScreen(showPreElitePrep)
        ));
        contentPane.setBottom(null);
    }

    private void showRestScreen() {
        showRestScreen(false);
    }

    private void showRestScreen(boolean isPreElitePrep) {
        inPathChoiceScreen = false;
        inTutorialScreen = false;
        updateTopBar();
        contentPane.setCenter(new RestScreen(
                player,
                getCurrentAct(),
                this::openRemoveCardDialog,
                () -> {
                    if (isPreElitePrep) {
                        visitedPreElitePrep = true;
                        showPathChoiceScreen();
                    } else {
                        encounter.setEliteBattle(false);
                        encounter.lvlIncrease();
                        startNextBattle();
                    }
                }
        ));
        contentPane.setBottom(null);
    }

    private void showShopScreen() {
        showShopScreen(false);
    }

    private void showShopScreen(boolean isPreElitePrep) {
        inPathChoiceScreen = false;
        inTutorialScreen = false;
        SoundManager.playBgm("shop.wav");
        updateTopBar();
        contentPane.setCenter(new ShopScreen(
                player,
                getCurrentAct(),
                this::openRemoveCardDialog,
                this::openUpgradeCardDialog,
                () -> showShopScreen(isPreElitePrep),
                () -> {
                    if (isPreElitePrep) {
                        visitedPreElitePrep = true;
                        showPathChoiceScreen();
                    } else {
                        encounter.setEliteBattle(false);
                        encounter.lvlIncrease();
                        startNextBattle();
                    }
                }
        ));
        contentPane.setBottom(null);
    }

    private void openUpgradeCardDialog(int cost, Runnable onComplete) {
        GameDialogs.openUpgradeCardDialog(player, cost, onComplete);
    }

    private void showGameOverScreen() {
        cleanupActiveCombatIfAny();
        inPathChoiceScreen = false;
        inTutorialScreen = false;
        int bossesDefeated = Math.max(0, (encounter.getLevel() - 1) / 4);
        MetaProgression.getInstance().awardRunShards(encounter.getLevel(), bossesDefeated, false);
        updateTopBar();
        contentPane.setCenter(new GameOverScreen(player.getPlayerName(), encounter.getLevel(), this::showStartScreen));
        contentPane.setBottom(null);
    }

    private void openRemoveCardDialog(int cost, Runnable onComplete) {
        GameDialogs.openRemoveCardDialog(player, cost, onComplete);
    }

    private void proceedAfterBattle() {
        cleanupActiveCombatIfAny();
        int level = encounter.getLevel();
        int stepInAct = ((level - 1) % 4) + 1;
        if (stepInAct == 1) {
            visitedPreElitePrep = false;
        }
        if (level > 1 && (stepInAct == 1 || stepInAct == 2 || stepInAct == 4)) {
            showCardDraftScreen(false);
        } else {
            showPathChoiceScreen();
        }
    }

    // ==================== TOP STATUS BAR ====================
    private StackPane createTopStatusBar() {
        StackPane topBar = new StackPane();
        topBar.setPadding(Insets.EMPTY);
        topBar.setMinHeight(50);
        topBar.setPrefHeight(50);
        topBar.setMaxHeight(50);
        topBar.setMaxWidth(Double.MAX_VALUE);

        int displayLevel = (encounter != null) ? encounter.getLevel() : 1;
        if (encounter != null && inPathChoiceScreen) {
            displayLevel = Math.min(EncounterLogic.MAX_ACTS * 4, encounter.getLevel() + 1);
        }
        int displayAct = Math.min(EncounterLogic.MAX_ACTS, ((Math.max(1, displayLevel) - 1) / 4) + 1);
        Biome topBiome = (encounter != null && !inTutorialScreen)
                ? Biome.getStandardBiomeForAct(displayAct)
                : Biome.SPACE;

        String actAccentHex = switch (topBiome) {
            case OCEAN -> "#38bdf8";
            case FOREST -> "#4ade80";
            case FORGE -> "#fb923c";
            case TEMPLE -> "#facc15";
            case MOUNTAIN -> "#94a3b8";
            default -> "#bb9af7";
        };
        topBar.setStyle(UIUtils.getBiomePanelCss(topBiome, false));

        HBox leftStats = new HBox(10);
        leftStats.setAlignment(Pos.CENTER_LEFT);
        leftStats.setMaxWidth(Region.USE_PREF_SIZE);

        HBox centerStats = new HBox(12);
        centerStats.setAlignment(Pos.CENTER);
        centerStats.setMaxWidth(Region.USE_PREF_SIZE);

        if (encounter != null && !inTutorialScreen) {
            String actName = ActTheme.forBiome(topBiome).getDisplayName();
            int stepInAct = ((Math.max(1, displayLevel) - 1) % 4) + 1;
            Label actLbl = new Label("✦ " + actName);
            actLbl.setMinHeight(34);
            actLbl.setPrefHeight(34);
            actLbl.setMaxHeight(34);
            actLbl.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 13px; -fx-font-weight: bold; "
                    + "-fx-text-fill: " + actAccentHex + "; -fx-background-color: rgba(14, 18, 30, 0.36); "
                    + "-fx-border-color: " + actAccentHex + "55; -fx-border-width: 1.2; -fx-padding: 0 14; "
                    + "-fx-background-radius: 9; -fx-border-radius: 9;");
            actLbl.setEffect(new DropShadow(6, Color.color(0, 0, 0, 0.55)));
            leftStats.getChildren().add(actLbl);

            HBox levelPill = buildLevelProgressPill(displayLevel, stepInAct, actAccentHex);
            centerStats.getChildren().add(levelPill);
        } else {
            Label brandLbl = new Label("✦  EVOLUTION ASCENDANT  ✦");
            brandLbl.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 15px; -fx-font-weight: bold; "
                    + "-fx-text-fill: #e0af68; -fx-letter-spacing: 1.5px;");
            centerStats.getChildren().add(brandLbl);
        }

        String glassBtnBase = "-fx-font-family: " + FONT_STACK + "; -fx-font-weight: bold; "
                + "-fx-background-color: rgba(14, 18, 30, 0.38); -fx-border-width: 1.2; "
                + "-fx-border-radius: 9; -fx-background-radius: 9; -fx-cursor: hand;";

        Button helpBtn = new Button("?");
        helpBtn.setStyle(glassBtnBase + " -fx-text-fill: #e0af68; -fx-border-color: rgba(224, 175, 104, 0.45); "
                + "-fx-padding: 4 12; -fx-font-size: 13.5px;");
        helpBtn.setOnMouseEntered(_ -> helpBtn.setStyle(glassBtnBase + " -fx-background-color: rgba(224, 175, 104, 0.22); "
                + "-fx-text-fill: #fde047; -fx-border-color: #fde047; -fx-padding: 4 12; -fx-font-size: 13.5px;"));
        helpBtn.setOnMouseExited(_ -> helpBtn.setStyle(glassBtnBase + " -fx-text-fill: #e0af68; "
                + "-fx-border-color: rgba(224, 175, 104, 0.45); -fx-padding: 4 12; -fx-font-size: 13.5px;"));
        helpBtn.setOnAction(_ -> {
            dismissedHelpHint = true;
            updateTopBar();
            MechanicsOverlay.show();
        });

        HBox audioCapsule = new HBox(8);
        audioCapsule.setAlignment(Pos.CENTER);
        audioCapsule.setMinHeight(34);
        audioCapsule.setPrefHeight(34);
        audioCapsule.setMaxHeight(34);
        audioCapsule.setPadding(new Insets(0, 10, 0, 10));
        audioCapsule.setStyle("-fx-background-color: rgba(14, 18, 30, 0.36); -fx-border-color: " + actAccentHex + "55; "
                + "-fx-border-width: 1.2; -fx-border-radius: 9; -fx-background-radius: 9;");

        Label musicLbl = new Label("🎵");
        musicLbl.setStyle("-fx-text-fill: " + actAccentHex + "; -fx-font-size: 13px;");
        Slider musicSlider = createBiomeStyledSlider(SoundManager.getMusicVolume(), actAccentHex);
        musicSlider.valueProperty().addListener((_, _, newVal) -> SoundManager.setMusicVolume(newVal.doubleValue()));

        Label sfxLbl = new Label("⚔");
        sfxLbl.setStyle("-fx-text-fill: " + actAccentHex + "; -fx-font-size: 13px;");
        Slider sfxSlider = createBiomeStyledSlider(SoundManager.getSfxVolume(), actAccentHex);
        sfxSlider.valueProperty().addListener((_, _, newVal) -> SoundManager.setSfxVolume(newVal.doubleValue()));
        sfxSlider.setOnMouseReleased(_ -> SoundManager.play(SoundManager.SoundEffect.CARD_PICK));

        Button muteBtn = new Button(SoundManager.isMuted() ? "🔇" : "🔊");
        String muteColor = SoundManager.isMuted() ? "#f7768e" : actAccentHex;
        muteBtn.setStyle(glassBtnBase + " -fx-text-fill: " + muteColor + "; -fx-border-color: " + muteColor + "55; "
                + "-fx-padding: 2 8; -fx-font-size: 12.5px;");
        muteBtn.setOnAction(_ -> {
            boolean newMuted = !SoundManager.isMuted();
            SoundManager.setMuted(newMuted);
            String c = newMuted ? "#f7768e" : actAccentHex;
            muteBtn.setText(newMuted ? "🔇" : "🔊");
            muteBtn.setStyle(glassBtnBase + " -fx-text-fill: " + c + "; -fx-border-color: " + c + "55; "
                    + "-fx-padding: 2 8; -fx-font-size: 12.5px;");
        });

        Button nextTrackBtn = new Button("⇄");
        nextTrackBtn.setTooltip(new Tooltip("Byt bakgrundsmusik"));
        nextTrackBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #e2e8f0; -fx-font-size: 14px; -fx-cursor: hand; -fx-padding: 2 6 2 6;");
        nextTrackBtn.setOnAction(_ -> {
            if (!dismissedTrackHint) {
                dismissedTrackHint = true;
                updateTopBar();
            }
            List<String> tracks = SoundManager.getCurrentActTracks();
            if (tracks.isEmpty()) return;

            ContextMenu menu = new ContextMenu();
            menu.setStyle("-fx-background-color: #1a1b26; -fx-border-color: " + actAccentHex + "55; -fx-border-radius: 6; -fx-background-radius: 6;");

            int activeIdx = SoundManager.getCurrentTrackIndex();
            for (int i = 0; i < tracks.size(); i++) {
                final int idx = i;
                String label = (i == activeIdx ? "▶ " : "   ") + SoundManager.formatTrackName(tracks.get(i));
                MenuItem item = new MenuItem(label);
                item.setStyle("-fx-text-fill: " + (i == activeIdx ? actAccentHex : "#e2e8f0") + "; -fx-font-size: 12px;");
                item.setOnAction(_ -> SoundManager.playTrackByIndex(idx));
                menu.getItems().add(item);
            }
            menu.show(nextTrackBtn, javafx.geometry.Side.BOTTOM, 0, 4);
        });

        audioCapsule.getChildren().addAll(musicLbl, musicSlider, sfxLbl, sfxSlider, nextTrackBtn, muteBtn);
        HBox rightTopControls = new HBox(10, helpBtn, audioCapsule);
        rightTopControls.setAlignment(Pos.CENTER_RIGHT);
        rightTopControls.setMaxWidth(Region.USE_PREF_SIZE);

        StackPane.setAlignment(leftStats, Pos.CENTER_LEFT);
        StackPane.setMargin(leftStats, new Insets(0, 0, 0, 20));
        StackPane.setAlignment(centerStats, Pos.CENTER);
        StackPane.setAlignment(rightTopControls, Pos.CENTER_RIGHT);
        StackPane.setMargin(rightTopControls, new Insets(0, 20, 0, 0));
        topBar.getChildren().addAll(leftStats, centerStats, rightTopControls);

        if (encounter != null && !inTutorialScreen && (!dismissedHelpHint || !dismissedTrackHint)) {
            HBox hintStrip = new HBox(14);
            hintStrip.setAlignment(Pos.CENTER_RIGHT);
            hintStrip.setPickOnBounds(false);

            String hintCss = "-fx-font-family: " + FONT_STACK + "; -fx-font-size: 11.5px; -fx-font-weight: bold; "
                    + "-fx-text-fill: #fde047; -fx-background-color: rgba(18, 22, 36, 0.92); "
                    + "-fx-border-color: #e0af68; -fx-border-width: 1.2; "
                    + "-fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 4 10; -fx-cursor: hand;";

            if (!dismissedHelpHint) {
                Label helpHint = new Label("⬆ Click '?' for game mechanics");
                helpHint.setStyle(hintCss);
                helpHint.setOnMouseClicked(_ -> {
                    dismissedHelpHint = true;
                    updateTopBar();
                    MechanicsOverlay.show();
                });
                hintStrip.getChildren().add(helpHint);
            }

            if (!dismissedTrackHint) {
                Label trackHint = new Label("⬆ Click '⇄' to change music track");
                trackHint.setStyle(hintCss);
                trackHint.setOnMouseClicked(_ -> {
                    dismissedTrackHint = true;
                    updateTopBar();
                });
                hintStrip.getChildren().add(trackHint);
            }

            StackPane.setAlignment(hintStrip, Pos.TOP_RIGHT);
            StackPane.setMargin(hintStrip, new Insets(54, 20, 0, 0));
            topBar.getChildren().add(hintStrip);
        }

        return topBar;
    }

    private Slider createBiomeStyledSlider(double initialValue, String accentHex) {
        Slider slider = new Slider(0, 1, initialValue);
        slider.setPrefWidth(72);
        slider.setMinWidth(58);
        slider.setStyle("-fx-cursor: hand; -fx-accent: " + accentHex + ";");
        slider.skinProperty().addListener((_, _, _) -> {
            javafx.scene.Node track = slider.lookup(".track");
            if (track != null) {
                track.setStyle("-fx-background-color: rgba(14, 18, 30, 0.75); -fx-border-color: " + accentHex + "66; "
                        + "-fx-border-width: 1; -fx-background-radius: 4; -fx-border-radius: 4; -fx-pref-height: 5;");
            }
            javafx.scene.Node thumb = slider.lookup(".thumb");
            if (thumb != null) {
                thumb.setStyle("-fx-background-color: " + accentHex + "; -fx-border-color: #ffffffaa; "
                        + "-fx-border-width: 1; -fx-background-radius: 7; -fx-border-radius: 7; "
                        + "-fx-pref-width: 13; -fx-pref-height: 13;");
            }
        });
        return slider;
    }
    private HBox buildLevelProgressPill(int level, int stepInAct, String actAccentHex) {
        HBox pill = new HBox(8);
        pill.setAlignment(Pos.CENTER);
        pill.setMinHeight(34);
        pill.setPrefHeight(34);
        pill.setMaxHeight(34);
        pill.setPadding(new Insets(0, 12, 0, 12));
        pill.setStyle("-fx-background-color: rgba(14, 18, 30, 0.36); -fx-border-color: " + actAccentHex + "55; "
                + "-fx-border-width: 1.2; -fx-border-radius: 9; -fx-background-radius: 9;");
        Label lvlLbl = new Label("LEVEL " + level);
        lvlLbl.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 12.5px; -fx-font-weight: bold; "
                + "-fx-text-fill: #bb9af7; -fx-letter-spacing: 0.6px;");
        HBox dotsBox = new HBox(5);
        dotsBox.setAlignment(Pos.CENTER);
        for (int step = 1; step <= 4; step++) {
            boolean isBoss = (step == 4);
            boolean isDone = (step < stepInAct);
            boolean isCurrent = (step == stepInAct);
            Label nodeChip = new Label(isBoss ? "★" : String.valueOf(step));
            nodeChip.setAlignment(Pos.CENTER);
            nodeChip.setMinSize(20, 20);
            nodeChip.setPrefSize(20, 20);
            String bg = isCurrent
                    ? (isBoss ? "#f7768e" : "#bb9af7")
                    : (isDone ? "rgba(158, 206, 106, 0.25)" : "rgba(20, 22, 34, 0.65)");
            String fg = isCurrent ? "#11131d" : (isDone ? "#9ece6a" : "#94a3b8");
            String border = isCurrent ? "#fde047" : (isDone ? "#9ece6a88" : "rgba(148, 163, 184, 0.25)");
            nodeChip.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 10.5px; -fx-font-weight: bold; "
                    + "-fx-text-fill: " + fg + "; -fx-background-color: " + bg + "; "
                    + "-fx-border-color: " + border + "; -fx-border-width: 1.2; "
                    + "-fx-background-radius: 6; -fx-border-radius: 6;");
            if (isCurrent) {
                nodeChip.setEffect(new DropShadow(8, Color.web(isBoss ? "#f7768e" : "#bb9af7")));
            }
            dotsBox.getChildren().add(nodeChip);
        }
        pill.getChildren().addAll(lvlLbl, dotsBox);
        return pill;
    }
    private int getCurrentAct() {
        if (encounter == null) return 1;
        return encounter.getCurrentAct();
    }
}