package se.william.firstgameturnbasedcard.ui;

import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.PauseTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.TranslateTransition;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.util.Duration;

public class CombatAnimator {

    public static void playLungeAnimation(Node node) {
        if (node == null) return;
        TranslateTransition lunge = new TranslateTransition(Duration.millis(130), node);
        lunge.setFromX(0);
        lunge.setByX(-24);
        lunge.setCycleCount(2);
        lunge.setAutoReverse(true);
        lunge.play();
    }

    public static void playShakeAnimation(Node node) {
        if (node == null) return;
        TranslateTransition shake = new TranslateTransition(Duration.millis(60), node);
        shake.setFromX(0);
        shake.setByX(10);
        shake.setCycleCount(4);
        shake.setAutoReverse(true);
        shake.play();
    }

    public static void spawnFloatingText(Pane floatingTextLayer, Node targetNode, String text, String colorHex) {
        if (floatingTextLayer == null || targetNode == null) return;
        Label popup = new Label(text);
        popup.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: " + colorHex + ";");
        popup.setEffect(new DropShadow(8, Color.BLACK));

        var bounds = targetNode.localToScene(targetNode.getBoundsInLocal());
        var localPos = floatingTextLayer.sceneToLocal(bounds.getMinX() + bounds.getWidth() / 2 - 38, bounds.getMinY());
        popup.setLayoutX(Math.max(10, localPos.getX()));
        popup.setLayoutY(Math.max(10, localPos.getY()));

        floatingTextLayer.getChildren().add(popup);

        TranslateTransition floatUp = new TranslateTransition(Duration.millis(1750), popup);
        floatUp.setByY(-55);

        PauseTransition holdVisible = new PauseTransition(Duration.millis(950));
        FadeTransition fade = new FadeTransition(Duration.millis(800), popup);
        fade.setFromValue(1.0);
        fade.setToValue(0.0);
        SequentialTransition fadeSequence = new SequentialTransition(holdVisible, fade);

        ParallelTransition anim = new ParallelTransition(floatUp, fadeSequence);
        anim.setOnFinished(e -> floatingTextLayer.getChildren().remove(popup));
        anim.play();
    }
}
