package se.william.firstgameturnbasedcard.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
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

        // Vinjett över bilden
        Region vignette = new Region();
        vignette.setPrefSize(CARD_W - 4, CARD_H - 4);
        vignette.setStyle("-fx-background-color: linear-gradient(to bottom, rgba(16,18,28,0.82) 0%, rgba(16,18,28,0.14) 45%, rgba(16,18,28,0.86) 100%); -fx-background-radius: 8;");
        getChildren().add(vignette);

        // 2. HUVUDINNEHÅLL (Fullbredds-namnbox i topp + stor mitt-ikon + effektbox i botten)
        VBox content = new VBox(4);
        content.setAlignment(Pos.TOP_CENTER);
        content.setPadding(new Insets(6, 6, 6, 6));

        // Svart namnbox som fyller hela toppen
        Label nameLbl = new Label(card.getCardName());
        nameLbl.setWrapText(true);
        nameLbl.setMaxWidth(Double.MAX_VALUE);
        nameLbl.setAlignment(Pos.CENTER);
        nameLbl.setStyle("-fx-font-size: 11.5px; -fx-font-weight: bold; -fx-line-spacing: -1.5px; -fx-text-fill: #f8fafc; -fx-text-alignment: center; -fx-background-color: rgba(16,18,28,0.88); -fx-padding: 4 6; -fx-background-radius: 6; -fx-border-color: " + catColor + "66; -fx-border-radius: 6;");

        // Stor mitt-ikon (42x42 px)
        StackPane centerBadge = buildCenterEmblem(card, catColor);
        VBox.setVgrow(centerBadge, Priority.ALWAYS);

        // Effektbox i botten (med lite extra vänstermarginal så energikulan får plats snyggt i nedre vänstra hörnet)
        VBox effectBox = new VBox(2.5);
        effectBox.setAlignment(Pos.CENTER);
        effectBox.setPadding(new Insets(5, 5, 5, 16));
        effectBox.setStyle("-fx-background-color: rgba(16, 18, 28, 0.90); -fx-border-color: " + catColor + "88; -fx-border-width: 1.2; -fx-border-radius: 7; -fx-background-radius: 7;");
        effectBox.getChildren().addAll(buildRichEffectLines(card));

        content.getChildren().addAll(nameLbl, centerBadge, effectBox);
        getChildren().add(content);

        // 3. 3D-ENERGIKULA I NEDRE VÄNSTRA HÖRNET
        StackPane energyOrb = createEnergyOrb(card.getEnergyCost());
        StackPane.setAlignment(energyOrb, Pos.BOTTOM_LEFT);
        StackPane.setMargin(energyOrb, new Insets(0, 0, 4, 4));
        getChildren().add(energyOrb);
    }

    private StackPane createEnergyOrb(int cost) {
        StackPane energyOrb = new StackPane();
        energyOrb.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);

        RadialGradient orbGrad = new RadialGradient(
                0, 0, 0.32, 0.32, 0.7, true, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#fff8d6")),
                new Stop(0.55, Color.web("#e0af68")),
                new Stop(1.0, Color.web("#7a5014"))
        );
        Circle orb = new Circle(13, orbGrad);
        orb.setStroke(Color.web("#fff3b0"));
        orb.setStrokeWidth(1.5);
        orb.setEffect(new DropShadow(8, Color.BLACK));

        Circle innerRing = new Circle(10.5, Color.TRANSPARENT);
        innerRing.setStroke(Color.web("#16161e", 0.35));
        innerRing.setStrokeWidth(1.0);

        Label costLbl = new Label(String.valueOf(cost));
        costLbl.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #16161e;");
        energyOrb.getChildren().addAll(orb, innerRing, costLbl);
        return energyOrb;
    }

    private StackPane buildCenterEmblem(CardType card, String catColor) {
        StackPane holder = new StackPane();
        holder.setAlignment(Pos.CENTER);

        String iconPath = null;
        String fallback = "✦";

        if (card == CardType.UTILITY_SHIELD_BASH_1 || card == CardType.UTILITY_SHIELD_BASH_2) {
            StackPane bashStack = new StackPane();
            bashStack.setAlignment(Pos.CENTER);

            Node shield = loadLargeIcon("/images/icons/icon_block.png", "⛨", "#7aa2f7", 42);
            Node sword = loadLargeIcon("/images/icons/icon_attack.png", "⚔", "#f7768e", 28);

            bashStack.getChildren().addAll(shield, sword);
            holder.getChildren().add(bashStack);
            return holder;
        } else if (card == CardType.UTILITY_ENERGY || card == CardType.UTILITY_ENERGY_1) {
            iconPath = "/images/icons/icon_energy.png";
            fallback = "⚡";
        } else if (card == CardType.POISON_DARTS_1 || card.getCategory() == CardType.CardCategory.POISON) {
            iconPath = "/images/icons/icon_poison.png";
            fallback = "☠";
        } else if (card.getCategory() == CardType.CardCategory.ATTACK) {
            iconPath = "/images/icons/icon_attack.png";
            fallback = "⚔";
        } else if (card.getCategory() == CardType.CardCategory.BLOCK) {
            iconPath = "/images/icons/icon_block.png";
            fallback = "⛨";
        } else if (card.getCategory() == CardType.CardCategory.COMBO) {
            HBox comboIcons = new HBox(2);
            comboIcons.setAlignment(Pos.CENTER);
            Node atk = loadLargeIcon("/images/icons/icon_attack.png", "⚔", "#f7768e", 34);
            Node blk = loadLargeIcon("/images/icons/icon_block.png", "⛨", "#7aa2f7", 34);
            comboIcons.getChildren().addAll(atk, blk);
            holder.getChildren().add(comboIcons);
            return holder;
        } else {
            iconPath = "/images/icons/icon_energy.png";
            fallback = "✦";
        }

        Node iconNode = loadLargeIcon(iconPath, fallback, catColor, 42);
        holder.getChildren().add(iconNode);
        return holder;
    }


    private Node loadLargeIcon(String path, String fallback, String hex, double size) {
        ImageView iv = UIUtils.loadImageView(path, size, size);
        if (iv != null) {
            iv.setEffect(new DropShadow(10, Color.BLACK));
            return iv;
        }
        Label lbl = new Label(fallback);
        lbl.setStyle("-fx-font-size: " + (int) (size * 0.7) + "px; -fx-text-fill: " + hex + ";");
        lbl.setEffect(new DropShadow(8, Color.BLACK));
        return lbl;
    }

    private List<Node> buildRichEffectLines(CardType card) {
        List<Node> lines = new ArrayList<>();

        if (card.getCategory() == CardType.CardCategory.COMBO) {
            HBox dmgRow = new HBox(4);
            dmgRow.setAlignment(Pos.CENTER);
            Label dmgTxt = new Label(card.getDamage() + " Damage");
            dmgTxt.setStyle("-fx-font-size: 10.5px; -fx-font-weight: bold; -fx-text-fill: #f7768e;");
            dmgRow.getChildren().addAll(
                    makeInlineIcon("/images/icons/icon_attack.png", "⚔", "#f7768e"),
                    dmgTxt
            );

            HBox blkRow = new HBox(4);
            blkRow.setAlignment(Pos.CENTER);
            Label blkTxt = new Label(card.getBlock() + " Block");
            blkTxt.setStyle("-fx-font-size: 10.5px; -fx-font-weight: bold; -fx-text-fill: #7aa2f7;");
            blkRow.getChildren().addAll(
                    makeInlineIcon("/images/icons/icon_block.png", "⛨", "#7aa2f7"),
                    blkTxt
            );

            lines.add(dmgRow);
            lines.add(blkRow);
            return lines;
        }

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
    private Node makeInlineIcon(String path, String fallback, String hex) {
        ImageView iv = UIUtils.loadImageView(path, 13, 13);
        if (iv != null) return iv;
        Label l = new Label(fallback);
        l.setStyle("-fx-font-size: 10.5px; -fx-font-weight: bold; -fx-text-fill: " + hex + ";");
        return l;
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
        List parts = new ArrayList<>();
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