package se.william.firstgameturnbasedcard.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import se.william.firstgameturnbasedcard.model.GameBalance;

import java.util.regex.Pattern;

public class TutorialScreen extends VBox {

    private static final String FONT_STACK = "'Segoe UI', 'Inter', 'Helvetica Neue', Arial, sans-serif";
    private static final double CONTENT_MAX_WIDTH = 1220;

    private record BulletLine(String iconPath, String fallback, String accentHex, String text) {}

    private record StatDetail(
            String id,
            String iconPath,
            String fallback,
            String shortTitle,
            String fullTitle,
            String accentHex,
            String shortSummary,
            String bullet1,
            String bullet2,
            String bullet3
    ) {}

    private int currentStep = 0;
    private final Runnable onFinish;

    private final StackPane contentSlot = new StackPane();
    private final Label stepIndicatorLbl = new Label();
    private final Button backBtn = new Button("← Previous");
    private Button primaryNextBtn;

    public TutorialScreen(String playerName, Runnable onFinish) {
        super(14);
        this.onFinish = onFinish;

        setAlignment(Pos.CENTER);
        // 76px topp-padding ger fritt utrymme nedanför toppbaren (50px hög)
        setPadding(new Insets(76, 36, 22, 36));
        setStyle(UIUtils.getBackgroundImageStyle("/images/backgrounds/bg_title.png", 1)
                + " -fx-font-family: " + FONT_STACK + ";");

        // --- TOPP-RUBRIK ---
        Label welcomeLbl = new Label("WELCOME, " + playerName.toUpperCase() + "  •  FIELD BRIEFING");
        welcomeLbl.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 13px; -fx-font-weight: bold; "
                + "-fx-letter-spacing: 1.2px; -fx-text-fill: #7dcfff;");

        Label titleLbl = new Label("How to Play Evolution Ascendant");
        titleLbl.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #e0af68;");
        titleLbl.setEffect(new DropShadow(12, Color.BLACK));

        HBox tabBar = buildStepTabBar();

        VBox headerBox = new VBox(5, welcomeLbl, titleLbl, tabBar);
        headerBox.setAlignment(Pos.CENTER);

        // --- INNEHÅLLSYTA ---
        contentSlot.setMaxWidth(CONTENT_MAX_WIDTH);
        contentSlot.setMinHeight(430);
        VBox.setVgrow(contentSlot, Priority.ALWAYS);

        // --- BOTTEN-NAVIGERING ---
        HBox navBar = buildNavigationBar();

        getChildren().addAll(headerBox, contentSlot, navBar);
        showStep(0);
    }

    private HBox buildStepTabBar() {
        HBox bar = new HBox(12);
        bar.setAlignment(Pos.CENTER);
        bar.setPadding(new Insets(4, 0, 0, 0));

        stepIndicatorLbl.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 13px; -fx-font-weight: bold; "
                + "-fx-text-fill: #c0caf5; -fx-background-color: rgba(14, 18, 30, 0.56); "
                + "-fx-padding: 5 16; -fx-background-radius: 12; -fx-border-color: rgba(122, 162, 247, 0.45); -fx-border-radius: 12;");

        bar.getChildren().add(stepIndicatorLbl);
        return bar;
    }

    private HBox buildNavigationBar() {
        HBox nav = new HBox(16);
        nav.setAlignment(Pos.CENTER);
        nav.setPadding(new Insets(4, 0, 0, 0));

        backBtn.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 14px; -fx-font-weight: bold; "
                + "-fx-text-fill: #a9b1d6; -fx-background-color: rgba(18, 22, 36, 0.68); -fx-border-color: rgba(122, 162, 247, 0.45); "
                + "-fx-border-width: 1.5; -fx-border-radius: 10; -fx-background-radius: 10; -fx-padding: 10 20; -fx-cursor: hand;");
        backBtn.setOnAction(_ -> showStep(0));

        primaryNextBtn = UIUtils.createCosmicButton(
                "Next: Combat & Mechanics ➔",
                "/images/icons/icon_energy.png",
                "#1e3a8a", "#172554", "#e0af68"
        );
        primaryNextBtn.setPrefWidth(320);
        primaryNextBtn.setOnAction(_ -> {
            if (currentStep == 0) {
                showStep(1);
            } else {
                onFinish.run();
            }
        });

        Button skipBtn = createSkipButton();

        nav.getChildren().addAll(backBtn, primaryNextBtn, skipBtn);
        return nav;
    }

    private Button createSkipButton() {
        String baseStyle = "-fx-font-family: " + FONT_STACK + "; -fx-font-size: 13.5px; -fx-font-weight: bold; "
                + "-fx-text-fill: #c0caf5; -fx-background-color: rgba(14, 18, 30, 0.56); -fx-border-color: rgba(148, 163, 184, 0.45); "
                + "-fx-border-width: 1.2; -fx-border-radius: 10; -fx-background-radius: 10; -fx-padding: 10 18; -fx-cursor: hand;";
        String hoverStyle = "-fx-font-family: " + FONT_STACK + "; -fx-font-size: 13.5px; -fx-font-weight: bold; "
                + "-fx-text-fill: #ffffff; -fx-background-color: rgba(28, 34, 54, 0.78); -fx-border-color: #e0af68; "
                + "-fx-border-width: 1.2; -fx-border-radius: 10; -fx-background-radius: 10; -fx-padding: 10 18; -fx-cursor: hand;";

        Button skipBtn = new Button("Skip Tutorial ⏭");
        skipBtn.setStyle(baseStyle);
        skipBtn.setOnMouseEntered(_ -> skipBtn.setStyle(hoverStyle));
        skipBtn.setOnMouseExited(_ -> skipBtn.setStyle(baseStyle));
        skipBtn.setOnAction(_ -> onFinish.run());
        return skipBtn;
    }

    private void showStep(int step) {
        this.currentStep = step;
        contentSlot.getChildren().clear();

        if (step == 0) {
            stepIndicatorLbl.setText("STEP 1 OF 2  •  THE JOURNEY, PATHS & DECKBUILDING");
            backBtn.setVisible(false);
            backBtn.setManaged(false);
            primaryNextBtn.setText("Next: Combat & Defense ➔");
            contentSlot.getChildren().add(buildJourneyStepView());
        } else {
            stepIndicatorLbl.setText("STEP 2 OF 2  •  COMBAT MECHANICS (CLICK ANY ICON TO INSPECT)");
            backBtn.setVisible(true);
            backBtn.setManaged(true);
            primaryNextBtn.setText("Got it — Begin Evolution Draft ➔");
            contentSlot.getChildren().add(buildCombatMechanicsStepView());
        }
    }

    // =========================================================================
    // STEG 1: FULLBREDD GLAS-BANNER + 3 HALVGENOMSKINLIGA GLASKORT
    // =========================================================================
    private VBox buildJourneyStepView() {
        VBox wrapper = new VBox(16);
        wrapper.setAlignment(Pos.CENTER);

        HBox actOverviewBanner = new HBox(14);
        actOverviewBanner.setAlignment(Pos.CENTER);
        actOverviewBanner.setPrefWidth(CONTENT_MAX_WIDTH);
        actOverviewBanner.setMaxWidth(CONTENT_MAX_WIDTH);
        actOverviewBanner.setPadding(new Insets(12, 24, 12, 24));
        actOverviewBanner.setStyle(UIUtils.getTranslucentPanelCss("rgba(122, 162, 247, 0.55)", 1.5, 14));
        actOverviewBanner.setEffect(new DropShadow(14, Color.color(0, 0, 0, 0.65)));

        ImageView pathIcon = UIUtils.loadImageView("/images/paths/path_battle.png", 24, 24);
        if (pathIcon != null) {
            actOverviewBanner.getChildren().add(pathIcon);
        }

        TextFlow overviewFlow = buildRichTextFlow(new String[]{
                "Climb through ",
                "text:#7dcfff|4 Escalating Acts",
                " — evolve your deck, visit shops & campfires, and adapt to tougher environments."
        }, 14.5);
        actOverviewBanner.getChildren().add(overviewFlow);

        HBox cardsRow = new HBox(18);
        cardsRow.setAlignment(Pos.CENTER);
        cardsRow.setMaxWidth(CONTENT_MAX_WIDTH);

        VBox card1 = createJourneyCard(
                "/images/icons/icon_attack.png", "⚔", "#f7768e",
                "Elites & Path Choices",
                new BulletLine[]{
                        new BulletLine("/images/paths/path_battle.png", "⚔", "#7aa2f7", "Pick your route between fights, shops & campfires."),
                        new BulletLine("/images/paths/path_elite.png", "💀", "#f7768e", "Challenge an Elite on fight #2 of each Act."),
                        new BulletLine("/images/icons/tier_elite.png", "★", "#e0af68", "Elites drop extra Gold & a unique Elite Card.")
                }
        );

        VBox card2 = createJourneyCard(
                "/images/icons/icon_dodge.png", "»", "#9ece6a",
                "Dodge Accumulation & Cash-In",
                new BulletLine[]{
                        new BulletLine("/images/icons/icon_dodge.png", "»", "#9ece6a", "Gain +" + GameBalance.BATTLE_VICTORY_DODGE_GAIN + "% Dodge after every battle victory."),
                        new BulletLine("/images/icons/icon_block.png", "🛡", "#7aa2f7", "Stack it up to your cap to evade enemy hits."),
                        new BulletLine("/images/icons/icon_energy.png", "⚡", "#e0af68", "Spend " + GameBalance.CASH_IN_MIN_THRESHOLD + "%+ after battle for permanent upgrades.")
                }
        );

        VBox card3 = createJourneyCard(
                "/images/icons/tier_elite_plus.png", "👑", "#e0af68",
                "Act Bosses & Relics",
                new BulletLine[]{
                        new BulletLine("/images/paths/path_boss.png", "☠", "#f7768e", "Every Act ends with a deadly Act Boss."),
                        new BulletLine("/images/icons/icon_armor.png", "◈", "#7dcfff", "Bosses feature unique phases & mechanics."),
                        new BulletLine("/images/icons/tier_elite_plus.png", "👑", "#e0af68", "Victory unlocks run-defining Boss Relics.")
                }
        );

        HBox.setHgrow(card1, Priority.ALWAYS);
        HBox.setHgrow(card2, Priority.ALWAYS);
        HBox.setHgrow(card3, Priority.ALWAYS);
        cardsRow.getChildren().addAll(card1, card2, card3);
        wrapper.getChildren().addAll(actOverviewBanner, cardsRow);
        return wrapper;
    }
    private VBox createJourneyCard(String headerIconPath, String fallback, String accentHex, String heading, BulletLine[] lines) {
        VBox card = new VBox(13);
        card.setAlignment(Pos.TOP_CENTER);
        card.setPadding(new Insets(18, 18, 18, 18));
        card.setPrefWidth(394);
        card.setMinHeight(265);
        card.setStyle("-fx-background-color: linear-gradient(to bottom, rgba(16, 20, 34, 0.54), rgba(10, 13, 22, 0.72)); "
                + "-fx-border-color: " + accentHex + "88; -fx-border-width: 1.8; "
                + "-fx-border-radius: 16; -fx-background-radius: 16;");
        card.setEffect(new DropShadow(16, Color.color(0, 0, 0, 0.7)));
        StackPane badge = new StackPane();
        badge.setPrefSize(50, 50);
        badge.setStyle("-fx-background-color: rgba(16, 20, 34, 0.75); -fx-border-color: " + accentHex + "; "
                + "-fx-border-width: 1.5; -fx-border-radius: 12; -fx-background-radius: 12;");
        ImageView iv = UIUtils.loadImageView(headerIconPath, 30, 30);
        if (iv != null) {
            badge.getChildren().add(iv);
        } else {
            Label fb = new Label(fallback);
            fb.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: " + accentHex + ";");
            badge.getChildren().add(fb);
        }
        Label title = new Label(heading);
        title.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: " + accentHex + ";");
        title.setEffect(new DropShadow(6, Color.BLACK));
        VBox listBox = new VBox(9);
        listBox.setAlignment(Pos.CENTER_LEFT);
        VBox.setVgrow(listBox, Priority.ALWAYS);
        for (BulletLine line : lines) {
            listBox.getChildren().add(createIconBulletRow(line));
        }
        card.getChildren().addAll(badge, title, listBox);
        return card;
    }
    private HBox createIconBulletRow(BulletLine line) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(8, 12, 8, 12));
        row.setStyle("-fx-background-color: rgba(12, 15, 26, 0.56); -fx-border-color: " + line.accentHex() + "44; "
                + "-fx-border-width: 1; -fx-border-radius: 9; -fx-background-radius: 9;");
        StackPane iconMini = new StackPane();
        iconMini.setPrefSize(26, 26);
        iconMini.setMinSize(26, 26);
        ImageView iv = UIUtils.loadImageView(line.iconPath(), 20, 20);
        if (iv != null) {
            iconMini.getChildren().add(iv);
        } else {
            Label fb = new Label(line.fallback());
            fb.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + line.accentHex() + ";");
            iconMini.getChildren().add(fb);
        }
        Label lbl = new Label(line.text());
        lbl.setWrapText(true);
        lbl.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 13.5px; -fx-text-fill: #f1f5f9;");
        row.getChildren().addAll(iconMini, lbl);
        return row;
    }
    // =========================================================================
// STEG 2: TIP ÖVERST + 5 HALVGENOMSKINLIGA GLASIKONER + GLASINSPEKTÖR
// =========================================================================
    private VBox buildCombatMechanicsStepView() {
        VBox wrapper = new VBox(14);
        wrapper.setAlignment(Pos.CENTER);
        HBox codexHintBar = new HBox(12);
        codexHintBar.setAlignment(Pos.CENTER);
        codexHintBar.setPrefWidth(CONTENT_MAX_WIDTH);
        codexHintBar.setMaxWidth(CONTENT_MAX_WIDTH);
        codexHintBar.setPadding(new Insets(8, 18, 8, 18));
        codexHintBar.setStyle(UIUtils.getTranslucentPanelCss("rgba(122, 162, 247, 0.45)", 1.3, 10));
        Label hintLbl = new Label("Tip: During any run, hover over stat icons or click '?' in the top-right corner to open the full Codex.");
        hintLbl.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 13.5px; -fx-text-fill: #e2e8f0;");
        Button openCodexBtn = new Button("Open Full '?' Codex Now");
        openCodexBtn.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 12.5px; -fx-font-weight: bold; "
                + "-fx-text-fill: #e0af68; -fx-background-color: rgba(16, 20, 34, 0.72); -fx-border-color: #e0af6888; "
                + "-fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 5 12; -fx-cursor: hand;");
        openCodexBtn.setOnAction(_ -> MechanicsOverlay.show());
        codexHintBar.getChildren().addAll(hintLbl, openCodexBtn);
        StatDetail[] stats = new StatDetail[]{
                new StatDetail(
                        "dodge", "/images/icons/icon_dodge.png", "»",
                        "Dodge", "Dodge, Cash-In & Wind Strike", "#9ece6a",
                        "Evade hits or spend for burst",
                        "Evades hits & Poison completely (starts capped at " + GameBalance.PLAYER_START_MAX_DODGE + "%, up to " + GameBalance.PLAYER_ABSOLUTE_MAX_DODGE + "%).",
                        "Wind Strike spends Combat Dodge down to Base Dodge for massive damage + Armor Shred.",
                        "Gain +" + GameBalance.BATTLE_VICTORY_DODGE_GAIN + "% Saved Run Dodge per victory — spend " + GameBalance.CASH_IN_MIN_THRESHOLD + "%+ after battle for upgrades."
                ),
                new StatDetail(
                        "block", "/images/icons/icon_block.png", "◈",
                        "Block", "Block (Temporary Shield)", "#7aa2f7",
                        "Absorbs hits, resets each turn",
                        "Absorbs incoming damage first before HP or Armor is touched.",
                        "Resets to 0 at the start of your next turn.",
                        "Fully blocking an enemy's Poison Attack halves the incoming Poison stacks."
                ),
                new StatDetail(
                        "armor", "/images/icons/icon_armor.png", "⛨",
                        "Armor", "Armor & Poison Resistance", "#7dcfff",
                        "Permanent reduction + Poison Res",
                        "Persists across turns for the entire battle (up to " + GameBalance.PLAYER_MAX_ARMOR + " max).",
                        "Reduces every incoming hit after Block is depleted.",
                        "Grants +" + GameBalance.ARMOR_POISON_RESIST_PER_POINT + "% Poison Resistance per point (max " + GameBalance.MAX_PLAYER_POISON_RESIST + "%)."
                ),
                new StatDetail(
                        "poison", "/images/icons/icon_poison.png", "☠",
                        "Poison", "Poison (True Damage Over Time)", "#9ece6a",
                        "Bypasses Block & Armor",
                        "Ignores Block and Armor, dealing stack damage and ticking down by 1.",
                        "Enemy Poison caps scale per Act (12 → 16 → 20 → " + GameBalance.ENEMY_MAX_POISON_STACKS + "; Venom Burst adds +" + GameBalance.CATALYST_EXTRA_CAP + ").",
                        "Ticks at end of turn on you (-" + GameBalance.POTION_POISON_CLEANSE + " via Healing Potions)."
                ),
                new StatDetail(
                        "shieldbash", "/images/icons/icon_shieldbash.png", "⚔",
                        "Shield Bash", "Shield Bash & Armor Synergy", "#e0af68",
                        "Turns Defense & Armor into Offense",
                        "Consumes all of your current Block when played.",
                        "Deals heavy damage equal to Block + (2× Armor) + card tier bonus.",
                        "Reckless Assault refunds 50% of spent Block on a Killing Blow!"
                )
        };
        HBox iconCardsRow = new HBox(14);
        iconCardsRow.setAlignment(Pos.CENTER);
        VBox inspectorBox = new VBox(10);
        inspectorBox.setPadding(new Insets(16, 24, 16, 24));
        inspectorBox.setPrefWidth(730);
        inspectorBox.setMaxWidth(730);
        inspectorBox.setMinHeight(185);
        inspectorBox.setEffect(new DropShadow(16, Color.color(0, 0, 0, 0.7)));
        VBox[] cardNodes = new VBox[stats.length];
        for (int i = 0; i < stats.length; i++) {
            final int idx = i;
            StatDetail stat = stats[i];
            VBox tile = new VBox(7);
            tile.setAlignment(Pos.CENTER);
            tile.setPadding(new Insets(12, 10, 12, 10));
            tile.setPrefWidth(232);
            tile.setMaxWidth(232);
            tile.setStyle(getTileStyle(stat.accentHex(), i == 0));
            StackPane badge = new StackPane();
            badge.setPrefSize(46, 46);
            badge.setStyle("-fx-background-color: rgba(16, 20, 34, 0.75); -fx-border-color: " + stat.accentHex() + "; "
                    + "-fx-border-width: 1.5; -fx-border-radius: 12; -fx-background-radius: 12;");
            ImageView iv = UIUtils.loadImageView(stat.iconPath(), 28, 28);
            if (iv != null) {
                badge.getChildren().add(iv);
            } else {
                Label fb = new Label(stat.fallback());
                fb.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: " + stat.accentHex() + ";");
                badge.getChildren().add(fb);
            }
            Label nameLbl = new Label(stat.shortTitle());
            nameLbl.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 15.5px; -fx-font-weight: bold; -fx-text-fill: #f8fafc;");
            Label shortLbl = new Label(stat.shortSummary());
            shortLbl.setWrapText(true);
            shortLbl.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 12px; -fx-text-fill: " + stat.accentHex() + "; -fx-text-alignment: center;");
            Label clickHint = new Label("Click for details");
            clickHint.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 11px; -fx-text-fill: #94a3b8;");
            tile.getChildren().addAll(badge, nameLbl, shortLbl, clickHint);
            tile.setOnMouseClicked(_ -> {
                for (int j = 0; j < cardNodes.length; j++) {
                    cardNodes[j].setStyle(getTileStyle(stats[j].accentHex(), j == idx));
                }
                updateInspector(inspectorBox, stat);
            });
            cardNodes[i] = tile;
            iconCardsRow.getChildren().add(tile);
        }
        updateInspector(inspectorBox, stats[0]);
        wrapper.getChildren().addAll(codexHintBar, iconCardsRow, inspectorBox);
        return wrapper;
    }
    private void updateInspector(VBox inspectorBox, StatDetail stat) {
        inspectorBox.getChildren().clear();
        inspectorBox.setStyle("-fx-background-color: linear-gradient(to bottom, rgba(18, 22, 38, 0.62), rgba(11, 14, 24, 0.78)); "
                + "-fx-border-color: " + stat.accentHex() + "; -fx-border-width: 2; -fx-border-radius: 14; -fx-background-radius: 14;");
        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);
        ImageView iv = UIUtils.loadImageView(stat.iconPath(), 24, 24);
        if (iv != null) {
            header.getChildren().add(iv);
        }
        Label title = new Label(stat.fullTitle());
        title.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 17px; -fx-font-weight: bold; -fx-text-fill: " + stat.accentHex() + ";");
        title.setEffect(new DropShadow(6, Color.BLACK));
        header.getChildren().add(title);
        VBox bulletsBox = new VBox(8);
        bulletsBox.setPadding(new Insets(4, 0, 0, 2));
        bulletsBox.getChildren().addAll(
                createInspectorBullet(stat.iconPath(), stat.fallback(), stat.accentHex(), stat.bullet1()),
                createInspectorBullet(stat.iconPath(), stat.fallback(), stat.accentHex(), stat.bullet2()),
                createInspectorBullet(stat.iconPath(), stat.fallback(), stat.accentHex(), stat.bullet3())
        );
        inspectorBox.getChildren().addAll(header, bulletsBox);
    }
    private HBox createInspectorBullet(String iconPath, String fallback, String accentHex, String text) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);
        ImageView iv = UIUtils.loadImageView(iconPath, 16, 16);
        if (iv != null) {
            row.getChildren().add(iv);
        } else {
            Label fb = new Label(fallback);
            fb.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + accentHex + ";");
            row.getChildren().add(fb);
        }
        Label lbl = new Label(text);
        lbl.setWrapText(true);
        lbl.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 14px; -fx-text-fill: #f1f5f9;");
        row.getChildren().add(lbl);
        return row;
    }
    private String getTileStyle(String accentHex, boolean selected) {
        if (selected) {
            return "-fx-background-color: linear-gradient(to bottom, rgba(30, 36, 58, 0.76), rgba(16, 20, 34, 0.86)); "
                    + "-fx-border-color: " + accentHex + "; -fx-border-width: 2.2; "
                    + "-fx-border-radius: 14; -fx-background-radius: 14; -fx-cursor: hand; "
                    + "-fx-effect: dropshadow(gaussian, " + accentHex + "55, 14, 0, 0, 2);";
        }
        return "-fx-background-color: rgba(14, 18, 30, 0.54); "
                + "-fx-border-color: " + accentHex + "44; -fx-border-width: 1.4; "
                + "-fx-border-radius: 14; -fx-background-radius: 14; -fx-cursor: hand;";
    }
    private TextFlow buildRichTextFlow(String[] tokens, double fontSize) {
        TextFlow flow = new TextFlow();
        flow.setLineSpacing(3.0);
        for (String token : tokens) {
            if (token.startsWith("icon:")) {
                String[] parts = token.substring(5).split(Pattern.quote("|"), 3);
                String path = parts[0];
                String hex = parts[1];
                String word = parts[2];
                ImageView inlineIcon = UIUtils.loadImageView(path, 16, 16);
                if (inlineIcon != null) {
                    inlineIcon.setTranslateY(2);
                    flow.getChildren().add(inlineIcon);
                    flow.getChildren().add(new Text("\u2009"));
                }
                Text kw = new Text(word);
                kw.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: " + fontSize + "px; -fx-font-weight: bold; -fx-fill: " + hex + ";");
                flow.getChildren().add(kw);
            } else if (token.startsWith("text:")) {
                String[] parts = token.substring(5).split(Pattern.quote("|"), 2);
                Text kw = new Text(parts[1]);
                kw.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: " + fontSize + "px; -fx-font-weight: bold; -fx-fill: " + parts[0] + ";");
                flow.getChildren().add(kw);
            } else {
                Text plain = new Text(token);
                plain.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: " + fontSize + "px; -fx-fill: #f1f5f9;");
                flow.getChildren().add(plain);
            }
        }
        return flow;
    }
}