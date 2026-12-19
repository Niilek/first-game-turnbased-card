package se.william.firstgameturnbasedcard.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;

import java.util.List;

public class TutorialScreen extends VBox {

    private record RuleItem(String iconPath, String fallback, String accent, String heading, String body) {}
    private record Pillar(String badgeText, String title, String accentHex, List<RuleItem> rules) {}

    public TutorialScreen(String playerName, Runnable onFinish) {
        super(18);
        setAlignment(Pos.CENTER);
        setPadding(new Insets(24, 32, 24, 32));
        setStyle(UIUtils.getBackgroundImageStyle("/images/backgrounds/bg_title.png", 1));

        // --- TOPP-RUBRIK ---
        Label welcomeLbl = new Label("Welcome, " + playerName + " — Quick Guide");
        welcomeLbl.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #7dcfff;");

        Label titleLbl = new Label("How to Play Evolution Ascendant");
        titleLbl.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #e0af68;");
        titleLbl.setEffect(new DropShadow(12, Color.BLACK));

        VBox headerBox = new VBox(4, welcomeLbl, titleLbl);
        headerBox.setAlignment(Pos.CENTER);

        // --- TRE PELARE / KORT BREVID VARANDRA ---
        List<Pillar> pillars = List.of(
                new Pillar(
                        "1 • COMBAT",
                        "Attacks & Cards",
                        "#f7768e",
                        List.of(
                                new RuleItem(
                                        "/images/icons/icon_attack.png", "⚔", "#f7768e",
                                        "Target & Play Cards",
                                        "Select an enemy, then play cards using Energy. Damage & Block roll within each card's range."
                                ),
                                new RuleItem(
                                        "/images/icons/icon_energy.png", "✦", "#ff9e64",
                                        "Killing Blows & Special Cards",
                                        "Landing a finishing blow triggers bonus effects, and special cards like Shield Bash scale with your defense."
                                )
                        )
                ),
                new Pillar(
                        "2 • DEFENSE",
                        "Block vs. Armor",
                        "#7aa2f7",
                        List.of(
                                new RuleItem(
                                        "/images/icons/icon_block.png", "⛨", "#7aa2f7",
                                        "Block (Temporary)",
                                        "Absorbs incoming damage before HP is touched, but resets to 0 at the end of the turn."
                                ),
                                new RuleItem(
                                        "/images/icons/icon_armor.png", "◈", "#7dcfff",
                                        "Armor (Permanent)",
                                        "Reduces every incoming hit by your Armor value and persists across turns for the entire battle."
                                )
                        )
                ),
                new Pillar(
                        "3 • MECHANICS",
                        "Stats & Tooltips",
                        "#e0af68",
                        List.of(
                                new RuleItem(
                                        "/images/icons/icon_dodge.png", "»", "#9ece6a",
                                        "Dodge & Poison",
                                        "Dodge evades attacks completely. Poison deals damage each turn, ignoring both Block and Armor."
                                ),
                                new RuleItem(
                                        "/images/icons/icon_backpack.png", "?", "#e0af68",
                                        "Hover Icons & Click '?'",
                                        "Hover over any icon in combat for quick stats, or click '?' in the top-right corner anytime."
                                )
                        )
                )
        );



        HBox columnsBox = new HBox(18);
        columnsBox.setAlignment(Pos.CENTER);
        columnsBox.setMaxWidth(1280);

        for (Pillar p : pillars) {
            VBox col = buildPillarCard(p);
            HBox.setHgrow(col, Priority.ALWAYS);
            columnsBox.getChildren().add(col);
        }

        // --- START-KNAPP LÄNGST NER ---
        Button startBtn = UIUtils.createCosmicButton(
                "Got it — Begin Evolution Draft ->",
                "/images/icons/icon_energy.png",
                "#1e3a8a", "#172554", "#e0af68"
        );
        startBtn.setPrefWidth(310);
        startBtn.setOnAction(e -> onFinish.run());

        getChildren().addAll(headerBox, columnsBox, startBtn);
    }

    private VBox buildPillarCard(Pillar pillar) {
        VBox card = new VBox(12);
        card.setAlignment(Pos.TOP_CENTER);
        card.setPadding(new Insets(18, 18, 20, 18));
        card.setPrefWidth(390);
        card.setMaxWidth(420);
        card.setStyle("-fx-background-color: linear-gradient(to bottom, rgba(26, 29, 46, 0.93), rgba(15, 17, 26, 0.96)); "
                + "-fx-border-color: " + pillar.accentHex() + "99; -fx-border-width: 2; "
                + "-fx-border-radius: 16; -fx-background-radius: 16;");
        card.setEffect(new DropShadow(18, Color.color(0, 0, 0, 0.85)));

        Label stepBadge = new Label(pillar.badgeText());
        stepBadge.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: " + pillar.accentHex() + "; "
                + "-fx-background-color: rgba(16, 18, 28, 0.85); -fx-padding: 3 10; -fx-background-radius: 10;");

        Label colTitle = new Label(pillar.title());
        colTitle.setStyle("-fx-font-size: 19px; -fx-font-weight: bold; -fx-text-fill: #f8fafc;");

        VBox header = new VBox(4, stepBadge, colTitle);
        header.setAlignment(Pos.CENTER);
        header.setPadding(new Insets(0, 0, 4, 0));

        card.getChildren().add(header);

        for (RuleItem item : pillar.rules()) {
            card.getChildren().add(buildRuleRow(item));
        }

        return card;
    }

    private HBox buildRuleRow(RuleItem item) {
        HBox row = new HBox(12);
        row.setAlignment(Pos.TOP_LEFT);
        row.setPadding(new Insets(10, 12, 10, 12));
        row.setStyle("-fx-background-color: #16161e; -fx-border-color: " + item.accent() + "44; "
                + "-fx-border-width: 1.3; -fx-border-radius: 10; -fx-background-radius: 10;");
        VBox.setVgrow(row, Priority.ALWAYS);

        StackPane iconHolder = new StackPane();
        iconHolder.setPrefSize(40, 40);
        iconHolder.setMinSize(40, 40);
        iconHolder.setStyle("-fx-background-color: #1f2335; -fx-border-color: " + item.accent() + "88; "
                + "-fx-border-width: 1.3; -fx-border-radius: 9; -fx-background-radius: 9;");

        ImageView iv = UIUtils.loadImageView(item.iconPath(), 26, 26);
        if (iv != null) {
            iconHolder.getChildren().add(iv);
        } else {
            Label fb = new Label(item.fallback());
            fb.setStyle("-fx-font-size: 17px; -fx-font-weight: bold; -fx-text-fill: " + item.accent() + ";");
            iconHolder.getChildren().add(fb);
        }

        VBox textCol = new VBox(3);
        Label hLbl = new Label(item.heading());
        hLbl.setWrapText(true);
        hLbl.setStyle("-fx-font-size: 13.5px; -fx-font-weight: bold; -fx-text-fill: " + item.accent() + ";");

        Label bLbl = new Label(item.body());
        bLbl.setWrapText(true);
        bLbl.setStyle("-fx-font-size: 12px; -fx-line-spacing: 1px; -fx-text-fill: #c0caf5;");

        textCol.getChildren().addAll(hLbl, bLbl);
        HBox.setHgrow(textCol, Priority.ALWAYS);

        row.getChildren().addAll(iconHolder, textCol);
        return row;
    }
}
