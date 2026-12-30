package se.william.firstgameturnbasedcard.ui;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.util.Duration;
import se.william.firstgameturnbasedcard.SoundManager;
import se.william.firstgameturnbasedcard.model.EncounterLogic;
import se.william.firstgameturnbasedcard.model.GameBalance;
import se.william.firstgameturnbasedcard.model.Player;

public class VictoryOverlay extends VBox {

    private static final String FONT_STACK = "'Segoe UI', 'Inter', 'Helvetica Neue', Arial, sans-serif";

    public VictoryOverlay(Player player, int earnedGold, int gainedDodge, Runnable onContinue) {
        this(player, null, earnedGold, gainedDodge, onContinue);
    }

    public VictoryOverlay(Player player, EncounterLogic encounter, int earnedGold, int gainedDodge, Runnable onContinue) {
        super(15);
        boolean isElite = (encounter != null && encounter.isEliteBattle());
        String accentHex = isElite ? "#bb9af7" : "#e0af68";

        DropShadow crispOutline = new DropShadow(5, Color.rgb(4, 6, 12, 0.98));
        crispOutline.setSpread(0.5);

        setAlignment(Pos.CENTER);
        setPadding(new Insets(26, 36, 26, 36));
        setMaxSize(500, isElite ? 350 : 305);
        setStyle("-fx-font-family: " + FONT_STACK + "; "
                + "-fx-background-color: rgba(12, 16, 28, 0.46); "
                + "-fx-border-color: " + accentHex + "bb; "
                + "-fx-border-width: 1.8; -fx-border-radius: 18; -fx-background-radius: 18;");

        // Rubrik med ikon
        HBox titleRow = new HBox(10);
        titleRow.setAlignment(Pos.CENTER);
        String titleIconPath = isElite ? "/images/icons/tier_elite.png" : "/images/icons/icon_attack.png";
        ImageView titleIcon = UIUtils.loadImageView(titleIconPath, 28, 28);
        if (titleIcon != null) {
            titleIcon.setEffect(crispOutline);
            titleRow.getChildren().add(titleIcon);
        }

        Label victoryTitle = new Label(isElite ? "ELITE VICTORY!" : "VICTORY!");
        victoryTitle.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 27px; -fx-font-weight: bold; "
                + "-fx-text-fill: " + accentHex + "; -fx-letter-spacing: 1px;");
        DropShadow titleGlow = new DropShadow(12, Color.web(accentHex, 0.55));
        titleGlow.setInput(crispOutline);
        victoryTitle.setEffect(titleGlow);
        titleRow.getChildren().add(victoryTitle);

        // Guld-bricka med icon_gold.png
        HBox goldPill = new HBox(8);
        goldPill.setAlignment(Pos.CENTER);
        goldPill.setPadding(new Insets(7, 18, 7, 16));
        goldPill.setStyle("-fx-background-color: rgba(12, 16, 28, 0.28); "
                + "-fx-background-radius: 10; -fx-border-color: #e0af6888; -fx-border-width: 1.3; -fx-border-radius: 10;");

        ImageView goldIcon = UIUtils.loadImageView("/images/icons/icon_gold.png", 22, 22);
        if (goldIcon != null) {
            goldIcon.setEffect(crispOutline);
            goldPill.getChildren().add(goldIcon);
        }

        Label goldLabel = new Label("Gold Earned: +0 Gold");
        goldLabel.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 15.5px; -fx-font-weight: bold; -fx-text-fill: #fde047;");
        goldLabel.setEffect(crispOutline);
        goldPill.getChildren().add(goldLabel);

        // Dodge- och HP-brickor med ikoner
        HBox statsPillRow = new HBox(12);
        statsPillRow.setAlignment(Pos.CENTER);

        HBox dodgePill = createIconStatPill(
                "/images/icons/icon_dodge.png", "»",
                "Dodge: +" + gainedDodge + "% (" + player.getCurrentDodge() + "%)",
                "#9ece6a", crispOutline
        );

        HBox hpPill = createIconStatPill(
                "/images/icons/icon_heart.png", "❤",
                "HP: " + player.getHp() + " / " + player.getMaxHealth(),
                "#7dcfff", crispOutline
        );

        statsPillRow.getChildren().addAll(dodgePill, hpPill);
        getChildren().addAll(titleRow, goldPill, statsPillRow);

        if (isElite) {
            int hpBonus = GameBalance.ELITE_VICTORY_HP_BONUS;
            Label bonusLbl = new Label("Elite Trophy Bonus:");
            bonusLbl.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 13.5px; -fx-font-weight: bold; -fx-text-fill: #e2e8f0; -fx-padding: 2 0 0 0;");
            bonusLbl.setEffect(crispOutline);

            Button claimHpBtn = UIUtils.createCosmicButton("Claim +" + hpBonus + " Max HP & Continue ➔", "#1e3a2f", "#13261f", "#9ece6a");
            ImageView heartBtnIcon = UIUtils.loadImageView("/images/icons/icon_heart.png", 18, 18);
            if (heartBtnIcon != null) {
                claimHpBtn.setGraphic(heartBtnIcon);
                claimHpBtn.setGraphicTextGap(8);
            }
            claimHpBtn.setMaxWidth(Double.MAX_VALUE);
            claimHpBtn.setOnAction(_ -> {
                SoundManager.play(SoundManager.SoundEffect.HEAL);
                player.increaseMaxHealth(hpBonus);
                onContinue.run();
            });

            getChildren().addAll(bonusLbl, claimHpBtn);
        } else {
            Button continueBtn = UIUtils.createCosmicButton("Continue ➔", "#1e3a2f", "#13261f", "#9ece6a");
            continueBtn.setPrefWidth(200);
            continueBtn.setOnAction(_ -> onContinue.run());
            getChildren().add(continueBtn);
        }

        playGoldCountAnimation(goldLabel, earnedGold, player.getCredits());
    }

    private HBox createIconStatPill(String iconPath, String fallbackGlyph, String text, String accentHex, DropShadow outline) {
        HBox pill = new HBox(6);
        pill.setAlignment(Pos.CENTER);
        pill.setPadding(new Insets(6, 13, 6, 11));
        pill.setStyle("-fx-background-color: rgba(12, 16, 28, 0.28); "
                + "-fx-background-radius: 9; -fx-border-color: " + accentHex + "77; -fx-border-width: 1.2; -fx-border-radius: 9;");

        Node icon = UIUtils.loadImageView(iconPath, 18, 18);
        if (icon != null) {
            icon.setEffect(outline);
            pill.getChildren().add(icon);
        } else {
            Label fb = new Label(fallbackGlyph);
            fb.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + accentHex + ";");
            fb.setEffect(outline);
            pill.getChildren().add(fb);
        }

        Label lbl = new Label(text);
        lbl.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + accentHex + ";");
        lbl.setEffect(outline);
        pill.getChildren().add(lbl);
        return pill;
    }

    private void playGoldCountAnimation(Label goldLabel, int earnedGold, int totalGold) {
        Timeline goldCounter = new Timeline();
        int steps = Math.max(1, earnedGold);
        for (int i = 1; i <= steps; i++) {
            final int val = i;
            goldCounter.getKeyFrames().add(new KeyFrame(
                    Duration.millis((700.0 / steps) * i),
                    _ -> {
                        goldLabel.setText("Gold Earned: +" + val + " Gold (Total: " + totalGold + "g)");
                        if (val % 3 == 0 || val == steps) {
                            SoundManager.play(SoundManager.SoundEffect.COIN);
                        }
                    }
            ));
        }
        goldCounter.play();
    }
}
