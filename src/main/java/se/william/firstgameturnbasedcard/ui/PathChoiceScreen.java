package se.william.firstgameturnbasedcard.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.TextAlignment;
import se.william.firstgameturnbasedcard.SoundManager;
import se.william.firstgameturnbasedcard.model.EncounterLogic;
import se.william.firstgameturnbasedcard.model.Player;

public class PathChoiceScreen extends VBox {

    public PathChoiceScreen(Player player, EncounterLogic encounter, int currentAct,
                            Runnable onStartBattle, Runnable onRest, Runnable onShop) {
        super(28);
        encounter.resetEncounterFlags();

        setAlignment(Pos.CENTER);
        setPadding(new Insets(25));
        setStyle(UIUtils.getBackgroundImageStyle("/images/backgrounds/bg_title.png", 1));

        int nextLevel = encounter.getLevel() + 1;
        int stepInAct = ((nextLevel - 1) % 4) + 1; // 1 = Ny akt, 2 = Strid 2, 3 = Strid 3, 4 = Boss
        boolean justBeatBoss = (encounter.getLevel() % 4 == 0);
        boolean isBossNext = (stepInAct == 4);

        // --- KOMPAKT & SNYGG TOPP-PANEL (utan onödig "Sector Cleared"-text) ---
        VBox topHeaderPanel = new VBox(16);
        topHeaderPanel.setAlignment(Pos.CENTER);
        topHeaderPanel.setPadding(new Insets(18, 30, 20, 30));
        topHeaderPanel.setMaxWidth(740);
        topHeaderPanel.setStyle(
                "-fx-background-color: linear-gradient(to bottom, rgba(22, 25, 40, 0.90), rgba(13, 15, 24, 0.95)); "
                        + "-fx-border-color: rgba(224, 175, 104, 0.55); "
                        + "-fx-border-width: 1.5; "
                        + "-fx-border-radius: 18; "
                        + "-fx-background-radius: 18;"
        );
        topHeaderPanel.setEffect(new DropShadow(22, Color.color(0, 0, 0, 0.85)));

        // Topprad: HP, Gold och View Deck-knapp
        HBox statusBar = new HBox(16);
        statusBar.setAlignment(Pos.CENTER);

        Label hpBadge = new Label("❤ HP: " + player.getHp() + " / " + player.getMaxHealth());
        hpBadge.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #f7768e; "
                + "-fx-background-color: rgba(22, 22, 30, 0.92); -fx-border-color: #f7768e88; "
                + "-fx-border-width: 1.5; -fx-padding: 6 14; -fx-background-radius: 10; -fx-border-radius: 10;");

        Node goldBadge = UIUtils.createCoinBadge(player.getCredits());

        Button deckBtn = UIUtils.createStyledButton("🃏 View Deck (" + player.getDeck().getPlayerDeck().size() + ")", "#7aa2f7");
        deckBtn.setOnAction(e -> GameDialogs.showDeckViewerDialog(player));

        statusBar.getChildren().addAll(hpBadge, goldBadge, deckBtn);
        topHeaderPanel.getChildren().add(statusBar);

        // Visa bara rubrik när en hel Akt-boss precis besegrats
        if (justBeatBoss) {
            Label bossClearTitle = new Label("★ Act " + currentAct + " Boss Defeated — New Sector Unlocked ★");
            bossClearTitle.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #e0af68;");
            bossClearTitle.setEffect(new DropShadow(10, Color.BLACK));
            topHeaderPanel.getChildren().add(bossClearTitle);
        }

        HBox timelineBox = createActTimelineNode(encounter);
        topHeaderPanel.getChildren().add(timelineBox);

        // --- VÄGVALSKORT ---
        HBox pathCardsRow = new HBox(26);
        pathCardsRow.setAlignment(Pos.CENTER);

        VBox battleCard = createPathCard(
                isBossNext ? "ACT BOSS" : "STANDARD BATTLE",
                isBossNext ? "CLIMAX" : "COMBAT",
                isBossNext ? "/images/paths/path_boss.png" : "/images/paths/path_battle.png",
                isBossNext
                        ? "Face the sector guardian.\nDefeat to evolve & claim relics."
                        : "Normal threat level.\nEarn Gold & +5% Dodge.",
                isBossNext ? "★ Boss Relic + Card" : "💰 Gold  |  +5% Dodge",
                isBossNext ? "#e0af68" : "#f7768e",
                () -> {
                    encounter.setEliteBattle(false);
                    encounter.lvlIncrease();
                    onStartBattle.run();
                }
        );

        String eliteEnemyName = encounter.getActEliteEnemy().getName();
        String eliteCardName = encounter.getActEliteCard().getCardName();

        VBox eliteCard = createPathCard(
                "ELITE BATTLE",
                "HIGH RISK",
                "/images/paths/path_elite.png",
                "Face " + eliteEnemyName + " (+2 CP).\n+60% Bonus Gold & Elite Card.",
                "★ " + eliteCardName + "  |  +60% Gold",
                "#bb9af7",
                () -> {
                    encounter.setEliteBattle(true);
                    encounter.lvlIncrease();
                    onStartBattle.run();
                }
        );

        javafx.scene.control.Tooltip eliteTip = new javafx.scene.control.Tooltip(
                "Elite Encounter: Guaranteed " + eliteEnemyName + " (+2 CP budget)\n"
                        + "• +60% Bonus Gold reward\n"
                        + "• Guaranteed '" + eliteCardName + "' in post-battle card draft"
        );
        eliteTip.setShowDelay(javafx.util.Duration.millis(120));
        javafx.scene.control.Tooltip.install(eliteCard, eliteTip);


        VBox restCard = createPathCard(
                "CAMPFIRE REST",
                "SANCTUARY",
                "/images/paths/path_rest.png",
                "Recover your strength.\nOptional card burn (10g).",
                "❤ Heal +10 HP  |  Burn Card",
                "#9ece6a",
                () -> {
                    player.restoreHealth(10);
                    onRest.run();
                }
        );

        VBox shopCard = createPathCard(
                "MERCHANT SHOP",
                "OUTPOST",
                "/images/paths/path_shop.png",
                "Trade Gold for potions, gear,\ncard upgrades or removal.",
                "🧪 Potions  |  ⬆ Upgrades",
                "#7dcfff",
                onShop
        );

        if (stepInAct == 2) {
            pathCardsRow.getChildren().addAll(battleCard, eliteCard, shopCard);
        } else if (stepInAct == 3) {
            pathCardsRow.getChildren().addAll(battleCard, restCard, shopCard);
        } else if (isBossNext) {
            pathCardsRow.getChildren().addAll(battleCard, shopCard);
        } else {
            pathCardsRow.getChildren().addAll(battleCard, restCard, shopCard);
        }

        getChildren().addAll(topHeaderPanel, pathCardsRow);
    }

    private HBox createActTimelineNode(EncounterLogic encounter) {
        HBox timeline = new HBox(0);
        timeline.setAlignment(Pos.CENTER);
        timeline.setPadding(new Insets(8, 16, 8, 16));
        timeline.setStyle("-fx-background-color: rgba(16, 18, 28, 0.90); "
                + "-fx-border-color: #292e42; -fx-border-width: 1.5; "
                + "-fx-border-radius: 14; -fx-background-radius: 14;");

        int nextLevel = encounter.getLevel() + 1;
        int nextAct = ((nextLevel - 1) / 4) + 1;
        int stepInAct = ((nextLevel - 1) % 4) + 1;

        for (int step = 1; step <= 4; step++) {
            boolean isBossStep = (step == 4);
            boolean isCompleted = (step < stepInAct);
            boolean isNext = (step == stepInAct);

            String stepText = isBossStep ? "★ ACT " + nextAct + " BOSS ★" : "Battle " + step;
            String bgStyle = isNext
                    ? (isBossStep
                    ? "linear-gradient(to bottom, #f7768e, #be185d)"
                    : "linear-gradient(to bottom, #7aa2f7, #2563eb)")
                    : (isCompleted ? "rgba(158, 206, 106, 0.16)" : "#16161e");
            String textColor = isNext ? "#ffffff" : (isCompleted ? "#9ece6a" : "#565f89");
            String borderColor = isNext ? "#e0af68" : (isCompleted ? "#9ece6a88" : "#292e42");

            Label stepLbl = new Label(isCompleted ? "✓ " + stepText : stepText);
            stepLbl.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + textColor + "; "
                    + "-fx-background-color: " + bgStyle + "; -fx-border-color: " + borderColor + "; "
                    + "-fx-border-width: 1.8; -fx-padding: 7 15; -fx-background-radius: 10; -fx-border-radius: 10;");

            if (isNext) {
                DropShadow activeGlow = new DropShadow(14, Color.web(isBossStep ? "#f7768e" : "#7aa2f7"));
                activeGlow.setSpread(0.35);
                stepLbl.setEffect(activeGlow);
            }

            timeline.getChildren().add(stepLbl);

            if (step < 4) {
                Region connector = new Region();
                connector.setPrefSize(28, 3);
                connector.setMaxHeight(3);
                String lineColor = isCompleted ? "#9ece6a" : "#292e42";
                connector.setStyle("-fx-background-color: " + lineColor + "; -fx-background-radius: 2;");
                timeline.getChildren().add(connector);
            }
        }
        return timeline;
    }

    private VBox createPathCard(String titleText, String tagText, String imagePath, String descText,
                                String rewardPillText, String accentColor, Runnable onSelect) {
        VBox card = new VBox(12);
        card.setAlignment(Pos.TOP_CENTER);
        card.setPadding(new Insets(16, 18, 16, 18));
        card.setPrefSize(242, 325);
        card.setMinSize(242, 325);
        card.setMaxSize(242, 325);

        String baseStyle = "-fx-background-color: linear-gradient(to bottom, rgba(28, 32, 52, 0.95), rgba(15, 17, 28, 0.98)); "
                + "-fx-border-color: " + accentColor + "aa; "
                + "-fx-border-width: 2; -fx-border-radius: 18; -fx-background-radius: 18; -fx-cursor: hand;";
        String hoverStyle = "-fx-background-color: linear-gradient(to bottom, rgba(38, 44, 72, 0.98), rgba(20, 23, 38, 0.99)); "
                + "-fx-border-color: #fde047; "
                + "-fx-border-width: 2.5; -fx-border-radius: 18; -fx-background-radius: 18; -fx-cursor: hand;";

        DropShadow baseShadow = new DropShadow(16, Color.color(0, 0, 0, 0.8));
        DropShadow hoverShadow = new DropShadow(24, Color.web(accentColor, 0.65));
        hoverShadow.setSpread(0.2);

        card.setStyle(baseStyle);
        card.setEffect(baseShadow);
// Liten kategori-tagg längst upp
        Label tagLbl = new Label(tagText);
        tagLbl.setStyle("-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: " + accentColor + "; "
                + "-fx-background-color: rgba(13, 15, 24, 0.85); -fx-padding: 3 10; "
                + "-fx-background-radius: 8; -fx-border-color: " + accentColor + "55; -fx-border-radius: 8;");
// Rubrik
        Label title = new Label(titleText);
        title.setStyle("-fx-font-size: 17px; -fx-font-weight: bold; -fx-text-fill: #ffffff;");
        title.setEffect(new DropShadow(6, Color.BLACK));
// Ikon med rundad klippning så bildens egen ram smälter in mjukt
        double iconSize = 128;
        StackPane iconWrapper = new StackPane();
        iconWrapper.setPrefSize(iconSize, iconSize);
        iconWrapper.setMaxSize(iconSize, iconSize);
        Node iconNode = UIUtils.loadImageView(imagePath, iconSize, iconSize);
        if (iconNode != null) {
            Rectangle clip = new Rectangle(iconSize, iconSize);
            clip.setArcWidth(24);
            clip.setArcHeight(24);
            iconNode.setClip(clip);
            iconWrapper.getChildren().add(iconNode);
        } else {
            iconWrapper.setStyle("-fx-background-color: #16161e; -fx-border-color: " + accentColor + "; -fx-border-radius: 14; -fx-background-radius: 14;");
            Label fallbackLbl = new Label(titleText.substring(0, 1));
            fallbackLbl.setStyle("-fx-font-size: 34px; -fx-font-weight: bold; -fx-text-fill: " + accentColor + ";");
            iconWrapper.getChildren().add(fallbackLbl);
        }
        iconWrapper.setEffect(new DropShadow(10, Color.BLACK));
// Beskrivningstext
        Label desc = new Label(descText);
        desc.setWrapText(true);
        desc.setTextAlignment(TextAlignment.CENTER);
        desc.setAlignment(Pos.CENTER);
        desc.setMinHeight(38);
        desc.setStyle("-fx-font-size: 12px; -fx-text-fill: #cbd5e1;");
// Belöningspill längst ner i kortet
        Label rewardPill = new Label(rewardPillText);
        rewardPill.setMaxWidth(Double.MAX_VALUE);
        rewardPill.setAlignment(Pos.CENTER);
        rewardPill.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: " + accentColor + "; "
                + "-fx-background-color: rgba(12, 14, 22, 0.88); -fx-padding: 6 10; "
                + "-fx-background-radius: 10; -fx-border-color: " + accentColor + "44; -fx-border-radius: 10;");
        card.getChildren().addAll(tagLbl, title, iconWrapper, desc, rewardPill);
        card.setOnMouseEntered(e -> {
            SoundManager.play(SoundManager.SoundEffect.CARD_HOVER);
            card.setStyle(hoverStyle);
            card.setEffect(hoverShadow);
            card.setScaleX(1.04);
            card.setScaleY(1.04);
            card.setTranslateY(-4);
        });
        card.setOnMouseExited(e -> {
            card.setStyle(baseStyle);
            card.setEffect(baseShadow);
            card.setScaleX(1.0);
            card.setScaleY(1.0);
            card.setTranslateY(0);
        });
        card.setOnMouseClicked(e -> {
            SoundManager.play(SoundManager.SoundEffect.CARD_PICK);
            onSelect.run();
        });
        return card;
    }
}