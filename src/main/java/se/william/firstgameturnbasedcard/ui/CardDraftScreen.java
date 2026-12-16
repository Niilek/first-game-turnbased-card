package se.william.firstgameturnbasedcard.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import se.william.firstgameturnbasedcard.model.CardType;
import se.william.firstgameturnbasedcard.model.Player;

import java.util.List;

public class CardDraftScreen extends VBox {

    public CardDraftScreen(Player player, int currentAct, int currentLevel, boolean isStartingDraft, int draftPicksLeft, Runnable onComplete) {
        super(24);
        setAlignment(Pos.CENTER);
        setPadding(new Insets(30));
        setStyle(UIUtils.getActBackgroundStyle(currentAct));

        String headerText = isStartingDraft
                ? "Evolution Draft: Choose a card (" + draftPicksLeft + " picks left)"
                : "Boss Defeated! Choose an Evolution Card:";

        Label header = new Label(headerText);
        header.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #e0af68;");
        header.setEffect(new DropShadow(10, Color.BLACK));

        HBox cardsBox = new HBox(24);
        cardsBox.setAlignment(Pos.CENTER);

        CardType.CardTier rewardTier = (!isStartingDraft && currentLevel >= 8)
                ? CardType.CardTier.TIER_2
                : CardType.CardTier.TIER_1;

        List<CardType> options = player.getDeck().offerCardReward(3, rewardTier);
        if (options.isEmpty()) {
            options = player.getDeck().offerCardReward(3, CardType.CardTier.TIER_1);
        }

        for (CardType card : options) {
            VBox cardVisual = new CardView(card, true);
            cardVisual.setOnMouseEntered(e -> {
                cardVisual.setScaleX(1.06);
                cardVisual.setScaleY(1.06);
            });
            cardVisual.setOnMouseExited(e -> {
                cardVisual.setScaleX(1.0);
                cardVisual.setScaleY(1.0);
            });
            cardVisual.setOnMouseClicked(e -> {
                player.getDeck().addCard(card);
                onComplete.run();
            });
            cardsBox.getChildren().add(cardVisual);
        }

        Button skipBtn = UIUtils.createStyledButton("Skip Card", "#565f89");
        skipBtn.setOnAction(e -> onComplete.run());

        getChildren().addAll(header, cardsBox, skipBtn);
    }
}
