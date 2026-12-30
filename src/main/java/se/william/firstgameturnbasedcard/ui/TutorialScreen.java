package se.william.firstgameturnbasedcard.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import se.william.firstgameturnbasedcard.model.GameBalance;

import java.util.regex.Pattern;

public class TutorialScreen extends VBox {

    private static final String FONT_STACK = "'Segoe UI', 'Inter', 'Helvetica Neue', Arial, sans-serif";
    private static final double CONTENT_MAX_WIDTH = 1220;

    private record BulletLine(String accentHex, String prefix, String text) {}

    private int currentStep = 0;
    private final Runnable onFinish;

    private final StackPane contentSlot = new StackPane();
    private final Label stepIndicatorLbl = new Label();
    private final Button backBtn = new Button("← Previous");
    private Button primaryNextBtn;

    public TutorialScreen(String playerName, Runnable onFinish) {
        super(16);
        this.onFinish = onFinish;

        setAlignment(Pos.CENTER);
        setPadding(new Insets(72, 36, 22, 36));
        setStyle(UIUtils.getBackgroundImageStyle("/images/backgrounds/bg_title.png", 1)
                + " -fx-font-family: " + FONT_STACK + ";");

        Label welcomeLbl = new Label("WELCOME, " + playerName.toUpperCase() + "  •  FIELD BRIEFING");
        welcomeLbl.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 13px; -fx-font-weight: bold; "
                + "-fx-letter-spacing: 1.2px; -fx-text-fill: #7dcfff;");

        Label titleLbl = new Label("How to Play Evolution Ascendant");
        titleLbl.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #e0af68;");
        titleLbl.setEffect(new DropShadow(12, Color.BLACK));

        stepIndicatorLbl.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 13px; -fx-font-weight: bold; "
                + "-fx-text-fill: #c0caf5; -fx-background-color: rgba(14, 18, 30, 0.65); "
                + "-fx-padding: 5 18; -fx-background-radius: 12; -fx-border-color: rgba(122, 162, 247, 0.45); -fx-border-radius: 12;");

        VBox headerBox = new VBox(5, welcomeLbl, titleLbl, stepIndicatorLbl);
        headerBox.setAlignment(Pos.CENTER);

        contentSlot.setMaxWidth(CONTENT_MAX_WIDTH);
        contentSlot.setMinHeight(395);
        VBox.setVgrow(contentSlot, Priority.ALWAYS);

        StackPane navBar = buildNavigationBar();

        getChildren().addAll(headerBox, contentSlot, navBar);
        showStep(0);
    }

    private StackPane buildNavigationBar() {
        StackPane nav = new StackPane();
        nav.setPrefWidth(CONTENT_MAX_WIDTH);
        nav.setMaxWidth(CONTENT_MAX_WIDTH);
        nav.setPadding(new Insets(4, 0, 0, 0));

        backBtn.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 14px; -fx-font-weight: bold; "
                + "-fx-text-fill: #a9b1d6; -fx-background-color: rgba(18, 22, 36, 0.72); -fx-border-color: rgba(122, 162, 247, 0.45); "
                + "-fx-border-width: 1.5; -fx-border-radius: 10; -fx-background-radius: 10; -fx-padding: 10 20; -fx-cursor: hand;");
        backBtn.setOnAction(_ -> showStep(0));

        primaryNextBtn = UIUtils.createCosmicButton(
                "Next: Combat & Inspector ➔",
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
                + "-fx-text-fill: #c0caf5; -fx-background-color: rgba(14, 18, 30, 0.62); -fx-border-color: rgba(148, 163, 184, 0.45); "
                + "-fx-border-width: 1.2; -fx-border-radius: 10; -fx-background-radius: 10; -fx-padding: 10 18; -fx-cursor: hand;";
        String hoverStyle = "-fx-font-family: " + FONT_STACK + "; -fx-font-size: 13.5px; -fx-font-weight: bold; "
                + "-fx-text-fill: #ffffff; -fx-background-color: rgba(28, 34, 54, 0.84); -fx-border-color: #e0af68; "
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
            stepIndicatorLbl.setText("STEP 1 OF 2  •  ACT STRUCTURE & PROGRESSION (4 ACTS TOTAL)");
            backBtn.setVisible(false);
            backBtn.setManaged(false);
            primaryNextBtn.setText("Next: Combat & Inspector ➔");
            contentSlot.getChildren().add(buildActMapStepView());
        } else {
            stepIndicatorLbl.setText("STEP 2 OF 2  •  COMBAT MECHANICS & INSPECTOR");
            backBtn.setVisible(true);
            backBtn.setManaged(true);
            primaryNextBtn.setText("Start Run — Choose Class ➔");
            contentSlot.getChildren().add(buildVisualMechanicsStepView());
        }
    }

    // =========================================================================
    // STEG 1: VISUELL ACT-KARTA + 3 KORTA FOKUSKORT
    // =========================================================================
    private VBox buildActMapStepView() {
        VBox wrapper = new VBox(16);
        wrapper.setAlignment(Pos.CENTER);

        // Visuell karta över en Act (4 nivåer + Shop + Boss)
        VBox mapPanel = new VBox(14);
        mapPanel.setAlignment(Pos.CENTER);
        mapPanel.setPrefWidth(CONTENT_MAX_WIDTH);
        mapPanel.setMaxWidth(CONTENT_MAX_WIDTH);
        mapPanel.setPadding(new Insets(18, 28, 20, 28));
        mapPanel.setStyle("-fx-background-color: linear-gradient(to bottom, rgba(16, 20, 34, 0.72), rgba(10, 13, 22, 0.86)); "
                + "-fx-border-color: rgba(125, 207, 255, 0.55); -fx-border-width: 1.6; "
                + "-fx-border-radius: 16; -fx-background-radius: 16;");
        mapPanel.setEffect(new DropShadow(16, Color.color(0, 0, 0, 0.75)));

        Label mapHeading = new Label("HOW EACH ACT FLOWS  (CONQUER 4 ESCALATING ACTS)");
        mapHeading.setStyle("-fx-font-size: 13.5px; -fx-font-weight: bold; -fx-text-fill: #e0af68; -fx-letter-spacing: 0.9px;");

        HBox flowRow = new HBox(14);
        flowRow.setAlignment(Pos.CENTER);

        // Nod 1: Level 1 (Alltid vanlig strid)
        VBox node1 = createMapNodeBox(
                "LEVEL 1", "Mandatory Warmup",
                "/images/paths/path_battle.png", "⚔", "#7dcfff",
                "Standard Fight"
        );

        // Nod 2: Level 2 (Vägval: Battle vs Elite)
        VBox branchBox = new VBox(8);
        branchBox.setAlignment(Pos.CENTER);
        branchBox.setPadding(new Insets(10, 14, 10, 14));
        branchBox.setStyle("-fx-background-color: rgba(20, 25, 44, 0.82); "
                + "-fx-border-color: #fde04788; -fx-border-width: 1.6; "
                + "-fx-border-radius: 14; -fx-background-radius: 14;");

        Label chooseTag = new Label("LEVEL 2  •  CHOOSE YOUR PATH");
        chooseTag.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #fde047;");

        HBox pathChoices = new HBox(12);
        pathChoices.setAlignment(Pos.CENTER);

        VBox safeChoice = createMiniBranchPill(
                "/images/paths/path_battle.png", "⚔", "#7aa2f7",
                "Standard Fight", "Safer + Card Draft"
        );
        VBox eliteChoice = createMiniBranchPill(
                "/images/paths/path_elite.png", "💀", "#f7768e",
                "Elite Squad (3 Foes)", "+5 Max HP, +60% Gold & Elite Card"
        );
        pathChoices.getChildren().addAll(safeChoice, eliteChoice);
        branchBox.getChildren().addAll(chooseTag, pathChoices);

        // Nod 3: Level 3 (Strid + Shop)
        VBox node3 = createMapNodeBox(
                "LEVEL 3  +  SHOP", "Prepare for Boss",
                "/images/paths/path_shop.png", "🛒", "#9ece6a",
                "Fight, Upgrade & Heal"
        );

        // Nod 4: Level 4 (Act Boss)
        VBox node4 = createMapNodeBox(
                "LEVEL 4  •  FINALE", "Act Boss",
                "/images/paths/path_boss.png", "👑", "#bb9af7",
                "+5 Max HP, Boss Relic & Draft"
        );

        flowRow.getChildren().addAll(
                node1,
                createMapArrow(),
                branchBox,
                createMapArrow(),
                node3,
                createMapArrow(),
                node4
        );

        mapPanel.getChildren().addAll(mapHeading, flowRow);

        // 3 luftiga fokuskort under kartan (1 enda tydlig mekanik per kort)
        HBox bottomCards = new HBox(18);
        bottomCards.setAlignment(Pos.CENTER);
        bottomCards.setMaxWidth(CONTENT_MAX_WIDTH);

        VBox c1 = createCompactConceptCard(
                "/images/cards/icon_draw.png", "🃏", "#7dcfff",
                "Archetype & Deck",
                "Start with 2 signature cards & a unique Class Ability. Keep your deck lean as you draft new cards."
        );
        VBox c2 = createCompactConceptCard(
                "/images/icons/icon_dodge.png", "»", "#fde047",
                "Dodge & Cash-In",
                "Every win builds Saved Dodge. Spend it between fights for permanent stats or +1 Base Energy."
        );
        VBox c3 = createCompactConceptCard(
                "/images/icons/tier_elite_plus.png", "✦", "#bb9af7",
                "Bosses & Astral Vault",
                "Beating Act 1 grants +1 Base Energy. Every run earns Astral Shards for permanent upgrades."
        );
        HBox.setHgrow(c1, Priority.ALWAYS);
        HBox.setHgrow(c2, Priority.ALWAYS);
        HBox.setHgrow(c3, Priority.ALWAYS);
        bottomCards.getChildren().addAll(c1, c2, c3);
        wrapper.getChildren().addAll(mapPanel, bottomCards);
        return wrapper;
    }
    private VBox createMapNodeBox(String stepTag, String title, String iconPath, String fallback, String accentHex, String sub) {
        VBox box = new VBox(6);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(10, 14, 10, 14));
        box.setPrefWidth(190);
        box.setStyle("-fx-background-color: rgba(14, 18, 30, 0.85); "
                + "-fx-border-color: " + accentHex + "88; -fx-border-width: 1.5; "
                + "-fx-border-radius: 14; -fx-background-radius: 14;");
        Label tagLbl = new Label(stepTag);
        tagLbl.setStyle("-fx-font-size: 10.5px; -fx-font-weight: bold; -fx-text-fill: " + accentHex + ";");
        ImageView iv = UIUtils.loadImageView(iconPath, 34, 34);
        if (iv != null) {
            box.getChildren().addAll(tagLbl, iv);
        } else {
            Label fb = new Label(fallback);
            fb.setStyle("-fx-font-size: 24px; -fx-text-fill: " + accentHex + ";");
            box.getChildren().addAll(tagLbl, fb);
        }
        Label titleLbl = new Label(title);
        titleLbl.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #f8fafc;");
        Label subLbl = new Label(sub);
        subLbl.setWrapText(true);
        subLbl.setStyle("-fx-font-size: 11.5px; -fx-font-weight: bold; -fx-text-fill: #cbd5e1; -fx-text-alignment: center;");
        box.getChildren().addAll(titleLbl, subLbl);
        return box;
    }
    private VBox createMiniBranchPill(String iconPath, String fallback, String accentHex, String title, String reward) {
        VBox pill = new VBox(4);
        pill.setAlignment(Pos.CENTER);
        pill.setPadding(new Insets(8, 12, 8, 12));
        pill.setPrefWidth(185);
        pill.setStyle("-fx-background-color: rgba(12, 15, 26, 0.88); "
                + "-fx-border-color: " + accentHex + "88; -fx-border-width: 1.3; "
                + "-fx-border-radius: 10; -fx-background-radius: 10;");
        ImageView iv = UIUtils.loadImageView(iconPath, 26, 26);
        if (iv != null) {
            pill.getChildren().add(iv);
        } else {
            Label fb = new Label(fallback);
            fb.setStyle("-fx-font-size: 18px; -fx-text-fill: " + accentHex + ";");
            pill.getChildren().add(fb);
        }
        Label tLbl = new Label(title);
        tLbl.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + accentHex + ";");
        Label rLbl = new Label(reward);
        rLbl.setWrapText(true);
        rLbl.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #f8fafc; -fx-text-alignment: center;");
        pill.getChildren().addAll(tLbl, rLbl);
        return pill;
    }
    private Label createMapArrow() {
        Label arrow = new Label("➔");
        arrow.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #e0af68;");
        return arrow;
    }
    private VBox createCompactConceptCard(String iconPath, String fallback, String accentHex, String title, String bodyText) {
        VBox card = new VBox(8);
        card.setAlignment(Pos.TOP_LEFT);
        card.setPadding(new Insets(14, 18, 14, 18));
        card.setStyle("-fx-background-color: linear-gradient(to bottom, rgba(16, 20, 34, 0.66), rgba(10, 13, 22, 0.84)); "
                + "-fx-border-color: " + accentHex + "66; -fx-border-width: 1.5; "
                + "-fx-border-radius: 14; -fx-background-radius: 14;");
        HBox header = new HBox(9);
        header.setAlignment(Pos.CENTER_LEFT);
        ImageView iv = UIUtils.loadImageView(iconPath, 22, 22);
        if (iv != null) {
            header.getChildren().add(iv);
        } else {
            Label fb = new Label(fallback);
            fb.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: " + accentHex + ";");
            header.getChildren().add(fb);
        }
        Label titleLbl = new Label(title);
        titleLbl.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: " + accentHex + ";");
        header.getChildren().add(titleLbl);
        Label bodyLbl = new Label(bodyText);
        bodyLbl.setWrapText(true);
        bodyLbl.setStyle("-fx-font-size: 13.5px; -fx-font-weight: bold; -fx-line-spacing: 2px; -fx-text-fill: #f8fafc;");
        card.getChildren().addAll(header, bodyLbl);
        return card;
    }
    // =========================================================================
// STEG 2: BILDKORT FÖR MEKANIKER + INSPECTOR POPUP-BANNER
// =========================================================================
    private VBox buildVisualMechanicsStepView() {
        VBox wrapper = new VBox(16);
        wrapper.setAlignment(Pos.CENTER);
// Tydlig "Popup"-banner för högerklick & hover
        HBox inspectorBanner = new HBox(12);
        inspectorBanner.setAlignment(Pos.CENTER);
        inspectorBanner.setPrefWidth(CONTENT_MAX_WIDTH);
        inspectorBanner.setMaxWidth(CONTENT_MAX_WIDTH);
        inspectorBanner.setPadding(new Insets(12, 24, 12, 24));
        inspectorBanner.setStyle("-fx-background-color: linear-gradient(to right, rgba(28, 34, 58, 0.88), rgba(16, 20, 34, 0.92)); "
                + "-fx-border-color: #fde047; -fx-border-width: 1.8; "
                + "-fx-border-radius: 14; -fx-background-radius: 14;");
        inspectorBanner.setEffect(new DropShadow(16, Color.web("#fde047", 0.25)));
        TextFlow bannerFlow = buildRichTextFlow(new String[]{
                "💡  ",
                "text:#fde047|Right-click any card or hover over any symbol",
                " for a detailed explanation & live combat math!"
        }, 15.0);
        inspectorBanner.getChildren().add(bannerFlow);
// 3 Breda bildkort med dina 16:9-illustrationer
        HBox visualCardsRow = new HBox(20);
        visualCardsRow.setAlignment(Pos.CENTER);
        visualCardsRow.setMaxWidth(CONTENT_MAX_WIDTH);
        VBox defenseCard = createIllustratedCard(
                "/images/backgrounds/tutorial_defense.png",
                "#7dcfff",
                "Defense Order",
                new BulletLine[]{
                        new BulletLine("#fde047", "1. Dodge:", "Evades hits & Poison completely."),
                        new BulletLine("#7dcfff", "2. Armor:", "Reduces every hit BEFORE Block."),
                        new BulletLine("#7aa2f7", "3. Block:", "Absorbs remaining damage (+" + GameBalance.PLAYER_TURN_1_START_BLOCK + " Turn 1).")
                }
        );
        VBox statusCard = createIllustratedCard(
                "/images/backgrounds/tutorial_status.png",
                "#9ece6a",
                "Status Effects",
                new BulletLine[]{
                        new BulletLine("#9ece6a", "Poison:", "True damage at turn end (ignores Armor & Block)."),
                        new BulletLine("#c084fc", "Armor Shred:", "Lowers Armor (even below 0 for bonus dmg)."),
                        new BulletLine("#e09f5a", "Weaken:", "Reduces enemy attack damage.")
                }
        );
        VBox inspectCard = createIllustratedCard(
                "/images/backgrounds/tutorial_inspect.png",
                "#fde047",
                "Inspect Anything",
                new BulletLine[]{
                        new BulletLine("#fde047", "Right-Click Cards:", "Full rules, symbols & live damage."),
                        new BulletLine("#7dcfff", "Hover Symbols:", "Live stats on enemies, buffs & bars."),
                        new BulletLine("#bb9af7", "'?' Codex:", "Full mechanics guide in the top-right.")
                }
        );
        HBox.setHgrow(defenseCard, Priority.ALWAYS);
        HBox.setHgrow(statusCard, Priority.ALWAYS);
        HBox.setHgrow(inspectCard, Priority.ALWAYS);
        visualCardsRow.getChildren().addAll(defenseCard, statusCard, inspectCard);
        wrapper.getChildren().addAll(inspectorBanner, visualCardsRow);
        return wrapper;
    }
    private VBox createIllustratedCard(String artPath, String accentHex, String heading, BulletLine[] lines) {
        VBox card = new VBox(10);
        card.setAlignment(Pos.TOP_CENTER);
        card.setPadding(new Insets(12, 14, 14, 14));
        card.setPrefWidth(392);
        card.setStyle("-fx-background-color: linear-gradient(to bottom, rgba(16, 20, 34, 0.72), rgba(10, 13, 22, 0.88)); "
                + "-fx-border-color: " + accentHex + "88; -fx-border-width: 1.8; "
                + "-fx-border-radius: 16; -fx-background-radius: 16;");
        card.setEffect(new DropShadow(16, Color.color(0, 0, 0, 0.75)));

        // 16:9 illustration i toppen av kortet
        double imgW = 362;
        double imgH = 148;
        StackPane artFrame = new StackPane();
        artFrame.setPrefSize(imgW, imgH);
        artFrame.setMaxSize(imgW, imgH);
        artFrame.setStyle("-fx-background-color: #0b0e18; -fx-border-color: " + accentHex + "55; "
                + "-fx-border-width: 1.2; -fx-border-radius: 10; -fx-background-radius: 10;");

        ImageView artView = null;
        String basePath = artPath.replaceFirst("\\.(png|jpg|jpeg)$", "");
        for (String ext : new String[]{".png", ".jpg", ".jpeg"}) {
            artView = UIUtils.loadImageView(basePath + ext, imgW, imgH);
            if (artView != null && artView.getImage() != null) break;
        }
        if (artView != null && artView.getImage() != null) {
            artView.setPreserveRatio(false);
            artView.setSmooth(true);
            artView.setFitWidth(imgW - 2);
            artView.setFitHeight(imgH - 2);
            Rectangle clip = new Rectangle(imgW - 2, imgH - 2);
            clip.setArcWidth(18);
            clip.setArcHeight(18);
            artView.setClip(clip);
            artFrame.getChildren().add(artView);
        }

        Label title = new Label(heading);
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: " + accentHex + ";");
        title.setEffect(new DropShadow(6, Color.BLACK));

        VBox bullets = new VBox(7);
        bullets.setAlignment(Pos.CENTER_LEFT);
        for (BulletLine line : lines) {
            HBox row = new HBox(7);
            row.setAlignment(Pos.TOP_LEFT);
            row.setPadding(new Insets(6, 10, 6, 10));
            row.setStyle("-fx-background-color: rgba(12, 15, 26, 0.72); -fx-border-color: " + line.accentHex() + "44; "
                    + "-fx-border-width: 1.0; -fx-border-radius: 8; -fx-background-radius: 8;");
            Text p = new Text("• " + line.prefix() + " ");
            p.setStyle("-fx-font-size: 13.5px; -fx-font-weight: bold; -fx-fill: " + line.accentHex() + ";");
            Text t = new Text(line.text());
            t.setStyle("-fx-font-size: 13.5px; -fx-font-weight: bold; -fx-fill: #f8fafc;");
            TextFlow flow = new TextFlow(p, t);
            row.getChildren().add(flow);
            bullets.getChildren().add(row);
        }

        card.getChildren().addAll(artFrame, title, bullets);
        return card;
    }

    private TextFlow buildRichTextFlow(String[] tokens, double fontSize) {
        TextFlow flow = new TextFlow();
        flow.setLineSpacing(3.0);
        for (String token : tokens) {
            if (token.startsWith("icon:")) {
                String[] parts = token.substring(5).split(Pattern.quote("|"), 3);
                ImageView inlineIcon = UIUtils.loadImageView(parts[0], 16, 16);
                if (inlineIcon != null) {
                    inlineIcon.setTranslateY(2);
                    flow.getChildren().add(inlineIcon);
                    flow.getChildren().add(new Text("\u2009"));
                }
                Text kw = new Text(parts[2]);
                kw.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: " + fontSize + "px; -fx-font-weight: bold; -fx-fill: " + parts[1] + ";");
                flow.getChildren().add(kw);
            } else if (token.startsWith("text:")) {
                String[] parts = token.substring(5).split(Pattern.quote("|"), 2);
                Text kw = new Text(parts[1]);
                kw.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: " + fontSize + "px; -fx-font-weight: bold; -fx-fill: " + parts[0] + ";");
                flow.getChildren().add(kw);
            } else {
                Text plain = new Text(token);
                plain.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: " + fontSize + "px; -fx-font-weight: bold; -fx-fill: #f8fafc;");
                flow.getChildren().add(plain);
            }
        }
        return flow;
    }
}