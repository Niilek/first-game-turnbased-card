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
import se.william.firstgameturnbasedcard.SoundManager;
import se.william.firstgameturnbasedcard.model.EncounterLogic;
import se.william.firstgameturnbasedcard.model.Player;

public class PathChoiceScreen extends VBox {

    public PathChoiceScreen(Player player, EncounterLogic encounter, int currentAct,
                            Runnable onStartBattle, Runnable onRest, Runnable onShop) {
        super(22);
        encounter.resetEncounterFlags();

        setAlignment(Pos.CENTER);
        setPadding(new Insets(25));
        setStyle(UIUtils.getBackgroundImageStyle("/images/backgrounds/title_bg.png", 1));

        int nextLevel = encounter.getLevel() + 1;
        int stepInAct = ((nextLevel - 1) % 4) + 1; // 1 = Ny akt, 2 = Strid 2, 3 = Strid 3, 4 = Boss
        boolean justBeatBoss = (encounter.getLevel() % 4 == 0);
        boolean isBossNext = (stepInAct == 4);

        // --- ENHETLIG KOSMISK TOPP-PANEL (HP/Guld/Deck + Guldrubrik + Progress-bar) ---
        VBox topHeaderPanel = new VBox(14);
        topHeaderPanel.setAlignment(Pos.CENTER);
        topHeaderPanel.setPadding(new Insets(18, 32, 20, 32));
        topHeaderPanel.setMaxWidth(760);
        topHeaderPanel.setStyle(
                "-fx-background-color: linear-gradient(to bottom, rgba(24, 27, 44, 0.90), rgba(14, 16, 26, 0.94)); "
                        + "-fx-border-color: rgba(224, 175, 104, 0.65); "
                        + "-fx-border-width: 1.8; "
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

        String headerText = justBeatBoss
                ? "Act " + currentAct + " Boss Defeated! Evolve to Next Sector"
                : "Sector Cleared! Choose Your Path";
        Label title = new Label(headerText);
        title.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: #e0af68;");
        title.setEffect(new DropShadow(10, Color.BLACK));

        HBox timelineBox = createActTimelineNode(encounter);

        topHeaderPanel.getChildren().addAll(statusBar, title, timelineBox);

        // --- VÄGVALSKORT ---
        HBox pathCardsRow = new HBox(22);
        pathCardsRow.setAlignment(Pos.CENTER);

        VBox battleCard = createPathCard(
                isBossNext ? "Boss Battle" : "Standard Battle",
                isBossNext ? "/images/paths/path_boss.png" : "/images/paths/path_battle.png",
                isBossNext
                        ? "Act Boss! High danger.\nDefeat to evolve & earn rewards."
                        : "Normal threat level.\nEarn Gold & +5% Dodge.",
                isBossNext ? "#e0af68" : "#f7768e",
                () -> {
                    encounter.setEliteBattle(false);
                    encounter.lvlIncrease();
                    onStartBattle.run();
                }
        );

        VBox eliteCard = createPathCard(
                "Elite Battle",
                "/images/paths/path_elite.png",
                "High danger (+2 CP).\nHigher Gold payout!",
                "#bb9af7",
                () -> {
                    encounter.setEliteBattle(true);
                    encounter.lvlIncrease();
                    onStartBattle.run();
                }
        );

        VBox restCard = createPathCard(
                "Rest at Campfire",
                "/images/paths/path_rest.png",
                "Heal +10 HP.\nOptional card burn (10g).",
                "#9ece6a",
                () -> {
                    player.restoreHealth(10);
                    onRest.run();
                }
        );

        VBox shopCard = createPathCard(
                "Merchant Shop",
                "/images/paths/path_shop.png",
                "Buy potions & unique gear.\nUpgrade or burn cards.",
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

    private VBox createPathCard(String titleText, String imagePath, String descText, String accentColor, Runnable onSelect) {
        VBox card = new VBox(12);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(16));
        card.setPrefSize(220, 275);
        String baseStyle = "-fx-background-color: rgba(24, 27, 44, 0.94); -fx-border-color: " + accentColor + "; "
                + "-fx-border-width: 2.5; -fx-border-radius: 14; -fx-background-radius: 14; -fx-cursor: hand;";
        String hoverStyle = "-fx-background-color: rgba(36, 41, 66, 0.98); -fx-border-color: #e0af68; "
                + "-fx-border-width: 2.5; -fx-border-radius: 14; -fx-background-radius: 14; -fx-cursor: hand;";

        card.setStyle(baseStyle);
        card.setEffect(new DropShadow(14, Color.BLACK));

        Label title = new Label(titleText);
        title.setStyle("-fx-font-size: 17px; -fx-font-weight: bold; -fx-text-fill: " + accentColor + ";");

        Node iconNode = UIUtils.loadImageView(imagePath, 115, 115);
        if (iconNode == null) {
            StackPane fallback = new StackPane();
            fallback.setPrefSize(115, 115);
            fallback.setStyle("-fx-background-color: #16161e; -fx-border-color: " + accentColor + "; -fx-border-radius: 10; -fx-background-radius: 10;");
            Label fallbackLbl = new Label(titleText.substring(0, 1));
            fallbackLbl.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: " + accentColor + ";");
            fallback.getChildren().add(fallbackLbl);
            iconNode = fallback;
        }

        Label desc = new Label(descText);
        desc.setWrapText(true);
        desc.setStyle("-fx-font-size: 12px; -fx-text-fill: #c0caf5; -fx-text-alignment: center;");
        card.getChildren().addAll(title, iconNode, desc);
        card.setOnMouseEntered(e -> {
            SoundManager.play(SoundManager.SoundEffect.CARD_HOVER);
            card.setStyle(hoverStyle);
            card.setScaleX(1.05);
            card.setScaleY(1.05);
        });
        card.setOnMouseExited(e -> {
            card.setStyle(baseStyle);
            card.setScaleX(1.0);
            card.setScaleY(1.0);
        });
        card.setOnMouseClicked(e -> {
            SoundManager.play(SoundManager.SoundEffect.CARD_PICK);
            onSelect.run();
        });
        return card;
    }
}