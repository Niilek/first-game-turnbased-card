package se.william.firstgameturnbasedcard.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import se.william.firstgameturnbasedcard.model.Player;

public class DodgeCashInScreen extends VBox {

    public DodgeCashInScreen(Player player, int currentAct, int earnedCredits, int gainedDodge, Runnable nextStep) {
        super(15);
        setAlignment(Pos.CENTER);
        setPadding(new Insets(30));
        setStyle(UIUtils.getActBackgroundStyle(currentAct));

        Label title = new Label("Victory! +" + earnedCredits + " Credits | +" + gainedDodge + "% Dodge");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #9ece6a;");
        Label sub = new Label("Current Dodge: " + player.getCurrentDodge() + "% — Trade Dodge for permanent evolution?");
        sub.setStyle("-fx-font-size: 16px; -fx-text-fill: #c0caf5;");

        getChildren().addAll(title, sub);

        int dodge = player.getCurrentDodge();
        if (dodge >= 15 && player.getBaseDodge() < 15) {
            Button b1 = UIUtils.createStyledButton("Spend 15% Dodge -> +5% Base Dodge (Now: " + player.getBaseDodge() + "%)", "#7aa2f7");
            b1.setPrefWidth(480);
            b1.setOnAction(e -> {
                player.cashInDodge(15);
                player.increaseBaseDodge(5);
                nextStep.run();
            });
            getChildren().add(b1);
        }
        if (dodge >= 20) {
            Button b2 = UIUtils.createStyledButton("Spend 20% Dodge -> +5% Max Dodge Cap (Now: " + player.getMaxDodge() + "%)", "#7aa2f7");
            b2.setPrefWidth(480);
            b2.setOnAction(e -> {
                player.cashInDodge(20);
                player.increaseMaxDodge(5);
                nextStep.run();
            });
            getChildren().add(b2);
        }
        if (dodge >= 25 && !player.isHasDodgeBoost()) {
            Button b3 = UIUtils.createStyledButton("Spend 25% Dodge -> Unlock 2x Dodge Boost (1/battle)", "#bb9af7");
            b3.setPrefWidth(480);
            b3.setOnAction(e -> {
                player.cashInDodge(25);
                player.learnDodgeBoost();
                nextStep.run();
            });
            getChildren().add(b3);
        }
        if (dodge >= 25 && player.canUpgradeEnergyWithDodge()) {
            Button b4 = UIUtils.createStyledButton("Spend 25% Dodge -> +1 Base Energy (Now: " + player.getBaseEnergy() + "/" + player.getMaxEnergy() + ")", "#e0af68");
            b4.setPrefWidth(480);
            b4.setOnAction(e -> {
                player.cashInDodge(25);
                player.increaseBaseEnergy(1);
                player.incrementDodgeEnergyUpgrades();
                nextStep.run();
            });
            getChildren().add(b4);
        }

        Button keepBtn = UIUtils.createStyledButton("Keep Dodge & Move On", "#565f89");
        keepBtn.setOnAction(e -> nextStep.run());
        getChildren().add(keepBtn);
    }
}
