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
            String[] simpleBullets,
            String[] detailedBullets
    ) {}

    private int currentStep = 0;
    private int selectedStatIndex = 0;
    private boolean detailedMode = false;
    private final Runnable onFinish;

    private final StackPane contentSlot = new StackPane();
    private final Label stepIndicatorLbl = new Label();
    private final Button backBtn = new Button("← Previous");
    private Button primaryNextBtn;

    public TutorialScreen(String playerName, Runnable onFinish) {
        super(14);
        this.onFinish = onFinish;

        setAlignment(Pos.CENTER);
        setPadding(new Insets(76, 36, 22, 36));
        setStyle(UIUtils.getBackgroundImageStyle("/images/backgrounds/bg_title.png", 1)
                + " -fx-font-family: " + FONT_STACK + ";");

        Label welcomeLbl = new Label("WELCOME, " + playerName.toUpperCase() + "  •  FIELD BRIEFING");
        welcomeLbl.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 13px; -fx-font-weight: bold; "
                + "-fx-letter-spacing: 1.2px; -fx-text-fill: #7dcfff;");

        Label titleLbl = new Label("How to Play Evolution Ascendant");
        titleLbl.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #e0af68;");
        titleLbl.setEffect(new DropShadow(12, Color.BLACK));

        HBox tabBar = buildStepTabBar();

        VBox headerBox = new VBox(5, welcomeLbl, titleLbl, tabBar);
        headerBox.setAlignment(Pos.CENTER);

        contentSlot.setMaxWidth(CONTENT_MAX_WIDTH);
        contentSlot.setMinHeight(430);
        VBox.setVgrow(contentSlot, Priority.ALWAYS);

        StackPane navBar = buildNavigationBar();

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

    private StackPane buildNavigationBar() {
        StackPane nav = new StackPane();
        nav.setPrefWidth(CONTENT_MAX_WIDTH);
        nav.setMaxWidth(CONTENT_MAX_WIDTH);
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

        StackPane.setAlignment(backBtn, Pos.CENTER_LEFT);
        StackPane.setAlignment(primaryNextBtn, Pos.CENTER);
        StackPane.setAlignment(skipBtn, Pos.CENTER_RIGHT);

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
            stepIndicatorLbl.setText("STEP 1 OF 2  •  CLASSES, PATHS & EVOLUTION");
            backBtn.setVisible(false);
            backBtn.setManaged(false);
            primaryNextBtn.setText("Next: Combat & Defense ➔");
            contentSlot.getChildren().add(buildJourneyStepView());
        } else {
            stepIndicatorLbl.setText("STEP 2 OF 2  •  COMBAT MECHANICS (CLICK ANY ICON TO INSPECT)");
            backBtn.setVisible(true);
            backBtn.setManaged(true);
            primaryNextBtn.setText("Got it — Choose Your Class ➔");
            contentSlot.getChildren().add(buildCombatMechanicsStepView());
        }
    }

    // =========================================================================
    // STEG 1: RESAN, KLASSER & VÄGVAL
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
                "Choose a ",
                "text:#e0af68|Starting Class",
                " and survive ",
                "text:#7dcfff|4 Escalating Acts",
                " — keep your deck lean, upgrade in shops, and check ",
                "text:#fde047|'?'",
                " in the top-right anytime for full rules."
        }, 14.5);
        actOverviewBanner.getChildren().add(overviewFlow);

        HBox cardsRow = new HBox(18);
        cardsRow.setAlignment(Pos.CENTER);
        cardsRow.setMaxWidth(CONTENT_MAX_WIDTH);

        VBox card1 = createJourneyCard(
                "/images/icons/icon_attack.png", "⚔", "#f7768e",
                "Classes, Abilities & Drafts",
                new BulletLine[]{
                        new BulletLine("/images/cards/icon_draw.png", "🃏", "#7dcfff", "Pick a Class (2 signature cards + a unique Class Ability) & 1 draft card."),
                        new BulletLine("/images/paths/path_elite.png", "💀", "#f7768e", "New card drafts unlock on Fight #2 & after each Act Boss."),
                        new BulletLine("/images/icons/tier_elite.png", "★", "#e0af68", "Elites are dangerous 3-enemy squads granting +5 Max HP, +60% Gold & an Elite Card.")
                }
        );

        VBox card2 = createJourneyCard(
                "/images/icons/icon_dodge.png", "»", "#9ece6a",
                "Dodge Accumulation & Cash-In",
                new BulletLine[]{
                        new BulletLine("/images/icons/icon_dodge.png", "»", "#9ece6a", "Every victory builds Saved Dodge up to your cap."),
                        new BulletLine("/images/icons/icon_block.png", "🛡", "#7aa2f7", "High Dodge lets you evade enemy attacks and Poison completely."),
                        new BulletLine("/images/icons/icon_energy.png", "⚡", "#e0af68", "Cash in Saved Dodge after battle for permanent stats or +1 Energy.")
                }
        );

        VBox card3 = createJourneyCard(
                "/images/icons/tier_elite_plus.png", "👑", "#e0af68",
                "Bosses & Astral Evolution",
                new BulletLine[]{
                        new BulletLine("/images/paths/path_boss.png", "☠", "#f7768e", "Every Act ends with a multi-phase Boss (+5 Max HP & a Boss Relic)."),
                        new BulletLine("/images/icons/icon_energy.png", "⚡", "#7dcfff", "Beating the Act 1 Boss permanently grants +1 Base Energy."),
                        new BulletLine("/images/icons/tier_elite_plus.png", "✦", "#bb9af7", "Every run earns Astral Shards for permanent upgrades (free respec anytime!).")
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
// STEG 2: QUICK OVERVIEW vs DETAILED RULES + 5 IKONER + GLASINSPEKTÖR
// =========================================================================
    private VBox buildCombatMechanicsStepView() {
        VBox wrapper = new VBox(14);
        wrapper.setAlignment(Pos.CENTER);
        StatDetail[] stats = new StatDetail[]{
                new StatDetail(
                        "dodge", "/images/icons/icon_dodge.png", "»",
                        "Dodge & Wind", "Dodge, Wind Charges & Wind Strike", "#9ece6a",
                        "Evade hits & build Wind Charges",
                        new String[]{
                                "Gives a % chance to completely avoid enemy attacks and Poison.",
                                "Phantom Dancer builds Wind Charges (max 6) from attacks & Dodge, granting passive Block each turn.",
                                "Wind Strike spends Wind Charges for big damage and temporary Combat Dodge for Weaken."
                        },
                        new String[]{
                                "Evades hits & Poison completely (starts capped at " + GameBalance.PLAYER_START_MAX_DODGE + "%, up to " + GameBalance.PLAYER_ABSOLUTE_MAX_DODGE + "%).",
                                "Phantom Dancer gains +1 passive Block per 3 Wind Charges at turn start and 1.25x Combat Dodge.",
                                "Wind Strike consumes Wind Charges (+2/+3 dmg each) and temporary Combat Dodge for Weaken; Preparation applies max Weaken 1x/battle."
                        }
                ),
                new StatDetail(
                        "block", "/images/icons/icon_block.png", "◈",
                        "Block & Taunt", "Block, Thorns & Enemy Taunt", "#7aa2f7",
                        "Temporary shield & frontline rules",
                        new String[]{
                                "Temporary shield that absorbs damage after Armor, then resets to 0 next turn.",
                                "Iron Vanguard can convert excess Block into Thorns once per turn via Iron Retaliation.",
                                "Frontline Tanks with Taunt and active Block protect enemies standing behind them."
                        },
                        new String[]{
                                "Damage is reduced by Armor first, then Block. Resets to 0 at the start of your next turn.",
                                "Iron Retaliation (1x/turn) converts 6 / 10 / 14 Block into +1 / +2 / +4 Thorns for that turn.",
                                "Enemies with active Taunt & Block block direct attacks against enemies behind them until their Block is broken."
                        }
                ),
                new StatDetail(
                        "armor", "/images/icons/icon_armor.png", "⛨",
                        "Armor", "Armor, Shifting (⇄) & Poison Res", "#7dcfff",
                        "Permanent battle reduction",
                        new String[]{
                                "Reduces incoming physical damage first on every hit for the entire battle.",
                                "Shifting Armor cards (⇄) grant battle Armor on first play, then shift into Block + Thorns.",
                                "Also increases your Poison Resistance against toxic enemies."
                        },
                        new String[]{
                                "Persists across turns for the entire battle (up to " + GameBalance.PLAYER_MAX_ARMOR + " max).",
                                "Shifting Armor cards (⇄) give +1/+2 battle Armor once, then become Block + Thorns for the rest of the fight.",
                                "Grants +" + GameBalance.ARMOR_POISON_RESIST_PER_POINT + "% Poison Resistance per point (max " + GameBalance.MAX_PLAYER_POISON_RESIST + "%)."
                        }
                ),
                new StatDetail(
                        "poison", "/images/icons/icon_poison.png", "☠",
                        "Poison", "Poison, Venom Charges & Siphon", "#9ece6a",
                        "True DoT & Venomancer mechanics",
                        new String[]{
                                "Deals true damage each turn, ignoring Block and Armor.",
                                "Venomancer builds Venom Charges (+1 Poison on attacks) and siphons Block from poisoned foes.",
                                "Toxic Splash (1x/battle) spreads Poison and Venom Charges to all enemies for one turn."
                        },
                        new String[]{
                                "Ignores Block and Armor, dealing stack damage and ticking down by 1 each turn.",
                                "Venomancer gains +1 Block per 2 total board Poison at turn end (up to +10) via Toxic Siphon.",
                                "Toxic Splash (1x/battle) makes attacks apply Poison equal to Energy cost + 1 per consumed Venom Charge to all other foes."
                        }
                ),
                new StatDetail(
                        "shieldbash", "/images/icons/icon_shieldbash.png", "⚔",
                        "Shield Bash", "Shield Bash & Armor Shred", "#e0af68",
                        "Shatters Armor & deals Block dmg",
                        new String[]{
                                "Spends half of your current Block to slam an enemy and crack their Armor.",
                                "Applies Armor Shred BEFORE dealing damage, making follow-up attacks hit harder.",
                                "Best used as an opener against armored Tanks and Bosses."
                        },
                        new String[]{
                                "Consumes 50% of your current Block (leaving half to protect you).",
                                "Deals 50%–65% of total Block + Armor damage and applies -1 to -4 Enemy Armor Shred (at 5 / 10 Block thresholds).",
                                "Negative enemy Armor increases physical damage taken and lowers their Poison Resistance."
                        }
                )
        };
        VBox inspectorBox = new VBox(10);
        inspectorBox.setPadding(new Insets(16, 24, 16, 24));
        inspectorBox.setPrefWidth(760);
        inspectorBox.setMaxWidth(760);
        inspectorBox.setMinHeight(185);
        inspectorBox.setEffect(new DropShadow(16, Color.color(0, 0, 0, 0.7)));
        HBox topControlBar = new HBox(14);
        topControlBar.setAlignment(Pos.CENTER);
        topControlBar.setPrefWidth(CONTENT_MAX_WIDTH);
        topControlBar.setMaxWidth(CONTENT_MAX_WIDTH);
        topControlBar.setPadding(new Insets(8, 18, 8, 18));
        topControlBar.setStyle(UIUtils.getTranslucentPanelCss("rgba(122, 162, 247, 0.45)", 1.3, 12));
        Button simpleModeBtn = new Button("Quick Overview");
        Button detailedModeBtn = new Button("Detailed Rules");
        Runnable updateToggleStyles = () -> {
            String activeCss = "-fx-font-family: " + FONT_STACK + "; -fx-font-size: 12.5px; -fx-font-weight: bold; "
                    + "-fx-text-fill: #11131d; -fx-background-color: #7dcfff; -fx-border-color: #fde047; "
                    + "-fx-border-width: 1.4; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 5 14; -fx-cursor: hand;";
            String inactiveCss = "-fx-font-family: " + FONT_STACK + "; -fx-font-size: 12.5px; -fx-font-weight: bold; "
                    + "-fx-text-fill: #cbd5e1; -fx-background-color: rgba(16, 20, 34, 0.72); -fx-border-color: #475569; "
                    + "-fx-border-width: 1.2; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 5 14; -fx-cursor: hand;";
            simpleModeBtn.setStyle(detailedMode ? inactiveCss : activeCss);
            detailedModeBtn.setStyle(detailedMode ? activeCss : inactiveCss);
        };
        updateToggleStyles.run();
        simpleModeBtn.setOnAction(_ -> {
            detailedMode = false;
            updateToggleStyles.run();
            updateInspector(inspectorBox, stats[selectedStatIndex]);
        });
        detailedModeBtn.setOnAction(_ -> {
            detailedMode = true;
            updateToggleStyles.run();
            updateInspector(inspectorBox, stats[selectedStatIndex]);
        });
        HBox modeToggleGroup = new HBox(6, simpleModeBtn, detailedModeBtn);
        modeToggleGroup.setAlignment(Pos.CENTER);
        Label hintLbl = new Label("You can open the full '?' Codex anytime in the top-right corner during a run.");
        hintLbl.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 13px; -fx-text-fill: #e2e8f0;");
        Button openCodexBtn = new Button("Open '?' Codex");
        openCodexBtn.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 12.5px; -fx-font-weight: bold; "
                + "-fx-text-fill: #e0af68; -fx-background-color: rgba(16, 20, 34, 0.72); -fx-border-color: #e0af6888; "
                + "-fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 5 12; -fx-cursor: hand;");
        openCodexBtn.setOnAction(_ -> MechanicsOverlay.show());
        topControlBar.getChildren().addAll(modeToggleGroup, hintLbl, openCodexBtn);
        HBox iconCardsRow = new HBox(14);
        iconCardsRow.setAlignment(Pos.CENTER);
        VBox[] cardNodes = new VBox[stats.length];
        for (int i = 0; i < stats.length; i++) {
            final int idx = i;
            StatDetail stat = stats[i];
            VBox tile = new VBox(7);
            tile.setAlignment(Pos.CENTER);
            tile.setPadding(new Insets(12, 10, 12, 10));
            tile.setPrefWidth(232);
            tile.setMaxWidth(232);
            tile.setStyle(getTileStyle(stat.accentHex(), i == selectedStatIndex));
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
                selectedStatIndex = idx;
                for (int j = 0; j < cardNodes.length; j++) {
                    cardNodes[j].setStyle(getTileStyle(stats[j].accentHex(), j == idx));
                }
                updateInspector(inspectorBox, stat);
            });
            cardNodes[i] = tile;
            iconCardsRow.getChildren().add(tile);
        }
        updateInspector(inspectorBox, stats[selectedStatIndex]);
        wrapper.getChildren().addAll(topControlBar, iconCardsRow, inspectorBox);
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
        String modeTag = detailedMode ? "  •  DETAILED RULES" : "  •  QUICK OVERVIEW";
        Label title = new Label(stat.fullTitle() + modeTag);
        title.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 17px; -fx-font-weight: bold; -fx-text-fill: " + stat.accentHex() + ";");
        title.setEffect(new DropShadow(6, Color.BLACK));
        header.getChildren().add(title);
        VBox bulletsBox = new VBox(8);
        bulletsBox.setPadding(new Insets(4, 0, 0, 2));
        String[] activeBullets = detailedMode ? stat.detailedBullets() : stat.simpleBullets();
        for (String line : activeBullets) {
            bulletsBox.getChildren().add(createInspectorBullet(stat.iconPath(), stat.fallback(), stat.accentHex(), line));
        }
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