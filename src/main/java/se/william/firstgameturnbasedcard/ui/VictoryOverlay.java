package se.william.firstgameturnbasedcard.ui;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.util.Duration;
import se.william.firstgameturnbasedcard.SoundManager;
import se.william.firstgameturnbasedcard.model.Player;

public class VictoryOverlay extends VBox {

    public VictoryOverlay(Player player, int earnedGold, int gainedDodge, Runnable onContinue) {
        super(14);
        setAlignment(Pos.CENTER);
        setPadding(new Insets(26, 40, 26, 40));
        setMaxSize(440, 290);
        setStyle("-fx-background-color: rgba(22, 22, 30, 0.94); -fx-border-color: #e0af68; "
                + "-fx-border-width: 3; -fx-border-radius: 16; -fx-background-radius: 16;");
        setEffect(new DropShadow(20, Color.BLACK));

        Label victoryTitle = new Label("★ VICTORY! ★");
        victoryTitle.setStyle("-fx-font-size: 30px; -fx-font-weight: bold; -fx-text-fill: #e0af68;");

        Label goldLabel = new Label("Gold Earned: +0 Gold");
        goldLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #e0af68;");

        Label dodgeLabel = new Label("Dodge Gained: +" + gainedDodge + "% (Current: " + player.getCurrentDodge() + "%)");
        dodgeLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #7dcfff;");

        Label hpLabel = new Label("Remaining HP: " + player.getHp() + " / " + player.getMaxHealth());
        hpLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #9ece6a;");

        Button continueBtn = UIUtils.createStyledButton("Continue ->", "#9ece6a");
        continueBtn.setOnAction(e -> onContinue.run());

        getChildren().addAll(victoryTitle, goldLabel, dodgeLabel, hpLabel, continueBtn);
        playGoldCountAnimation(goldLabel, earnedGold, player.getCredits());
    }

    private void playGoldCountAnimation(Label goldLabel, int earnedGold, int totalGold) {
        Timeline goldCounter = new Timeline();
        int steps = Math.max(1, earnedGold);
        for (int i = 1; i <= steps; i++) {
            final int val = i;
            goldCounter.getKeyFrames().add(new KeyFrame(
                    Duration.millis((700.0 / steps) * i),
                    ev -> {
                        goldLabel.setText("Gold Earned: +" + val + " Gold (Total: " + totalGold + "g)");
                        if (val % 3 == 0 || val == steps) {
                            SoundManager.play(SoundManager.SoundEffect.COIN);
                        }
                    }
            ));
        }
        goldCounter.play();
    }
}
