package se.william.firstgameturnbasedcard.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;
import se.william.firstgameturnbasedcard.SoundManager;
import se.william.firstgameturnbasedcard.model.ActTheme;
import se.william.firstgameturnbasedcard.model.Biome;
import se.william.firstgameturnbasedcard.model.GameBalance;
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

        VBox panel = new VBox(16);
        panel.setAlignment(Pos.CENTER);
        panel.setPadding(new Insets(26, 38, 28, 38));
        panel.setMaxWidth(690);
        panel.setStyle("-fx-background-color: linear-gradient(to bottom, rgba(14, 17, 28, 0.52), rgba(9, 11, 19, 0.72)); "
                + "-fx-border-color: rgba(122, 162, 247, 0.65); -fx-border-width: 1.8; "
                + "-fx-border-radius: 18; -fx-background-radius: 18;");

        panel.setEffect(new DropShadow(22, Color.color(0, 0, 0, 0.85)));

        Label title = new Label("Victory! +" + earnedCredits + " Gold  |  +" + gainedDodge + "% Dodge");
        title.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #9ece6a;");

        Label sub = new Label("Saved Dodge: " + player.getCurrentDodge() + "% / " + player.getMaxDodge() + "% — Trade Dodge for permanent evolution?");
        sub.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 14px; -fx-text-fill: #c0caf5;");

        Label cashInNote = new Label(
                "Trade safety for power: Cash-ins completed: " + player.getDodgeCashIns()
                        + "  •  Spending Dodge lowers your current Dodge down toward your Base Dodge floor."
        );
        cashInNote.setWrapText(true);
        cashInNote.setTextAlignment(TextAlignment.CENTER);
        cashInNote.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 12.5px; "
                + "-fx-font-weight: bold; -fx-text-fill: #38bdf8; "
                + "-fx-background-color: rgba(56, 189, 248, 0.12); -fx-padding: 6 14; "
                + "-fx-background-radius: 10; -fx-border-color: rgba(56, 189, 248, 0.4); -fx-border-radius: 10;");

        VBox optionsBox = new VBox(11);
        optionsBox.setAlignment(Pos.CENTER);
        optionsBox.setMaxWidth(600);

        int dodge = player.getCurrentDodge();

        // 1. +5% Base Dodge & +8% Max Dodge Cap (20% Dodge)
        int evoCost = GameBalance.CASH_IN_DODGE_EVOLUTION_COST;
        int baseGain = GameBalance.CASH_IN_BASE_DODGE_GAIN;
        int maxGain = GameBalance.CASH_IN_MAX_DODGE_GAIN;
        if (player.getMaxDodge() < GameBalance.PLAYER_ABSOLUTE_MAX_DODGE) {
            boolean canAfford = dodge >= evoCost;
            String tag = canAfford
                    ? "Cost: " + evoCost + "% Dodge"
                    : "LOCKED • Need " + evoCost + "% Dodge (Now: " + dodge + "%)";

            optionsBox.getChildren().add(createUpgradeTile(
                    "/images/icons/icon_dodge.png", "»", "#7dcfff",
                    tag,
                    "+" + baseGain + "% Base Dodge & +" + maxGain + "% Max Cap",
                    "Raises your permanent Dodge floor (" + player.getBaseDodge() + "% → " + Math.min(player.getMaxDodge(), player.getBaseDodge() + baseGain) + "%) and cap (" + player.getMaxDodge() + "% → " + Math.min(GameBalance.PLAYER_ABSOLUTE_MAX_DODGE, player.getMaxDodge() + maxGain) + "%).",
                    canAfford ? () -> {
                        player.cashInDodge(evoCost);
                        player.increaseBaseDodge(baseGain);
                        player.increaseMaxDodge(maxGain);
                        nextStep.run();
                    } : null
            ));
        }

        // 2. Unlock 2x Dodge Boost (25% Dodge)
        int boostCost = GameBalance.CASH_IN_DODGE_BOOST_COST;
        if (!player.isHasDodgeBoost()) {
            boolean canAfford = dodge >= boostCost;
            boolean capTooLow = player.getMaxDodge() < boostCost;
            String tag = canAfford
                    ? "Cost: " + boostCost + "% Dodge"
                    : (capTooLow
                    ? "LOCKED • Raise Max Dodge Cap to " + boostCost + "%+ first"
                    : "LOCKED • Need " + boostCost + "% Dodge (Now: " + dodge + "%)");

            optionsBox.getChildren().add(createUpgradeTile(
                    "/images/icons/icon_dodge.png", "↻", "#bb9af7",
                    tag,
                    "Unlock Tactical Mulligan",
                    "Active ability: Discard your current hand and draw the same number of new cards (1 use per battle).",
                    canAfford ? () -> {
                        player.cashInDodge(boostCost);
                        player.learnDodgeBoost();
                        nextStep.run();
                    } : null
            ));
        }

        // 3. +1 Permanent Base Energy (35% Dodge - sena spelet)
        int energyCost = GameBalance.CASH_IN_ENERGY_COST;
        if (player.canUpgradeEnergyWithDodge() && player.getBaseEnergy() < player.getMaxEnergy()) {
            boolean canAfford = dodge >= energyCost;
            boolean capTooLow = player.getMaxDodge() < energyCost;
            String tag = canAfford
                    ? "Cost: " + energyCost + "% Dodge"
                    : (capTooLow
                    ? "LOCKED • Raise Max Dodge Cap to " + energyCost + "%+ first"
                    : "LOCKED • Need " + energyCost + "% Dodge (Now: " + dodge + "%)");

            optionsBox.getChildren().add(createUpgradeTile(
                    "/images/icons/icon_energy.png", "⚡", "#e0af68",
                    tag,
                    "+1 Permanent Base Energy",
                    "High-risk evolution: Start every turn with +1 extra Energy (Now: " + player.getBaseEnergy() + "/" + player.getMaxEnergy() + ").",
                    canAfford ? () -> {
                        player.cashInDodge(energyCost);
                        player.increaseBaseEnergy(1);
                        player.incrementDodgeEnergyUpgrades();
                        nextStep.run();
                    } : null
            ));
        }

        Button keepBtn = UIUtils.createStyledButton("Keep Dodge & Continue ->", "#565f89");
        keepBtn.setOnAction(_ -> nextStep.run());

        panel.getChildren().addAll(title, sub, cashInNote, optionsBox, keepBtn);
        getChildren().add(panel);
    }

    private HBox createUpgradeTile(String iconPath, String fallback, String accentHex,
                                   String costTag, String heading, String description, Runnable onSelect) {
        boolean enabled = (onSelect != null);
        String activeAccent = enabled ? accentHex : "#64748b";

        HBox tile = new HBox(16);
        tile.setAlignment(Pos.CENTER_LEFT);
        tile.setPadding(new Insets(11, 16, 11, 16));

        String baseStyle = "-fx-background-color: rgba(16, 20, 34, " + (enabled ? "0.62" : "0.35") + "); "
                + "-fx-border-color: " + activeAccent + (enabled ? "99" : "44") + "; "
                + "-fx-border-width: 1.8; -fx-border-radius: 12; -fx-background-radius: 12; "
                + "-fx-cursor: " + (enabled ? "hand" : "default") + "; "
                + (enabled ? "" : "-fx-opacity: 0.62;");

        String hoverStyle = "-fx-background-color: #24283b; -fx-border-color: #fde047; "
                + "-fx-border-width: 2.2; -fx-border-radius: 12; -fx-background-radius: 12; -fx-cursor: hand;";

        tile.setStyle(baseStyle);
        tile.setEffect(new DropShadow(10, Color.color(0, 0, 0, 0.6)));

        StackPane iconHolder = new StackPane();
        iconHolder.setPrefSize(50, 50);
        iconHolder.setMinSize(50, 50);
        iconHolder.setStyle("-fx-background-color: #1f2335; -fx-border-color: " + activeAccent + "; "
                + "-fx-border-width: 1.5; -fx-border-radius: 11; -fx-background-radius: 11;");

        ImageView iv = UIUtils.loadImageView(iconPath, 32, 32);
        if (iv != null) {
            iconHolder.getChildren().add(iv);
        } else {
            Label fb = new Label(fallback);
            fb.setStyle("-fx-font-size: 21px; -fx-font-weight: bold; -fx-text-fill: " + activeAccent + ";");
            iconHolder.getChildren().add(fb);
        }

        VBox textCol = new VBox(3);
        HBox topLine = new HBox(10);
        topLine.setAlignment(Pos.CENTER_LEFT);

        Label hLbl = new Label(heading);
        hLbl.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 14.5px; -fx-font-weight: bold; "
                + "-fx-text-fill: " + (enabled ? "#f8fafc" : "#94a3b8") + ";");

        Label costLbl = new Label(costTag);
        costLbl.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 11px; -fx-font-weight: bold; "
                + "-fx-text-fill: " + (enabled ? accentHex : "#f7768e") + "; "
                + "-fx-background-color: #1f2335; -fx-padding: 2 8; -fx-background-radius: 8;");

        topLine.getChildren().addAll(hLbl, costLbl);

        Label dLbl = new Label(description);
        dLbl.setWrapText(true);
        dLbl.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 12px; -fx-text-fill: #cbd5e1;");
        textCol.getChildren().addAll(topLine, dLbl);
        HBox.setHgrow(textCol, Priority.ALWAYS);
        tile.getChildren().addAll(iconHolder, textCol);
        if (enabled) {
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
        }
        return tile;
    }
}