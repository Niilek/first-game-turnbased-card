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
import se.william.firstgameturnbasedcard.model.EncounterLogic;
import se.william.firstgameturnbasedcard.model.Player;

import java.util.ArrayList;
import java.util.List;

public class CardDraftScreen extends VBox {

    public CardDraftScreen(Player player, EncounterLogic encounter, int currentAct, int currentLevel,
                           boolean isStartingDraft, int draftPicksLeft, Runnable onComplete) {
        super(0);
        setAlignment(Pos.CENTER);
        setPadding(new Insets(30));

        String bgFile = isStartingDraft
                ? "bg_title.png"
                : switch (currentAct) {
            case 1 -> "bg_ocean.png";
            case 2 -> "bg_forest.png";
            case 3 -> "bg_temple.png";
            default -> "bg_space.png";
        };
        java.net.URL bgUrl = getClass().getResource("/images/backgrounds/" + bgFile);
        if (bgUrl != null) {
            setStyle("-fx-background-image: url('" + bgUrl.toExternalForm() + "'); "
                    + "-fx-background-size: cover; -fx-background-position: center;");
        } else {
            setStyle(UIUtils.getActBackgroundStyle(currentAct));
        }


        VBox draftPanel = new VBox(22);
        draftPanel.setAlignment(Pos.CENTER);
        draftPanel.setPadding(new Insets(28, 42, 32, 42));
        draftPanel.setMaxWidth(760);
        draftPanel.setStyle("-fx-background-color: rgba(13, 16, 28, 0.68); "
                + "-fx-border-color: rgba(125, 207, 255, 0.55); -fx-border-width: 1.5; "
                + "-fx-border-radius: 18; -fx-background-radius: 18;");
        draftPanel.setEffect(new DropShadow(20, Color.color(0, 0, 0, 0.8)));

        boolean isBoss = (!isStartingDraft && currentLevel % 4 == 0);
        boolean isElite = (!isStartingDraft && encounter != null && encounter.isEliteBattle());

        String headerText = isStartingDraft
                ? "Evolution Draft: Choose a card (" + draftPicksLeft + " picks left)"
                : (isBoss ? "Boss Defeated! Choose a High-Tier Evolution Card:"
                : (isElite ? "Elite Spoils! Claim the Elite Card or evolve your deck:"
                : "Battle Spoils: Choose 1 Card to add to your deck:"));

        Label header = new Label(headerText);
        header.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #e0af68;");
        header.setEffect(new DropShadow(10, Color.BLACK));

        HBox cardsBox = new HBox(24);
        cardsBox.setAlignment(Pos.CENTER);

        // Bestäm Tier utifrån var i spelet vi är
        CardType.CardTier rewardTier = CardType.CardTier.TIER_1;
        if (!isStartingDraft) {
            if (isBoss) {
                rewardTier = (currentAct == 1) ? CardType.CardTier.TIER_2 : CardType.CardTier.TIER_3;
            } else if (currentAct >= 3) {
                rewardTier = CardType.CardTier.TIER_2;
            }
        }

        List<CardType> options = new ArrayList<>();
        if (isElite) {
            // I Elite-fight är aktens unika fiendekort alltid med som alternativ 1 + 2 vanliga kort!
            options.add(encounter.getActEliteCard());
            options.addAll(player.getDeck().offerCardReward(2, rewardTier));
        } else {
            options.addAll(player.getDeck().offerCardReward(3, rewardTier));
        }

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

        String skipText = isStartingDraft ? "Skip Card" : "Skip Card (+5 Gold)";
        Button skipBtn = UIUtils.createStyledButton(skipText, "#565f89");
        skipBtn.setOnAction(e -> {
            if (!isStartingDraft) {
                SoundManager.play(SoundManager.SoundEffect.COIN);
                player.gainCredits(5);
            }
            onComplete.run();
        });

        draftPanel.getChildren().addAll(header, cardsBox, skipBtn);
        getChildren().add(draftPanel);
    }
}
