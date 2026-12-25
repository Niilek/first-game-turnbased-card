package se.william.firstgameturnbasedcard;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCombination;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.Pane;
import javafx.scene.transform.Scale;
import javafx.stage.Stage;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) {
        double baseWidth = 1580;
        double baseHeight = 840;

        GameUI gameRoot = new GameUI();
        Pane letterboxContainer = new Pane(gameRoot);
        letterboxContainer.setStyle("-fx-background-color: #11131d;");

        Scene scene = new Scene(letterboxContainer, 1920, 1080);

        Scale scale = new Scale(1, 1, 0, 0);
        gameRoot.getTransforms().add(scale);

        Runnable updateScale = () -> {
            double sceneW = scene.getWidth();
            double sceneH = scene.getHeight();
            if (sceneW <= 0 || sceneH <= 0) return;

            double aspect = sceneW / sceneH;
            double baseAspect = baseWidth / baseHeight;

            double targetW;
            double targetH;
            if (aspect >= baseAspect) {
                // Bredare skärm (t.ex. 16:9 eller ultrawide): fyll hela bredden kant-i-kant
                targetH = baseHeight;
                targetW = Math.round(baseHeight * aspect);
            } else {
                // Högre skärm: fyll hela höjden kant-i-kant
                targetW = baseWidth;
                targetH = Math.round(baseWidth / aspect);
            }

            gameRoot.setPrefSize(targetW, targetH);
            gameRoot.setMinSize(targetW, targetH);
            gameRoot.setMaxSize(targetW, targetH);

            double uniformScale = sceneW / targetW;
            scale.setX(uniformScale);
            scale.setY(uniformScale);

            gameRoot.setLayoutX(0);
            gameRoot.setLayoutY(0);
        };

        scene.widthProperty().addListener((_, _, _) -> updateScale.run());
        scene.heightProperty().addListener((_, _, _) -> updateScale.run());

        // Växla mellan Fullscreen och Fönsterläge med F11 eller Alt+Enter
        scene.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.F11 || (event.getCode() == KeyCode.ENTER && event.isAltDown())) {
                stage.setFullScreen(!stage.isFullScreen());
                event.consume();
            }
        });

        stage.setTitle("Evolution Ascendant");
        stage.setScene(scene);
        stage.setMinWidth(960);
        stage.setMinHeight(540);
        stage.setFullScreenExitHint("");
        stage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);
        stage.setFullScreen(true);
        stage.show();
        updateScale.run();
    }
}
