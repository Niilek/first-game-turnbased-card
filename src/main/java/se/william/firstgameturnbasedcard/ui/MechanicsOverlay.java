package se.william.firstgameturnbasedcard.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.Window;
import se.william.firstgameturnbasedcard.model.GameBalance;

public class MechanicsOverlay {

    private static final String FONT_STACK = "'Segoe UI', 'Inter', 'Helvetica Neue', Arial, sans-serif";

    public static void show() {
        Stage stage = new Stage();
        stage.initStyle(StageStyle.TRANSPARENT);
        stage.initModality(Modality.APPLICATION_MODAL);

        Window owner = Window.getWindows().stream().filter(Window::isShowing).findFirst().orElse(null);
        if (owner != null) {
            stage.initOwner(owner);
        }

        double width = 840;
        double height = 680;

        VBox container = new VBox(16);
        container.setAlignment(Pos.TOP_CENTER);
        container.setPadding(new Insets(24, 30, 22, 30));
        container.setPrefSize(width, height);
        container.setMaxSize(width, height);
        container.setStyle("-fx-font-family: " + FONT_STACK + "; "
                + "-fx-background-color: linear-gradient(to bottom, #1f2335, #141622); "
                + "-fx-border-color: #e0af68; -fx-border-width: 2; -fx-border-radius: 16; -fx-background-radius: 16;");
        container.setEffect(new DropShadow(24, Color.BLACK));

        Label titleLbl = new Label("Combat & Evolution Codex");
        titleLbl.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: #e0af68;");

        Label subLbl = new Label("Complete reference for stats, defense layers, and combat mechanics");
        subLbl.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 14px; -fx-text-fill: #cbd5e1;");

        VBox headerBox = new VBox(4, titleLbl, subLbl);
        headerBox.setAlignment(Pos.CENTER);

        VBox entriesBox = new VBox(12);
        entriesBox.setPadding(new Insets(4, 8, 4, 4));
        entriesBox.getChildren().addAll(
                createMechanicRow(
                        "/images/icons/icon_dodge.png", "»", "#9ece6a",
                        "Dodge, Cash-In & Wind Strike",
                        new String[]{
                                "Evades incoming hits and Poison completely (starts capped at " + GameBalance.PLAYER_START_MAX_DODGE + "%, up to " + GameBalance.PLAYER_ABSOLUTE_MAX_DODGE + "%).",
                                "Wind Strike / Gale Tempest consume temporary Combat Dodge above Base Dodge (+1 dmg & +3% Weaken per 3%).",
                                "Gain +" + GameBalance.BATTLE_VICTORY_DODGE_GAIN + "% Saved Run Dodge per victory — spend " + GameBalance.CASH_IN_DODGE_EVOLUTION_COST + "%+ after battle for permanent upgrades."
                        }
                ),
                createMechanicRow(
                        "/images/icons/icon_block.png", "◈", "#7aa2f7",
                        "Block & Thorns (Temporary Shield)",
                        new String[]{
                                "Absorbs remaining damage AFTER Armor has reduced the hit, then resets to 0 next turn.",
                                "Cards like Iron Brace (and shifted ⇄ Armor cards) grant Thorns for 1 turn, reflecting damage on every hit taken.",
                                "Fully blocking an enemy Poison Attack halves the incoming Poison stacks."
                        }
                ),
                createMechanicRow(
                        "/images/icons/icon_armor.png", "⛨", "#7dcfff",
                        "Armor, Shifting Cards (⇄) & Poison Resistance",
                        new String[]{
                                "Reduces incoming physical damage FIRST (before Block is used) and lasts the entire battle (up to " + GameBalance.PLAYER_MAX_ARMOR + " max).",
                                "Shifting Armor cards (⇄) grant permanent battle Armor on their first play, then shift into Block + Thorns for the rest of the fight.",
                                "Armor Penetration ignores an equal amount of enemy Armor (down to 0); each Armor point also grants +" + GameBalance.ARMOR_POISON_RESIST_PER_POINT + "% Poison Resist."
                        }
                ),
                createMechanicRow(
                        "/images/icons/icon_poison.png", "☠", "#9ece6a",
                        "Poison (True Damage Over Time)",
                        new String[]{
                                "Ignores Block and Armor, dealing stack damage and ticking down by 1 each turn.",
                                "Enemy Poison caps scale per Act (6 → 8 → 11 → 14; Venom Burst adds +" + GameBalance.CATALYST_EXTRA_CAP + "). Each enemy Armor adds +8% Poison Resist.",
                                "Ticks at end of turn on you (-" + GameBalance.POTION_POISON_CLEANSE + " stacks via Healing Potions)."
                        }
                ),
                createMechanicRow(
                        "/images/icons/icon_shieldbash.png", "⚔", "#e0af68",
                        "Shield Bash & Armor Shred",
                        new String[]{
                                "Consumes 50% of your current Block (leaving half to protect you) and deals 50%–65% of total Block + Armor damage.",
                                "Applies -1 to -4 Enemy Armor Shred (at 5 / 10 Block thresholds) BEFORE dealing damage.",
                                "Shredding enemy Armor below 0 increases physical damage taken and lowers their Poison Resistance."
                        }
                ),
                createMechanicRow(
                        "/images/icons/icon_energy.png", "⚡", "#ff9e64",
                        "Archetypes, Energy & Boss Evolution",
                        new String[]{
                                "Choose a Starting Archetype (2 signature cards) + 1 bonus card; new card drafts appear on Fight #2 and after Act Bosses.",
                                "Defeating the Act 1 Boss permanently grants +1 Base Energy (up to " + GameBalance.PLAYER_MAX_ENERGY + " max via Dodge Cash-In).",
                                "Elites and Act Bosses grant +5 Max HP permanently; Bosses also reward a permanent Boss Relic."
                        }
                )
        );

        ScrollPane scroll = new ScrollPane(entriesBox);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent; -fx-border-color: transparent;");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        Button closeBtn = UIUtils.createCosmicButton("Got it!", "#292e42", "#1a1b26", "#e0af68");
        closeBtn.setPrefWidth(180);
        closeBtn.setOnAction(_ -> stage.close());

        container.getChildren().addAll(headerBox, scroll, closeBtn);

        StackPane root = new StackPane(container);
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color: rgba(10, 11, 18, 0.80);");

        Scene scene = new Scene(root);
        scene.setFill(Color.TRANSPARENT);
        stage.setScene(scene);

        if (owner != null) {
            stage.setX(owner.getX() + (owner.getWidth() - (width + 40)) / 2.0);
            stage.setY(owner.getY() + (owner.getHeight() - (height + 40)) / 2.0);
        }
        stage.showAndWait();
    }

    private static HBox createMechanicRow(String iconPath, String fallback, String accentHex, String title, String[] bullets) {
        HBox row = new HBox(16);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(14, 18, 14, 18));
        row.setStyle("-fx-background-color: #16161e; -fx-border-color: " + accentHex + "55; "
                + "-fx-border-width: 1.5; -fx-border-radius: 12; -fx-background-radius: 12;");

        StackPane iconBox = new StackPane();
        iconBox.setPrefSize(52, 52);
        iconBox.setMinSize(52, 52);
        iconBox.setStyle("-fx-background-color: #1f2335; -fx-border-color: " + accentHex + "99; "
                + "-fx-border-width: 1.5; -fx-border-radius: 12; -fx-background-radius: 12;");

        ImageView iv = UIUtils.loadImageView(iconPath, 32, 32);
        if (iv != null) {
            iconBox.getChildren().add(iv);
        } else {
            Label fb = new Label(fallback);
            fb.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: " + accentHex + ";");
            iconBox.getChildren().add(fb);
        }

        VBox textCol = new VBox(6);
        Label titleLbl = new Label(title);
        titleLbl.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 16.5px; -fx-font-weight: bold; -fx-text-fill: " + accentHex + ";");

        VBox bulletsCol = new VBox(4);
        for (String b : bullets) {
            Label bLbl = new Label("•  " + b);
            bLbl.setWrapText(true);
            bLbl.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 14.5px; -fx-text-fill: #f8fafc;");
            bulletsCol.getChildren().add(bLbl);
        }

        textCol.getChildren().addAll(titleLbl, bulletsCol);
        HBox.setHgrow(textCol, Priority.ALWAYS);

        row.getChildren().addAll(iconBox, textCol);
        return row;
    }
}