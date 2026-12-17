package se.william.firstgameturnbasedcard.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import se.william.firstgameturnbasedcard.model.EncounterLogic;
import se.william.firstgameturnbasedcard.model.Player;

public class PathChoiceScreen extends VBox {

    public PathChoiceScreen(Player player, EncounterLogic encounter, int currentAct,
                            Runnable onStartBattle, Runnable onRest, Runnable onShop) {
        super(20);
        encounter.resetEncounterFlags();

        setAlignment(Pos.CENTER);
        setPadding(new Insets(25));
        setStyle(UIUtils.getActBackgroundStyle(currentAct));

        int nextLevel = encounter.getLevel() + 1;
        int stepInAct = ((nextLevel - 1) % 4) + 1; // 1 = Ny akt, 2 = Strid 2, 3 = Strid 3, 4 = Boss
        boolean justBeatBoss = (encounter.getLevel() % 4 == 0);
        boolean isBossNext = (stepInAct == 4);

        // Topprad: HP, Gold och View Deck-knapp så spelaren har full överblick
        HBox statusBar = new HBox(16);
        statusBar.setAlignment(Pos.CENTER);

        Label hpBadge = new Label("❤ HP: " + player.getHp() + " / " + player.getMaxHealth());
        hpBadge.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #f7768e; "
                + "-fx-background-color: rgba(22, 22, 30, 0.9); -fx-border-color: #f7768e; "
                + "-fx-border-width: 1.5; -fx-padding: 6 14; -fx-background-radius: 10; -fx-border-radius: 10;");

        Node goldBadge = UIUtils.createCoinBadge(player.getCredits());

        Button deckBtn = UIUtils.createStyledButton("🃏 View Deck (" + player.getDeck().getPlayerDeck().size() + ")", "#7aa2f7");
        deckBtn.setOnAction(e -> GameDialogs.showDeckViewerDialog(player));

        statusBar.getChildren().addAll(hpBadge, goldBadge, deckBtn);

        String headerText = justBeatBoss
                ? "Act " + currentAct + " Boss Defeated! Evolve to Next Sector"
                : "Sector Cleared! Choose Your Path";
        Label title = new Label(headerText);
        title.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: #7dcfff;");
        title.setEffect(new DropShadow(10, Color.BLACK));

        HBox timelineBox = createActTimelineNode(encounter);

        HBox pathCardsRow = new HBox(20);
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

        // Balanserade vägval beroende på var i akten spelaren befinner sig
        if (stepInAct == 2) {
            // Inför strid 2: Elite-striden är tillgänglig här!
            pathCardsRow.getChildren().addAll(battleCard, eliteCard, shopCard);
        } else if (stepInAct == 3) {
            // Inför strid 3: Välj mellan att vila (Campfire) eller handla (Shop)
            pathCardsRow.getChildren().addAll(battleCard, restCard, shopCard);
        } else if (isBossNext) {
            // Inför Bossen: Ingen gratis vila precis innan — välj Boss eller sista Shop
            pathCardsRow.getChildren().addAll(battleCard, shopCard);
        } else {
            // Direkt efter avklarad Boss (inför ny akt): Vila, handla eller gå rakt på
            pathCardsRow.getChildren().addAll(battleCard, restCard, shopCard);
        }

        getChildren().addAll(statusBar, title, timelineBox, pathCardsRow);
    }

    private HBox createActTimelineNode(EncounterLogic encounter) {
        HBox timeline = new HBox(12);
        timeline.setAlignment(Pos.CENTER);
        timeline.setPadding(new Insets(10, 22, 10, 22));
        timeline.setMaxWidth(760);
        timeline.setStyle("-fx-background-color: rgba(22, 22, 30, 0.85); -fx-border-color: #414868; -fx-border-width: 2; -fx-border-radius: 12; -fx-background-radius: 12;");

        int nextLevel = encounter.getLevel() + 1;
        int nextAct = ((nextLevel - 1) / 4) + 1;
        int stepInAct = ((nextLevel - 1) % 4) + 1;

        for (int step = 1; step <= 4; step++) {
            boolean isBossStep = (step == 4);
            boolean isCompleted = (step < stepInAct);
            boolean isNext = (step == stepInAct);

            String stepText = isBossStep ? "★ ACT " + nextAct + " BOSS ★" : "Battle " + step;
            String bgColor = isNext ? (isBossStep ? "#f7768e" : "#7aa2f7") : (isCompleted ? "#24283b" : "#1a1b26");
            String textColor = isNext ? "#16161e" : (isCompleted ? "#9ece6a" : "#565f89");
            String borderColor = isNext ? "#e0af68" : (isCompleted ? "#9ece6a" : "#292e42");

            Label stepLbl = new Label(isCompleted ? "✓ " + stepText : stepText);
            stepLbl.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + textColor + ";"
                    + "-fx-background-color: " + bgColor + "; -fx-border-color: " + borderColor + ";"
                    + "-fx-border-width: 2; -fx-padding: 6 14; -fx-background-radius: 8; -fx-border-radius: 8;");

            timeline.getChildren().add(stepLbl);

            if (step < 4) {
                Label arrow = new Label("→");
                arrow.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #565f89;");
                timeline.getChildren().add(arrow);
            }
        }
        return timeline;
    }

    private VBox createPathCard(String titleText, String imagePath, String descText, String accentColor, Runnable onSelect) {
        VBox card = new VBox(12);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(16));
        card.setPrefSize(215, 275);
        card.setStyle("-fx-background-color: rgba(31, 35, 53, 0.94); -fx-border-color: " + accentColor + ";"
                + "-fx-border-width: 2.5; -fx-border-radius: 14; -fx-background-radius: 14; -fx-cursor: hand;");
        card.setEffect(new DropShadow(12, Color.BLACK));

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
            card.setScaleX(1.05);
            card.setScaleY(1.05);
        });
        card.setOnMouseExited(e -> {
            card.setScaleX(1.0);
            card.setScaleY(1.0);
        });
        card.setOnMouseClicked(e -> onSelect.run());

        return card;
    }
}
