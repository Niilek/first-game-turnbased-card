package se.william.firstgameturnbasedcard.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import se.william.firstgameturnbasedcard.SoundManager;
import se.william.firstgameturnbasedcard.model.Player;

import java.util.function.BiConsumer;

public class RestScreen extends VBox {

    public RestScreen(Player player, int currentAct,
                      BiConsumer<Integer, Runnable> onOpenRemoveCardDialog,
                      Runnable onContinue) {
        super(0);
        setAlignment(Pos.CENTER);
        setPadding(new Insets(30));
        setStyle(UIUtils.getBackgroundImageStyle("/images/backgrounds/bg_rest.jpg", currentAct));

        SoundManager.play(SoundManager.SoundEffect.REST_CAMPFIRE);

        VBox restPanel = new VBox(18);
        restPanel.setAlignment(Pos.CENTER);
        restPanel.setPadding(new Insets(28, 42, 32, 42));
        restPanel.setMaxWidth(540);
        restPanel.setStyle("-fx-background-color: rgba(13, 16, 28, 0.78); "
                + "-fx-border-color: rgba(158, 206, 106, 0.65); -fx-border-width: 1.8; "
                + "-fx-border-radius: 18; -fx-background-radius: 18;");
        restPanel.setEffect(new DropShadow(20, Color.color(0, 0, 0, 0.85)));

        HBox coinRow = new HBox(UIUtils.createCoinBadge(player.getCredits()));
        coinRow.setAlignment(Pos.CENTER);

        Label title = new Label("Rested! Recovered up to 10 HP.");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #9ece6a;");

        Button burnBtn = UIUtils.createStyledButton("🔥 Burn a Card from Deck (10 Credits)", "#e0af68");
        burnBtn.setDisable(player.getCredits() < 10);
        burnBtn.setOnAction(e -> onOpenRemoveCardDialog.accept(10, onContinue));

        Button continueBtn = UIUtils.createStyledButton("Continue Journey ->", "#7aa2f7");
        continueBtn.setOnAction(e -> onContinue.run());

        restPanel.getChildren().addAll(title, coinRow, burnBtn, continueBtn);
        getChildren().add(restPanel);
    }
}
