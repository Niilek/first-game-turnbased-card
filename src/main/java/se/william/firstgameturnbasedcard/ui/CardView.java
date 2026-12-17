package se.william.firstgameturnbasedcard.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import se.william.firstgameturnbasedcard.model.CardType;

import java.util.ArrayList;
import java.util.List;

public class CardView extends StackPane {

    private static final double CARD_W = 128;
    private static final double CARD_H = 178;

    public CardView(CardType card, boolean affordable) {
        setPrefSize(CARD_W, CARD_H);
        setMinSize(CARD_W, CARD_H);
        setMaxSize(CARD_W, CARD_H);

        String catColor = switch (card.getCategory()) {
            case ATTACK -> "#f7768e";                   // Coral-red
            case BLOCK -> "#7aa2f7";                    // Blue
            case COMBO -> "#bb9af7";                    // Purple
            case POISON -> "#9ece6a";                   // Green
            case UTILITY, UTILITY_TARGET -> "#e0af68";  // Gold
        };

        String opacity = affordable ? "1.0" : "0.55";
        setStyle("-fx-background-color: #16161e; -fx-border-color: " + catColor + "; -fx-border-width: 2.5; -fx-border-radius: 10; -fx-background-radius: 10; -fx-cursor: hand; -fx-opacity: " + opacity + ";");
        setEffect(new DropShadow(10, Color.BLACK));

        // 1. BAKGRUNDSBILD ÖVER HELA KORTETS YTA (PROPORTIONERLIG CENTER-CROP)
        ImageView fullArt = loadFullCardArt(card, CARD_W - 4, CARD_H - 4);
        if (fullArt != null) {
            getChildren().add(fullArt);
        }

        // Vinjett över bilden så text och ikoner alltid har hög kontrast
        Region vignette = new Region();
        vignette.setPrefSize(CARD_W - 4, CARD_H - 4);
        vignette.setStyle("-fx-background-color: linear-gradient(to bottom, rgba(16,18,28,0.75) 0%, rgba(16,18,28,0.08) 45%, rgba(16,18,28,0.82) 100%); -fx-background-radius: 8;");
        getChildren().add(vignette);

        // 2. INNEHÅLLSLAGER
        VBox content = new VBox(5);
        content.setAlignment(Pos.TOP_CENTER);
        content.setPadding(new Insets(6, 7, 7, 7));

        // Topprad: Tydligare Energy-kula + Kategoribadge
        HBox topRow = new HBox(4);
        topRow.setAlignment(Pos.CENTER_LEFT);

        StackPane energyOrb = new StackPane();
        Circle orb = new Circle(13.5, Color.web("#e0af68"));
        orb.setStroke(Color.web("#fff3b0"));
        orb.setStrokeWidth(1.5);
        orb.setEffect(new DropShadow(6, Color.BLACK));
        Label costLbl = new Label(String.valueOf(card.getEnergyCost()));
        costLbl.setStyle("-fx-font-size: 13.5px; -fx-font-weight: bold; -fx-text-fill: #16161e;");
        energyOrb.getChildren().addAll(orb, costLbl);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        String catText = card.getCategory() == CardType.CardCategory.UTILITY_TARGET ? "TARGET" : card.getCategory().name();
        Label catLbl = new Label(catText);
        catLbl.setStyle("-fx-font-size: 8.5px; -fx-font-weight: bold; -fx-text-fill: " + catColor + "; -fx-background-color: rgba(16,18,28,0.85); -fx-padding: 2 5; -fx-background-radius: 5; -fx-border-color: " + catColor + "66; -fx-border-radius: 5;");
        topRow.getChildren().addAll(energyOrb, spacer, catLbl);

        // Kortnamn på stilren banner med tydlig läsbarhet
        Label nameLbl = new Label(card.getCardName());
        nameLbl.setWrapText(true);
        nameLbl.setMaxWidth(Double.MAX_VALUE);
        nameLbl.setAlignment(Pos.CENTER);
        nameLbl.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #f8fafc; -fx-text-alignment: center; -fx-background-color: rgba(16,18,28,0.84); -fx-padding: 3 5; -fx-background-radius: 6; -fx-border-color: rgba(255,255,255,0.12); -fx-border-radius: 6;");
        nameLbl.setEffect(new DropShadow(4, Color.BLACK));

        Region middlePush = new Region();
        VBox.setVgrow(middlePush, Priority.ALWAYS);

        // 3. GLASRUTA I NEDERKANT MED IKON + BESKRIVNINGSTEXT
        // 3. GLASRUTA I NEDERKANT MED IKON + KOMPAKT EFFEKTINNEHÅLL
        VBox effectBox = new VBox(3);
        effectBox.setAlignment(Pos.CENTER);
        effectBox.setPadding(new Insets(5, 5, 5, 5));
        effectBox.setStyle("-fx-background-color: rgba(16, 18, 28, 0.88); -fx-border-color: " + catColor + "88; -fx-border-width: 1.2; -fx-border-radius: 7; -fx-background-radius: 7;");

        HBox iconRow = buildCardIconRow(card, catColor);
        effectBox.getChildren().add(iconRow);
        effectBox.getChildren().addAll(buildRichEffectLines(card));


        content.getChildren().addAll(topRow, nameLbl, middlePush, effectBox);
        getChildren().add(content);
    }

    private HBox buildCardIconRow(CardType card, String catColor) {
        HBox row = new HBox(4);
        row.setAlignment(Pos.CENTER);

        if (card == CardType.UTILITY_SHIELD_BASH_1 || card == CardType.UTILITY_SHIELD_BASH_2) {
            addIconOrFallback(row, "/images/icons/icon_shield_bash.png", "⛨⚔", "#7aa2f7");
        } else if (card == CardType.UTILITY_ENERGY || card == CardType.UTILITY_ENERGY_1) {
            addIconOrFallback(row, "/images/icons/icon_energy.png", "⚡", "#e0af68");
        } else if (card == CardType.POISON_DARTS_1 || card.getCategory() == CardType.CardCategory.POISON) {
            addIconOrFallback(row, "/images/icons/icon_poison.png", "☠", "#9ece6a");
        } else if (card.getCategory() == CardType.CardCategory.COMBO) {
            addIconOrFallback(row, "/images/icons/icon_attack.png", "⚔", "#f7768e");
            addIconOrFallback(row, "/images/icons/icon_block.png", "⛨", "#7aa2f7");
        } else if (card.getCategory() == CardType.CardCategory.ATTACK) {
            addIconOrFallback(row, "/images/icons/icon_attack.png", "⚔", "#f7768e");
        } else if (card.getCategory() == CardType.CardCategory.BLOCK) {
            addIconOrFallback(row, "/images/icons/icon_block.png", "⛨", "#7aa2f7");
        } else {
            addIconOrFallback(row, "/images/icons/icon_energy.png", "✦", catColor);
        }
        return row;
    }

    private void addIconOrFallback(HBox row, String iconPath, String fallback, String hex) {
        ImageView iv = UIUtils.loadImageView(iconPath, 16, 16);
        if (iv != null) {
            row.getChildren().add(iv);
        } else {
            Label lbl = new Label(fallback);
            lbl.setStyle("-fx-font-size: 12px; -fx-text-fill: " + hex + ";");
            row.getChildren().add(lbl);
        }
    }

    private ImageView tryLoadAnyExtension(String basePathWithoutExt, double targetW, double targetH) {
        for (String ext : new String[]{".png", ".jpg", ".jpeg"}) {
            ImageView iv = UIUtils.loadImageView(basePathWithoutExt + ext, 0, 0);
            if (iv != null && iv.getImage() != null) {
                double imgW = iv.getImage().getWidth();
                double imgH = iv.getImage().getHeight();

                double scale = Math.max(targetW / imgW, targetH / imgH);
                double drawW = imgW * scale;
                double drawH = imgH * scale;

                iv.setPreserveRatio(true);
                iv.setFitWidth(drawW);
                iv.setFitHeight(drawH);

                double cropX = (drawW - targetW) / 2.0;
                double cropY = (drawH - targetH) / 2.0;
                Rectangle clip = new Rectangle(cropX, cropY, targetW, targetH);
                clip.setArcWidth(16);
                clip.setArcHeight(16);
                iv.setClip(clip);

                return iv;
            }
        }
        return null;
    }

    private ImageView loadFullCardArt(CardType card, double width, double height) {
        String cleanName = card.name().toLowerCase();
        ImageView specificImg = tryLoadAnyExtension("/images/cards/" + cleanName, width, height);
        if (specificImg != null) return specificImg;

        String catFile = (card == CardType.POISON_DARTS_1) ? "cat_poison" : switch (card.getCategory()) {
            case ATTACK -> "cat_attack";
            case BLOCK -> "cat_block";
            case COMBO -> "cat_combo";
            case POISON -> "cat_poison";
            case UTILITY, UTILITY_TARGET -> "cat_utility";
        };
        return tryLoadAnyExtension("/images/cards/" + catFile, width, height);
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
    private List<javafx.scene.Node> buildRichEffectLines(CardType card) {
        List<javafx.scene.Node> lines = new ArrayList<>();

        if (card == CardType.UTILITY_SHIELD_BASH_1 || card == CardType.UTILITY_SHIELD_BASH_2) {
            HBox formulaRow = new HBox(3);
            formulaRow.setAlignment(Pos.CENTER);
            formulaRow.getChildren().addAll(
                    makeInlineIcon("/images/icons/icon_attack.png", "⚔", "#f7768e"),
                    makeText("= "),
                    makeInlineIcon("/images/icons/icon_block.png", "⛨", "#7aa2f7"),
                    makeText("+"),
                    makeInlineIcon("/images/icons/icon_armor.png", "◈", "#7dcfff")
            );
            if (card == CardType.UTILITY_SHIELD_BASH_2) {
                formulaRow.getChildren().add(makeText("+ 3"));
            }

            HBox consumeRow = new HBox(3);
            consumeRow.setAlignment(Pos.CENTER);
            Label sub = new Label("(Consumes");
            sub.setStyle("-fx-font-size: 9.5px; -fx-text-fill: #94a3b8;");
            Label endParen = new Label(")");
            endParen.setStyle("-fx-font-size: 9.5px; -fx-text-fill: #94a3b8;");
            consumeRow.getChildren().addAll(
                    sub,
                    makeInlineIcon("/images/icons/icon_block.png", "⛨", "#7aa2f7"),
                    endParen
            );

            lines.add(formulaRow);
            lines.add(consumeRow);
            return lines;
        }

        Label descLbl = new Label(buildCardEffectText(card));
        descLbl.setWrapText(true);
        descLbl.setAlignment(Pos.CENTER);
        descLbl.setStyle("-fx-font-size: 10.5px; -fx-font-weight: bold; -fx-line-spacing: -1px; -fx-text-fill: #e2e8f0; -fx-text-alignment: center;");
        lines.add(descLbl);
        return lines;
    }

    private Label makeText(String txt) {
        Label l = new Label(txt);
        l.setStyle("-fx-font-size: 10.5px; -fx-font-weight: bold; -fx-text-fill: #e2e8f0;");
        return l;
    }

    private javafx.scene.Node makeInlineIcon(String path, String fallback, String hex) {
        ImageView iv = UIUtils.loadImageView(path, 13, 13);
        if (iv != null) return iv;
        Label l = new Label(fallback);
        l.setStyle("-fx-font-size: 10.5px; -fx-font-weight: bold; -fx-text-fill: " + hex + ";");
        return l;
    }

}
