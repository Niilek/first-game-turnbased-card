package se.william.firstgameturnbasedcard.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import se.william.firstgameturnbasedcard.SoundManager;
import se.william.firstgameturnbasedcard.model.Player;

public class BossRelicRewardScreen extends VBox {

    public BossRelicRewardScreen(Player player, int currentAct, int nextAct, Runnable onComplete) {
        super(0);
        setAlignment(Pos.CENTER);
        setPadding(new Insets(30));
        java.net.URL bgUrl = getClass().getResource("/images/backgrounds/act_" + currentAct + ".png");
        if (bgUrl != null) {
            setStyle("-fx-background-image: url('" + bgUrl.toExternalForm() + "'); "
                    + "-fx-background-size: cover; -fx-background-position: center;");
        } else {
            setStyle(UIUtils.getActBackgroundStyle(currentAct));
        }


        VBox panel = new VBox(18);
        panel.setAlignment(Pos.CENTER);
        panel.setPadding(new Insets(28, 38, 32, 38));
        panel.setMaxWidth(640);
        panel.setStyle("-fx-background-color: rgba(13, 16, 28, 0.85); "
                + "-fx-border-color: rgba(224, 175, 104, 0.75); -fx-border-width: 2.0; "
                + "-fx-border-radius: 18; -fx-background-radius: 18;");
        panel.setEffect(new DropShadow(24, Color.color(0, 0, 0, 0.85)));

        Label header = new Label("Act " + currentAct + " Boss Defeated! Choose a Boss Relic:");
        header.setStyle("-fx-font-size: 23px; -fx-font-weight: bold; -fx-text-fill: #e0af68;");

        Label sub = new Label("Prepare for Act " + nextAct + " with a permanent evolutionary blessing:");
        sub.setStyle("-fx-font-size: 14px; -fx-text-fill: #c0caf5;");

        VBox optionsBox = new VBox(12);
        optionsBox.setAlignment(Pos.CENTER);
        optionsBox.setMaxWidth(540);

        if (player.getBaseEnergy() < 10) {
            optionsBox.getChildren().add(createRelicTile(
                    "/images/icons/icon_energy.png", "⚡", "#e0af68",
                    "Boss Relic",
                    "+1 Permanent Base Energy",
                    "Start every turn with +1 extra Energy (Now: " + player.getBaseEnergy() + "/10).",
                    () -> {
                        SoundManager.play(SoundManager.SoundEffect.ENERGY);
                        player.increaseBaseEnergy(1);
                        onComplete.run();
                    }
            ));
        }

        if (player.getBaseArmor() < 50) {
            optionsBox.getChildren().add(createRelicTile(
                    "/images/icons/icon_armor.png", "⛨", "#7dcfff",
                    "Boss Relic",
                    "+1 Permanent Base Armor",
                    "Reduce all incoming unblocked damage by +1 permanently (Now: " + player.getBaseArmor() + ").",
                    () -> {
                        SoundManager.play(SoundManager.SoundEffect.BLOCK);
                        player.increaseBaseArmor(1);
                        onComplete.run();
                    }
            ));
        }

        optionsBox.getChildren().add(createRelicTile(
                "/images/icons/icon_heart.png", "❤", "#9ece6a",
                "Boss Relic",
                "Full Heal & +15 Gold",
                "Restore your HP to maximum (" + player.getMaxHealth() + " HP) and gain +15 Gold.",
                () -> {
                    SoundManager.play(SoundManager.SoundEffect.HEAL);
                    player.restoreHealth(player.getMaxHealth());
                    player.gainCredits(15);
                    onComplete.run();
                }
        ));

        panel.getChildren().addAll(header, sub, optionsBox);
        getChildren().add(panel);
    }

    private HBox createRelicTile(String iconPath, String fallback, String accentHex,
                                 String tag, String heading, String description, Runnable onSelect) {
        HBox tile = new HBox(16);
        tile.setAlignment(Pos.CENTER_LEFT);
        tile.setPadding(new Insets(12, 16, 12, 16));

        String baseStyle = "-fx-background-color: #16161e; -fx-border-color: " + accentHex + "88; "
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
        hLbl.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #f8fafc;");

        Label tagLbl = new Label(tag);
        tagLbl.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: " + accentHex + "; "
                + "-fx-background-color: #1f2335; -fx-padding: 2 8; -fx-background-radius: 8;");

        topLine.getChildren().addAll(hLbl, tagLbl);

        Label dLbl = new Label(description);
        dLbl.setWrapText(true);
        dLbl.setStyle("-fx-font-size: 12px; -fx-text-fill: #a9b1d6;");

        textCol.getChildren().addAll(topLine, dLbl);
        HBox.setHgrow(textCol, Priority.ALWAYS);

        tile.getChildren().addAll(iconHolder, textCol);

        tile.setOnMouseEntered(e -> {
            SoundManager.play(SoundManager.SoundEffect.CARD_HOVER);
            tile.setStyle(hoverStyle);
            tile.setScaleX(1.02);
            tile.setScaleY(1.02);
        });
        tile.setOnMouseExited(e -> {
            tile.setStyle(baseStyle);
            tile.setScaleX(1.0);
            tile.setScaleY(1.0);
        });
        tile.setOnMouseClicked(e -> onSelect.run());

        return tile;
    }
}
