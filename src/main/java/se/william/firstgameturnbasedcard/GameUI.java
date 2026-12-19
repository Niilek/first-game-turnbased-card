package se.william.firstgameturnbasedcard;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.*;
import se.william.firstgameturnbasedcard.model.EncounterLogic;
import se.william.firstgameturnbasedcard.model.Player;
import se.william.firstgameturnbasedcard.ui.*;

public class GameUI extends VBox {

    private final BorderPane contentPane = new BorderPane();

    private Player player;
    private EncounterLogic encounter;
    private CombatController combatController;
    private int draftPicksLeft = 3;

    public GameUI() {
        setStyle("-fx-background-color: #16161e; -fx-font-family: 'Segoe UI', sans-serif;");
        VBox.setVgrow(contentPane, Priority.ALWAYS);
        getChildren().addAll(createTopStatusBar(), contentPane);

        if (DevLauncherConfig.isDevJumpActive()) {
            beginRun("Traveler");
        } else {
            showStartScreen();
        }
    }

    private void beginRun(String playerName) {
        player = new Player(playerName);
        encounter = new EncounterLogic();
        combatController = new CombatController(
                contentPane,
                player,
                encounter,
                this::updateTopBar,
                this::handleBattleVictory,
                this::showGameOverScreen
        );
        draftPicksLeft = 3;

        if (DevLauncherConfig.isDevJumpActive()) {
            DevLauncherConfig.applyJump(player, encounter);
            startNextBattle();
        } else {
            showTutorialScreen(playerName);
        }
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
        combatController = null;
        updateTopBar();
        StartScreen startScreen = new StartScreen(UIUtils.getActBackgroundStyle(1), this::beginRun);
        contentPane.setCenter(startScreen);
        contentPane.setBottom(null);
        SoundManager.playTitleMusic();
    }


    private void showTutorialScreen(String playerName) {
        updateTopBar();
        contentPane.setBottom(null);
        contentPane.setCenter(new TutorialScreen(playerName, () -> showCardDraftScreen(true)));
    }

    // ==================== 2. CARD DRAFT / BATTLE CARD REWARD ====================
    private void showCardDraftScreen(boolean isStartingDraft) {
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
                showBossRelicRewardScreen(); // Boss ger BÅDE kortval och Boss Relic!
            } else {
                showPathChoiceScreen();
            }
        }));
        contentPane.setBottom(null);
    }

    // ==================== 2B. BOSS EVOLUTION REWARD ====================
    private void showBossRelicRewardScreen() {
        updateTopBar();
        int currentAct = getCurrentAct();
        contentPane.setCenter(new BossRelicRewardScreen(player, currentAct, currentAct + 1, this::showPathChoiceScreen));
        contentPane.setBottom(null);
    }

    // ==================== 3. COMBAT SCREEN ====================
    private void startNextBattle() {
        combatController.startNextBattle();
    }

    // ==================== BETWEEN BATTLES ====================
    private void handleBattleVictory() {
        SoundManager.play(SoundManager.SoundEffect.VICTORY);
        SoundManager.playActMusic(getCurrentAct(), false);
        if (encounter.getLevel() % 4 == 0) {
            player.increaseMaxHealth(5); // Evolution Bonus: +5 Max HP efter varje besegrad Akt-boss!
        }
        int earnedGold = encounter.getBattleCreditReward();
        int gainedDodge = player.gainDodge(5);
        player.gainCredits(earnedGold);
        player.prepareBattleFlags();
        updateTopBar();
        VictoryOverlay overlay = new VictoryOverlay(player, encounter, earnedGold, gainedDodge, () -> {
            if (player.getCurrentDodge() >= 15) {
                showDodgeCashInScreen(earnedGold, gainedDodge);
            } else {
                showCardDraftScreen(false); // Alla strider ger nu ett kortval!
            }
        });
        if (contentPane.getCenter() instanceof StackPane stack) {
            stack.getChildren().add(overlay);
        } else {
            contentPane.setCenter(new StackPane(contentPane.getCenter(), overlay));
        }
    }

    private void showDodgeCashInScreen(int earnedCredits, int gainedDodge) {
        Runnable nextStep = () -> showCardDraftScreen(false); // Efter Dodge Cash-In kommer kortvalet!
        updateTopBar();
        contentPane.setCenter(new DodgeCashInScreen(player, getCurrentAct(), earnedCredits, gainedDodge, nextStep));
        contentPane.setBottom(null);
    }

    private void showPathChoiceScreen() {
        SoundManager.playTitleMusic();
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
        SoundManager.playBgm("shop.wav"); // Byter sömlöst bakgrundsmusik till shoppen!
        updateTopBar();
        contentPane.setCenter(new ShopScreen(
                player,
                getCurrentAct(),
                this::openRemoveCardDialog,
                this::openUpgradeCardDialog,
                this::showShopScreen,
                () -> {
                    encounter.lvlIncrease();
                    startNextBattle(); // Kommer automatiskt byta tillbaka till aktmusiken via playActMusic!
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

    private void openRemoveCardDialog(int cost, Runnable onComplete) {
        GameDialogs.openRemoveCardDialog(player, cost, onComplete);
    }

    // ==================== TOP STATUS BAR ====================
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
                case 3 -> "Act III: Ancient Ruins";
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

        // 1. Musik-reglage
        Label musicLbl = new Label("🎵");
        musicLbl.setStyle("-fx-text-fill: #7dcfff; -fx-font-size: 13px;");
        Slider musicSlider = new Slider(0, 1, SoundManager.getMusicVolume());
        musicSlider.setPrefWidth(75);
        musicSlider.setMinWidth(60);
        musicSlider.setStyle("-fx-cursor: hand;");
        musicSlider.setTooltip(new Tooltip("Music Volume"));
        musicSlider.valueProperty().addListener((obs, oldVal, newVal) -> SoundManager.setMusicVolume(newVal.doubleValue()));

// 2. Ljudeffekt-reglage (SFX)
        Label sfxLbl = new Label("⚔");
        sfxLbl.setStyle("-fx-text-fill: #e0af68; -fx-font-size: 13px;");
        Slider sfxSlider = new Slider(0, 1, SoundManager.getSfxVolume());
        sfxSlider.setPrefWidth(75);
        sfxSlider.setMinWidth(60);
        sfxSlider.setStyle("-fx-cursor: hand;");
        sfxSlider.setTooltip(new Tooltip("Sound Effects Volume"));
        sfxSlider.valueProperty().addListener((obs, oldVal, newVal) -> SoundManager.setSfxVolume(newVal.doubleValue()));
        sfxSlider.setOnMouseReleased(e -> SoundManager.play(SoundManager.SoundEffect.CARD_PICK));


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

        HBox rightTopControls = new HBox(8, musicLbl, musicSlider, sfxLbl, sfxSlider, muteBtn, helpBtn);
        rightTopControls.setAlignment(Pos.CENTER_RIGHT);
        rightTopControls.setMaxWidth(Region.USE_PREF_SIZE);

        StackPane.setAlignment(centerStats, Pos.CENTER);
        StackPane.setAlignment(rightTopControls, Pos.CENTER_RIGHT);

        topBar.getChildren().addAll(centerStats, rightTopControls);
        return topBar;
    }

    private int getCurrentAct() {
        if (encounter == null) return 1;
        return encounter.getCurrentAct();
    }
}