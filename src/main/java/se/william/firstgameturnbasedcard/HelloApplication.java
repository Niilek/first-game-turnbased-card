package se.william.firstgameturnbasedcard;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.scene.transform.Scale;
import javafx.stage.Stage;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) {
        // 16:9-proportioner (1440x810) fyller widescreen-skärmar kant-i-kant
        double baseWidth = 1580;
        double baseHeight = 840;


        GameUI gameRoot = new GameUI();
        gameRoot.setPrefSize(baseWidth, baseHeight);
        gameRoot.setMinSize(baseWidth, baseHeight);
        gameRoot.setMaxSize(baseWidth, baseHeight);

        StackPane letterboxContainer = new StackPane(gameRoot);
        letterboxContainer.setStyle("-fx-background-color: #16161e;");

        Scene scene = new Scene(letterboxContainer, baseWidth, baseHeight);

        Scale scale = new Scale(1, 1, baseWidth / 2.0, baseHeight / 2.0);
        gameRoot.getTransforms().add(scale);

        Runnable updateScale = () -> {
            double scaleX = scene.getWidth() / baseWidth;
            double scaleY = scene.getHeight() / baseHeight;
            double uniformScale = Math.min(scaleX, scaleY);
            scale.setX(uniformScale);
            scale.setY(uniformScale);
        };

        scene.widthProperty().addListener((obs, oldVal, newVal) -> updateScale.run());
        scene.heightProperty().addListener((obs, oldVal, newVal) -> updateScale.run());

        stage.setTitle("Evolution: Card Roguelike");
        stage.setScene(scene);
        stage.setMinWidth(960);
        stage.setMinHeight(540);
        stage.show();
        updateScale.run();

    }
}
