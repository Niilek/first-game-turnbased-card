package se.william.firstgameturnbasedcard;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) {
        GameUI root = new GameUI();
        Scene scene = new Scene(root, 1050, 720);
        stage.setTitle("Turn-Based Card Roguelike");
        stage.setScene(scene);
        stage.show();
    }
}
