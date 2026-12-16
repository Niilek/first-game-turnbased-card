package se.william.firstgameturnbasedcard.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import java.util.function.Consumer;

public class StartScreen extends VBox {

    public StartScreen(String backgroundStyle, Consumer<String> onStartGame) {
        super(22);
        setAlignment(Pos.CENTER);
        setPadding(new Insets(40));
        setStyle(backgroundStyle);

        Label title = new Label("EVOLUTION: CARD ROGUELIKE");
        title.setStyle("-fx-font-size: 36px; -fx-font-weight: bold; -fx-text-fill: #7dcfff;");
        title.setEffect(new DropShadow(15, Color.BLACK));

        Label subtitle = new Label("From the Deep Ocean to the Stars — Enter your name:");
        subtitle.setStyle("-fx-font-size: 16px; -fx-text-fill: #c0caf5;");

        TextField nameField = new TextField("Traveler");
        nameField.setMaxWidth(280);
        nameField.setAlignment(Pos.CENTER);
        nameField.setStyle("-fx-font-size: 16px; -fx-background-color: #1f2335; -fx-text-fill: white; -fx-border-color: #7aa2f7; -fx-border-radius: 6; -fx-background-radius: 6; -fx-padding: 10;");

        // Vi återanvänder din egen knapp-styling via en hjälpklass
        Button startBtn = UIUtils.createStyledButton("Begin Evolution", "#9ece6a");
        startBtn.setOnAction(e -> {
            String name = nameField.getText().trim().isEmpty() ? "Traveler" : nameField.getText().trim();
            onStartGame.accept(name); // Meddelar GameUI att spelet ska starta med detta namn
        });

        getChildren().addAll(title, subtitle, nameField, startBtn);
    }
}
