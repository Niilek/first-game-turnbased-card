package se.william.firstgameturnbasedcard.ui;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import se.william.firstgameturnbasedcard.model.MetaProgression;

public class GameOverScreen extends VBox {

    public GameOverScreen(String playerName, int levelReached, Runnable onRestart) {
        super(18);
        setAlignment(Pos.CENTER);
        setStyle("-fx-background-color: #16161e;");

        Label title = new Label("EXTINCTION — YOU DIED!");
        title.setStyle("-fx-font-size: 36px; -fx-font-weight: bold; -fx-text-fill: #f7768e;");

        Label stats = new Label("Hero: " + playerName + " | Level Reached: " + levelReached);
        stats.setStyle("-fx-font-size: 18px; -fx-text-fill: #c0caf5;");

        Label shardsLbl = new Label();
        shardsLbl.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #bb9af7;");
        Runnable updateShards = () -> shardsLbl.setText(
                "◈ Total Astral Shards: " + MetaProgression.getInstance().getAstralShards()
        );
        updateShards.run();

        HBox buttons = new HBox(16);
        buttons.setAlignment(Pos.CENTER);

        Button metaBtn = UIUtils.createStyledButton("✦ Astral Upgrades", "#bb9af7");
        metaBtn.setOnAction(_ -> MetaUpgradeDialog.show(updateShards));

        Button restartBtn = UIUtils.createStyledButton("Evolve Again", "#9ece6a");
        restartBtn.setOnAction(_ -> onRestart.run());

        buttons.getChildren().addAll(metaBtn, restartBtn);
        getChildren().addAll(title, stats, shardsLbl, buttons);
    }
}
