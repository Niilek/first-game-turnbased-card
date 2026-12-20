package se.william.firstgameturnbasedcard.ui;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.util.Duration;
import se.william.firstgameturnbasedcard.SoundManager;
import se.william.firstgameturnbasedcard.model.EncounterLogic;
import se.william.firstgameturnbasedcard.model.Player;

public class VictoryOverlay extends VBox {

    public VictoryOverlay(Player player, int earnedGold, int gainedDodge, Runnable onContinue) {
        this(player, null, earnedGold, gainedDodge, onContinue);
    }

    public VictoryOverlay(Player player, EncounterLogic encounter, int earnedGold, int gainedDodge, Runnable onContinue) {
        super(14);
        boolean isElite = (encounter != null && encounter.isEliteBattle());
        String accentHex = isElite ? "#bb9af7" : "#e0af68";

        setAlignment(Pos.CENTER);
        setPadding(new Insets(26, 36, 26, 36));
        setMaxSize(490, isElite ? 410 : 300);
        setStyle("-fx-background-color: rgba(14, 17, 29, 0.78); "
                + "-fx-border-color: " + accentHex + "cc; "
                + "-fx-border-width: 2.2; -fx-border-radius: 18; -fx-background-radius: 18;");
        setEffect(new DropShadow(26, Color.color(0, 0, 0, 0.88)));

        Label victoryTitle = new Label(isElite ? "★ ELITE VICTORY! ★" : "★ VICTORY! ★");
        victoryTitle.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: " + accentHex + "; -fx-letter-spacing: 1px;");
        victoryTitle.setEffect(new DropShadow(12, Color.web(accentHex, 0.55)));

        Label goldLabel = new Label("Gold Earned: +0 Gold");
        goldLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #fde047; "
                + "-fx-background-color: rgba(10, 12, 22, 0.65); -fx-padding: 6 16; "
                + "-fx-background-radius: 10; -fx-border-color: #e0af6855; -fx-border-radius: 10;");

        HBox statsPillRow = new HBox(12);
        statsPillRow.setAlignment(Pos.CENTER);

        Label dodgeLabel = new Label("» Dodge: +" + gainedDodge + "% (" + player.getCurrentDodge() + "%)");
        dodgeLabel.setStyle("-fx-font-size: 12.5px; -fx-font-weight: bold; -fx-text-fill: #7dcfff; "
                + "-fx-background-color: rgba(10, 12, 22, 0.60); -fx-padding: 5 12; "
                + "-fx-background-radius: 8; -fx-border-color: #7dcfff44; -fx-border-radius: 8;");

        Label hpLabel = new Label("❤ HP: " + player.getHp() + " / " + player.getMaxHealth());
        hpLabel.setStyle("-fx-font-size: 12.5px; -fx-font-weight: bold; -fx-text-fill: #9ece6a; "
                + "-fx-background-color: rgba(10, 12, 22, 0.60); -fx-padding: 5 12; "
                + "-fx-background-radius: 8; -fx-border-color: #9ece6a44; -fx-border-radius: 8;");

        statsPillRow.getChildren().addAll(dodgeLabel, hpLabel);
        getChildren().addAll(victoryTitle, goldLabel, statsPillRow);

        if (isElite) {
            Label chooseLbl = new Label("Choose Your Elite Stat Boost:");
            chooseLbl.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #e2e8f0; -fx-padding: 4 0 0 0;");

            Button hpBtn = UIUtils.createCosmicButton("❤ Permanent +5 Max HP", "#1e3a2f", "#13261f", "#9ece6a");
            hpBtn.setMaxWidth(Double.MAX_VALUE);
            hpBtn.setOnAction(e -> {
                SoundManager.play(SoundManager.SoundEffect.HEAL);
                player.increaseMaxHealth(5);
                onContinue.run();
            });

            Button armorBtn = UIUtils.createCosmicButton("⛨ Permanent +1 Base Armor", "#1e2d47", "#131c2e", "#7dcfff");
            armorBtn.setMaxWidth(Double.MAX_VALUE);
            armorBtn.setOnAction(e -> {
                SoundManager.play(SoundManager.SoundEffect.BLOCK);
                player.increaseBaseArmor(1);
                onContinue.run();
            });

            getChildren().addAll(chooseLbl, hpBtn, armorBtn);
        } else {
            Button continueBtn = UIUtils.createCosmicButton("Continue ➔", "#1e3a2f", "#13261f", "#9ece6a");
            continueBtn.setPrefWidth(190);
            continueBtn.setOnAction(e -> onContinue.run());
            getChildren().add(continueBtn);
        }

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