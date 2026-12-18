package se.william.firstgameturnbasedcard;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.scene.transform.Scale;
import javafx.stage.Stage;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) {
        double baseWidth = 1580;
        double baseHeight = 840;

        GameUI gameRoot = new GameUI();
        gameRoot.setPrefSize(baseWidth, baseHeight);
        gameRoot.setMinSize(baseWidth, baseHeight);
        gameRoot.setMaxSize(baseWidth, baseHeight);

        Pane letterboxContainer = new Pane(gameRoot);
        letterboxContainer.setStyle("-fx-background-color: #16161e;");

        Scene scene = new Scene(letterboxContainer, 1280, 720);

        Scale scale = new Scale(1, 1, 0, 0);
        gameRoot.getTransforms().add(scale);

        Runnable updateScale = () -> {
            double sceneW = scene.getWidth();
            double sceneH = scene.getHeight();
            double uniformScale = Math.min(sceneW / baseWidth, sceneH / baseHeight);

            scale.setX(uniformScale);
            scale.setY(uniformScale);

            // Centrera exakt utifrån den SKALADE bredden och höjden
            double scaledW = baseWidth * uniformScale;
            double scaledH = baseHeight * uniformScale;
            gameRoot.setLayoutX((sceneW - scaledW) / 2.0);
            gameRoot.setLayoutY((sceneH - scaledH) / 2.0);
        };

        scene.widthProperty().addListener((obs, oldVal, newVal) -> updateScale.run());
        scene.heightProperty().addListener((obs, oldVal, newVal) -> updateScale.run());

        stage.setTitle("Evolution: Card Roguelike");
        stage.setScene(scene);
        stage.setMinWidth(960);
        stage.setMinHeight(540);
        stage.setMaximized(true);
        stage.show();
        updateScale.run();
    }
}
