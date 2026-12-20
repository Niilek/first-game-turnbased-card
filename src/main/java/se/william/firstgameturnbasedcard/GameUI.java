package se.william.firstgameturnbasedcard;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import se.william.firstgameturnbasedcard.model.ActTheme;
import se.william.firstgameturnbasedcard.model.EncounterLogic;
import se.william.firstgameturnbasedcard.model.Player;
import se.william.firstgameturnbasedcard.ui.*;

public class GameUI extends StackPane {

    private static final String FONT_STACK = "'Segoe UI', 'Inter', 'Helvetica Neue', Arial, sans-serif";
    private final BorderPane contentPane = new BorderPane();
    private StackPane topBarContainer;
    private boolean inCombatScreen = false;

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
        if (getChildren().size() >= 2) {
            topBarContainer = createTopStatusBar();
            StackPane.setAlignment(topBarContainer, Pos.TOP_CENTER);
            getChildren().set(1, topBarContainer);
        }
    }

    // ==================== 1. START SCREEN ====================
    private void showStartScreen() {
        inCombatScreen = false;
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
        inCombatScreen = false;
        updateTopBar();
        contentPane.setBottom(null);
        contentPane.setCenter(new TutorialScreen(playerName, () -> showCardDraftScreen(true)));
    }

    // ==================== 2. CARD DRAFT / BATTLE CARD REWARD ====================
    private void showCardDraftScreen(boolean isStartingDraft) {
        inCombatScreen = false;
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
    private void showBossRelicRewardScreen() {
        inCombatScreen = false;
        updateTopBar();
        int currentAct = getCurrentAct();
        contentPane.setCenter(new BossRelicRewardScreen(player, currentAct, currentAct + 1, this::showPathChoiceScreen));
        contentPane.setBottom(null);
    }

    // ==================== 3. COMBAT SCREEN ====================
    private void startNextBattle() {
        inCombatScreen = true;
        updateTopBar();
        combatController.startNextBattle();
    }


    // ==================== BETWEEN BATTLES ====================
    private void handleBattleVictory() {
        SoundManager.play(SoundManager.SoundEffect.VICTORY);
        SoundManager.playActMusic(getCurrentAct(), false);
        if (encounter.getLevel() % 4 == 0) {
            player.increaseMaxHealth(5);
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
                showCardDraftScreen(false);
            }
        });
        if (contentPane.getCenter() instanceof StackPane stack) {
            stack.getChildren().add(overlay);
        } else {
            contentPane.setCenter(new StackPane(contentPane.getCenter(), overlay));
        }
    }

    private void showDodgeCashInScreen(int earnedCredits, int gainedDodge) {
        inCombatScreen = false;
        Runnable nextStep = () -> showCardDraftScreen(false);
        updateTopBar();
        contentPane.setCenter(new DodgeCashInScreen(player, getCurrentAct(), earnedCredits, gainedDodge, nextStep));
        contentPane.setBottom(null);
    }

    private void showPathChoiceScreen() {
        inCombatScreen = false;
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
        inCombatScreen = false;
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
        inCombatScreen = false;
        SoundManager.playBgm("shop.wav");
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

    private void openRemoveCardDialog(int cost, Runnable onComplete) {
        GameDialogs.openRemoveCardDialog(player, cost, onComplete);
    }

    // ==================== TOP STATUS BAR ====================
    // ==================== TOP STATUS BAR ====================
    private StackPane createTopStatusBar() {
        StackPane topBar = new StackPane();
        topBar.setPadding(Insets.EMPTY);
        topBar.setMinHeight(50);
        topBar.setPrefHeight(50);
        topBar.setMaxHeight(50);
        topBar.setMaxWidth(Double.MAX_VALUE);

        se.william.firstgameturnbasedcard.model.Biome topBiome = (encounter != null)
                ? encounter.getCurrentBiome()
                : se.william.firstgameturnbasedcard.model.Biome.SPACE;

        String actAccentHex = switch (topBiome) {
            case OCEAN -> "#38bdf8";
            case FOREST -> "#4ade80";
            case FORGE -> "#fb923c";
            case TEMPLE -> "#facc15";
            case MOUNTAIN -> "#94a3b8";
            default -> "#bb9af7";
        };

        String accentBorder = switch (topBiome) {
            case OCEAN -> "rgba(56, 189, 248, 0.55)";
            case FOREST -> "rgba(74, 222, 128, 0.50)";
            case FORGE -> "rgba(251, 146, 60, 0.55)";
            case TEMPLE -> "rgba(250, 204, 21, 0.55)";
            case MOUNTAIN -> "rgba(148, 163, 184, 0.55)";
            default -> "rgba(224, 175, 104, 0.55)";
        };
        topBar.setStyle("-fx-background-color: linear-gradient(to bottom, rgba(11, 14, 24, 0.50), rgba(8, 10, 18, 0.68)); "
                + "-fx-border-color: " + accentBorder + "; -fx-border-width: 0 0 1.5 0;");

        // Vänster: Akt-namn i biotop-anpassad färg
        HBox leftStats = new HBox(10);
        leftStats.setAlignment(Pos.CENTER_LEFT);
        leftStats.setMaxWidth(Region.USE_PREF_SIZE);

        // Mitten: Exakt centrerad Level- & Progress-kapsel
        HBox centerStats = new HBox(12);
        centerStats.setAlignment(Pos.CENTER);
        centerStats.setMaxWidth(Region.USE_PREF_SIZE);

        if (encounter != null) {
            String actName = ActTheme.forBiome(encounter.getCurrentBiome()).getDisplayName();
            int level = encounter.getLevel();
            int stepInAct = ((Math.max(1, level) - 1) % 4) + 1;

            Label actLbl = new Label(actName);
            actLbl.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 13.5px; -fx-font-weight: bold; "
                    + "-fx-text-fill: " + actAccentHex + "; -fx-background-color: rgba(14, 17, 28, 0.80); "
                    + "-fx-border-color: " + actAccentHex + "66; -fx-border-width: 1.3; -fx-padding: 4 12; "
                    + "-fx-background-radius: 9; -fx-border-radius: 9;");
            leftStats.getChildren().add(actLbl);

            HBox levelPill = buildLevelProgressPill(level, stepInAct);
            centerStats.getChildren().add(levelPill);

            // Visa guld i toppbaren endast när vi INTE är inne i stridsarenan
            if (player != null && !inCombatScreen) {
                centerStats.getChildren().add(UIUtils.createCoinBadge(player.getCredits()));
            }
        } else {
            Label brandLbl = new Label("✦  EVOLUTION ASCENDANT  ✦");
            brandLbl.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 15px; -fx-font-weight: bold; "
                    + "-fx-text-fill: #e0af68; -fx-letter-spacing: 1.5px;");
            centerStats.getChildren().add(brandLbl);
        }

        // Högerkontroll: Ljudkapsel + Hjälp-knapp
        HBox audioCapsule = new HBox(8);
        audioCapsule.setAlignment(Pos.CENTER);
        audioCapsule.setPadding(new Insets(3, 10, 3, 10));
        audioCapsule.setStyle("-fx-background-color: rgba(14, 17, 28, 0.78); -fx-border-color: #292e42; "
                + "-fx-border-width: 1.2; -fx-border-radius: 10; -fx-background-radius: 10;");

        Label musicLbl = new Label("🎵");
        musicLbl.setStyle("-fx-text-fill: #7dcfff; -fx-font-size: 13px;");
        Slider musicSlider = new Slider(0, 1, SoundManager.getMusicVolume());
        musicSlider.setPrefWidth(72);
        musicSlider.setMinWidth(58);
        musicSlider.setStyle("-fx-cursor: hand;");
        musicSlider.valueProperty().addListener((_, _, newVal) -> SoundManager.setMusicVolume(newVal.doubleValue()));

        Label sfxLbl = new Label("⚔");
        sfxLbl.setStyle("-fx-text-fill: #e0af68; -fx-font-size: 13px;");
        Slider sfxSlider = new Slider(0, 1, SoundManager.getSfxVolume());
        sfxSlider.setPrefWidth(72);
        sfxSlider.setMinWidth(58);
        sfxSlider.setStyle("-fx-cursor: hand;");
        sfxSlider.valueProperty().addListener((_, _, newVal) -> SoundManager.setSfxVolume(newVal.doubleValue()));
        sfxSlider.setOnMouseReleased(_ -> SoundManager.play(SoundManager.SoundEffect.CARD_PICK));

        Button muteBtn = UIUtils.createCosmicButton(
                SoundManager.isMuted() ? "🔇" : "🔊",
                "#292e42", "#1a1b26",
                SoundManager.isMuted() ? "#f7768e" : "#7aa2f7"
        );
        muteBtn.setStyle(muteBtn.getStyle() + " -fx-padding: 3 9; -fx-font-size: 13px;");
        muteBtn.setOnAction(_ -> {
            boolean newMuted = !SoundManager.isMuted();
            SoundManager.setMuted(newMuted);
            muteBtn.setText(newMuted ? "🔇" : "🔊");
        });

        audioCapsule.getChildren().addAll(musicLbl, musicSlider, sfxLbl, sfxSlider, muteBtn);

        Button helpBtn = UIUtils.createCosmicButton("?", "#292e42", "#1a1b26", "#e0af68");
        helpBtn.setStyle(helpBtn.getStyle() + " -fx-padding: 4 13; -fx-font-size: 14px; -fx-font-weight: bold;");
        helpBtn.setOnAction(_ -> MechanicsOverlay.show());

        HBox rightTopControls = new HBox(10, audioCapsule, helpBtn);
        rightTopControls.setAlignment(Pos.CENTER_RIGHT);
        rightTopControls.setMaxWidth(Region.USE_PREF_SIZE);

        StackPane.setAlignment(leftStats, Pos.CENTER_LEFT);
        StackPane.setMargin(leftStats, new Insets(0, 0, 0, 20));

        StackPane.setAlignment(centerStats, Pos.CENTER);

        StackPane.setAlignment(rightTopControls, Pos.CENTER_RIGHT);
        StackPane.setMargin(rightTopControls, new Insets(0, 20, 0, 0));

        topBar.getChildren().addAll(leftStats, centerStats, rightTopControls);
        return topBar;
    }

    private HBox buildLevelProgressPill(int level, int stepInAct) {
        HBox pill = new HBox(8);
        pill.setAlignment(Pos.CENTER);
        pill.setPadding(new Insets(4, 12, 4, 12));
        pill.setStyle("-fx-background-color: rgba(14, 17, 28, 0.78); -fx-border-color: #bb9af766; "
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
                    : (isDone ? "rgba(158, 206, 106, 0.25)" : "#141622");
            String fg = isCurrent ? "#11131d" : (isDone ? "#9ece6a" : "#565f89");
            String border = isCurrent ? "#fde047" : (isDone ? "#9ece6a88" : "#292e42");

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