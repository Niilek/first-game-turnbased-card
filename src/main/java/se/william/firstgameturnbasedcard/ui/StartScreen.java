package se.william.firstgameturnbasedcard.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import se.william.firstgameturnbasedcard.model.MetaProgression;

import java.util.function.Consumer;

public class StartScreen extends VBox {

    public StartScreen(String backgroundStyle, Consumer<String> onStartGame) {
        super(0);
        setAlignment(Pos.CENTER);
        setPadding(new Insets(0, 40, 120, 40));

        setStyle(UIUtils.getBackgroundImageStyle("/images/backgrounds/bg_title.png", 1));

        VBox titlePanel = new VBox(14);
        titlePanel.setAlignment(Pos.CENTER);
        titlePanel.setPadding(new Insets(24, 38, 28, 38));
        titlePanel.setMaxWidth(480);
        titlePanel.setStyle("-fx-background-color: rgba(13, 16, 28, 0.52); "
                + "-fx-border-color: rgba(125, 207, 255, 0.55); -fx-border-width: 1.5; "
                + "-fx-border-radius: 16; -fx-background-radius: 16;");
        titlePanel.setEffect(new DropShadow(20, Color.color(0, 0, 0, 0.75)));

        Label badge = new Label("★ TURN-BASED EVOLUTION ROGUELIKE ★");
        badge.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #e0af68;");

        Label title = new Label("EVOLUTION ASCENDANT");
        title.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: #ffffff;");
        title.setEffect(new DropShadow(14, Color.web("#38bdf8", 0.85)));

        Label subtitle = new Label("From the Deep Ocean to the Stars");
        subtitle.setStyle("-fx-font-size: 14px; -fx-text-fill: #cbd5e1;");
        subtitle.setEffect(new DropShadow(8, Color.BLACK));

        TextField nameField = new TextField("Traveler");
        nameField.setMaxWidth(240);
        nameField.setAlignment(Pos.CENTER);
        nameField.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; "
                + "-fx-background-color: rgba(15, 23, 42, 0.75); "
                + "-fx-text-fill: #f8fafc; -fx-border-color: rgba(125, 207, 255, 0.6); -fx-border-width: 1.5; "
                + "-fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 8;");

        Button startBtn = new Button("▶  BEGIN EVOLUTION");
        String btnNormal = "-fx-background-color: linear-gradient(to right, #1e3a8a, #0284c7); "
                + "-fx-text-fill: #ffffff; -fx-font-size: 16px; "
                + "-fx-font-weight: bold; -fx-padding: 12 32; -fx-background-radius: 10; "
                + "-fx-border-color: #e0af68; -fx-border-width: 1.5; -fx-border-radius: 10; -fx-cursor: hand;";
        String btnHover = "-fx-background-color: linear-gradient(to right, #2563eb, #38bdf8); "
                + "-fx-text-fill: #ffffff; -fx-font-size: 16px; "
                + "-fx-font-weight: bold; -fx-padding: 12 32; -fx-background-radius: 10; "
                + "-fx-border-color: #fde047; -fx-border-width: 2; -fx-border-radius: 10; -fx-cursor: hand;";

        startBtn.setStyle(btnNormal);
        startBtn.setEffect(new DropShadow(12, Color.color(0, 0, 0, 0.7)));
        startBtn.setOnMouseEntered(_ -> {
            startBtn.setStyle(btnHover);
            startBtn.setScaleX(1.03);
            startBtn.setScaleY(1.03);
        });
        startBtn.setOnMouseExited(_ -> {
            startBtn.setStyle(btnNormal);
            startBtn.setScaleX(1.0);
            startBtn.setScaleY(1.0);
        });

        Button metaBtn = new Button();
        Runnable updateMetaLabel = () -> metaBtn.setText(
                "✦ ASTRAL UPGRADES  (◈ " + MetaProgression.getInstance().getAstralShards() + ")"
        );
        updateMetaLabel.run();

        String metaNormal = "-fx-background-color: rgba(30, 27, 75, 0.78); "
                + "-fx-text-fill: #e9d5ff; -fx-font-size: 13px; -fx-font-weight: bold; "
                + "-fx-padding: 8 22; -fx-background-radius: 9; "
                + "-fx-border-color: #bb9af7; -fx-border-width: 1.3; -fx-border-radius: 9; -fx-cursor: hand;";
        String metaHover = "-fx-background-color: rgba(76, 29, 149, 0.88); "
                + "-fx-text-fill: #ffffff; -fx-font-size: 13px; -fx-font-weight: bold; "
                + "-fx-padding: 8 22; -fx-background-radius: 9; "
                + "-fx-border-color: #fde047; -fx-border-width: 1.5; -fx-border-radius: 9; -fx-cursor: hand;";

        metaBtn.setStyle(metaNormal);
        metaBtn.setOnMouseEntered(_ -> metaBtn.setStyle(metaHover));
        metaBtn.setOnMouseExited(_ -> metaBtn.setStyle(metaNormal));
        metaBtn.setOnAction(_ -> MetaUpgradeDialog.show(updateMetaLabel));

        Runnable launchAction = () -> {
            String name = nameField.getText().trim().isEmpty() ? "Traveler" : nameField.getText().trim();
            onStartGame.accept(name);
        };

        startBtn.setOnAction(_ -> launchAction.run());
        nameField.setOnAction(_ -> launchAction.run());

        titlePanel.getChildren().addAll(badge, title, subtitle, nameField, startBtn, metaBtn);
        getChildren().add(titlePanel);
    }
}
