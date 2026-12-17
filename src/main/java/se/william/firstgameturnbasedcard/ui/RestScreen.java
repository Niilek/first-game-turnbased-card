package se.william.firstgameturnbasedcard.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import se.william.firstgameturnbasedcard.SoundManager;
import se.william.firstgameturnbasedcard.model.Player;

import java.util.function.BiConsumer;

public class RestScreen extends VBox {

    public RestScreen(Player player, int currentAct,
                      BiConsumer<Integer, Runnable> onOpenRemoveCardDialog,
                      Runnable onContinue) {
        super(20);
        setAlignment(Pos.CENTER);
        setPadding(new Insets(30));
        setStyle("-fx-background-image: url('/images/backgrounds/rest.png'); -fx-background-size: cover; -fx-background-position: center;");


        SoundManager.play(SoundManager.SoundEffect.HEAL);

        HBox coinRow = new HBox(UIUtils.createCoinBadge(player.getCredits()));
        coinRow.setAlignment(Pos.CENTER);

        Label title = new Label("Rested! Recovered up to 10 HP.");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #9ece6a;");

        Button burnBtn = UIUtils.createStyledButton("Burn a Card from Deck (10 Credits)", "#e0af68");
        burnBtn.setDisable(player.getCredits() < 10);
        burnBtn.setOnAction(e -> onOpenRemoveCardDialog.accept(10, onContinue));

        Button continueBtn = UIUtils.createStyledButton("Continue Journey", "#7aa2f7");
        continueBtn.setOnAction(e -> onContinue.run());

        getChildren().addAll(title, coinRow, burnBtn, continueBtn);
    }
}
