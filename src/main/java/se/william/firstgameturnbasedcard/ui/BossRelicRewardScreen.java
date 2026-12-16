package se.william.firstgameturnbasedcard.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import se.william.firstgameturnbasedcard.model.Player;

public class BossRelicRewardScreen extends VBox {

    public BossRelicRewardScreen(Player player, int currentAct, Runnable onRewardChosen) {
        super(18);
        setAlignment(Pos.CENTER);
        setPadding(new Insets(30));
        setStyle(UIUtils.getActBackgroundStyle(currentAct));

        Label title = new Label("★ Act " + currentAct + " Boss Evolution Reward ★");
        title.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: #e0af68;");

        Label sub = new Label("Choose one permanent evolution bonus before entering the next Act:");
        sub.setStyle("-fx-font-size: 16px; -fx-text-fill: #c0caf5;");

        getChildren().addAll(title, sub);

        if (player.getBaseEnergy() < player.getMaxEnergy()) {
            Button energyBtn = UIUtils.createStyledButton("⚡ +1 Permanent Base Energy (Now: " + player.getBaseEnergy() + "/" + player.getMaxEnergy() + ")", "#e0af68");
            energyBtn.setPrefWidth(430);
            energyBtn.setOnAction(e -> {
                player.increaseBaseEnergy(1);
                onRewardChosen.run();
            });
            getChildren().add(energyBtn);
        }

        if (player.getBaseArmor() < player.getMaxArmor()) {
            Button armorBtn = UIUtils.createStyledButton("🛡️ +1 Permanent Base Armor (Now: " + player.getBaseArmor() + ")", "#7dcfff");
            armorBtn.setPrefWidth(430);
            armorBtn.setOnAction(e -> {
                player.increaseBaseArmor(1);
                onRewardChosen.run();
            });
            getChildren().add(armorBtn);
        }

        Button healBtn = UIUtils.createStyledButton("❤️ Full Heal (" + player.getHp() + " -> " + player.getMaxHealth() + " HP) & +15 Credits", "#9ece6a");
        healBtn.setPrefWidth(430);
        healBtn.setOnAction(e -> {
            player.restoreHealth(player.getMaxHealth());
            player.gainCredits(15);
            onRewardChosen.run();
        });
        getChildren().add(healBtn);
    }
}
