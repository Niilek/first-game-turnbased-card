package se.william.firstgameturnbasedcard.ui;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public class GameOverScreen extends VBox {

    public GameOverScreen(String playerName, int levelReached, Runnable onRestart) {
        super(20);
        setAlignment(Pos.CENTER);
        setStyle("-fx-background-color: #16161e;");

        Label title = new Label("EXTINCTION — YOU DIED!");
        title.setStyle("-fx-font-size: 36px; -fx-font-weight: bold; -fx-text-fill: #f7768e;");

        Label stats = new Label("Hero: " + playerName + " | Level Reached: " + levelReached);
        stats.setStyle("-fx-font-size: 18px; -fx-text-fill: #c0caf5;");

        Button restartBtn = UIUtils.createStyledButton("Evolve Again", "#9ece6a");
        restartBtn.setOnAction(e -> onRestart.run());

        getChildren().addAll(title, stats, restartBtn);
    }
}
