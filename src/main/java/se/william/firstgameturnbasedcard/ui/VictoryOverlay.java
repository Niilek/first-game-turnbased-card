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
import se.william.firstgameturnbasedcard.model.CardType;
import se.william.firstgameturnbasedcard.model.EncounterLogic;
import se.william.firstgameturnbasedcard.model.Player;

public class VictoryOverlay extends VBox {

    public VictoryOverlay(Player player, int earnedGold, int gainedDodge, Runnable onContinue) {
        this(player, null, earnedGold, gainedDodge, onContinue);
    }

    public VictoryOverlay(Player player, EncounterLogic encounter, int earnedGold, int gainedDodge, Runnable onContinue) {
        super(12);
        boolean isElite = (encounter != null && encounter.isEliteBattle());

        setAlignment(Pos.CENTER);
        setPadding(new Insets(24, 36, 24, 36));
        setMaxSize(480, isElite ? 420 : 290);
        setStyle("-fx-background-color: rgba(22, 22, 30, 0.96); -fx-border-color: " + (isElite ? "#bb9af7" : "#e0af68") + "; "
                + "-fx-border-width: 3; -fx-border-radius: 16; -fx-background-radius: 16;");
        setEffect(new DropShadow(20, Color.BLACK));

        Label victoryTitle = new Label(isElite ? "★ ELITE VICTORY! ★" : "★ VICTORY! ★");
        victoryTitle.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: " + (isElite ? "#bb9af7" : "#e0af68") + ";");

        Label goldLabel = new Label("Gold Earned: +0 Gold");
        goldLabel.setStyle("-fx-font-size: 17px; -fx-font-weight: bold; -fx-text-fill: #e0af68;");

        Label dodgeLabel = new Label("Dodge Gained: +" + gainedDodge + "% (Current: " + player.getCurrentDodge() + "%)");
        dodgeLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #7dcfff;");

        Label hpLabel = new Label("Remaining HP: " + player.getHp() + " / " + player.getMaxHealth());
        hpLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #9ece6a;");

        getChildren().addAll(victoryTitle, goldLabel, dodgeLabel, hpLabel);

        if (isElite) {
            Label chooseLbl = new Label("Choose Your Elite Reward:");
            chooseLbl.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #ffffff; -fx-padding: 6 0 2 0;");

            CardType eliteCard = encounter.getActEliteCard();
            Button cardBtn = UIUtils.createStyledButton("🃏 Claim Card: " + eliteCard.getCardName() + " (" + eliteCard.getEnergyCost() + " Energy)", "#ff9e64");
            cardBtn.setMaxWidth(Double.MAX_VALUE);
            cardBtn.setOnAction(e -> {
                SoundManager.play(SoundManager.SoundEffect.CARD_PICK);
                player.getDeck().addCard(eliteCard);
                onContinue.run();
            });

            Button hpBtn = UIUtils.createStyledButton("❤ Permanent +5 Max HP", "#9ece6a");
            hpBtn.setMaxWidth(Double.MAX_VALUE);
            hpBtn.setOnAction(e -> {
                SoundManager.play(SoundManager.SoundEffect.HEAL);
                player.increaseMaxHealth(5);
                onContinue.run();
            });

            Button armorBtn = UIUtils.createStyledButton("⛨ Permanent +1 Base Armor", "#7dcfff");
            armorBtn.setMaxWidth(Double.MAX_VALUE);
            armorBtn.setOnAction(e -> {
                SoundManager.play(SoundManager.SoundEffect.BLOCK);
                player.increaseBaseArmor(1);
                onContinue.run();
            });

            getChildren().addAll(chooseLbl, cardBtn, hpBtn, armorBtn);
        } else {
            Button continueBtn = UIUtils.createStyledButton("Continue ->", "#9ece6a");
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
