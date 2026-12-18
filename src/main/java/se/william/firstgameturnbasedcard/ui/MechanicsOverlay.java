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

public class MechanicsOverlay {

    public static void show() {
        Stage stage = new Stage();
        stage.initStyle(StageStyle.TRANSPARENT);
        stage.initModality(Modality.APPLICATION_MODAL);

        Window owner = Window.getWindows().stream().filter(Window::isShowing).findFirst().orElse(null);
        if (owner != null) {
            stage.initOwner(owner);
        }

        double width = 680;
        double height = 560;

        VBox container = new VBox(14);
        container.setAlignment(Pos.TOP_CENTER);
        container.setPadding(new Insets(22, 26, 20, 26));
        container.setPrefSize(width, height);
        container.setMaxSize(width, height);
        container.setStyle("-fx-background-color: linear-gradient(to bottom, #1f2335, #141622); "
                + "-fx-border-color: #e0af68; -fx-border-width: 2; -fx-border-radius: 16; -fx-background-radius: 16;");
        container.setEffect(new DropShadow(24, Color.BLACK));

        Label titleLbl = new Label("Combat & Evolution Guide");
        titleLbl.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #e0af68;");
        Label subLbl = new Label("How stats, defense, and combat mechanics work:");
        subLbl.setStyle("-fx-font-size: 13px; -fx-text-fill: #a9b1d6;");
        VBox headerBox = new VBox(4, titleLbl, subLbl);
        headerBox.setAlignment(Pos.CENTER);

        VBox entriesBox = new VBox(10);
        entriesBox.setPadding(new Insets(6));
        entriesBox.getChildren().addAll(
                createMechanicRow(
                        "/images/icons/icon_block.png", "◈", "#7aa2f7",
                        "Block (Temporary Shield)",
                        "Absorbs incoming damage before HP or Armor is touched. Resets to 0 at the start of your next turn."
                ),
                createMechanicRow(
                        "/images/icons/icon_armor.png", "⛨", "#7dcfff",
                        "Armor (Permanent Damage Reduction)",
                        "Reduces every incoming hit by your Armor value. Unlike Block, Armor persists across turns for the entire battle!"
                ),
                createMechanicRow(
                        "/images/icons/icon_dodge.png", "»", "#9ece6a",
                        "Dodge (Evasion & Cash-In)",
                        "Percentage chance to completely avoid an enemy attack (0 damage). Winning battles grants +5% Dodge — reach 15%+ to cash it in for permanent upgrades!"
                ),
                createMechanicRow(
                        "/images/icons/icon_poison.png", "☠", "#9ece6a",
                        "Poison (Damage Over Time)",
                        "Deals damage equal to the Poison stacks at the start of the enemy's turn, ignoring Block and Armor, then decreases by 1."
                ),
                createMechanicRow(
                        "/images/icons/icon_poison_res.png", "🛡☠", "#bb9af7",
                        "Poison Resistance",
                        "Percentage chance for an enemy to resist new Poison applications. High-tier beasts and cosmic bosses often resist poison."
                ),
                createMechanicRow(
                        "/images/icons/icon_shield_bash.png", "⚔", "#e0af68",
                        "Shield Bash & Killing Blow",
                        "Shield Bash deals bonus damage equal to your current Block. Killing Blow cards grant extra rewards if they land the final hit on an enemy!"
                ),
                createMechanicRow(
                        "/images/icons/icon_energy.png", "⚡", "#e0af68",
                        "Energy & Consumables",
                        "Refills every turn to play cards from your hand. You may also use up to 1 consumable item per battle from your inventory."
                )
        );

        ScrollPane scroll = new ScrollPane(entriesBox);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent; -fx-border-color: transparent;");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        Button closeBtn = UIUtils.createCosmicButton("Got it!", "#292e42", "#1a1b26", "#e0af68");
        closeBtn.setPrefWidth(150);
        closeBtn.setOnAction(e -> stage.close());

        container.getChildren().addAll(headerBox, scroll, closeBtn);

        StackPane root = new StackPane(container);
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color: rgba(10, 11, 18, 0.75);");

        Scene scene = new Scene(root);
        scene.setFill(Color.TRANSPARENT);
        stage.setScene(scene);

        if (owner != null) {
            stage.setX(owner.getX() + (owner.getWidth() - (width + 40)) / 2.0);
            stage.setY(owner.getY() + (owner.getHeight() - (height + 40)) / 2.0);
        }
        stage.showAndWait();
    }

    private static HBox createMechanicRow(String iconPath, String fallback, String accentHex, String title, String description) {
        HBox row = new HBox(14);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(10, 14, 10, 14));
        row.setStyle("-fx-background-color: #16161e; -fx-border-color: " + accentHex + "44; "
                + "-fx-border-width: 1.5; -fx-border-radius: 10; -fx-background-radius: 10;");

        StackPane iconBox = new StackPane();
        iconBox.setPrefSize(44, 44);
        iconBox.setMinSize(44, 44);
        iconBox.setStyle("-fx-background-color: #1f2335; -fx-border-color: " + accentHex + "88; "
                + "-fx-border-width: 1.5; -fx-border-radius: 10; -fx-background-radius: 10;");

        ImageView iv = UIUtils.loadImageView(iconPath, 28, 28);
        if (iv != null) {
            iconBox.getChildren().add(iv);
        } else {
            Label fb = new Label(fallback);
            fb.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: " + accentHex + ";");
            iconBox.getChildren().add(fb);
        }

        VBox textCol = new VBox(3);
        Label titleLbl = new Label(title);
        titleLbl.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + accentHex + ";");

        Label descLbl = new Label(description);
        descLbl.setWrapText(true);
        descLbl.setStyle("-fx-font-size: 12.5px; -fx-text-fill: #c0caf5;");

        textCol.getChildren().addAll(titleLbl, descLbl);
        HBox.setHgrow(textCol, Priority.ALWAYS);

        row.getChildren().addAll(iconBox, textCol);
        return row;
    }
}
