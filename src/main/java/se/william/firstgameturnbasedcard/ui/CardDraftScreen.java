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
import se.william.firstgameturnbasedcard.model.CardType;
import se.william.firstgameturnbasedcard.model.Player;

import java.net.URL;
import java.util.List;

public class CardDraftScreen extends VBox {

    public CardDraftScreen(Player player, int currentAct, int currentLevel, boolean isStartingDraft, int draftPicksLeft, Runnable onComplete) {
        super(0);
        setAlignment(Pos.CENTER);
        setPadding(new Insets(30));

        // Använd startskärmens bakgrund under startdraften, annars aktens bakgrund
        URL titleBgUrl = isStartingDraft ? getClass().getResource("/images/backgrounds/title_bg.png") : null;
        if (titleBgUrl != null) {
            setStyle("-fx-background-image: url('" + titleBgUrl.toExternalForm() + "'); "
                    + "-fx-background-size: cover; -fx-background-position: center;");
        } else {
            setStyle(UIUtils.getActBackgroundStyle(currentAct));
        }

        // Halvtransparent panel som ramar in kortvalet snyggt mot bakgrunden
        VBox draftPanel = new VBox(22);
        draftPanel.setAlignment(Pos.CENTER);
        draftPanel.setPadding(new Insets(28, 42, 32, 42));
        draftPanel.setMaxWidth(760);
        draftPanel.setStyle("-fx-background-color: rgba(13, 16, 28, 0.62); "
                + "-fx-border-color: rgba(125, 207, 255, 0.55); -fx-border-width: 1.5; "
                + "-fx-border-radius: 18; -fx-background-radius: 18;");
        draftPanel.setEffect(new DropShadow(20, Color.color(0, 0, 0, 0.8)));

        String headerText = isStartingDraft
                ? "Evolution Draft: Choose a card (" + draftPicksLeft + " picks left)"
                : "Boss Defeated! Choose an Evolution Card:";

        Label header = new Label(headerText);
        header.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #e0af68;");
        header.setEffect(new DropShadow(10, Color.BLACK));

        HBox cardsBox = new HBox(24);
        cardsBox.setAlignment(Pos.CENTER);

        // Skala kortbelöningen efter nivå (Tier 3 i sena akter, Tier 2 i mitten, Tier 1 tidigt)
        CardType.CardTier rewardTier = CardType.CardTier.TIER_1;
        if (!isStartingDraft) {
            if (currentLevel >= 12) rewardTier = CardType.CardTier.TIER_3;
            else if (currentLevel >= 8) rewardTier = CardType.CardTier.TIER_2;
        }

        List<CardType> options = player.getDeck().offerCardReward(3, rewardTier);
        if (options.isEmpty()) {
            options = player.getDeck().offerCardReward(3, CardType.CardTier.TIER_1);
        }
        for (CardType card : options) {
            CardView cardVisual = new CardView(card, true);
            cardVisual.setOnMouseEntered(e -> {
                SoundManager.play(SoundManager.SoundEffect.CARD_HOVER);

                cardVisual.setScaleX(1.06);
                cardVisual.setScaleY(1.06);
            });
            cardVisual.setOnMouseExited(e -> {
                cardVisual.setScaleX(1.0);
                cardVisual.setScaleY(1.0);
            });
            cardVisual.setOnMouseClicked(e -> {
                SoundManager.play(SoundManager.SoundEffect.CARD_PICK);

                player.getDeck().addCard(card);
                onComplete.run();
            });
            cardsBox.getChildren().add(cardVisual);
        }

        Button skipBtn = UIUtils.createStyledButton("Skip Card", "#565f89");
        skipBtn.setOnAction(e -> onComplete.run());

        draftPanel.getChildren().addAll(header, cardsBox, skipBtn);
        getChildren().add(draftPanel);
    }
}
