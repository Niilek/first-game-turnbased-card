package se.william.firstgameturnbasedcard.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import se.william.firstgameturnbasedcard.SoundManager;
import se.william.firstgameturnbasedcard.model.GameBalance;
import se.william.firstgameturnbasedcard.model.Player;

import java.util.function.BiConsumer;

public class RestScreen extends VBox {

    private static final String FONT_STACK = "'Segoe UI', 'Inter', 'Helvetica Neue', Arial, sans-serif";

    public RestScreen(Player player, int currentAct,
                      BiConsumer<Integer, Runnable> onOpenRemoveCardDialog,
                      Runnable onContinue) {
        super(0);
        setAlignment(Pos.CENTER);
        setPadding(new Insets(30));
        setStyle(UIUtils.getBackgroundImageStyle("/images/backgrounds/bg_rest.jpg", currentAct)
                + " -fx-font-family: " + FONT_STACK + ";");

        SoundManager.play(SoundManager.SoundEffect.REST_CAMPFIRE);

        VBox restPanel = new VBox(18);
        restPanel.setAlignment(Pos.CENTER);
        restPanel.setPadding(new Insets(28, 42, 32, 42));
        restPanel.setMaxWidth(540);
        restPanel.setStyle(UIUtils.getTranslucentPanelCss("rgba(158, 206, 106, 0.65)", 1.8, 18));

        restPanel.setEffect(new DropShadow(20, Color.color(0, 0, 0, 0.85)));

        StackPane heartMedallion = new StackPane();
        heartMedallion.setPrefSize(68, 68);
        heartMedallion.setMaxSize(68, 68);
        heartMedallion.setStyle("-fx-background-color: radial-gradient(center 50% 45%, radius 65%, rgba(158, 206, 106, 0.25), #111422); "
                + "-fx-border-color: #9ece6a; -fx-border-width: 2.0; -fx-border-radius: 34; -fx-background-radius: 34;");
        ImageView heartIv = UIUtils.loadImageView("/images/icons/icon_heart.png", 38, 38);
        if (heartIv != null) {
            heartMedallion.getChildren().add(heartIv);
        }

        int healPct = (int) Math.round(GameBalance.REST_HEAL_PERCENT * 100);
        Label title = new Label("Rested! Recovered " + healPct + "% of Max HP.");
        title.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #9ece6a;");

        Label hpSummary = new Label("Current Health: " + player.getHp() + " / " + player.getMaxHealth() + " HP");
        hpSummary.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 14px; -fx-text-fill: #cbd5e1;");

        int burnCost = GameBalance.REST_BURN_CARD_COST;
        String burnLabel = (burnCost == 0)
                ? "🔥 Burn 1 Card from Deck (Free)"
                : "🔥 Burn a Card from Deck (" + burnCost + " Gold)";
        Button burnBtn = UIUtils.createStyledButton(burnLabel, "#e0af68");
        burnBtn.setDisable(player.getGold() < burnCost || player.getDeck().getPlayerDeck().size() <= 1);
        burnBtn.setOnAction(_ -> onOpenRemoveCardDialog.accept(burnCost, onContinue));

        Button continueBtn = UIUtils.createStyledButton("Continue Journey ->", "#7aa2f7");
        continueBtn.setOnAction(_ -> onContinue.run());

        restPanel.getChildren().addAll(heartMedallion, title, hpSummary, burnBtn, continueBtn);
        getChildren().add(restPanel);
    }
}
