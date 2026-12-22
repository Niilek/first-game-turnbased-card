package se.william.firstgameturnbasedcard.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import se.william.firstgameturnbasedcard.SoundManager;
import se.william.firstgameturnbasedcard.model.ItemType;
import se.william.firstgameturnbasedcard.model.Player;

public class CampaignVictoryScreen extends StackPane {

    public CampaignVictoryScreen(Player player, Runnable onPlayAgain, Runnable onMainMenu) {
        setMinSize(0, 0);

        Rectangle clip = new Rectangle();
        clip.widthProperty().bind(widthProperty());
        clip.heightProperty().bind(heightProperty());
        setClip(clip);

        // Bakgrund: bg_victory.png (completedAct = 4 faller in i default -> bg_victory.png)
        ImageView bgView = SpriteLoader.loadTransitionBackground(4);
        if (bgView != null) {
            bgView.fitWidthProperty().bind(widthProperty());
            bgView.fitHeightProperty().bind(heightProperty());
            bgView.setPreserveRatio(false);
            getChildren().add(bgView);
        } else {
            setStyle("-fx-background-color: linear-gradient(to bottom, #0f172a, #1e1b4b);");
        }

        // Halvgenomskinligt kort i mitten för bra läsbarhet
        VBox panel = new VBox(16);
        panel.setAlignment(Pos.CENTER);
        panel.setPadding(new Insets(34, 48, 34, 48));
        panel.setMaxWidth(560);
        panel.setMaxHeight(420);
        panel.setStyle("-fx-background-color: rgba(10, 13, 24, 0.78); "
                + "-fx-border-color: #fde047cc; -fx-border-width: 2.4; "
                + "-fx-border-radius: 20; -fx-background-radius: 20;");
        panel.setEffect(new DropShadow(28, Color.color(0, 0, 0, 0.9)));

        Label title = new Label("★ CAMPAIGN VICTORY! ★");
        title.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: #fde047; -fx-letter-spacing: 1.5px;");
        title.setEffect(new DropShadow(14, Color.web("#fde047", 0.55)));

        Label subtitle = new Label("You conquered all four realms and ascended beyond the stars.");
        subtitle.setWrapText(true);
        subtitle.setStyle("-fx-font-size: 14.5px; -fx-text-fill: #e2e8f0; -fx-text-alignment: center;");

        HBox statsRow = new HBox(14);
        statsRow.setAlignment(Pos.CENTER);
        statsRow.getChildren().addAll(
                createStatBadge("❤ HP", player.getHp() + " / " + player.getMaxHealth(), "#9ece6a"),
                createStatBadge("🪙 Gold", player.getCredits() + "g", "#fde047"),
                createStatBadge("🃏 Deck", player.getDeck().size() + " cards", "#7dcfff")
        );

        VBox relicsBox = new VBox(4);
        relicsBox.setAlignment(Pos.CENTER);
        if (!player.getUniqueItems().isEmpty()) {
            Label relicsHeader = new Label("Relics Claimed:");
            relicsHeader.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #bb9af7;");
            relicsBox.getChildren().add(relicsHeader);

            StringBuilder relicNames = new StringBuilder();
            for (int i = 0; i < player.getUniqueItems().size(); i++) {
                ItemType relic = player.getUniqueItems().get(i);
                if (i > 0) relicNames.append("  •  ");
                relicNames.append("★ ").append(relic.getItemName());
            }
            Label relicsLbl = new Label(relicNames.toString());
            relicsLbl.setWrapText(true);
            relicsLbl.setStyle("-fx-font-size: 12px; -fx-text-fill: #cbd5e1;");
            relicsBox.getChildren().add(relicsLbl);
        }

        HBox buttonRow = new HBox(16);
        buttonRow.setAlignment(Pos.CENTER);
        buttonRow.setPadding(new Insets(10, 0, 0, 0));

        Button playAgainBtn = UIUtils.createCosmicButton("Play Again ➔", "#1e3a2f", "#13261f", "#9ece6a");
        playAgainBtn.setPrefWidth(180);
        playAgainBtn.setOnAction(_ -> {
            SoundManager.play(SoundManager.SoundEffect.CARD_PICK);
            onPlayAgain.run();
        });

        Button mainMenuBtn = UIUtils.createCosmicButton("Main Menu", "#1e293b", "#0f172a", "#7aa2f7");
        mainMenuBtn.setPrefWidth(160);
        mainMenuBtn.setOnAction(_ -> {
            SoundManager.play(SoundManager.SoundEffect.CARD_PICK);
            onMainMenu.run();
        });

        buttonRow.getChildren().addAll(playAgainBtn, mainMenuBtn);

        panel.getChildren().addAll(title, subtitle, statsRow);
        if (!player.getUniqueItems().isEmpty()) {
            panel.getChildren().add(relicsBox);
        }
        panel.getChildren().add(buttonRow);

        getChildren().add(panel);
        SoundManager.play(SoundManager.SoundEffect.VICTORY);
    }

    private Label createStatBadge(String label, String value, String colorHex) {
        Label badge = new Label(label + ": " + value);
        badge.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + colorHex + "; "
                + "-fx-background-color: rgba(12, 16, 28, 0.72); -fx-padding: 6 14; "
                + "-fx-background-radius: 10; -fx-border-color: " + colorHex + "55; -fx-border-radius: 10;");
        return badge;
    }
}