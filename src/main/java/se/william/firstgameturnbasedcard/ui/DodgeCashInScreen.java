package se.william.firstgameturnbasedcard.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import se.william.firstgameturnbasedcard.SoundManager;
import se.william.firstgameturnbasedcard.model.ActTheme;
import se.william.firstgameturnbasedcard.model.Biome;
import se.william.firstgameturnbasedcard.model.Player;

public class DodgeCashInScreen extends VBox {

    private static final String FONT_STACK = "'Segoe UI', 'Inter', 'Helvetica Neue', Arial, sans-serif";

    public DodgeCashInScreen(Player player, int currentAct, int earnedCredits, int gainedDodge, Runnable nextStep) {
        super(0);
        setAlignment(Pos.CENTER);
        setPadding(new Insets(30));
        SoundManager.playTitleMusic();

        ActTheme theme = ActTheme.forBiome(Biome.getStandardBiomeForAct(currentAct));
        setStyle(UIUtils.getBackgroundImageStyle("/images/backgrounds/" + theme.getBgFileName(), currentAct)
                + " -fx-font-family: " + FONT_STACK + ";");

        VBox panel = new VBox(18);
        panel.setAlignment(Pos.CENTER);
        panel.setPadding(new Insets(28, 38, 30, 38));
        panel.setMaxWidth(650);
        panel.setStyle("-fx-background-color: linear-gradient(to bottom, rgba(14, 17, 28, 0.42), rgba(9, 11, 19, 0.62)); "
                + "-fx-border-color: rgba(122, 162, 247, 0.65); -fx-border-width: 1.8; "
                + "-fx-border-radius: 18; -fx-background-radius: 18;");

        panel.setEffect(new DropShadow(22, Color.color(0, 0, 0, 0.85)));

        Label title = new Label("Victory! +" + earnedCredits + " Gold  |  +" + gainedDodge + "% Dodge");
        title.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #9ece6a;");

        Label sub = new Label("Saved Dodge: " + player.getCurrentDodge() + "% / " + player.getMaxDodge() + "% — Trade Dodge for permanent evolution?");
        sub.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 14px; -fx-text-fill: #c0caf5;");

        VBox optionsBox = new VBox(12);
        optionsBox.setAlignment(Pos.CENTER);
        optionsBox.setMaxWidth(550);

        int dodge = player.getCurrentDodge();
        if (dodge >= 15 && player.getBaseDodge() < 15) {
            optionsBox.getChildren().add(createUpgradeTile(
                    "/images/icons/icon_dodge.png", "»", "#7aa2f7",
                    "Cost: 15% Dodge",
                    "+5% Permanent Base Dodge",
                    "Raises your minimum Dodge floor & Wind Strike recovery floor (Now: " + player.getBaseDodge() + "%).",
                    () -> {
                        player.cashInDodge(15);
                        player.increaseBaseDodge(5);
                        nextStep.run();
                    }
            ));
        }
        if (dodge >= 20 && player.getMaxDodge() < 75) {
            optionsBox.getChildren().add(createUpgradeTile(
                    "/images/icons/icon_dodge.png", "»", "#7dcfff",
                    "Cost: 20% Dodge",
                    "+10% Max Dodge Cap",
                    "Raises your maximum Dodge cap for higher evasion & Wind Strike burst (Now: " + player.getMaxDodge() + "%).",
                    () -> {
                        player.cashInDodge(20);
                        player.increaseMaxDodge(10);
                        nextStep.run();
                    }
            ));
        }

        if (dodge >= 25 && !player.isHasDodgeBoost()) {
            optionsBox.getChildren().add(createUpgradeTile(
                    "/images/icons/icon_dodge.png", "⚡»", "#bb9af7",
                    "Cost: 25% Dodge",
                    "Unlock 2x Dodge Boost",
                    "Active ability: Double your Dodge for 1 turn (1 use per battle).",
                    () -> {
                        player.cashInDodge(25);
                        player.learnDodgeBoost();
                        nextStep.run();
                    }
            ));
        }
        if (dodge >= 25 && player.canUpgradeEnergyWithDodge()) {
            optionsBox.getChildren().add(createUpgradeTile(
                    "/images/icons/icon_energy.png", "⚡", "#e0af68",
                    "Cost: 25% Dodge",
                    "+1 Permanent Base Energy",
                    "Start every turn with +1 extra Energy (Now: " + player.getBaseEnergy() + "/" + player.getMaxEnergy() + ").",
                    () -> {
                        player.cashInDodge(25);
                        player.increaseBaseEnergy(1);
                        player.incrementDodgeEnergyUpgrades();
                        nextStep.run();
                    }
            ));
        }

        Button keepBtn = UIUtils.createStyledButton("Keep Dodge & Continue ->", "#565f89");
        keepBtn.setOnAction(_ -> nextStep.run());

        panel.getChildren().addAll(title, sub, optionsBox, keepBtn);
        getChildren().add(panel);
    }

    private HBox createUpgradeTile(String iconPath, String fallback, String accentHex,
                                   String costTag, String heading, String description, Runnable onSelect) {
        HBox tile = new HBox(16);
        tile.setAlignment(Pos.CENTER_LEFT);
        tile.setPadding(new Insets(12, 16, 12, 16));

        String baseStyle = "-fx-background-color: rgba(16, 20, 34, 0.52); -fx-border-color: " + accentHex + "88; "
                + "-fx-border-width: 1.8; -fx-border-radius: 12; -fx-background-radius: 12; -fx-cursor: hand;";

        String hoverStyle = "-fx-background-color: #24283b; -fx-border-color: #fde047; "
                + "-fx-border-width: 2.2; -fx-border-radius: 12; -fx-background-radius: 12; -fx-cursor: hand;";

        tile.setStyle(baseStyle);
        tile.setEffect(new DropShadow(10, Color.color(0, 0, 0, 0.6)));

        StackPane iconHolder = new StackPane();
        iconHolder.setPrefSize(52, 52);
        iconHolder.setMinSize(52, 52);
        iconHolder.setStyle("-fx-background-color: #1f2335; -fx-border-color: " + accentHex + "; "
                + "-fx-border-width: 1.5; -fx-border-radius: 11; -fx-background-radius: 11;");

        ImageView iv = UIUtils.loadImageView(iconPath, 34, 34);
        if (iv != null) {
            iconHolder.getChildren().add(iv);
        } else {
            Label fb = new Label(fallback);
            fb.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: " + accentHex + ";");
            iconHolder.getChildren().add(fb);
        }

        VBox textCol = new VBox(3);
        HBox topLine = new HBox(10);
        topLine.setAlignment(Pos.CENTER_LEFT);

        Label hLbl = new Label(heading);
        hLbl.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #f8fafc;");

        Label costLbl = new Label(costTag);
        costLbl.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: " + accentHex + "; "
                + "-fx-background-color: #1f2335; -fx-padding: 2 8; -fx-background-radius: 8;");

        topLine.getChildren().addAll(hLbl, costLbl);

        Label dLbl = new Label(description);
        dLbl.setWrapText(true);
        dLbl.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 12.5px; -fx-text-fill: #cbd5e1;");

        textCol.getChildren().addAll(topLine, dLbl);
        HBox.setHgrow(textCol, Priority.ALWAYS);

        tile.getChildren().addAll(iconHolder, textCol);

        tile.setOnMouseEntered(_ -> {
            SoundManager.play(SoundManager.SoundEffect.CARD_HOVER);
            tile.setStyle(hoverStyle);
            tile.setScaleX(1.02);
            tile.setScaleY(1.02);
        });
        tile.setOnMouseExited(_ -> {
            tile.setStyle(baseStyle);
            tile.setScaleX(1.0);
            tile.setScaleY(1.0);
        });
        tile.setOnMouseClicked(_ -> {
            SoundManager.play(SoundManager.SoundEffect.CARD_PICK);
            onSelect.run();
        });

        return tile;
    }
}
