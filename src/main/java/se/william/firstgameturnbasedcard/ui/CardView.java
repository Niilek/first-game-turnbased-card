package se.william.firstgameturnbasedcard.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import se.william.firstgameturnbasedcard.model.CardType;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class CardView extends VBox {

    public CardView(CardType card, boolean affordable) {
        super(6);
        setAlignment(Pos.TOP_CENTER);
        setPadding(new Insets(10));
        setPrefSize(128, 175);

        String catColor = switch (card.getCategory()) {
            case ATTACK -> "#f7768e";                   // Coral-red
            case BLOCK -> "#7aa2f7";                    // Blue
            case COMBO -> "#bb9af7";                    // Purple
            case POISON -> "#9ece6a";                   // Cyan
            case UTILITY, UTILITY_TARGET -> "#e0af68";  // Yellow
        };

        String opacity = affordable ? "1.0" : "0.55";

        setStyle("-fx-background-color: #1f2335; -fx-border-color: " + catColor + "; -fx-border-width: 2.5; -fx-border-radius: 10; -fx-background-radius: 10; -fx-cursor: hand; -fx-opacity: " + opacity + ";");
        setEffect(new DropShadow(10, Color.BLACK));

        HBox topRow = new HBox();
        topRow.setAlignment(Pos.CENTER_LEFT);
        StackPane energyOrb = new StackPane();
        Circle orb = new Circle(13, Color.web("#e0af68"));
        Label costLbl = new Label(String.valueOf(card.getEnergyCost()));
        costLbl.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #1a1b26;");
        energyOrb.getChildren().addAll(orb, costLbl);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label catLbl = new Label(card.getCategory().name());
        catLbl.setStyle("-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: " + catColor + ";");
        topRow.getChildren().addAll(energyOrb, spacer, catLbl);

        Label nameLbl = new Label(card.getCardName());
        nameLbl.setWrapText(true);
        nameLbl.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: white; -fx-text-alignment: center;");

        StackPane artFrame = new StackPane();
        artFrame.setPrefSize(124, 62);
        artFrame.setStyle("-fx-background-color: #16161e; -fx-border-color: " + catColor + "55; -fx-border-radius: 6; -fx-background-radius: 6;");
        Node cardArt = loadCardArt(card);
        artFrame.getChildren().add(cardArt);

        Label descLbl = new Label(buildCardEffectText(card));
        descLbl.setWrapText(true);
        descLbl.setStyle("-fx-font-size: 12px; -fx-text-fill: #c0caf5; -fx-text-alignment: center;");

        getChildren().addAll(topRow, nameLbl, artFrame, descLbl);
    }

    private Node loadCardArt(CardType card) {
        String cleanName = card.name().toLowerCase();
        ImageView img = UIUtils.loadImageView("/images/cards/" + cleanName + ".png", 120, 62);
        if (img != null) return img;

        String symbol = switch (card.getCategory()) {
            case ATTACK -> "⚔";
            case BLOCK -> "⛨";
            case COMBO -> "✦";
            case POISON -> "☠";
            case UTILITY, UTILITY_TARGET -> "⚡";
        };
        String glowHex = switch (card.getCategory()) {
            case ATTACK -> "#f7768e";
            case BLOCK -> "#7aa2f7";
            case COMBO -> "#bb9af7";
            case POISON -> "#9ece6a";
            case UTILITY, UTILITY_TARGET -> "#e0af68";
        };
        Label lbl = new Label(symbol);
        lbl.setStyle("-fx-font-size: 32px; -fx-text-fill: " + glowHex + ";");
        lbl.setEffect(new DropShadow(10, Color.web(glowHex, 0.7)));
        return lbl;
    }

    public static String buildCardEffectText(CardType card) {
        if (!card.getDescription().isEmpty()) {
            return card.getDescription();
        }
        List<String> parts = new ArrayList<>();
        if (card.getCategory() == CardType.CardCategory.POISON) {
            parts.add("Apply " + card.getDamage() + " Poison");
        } else if (card.getDamage() > 0) {
            parts.add("Deal " + card.getDamage() + " Damage");
        }
        if (card.getBlock() > 0) {
            parts.add("Gain " + card.getBlock() + " Block");
        }
        return String.join("\n", parts);
    }
}

