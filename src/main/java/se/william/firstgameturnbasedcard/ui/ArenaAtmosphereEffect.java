package se.william.firstgameturnbasedcard.ui;

import javafx.animation.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.util.Duration;

import java.util.Random;

public class ArenaAtmosphereEffect {

    private static final Random RAND = new Random();

    public static Pane createForAct(int act, boolean isBoss) {
        Pane layer = new Pane();
        layer.setMouseTransparent(true); // Blockerar aldrig musklick på fiender eller kort

        switch (act) {
            case 1 -> spawnOceanBubbles(layer, isBoss);
            case 2 -> spawnWildlandFireflies(layer, isBoss);
            case 3 -> spawnMountainSnow(layer, isBoss);
            default -> spawnCosmicStars(layer, isBoss);
        }

        return layer;
    }

    // ACT 1: Bubblor som stiger från havsbotten och gungar lätt i sidled
    private static void spawnOceanBubbles(Pane layer, boolean isBoss) {
        int count = isBoss ? 28 : 18;
        for (int i = 0; i < count; i++) {
            double radius = 3.0 + RAND.nextDouble() * 6.5;
            Circle bubble = new Circle(radius);
            bubble.setFill(Color.web("#7dcfff", 0.14 + RAND.nextDouble() * 0.16));
            bubble.setStroke(Color.web("#bae6fd", 0.45));
            bubble.setStrokeWidth(1.0);

            double startX = 80 + RAND.nextDouble() * 1420;
            double startY = 580 + RAND.nextDouble() * 160;
            bubble.setLayoutX(startX);
            bubble.setLayoutY(startY);
            layer.getChildren().add(bubble);

            double riseTime = (isBoss ? 4.5 : 6.5) + RAND.nextDouble() * 5.0;
            TranslateTransition rise = new TranslateTransition(Duration.seconds(riseTime), bubble);
            rise.setFromY(0);
            rise.setToY(-620 - RAND.nextDouble() * 120);
            rise.setInterpolator(Interpolator.LINEAR);

            // Lätt sidogungning som en riktig bubbla
            TranslateTransition sway = new TranslateTransition(Duration.seconds(1.8 + RAND.nextDouble()), bubble);
            sway.setFromX(-12);
            sway.setToX(12);
            sway.setAutoReverse(true);
            sway.setCycleCount(Animation.INDEFINITE);

            FadeTransition fade = new FadeTransition(Duration.seconds(riseTime), bubble);
            fade.setFromValue(0.0);
            fade.setToValue(0.85);
            fade.setAutoReverse(true);
            fade.setCycleCount(2);

            ParallelTransition loop = new ParallelTransition(rise, fade);
            loop.setDelay(Duration.seconds(RAND.nextDouble() * 5.0));
            loop.setCycleCount(Animation.INDEFINITE);

            sway.play();
            loop.play();
        }
    }

    // ACT 2: Varma, pulserande eldflugor / solpartiklar
    private static void spawnWildlandFireflies(Pane layer, boolean isBoss) {
        int count = isBoss ? 24 : 16;
        String glowHex = isBoss ? "#ff9e64" : "#fde047";

        for (int i = 0; i < count; i++) {
            Circle mote = new Circle(2.5 + RAND.nextDouble() * 3.0, Color.web(glowHex, 0.85));
            mote.setEffect(new DropShadow(10, Color.web(glowHex)));
            mote.setLayoutX(100 + RAND.nextDouble() * 1380);
            mote.setLayoutY(100 + RAND.nextDouble() * 480);
            layer.getChildren().add(mote);

            TranslateTransition drift = new TranslateTransition(Duration.seconds(4 + RAND.nextDouble() * 4), mote);
            drift.setByX((RAND.nextDouble() - 0.5) * 90);
            drift.setByY((RAND.nextDouble() - 0.5) * 60);
            drift.setAutoReverse(true);
            drift.setCycleCount(Animation.INDEFINITE);

            FadeTransition pulse = new FadeTransition(Duration.seconds(1.5 + RAND.nextDouble() * 2.0), mote);
            pulse.setFromValue(0.15);
            pulse.setToValue(0.95);
            pulse.setAutoReverse(true);
            pulse.setCycleCount(Animation.INDEFINITE);

            drift.play();
            pulse.play();
        }
    }

    // ACT 3: Snöflingor / vindstråk som driver snett neråt
    private static void spawnMountainSnow(Pane layer, boolean isBoss) {
        int count = isBoss ? 34 : 22;
        for (int i = 0; i < count; i++) {
            Circle flake = new Circle(2.0 + RAND.nextDouble() * 2.5, Color.web("#f8fafc", 0.55));
            flake.setLayoutX(RAND.nextDouble() * 1650);
            flake.setLayoutY(-20 - RAND.nextDouble() * 120);
            layer.getChildren().add(flake);

            double fallTime = (isBoss ? 3.5 : 5.5) + RAND.nextDouble() * 3.5;
            TranslateTransition fall = new TranslateTransition(Duration.seconds(fallTime), flake);
            fall.setByX(isBoss ? -220 : -110);
            fall.setByY(720);
            fall.setInterpolator(Interpolator.LINEAR);
            fall.setDelay(Duration.seconds(RAND.nextDouble() * 4.0));
            fall.setCycleCount(Animation.INDEFINITE);
            fall.play();
        }
    }

    // ACT 4: Blinkande stjärnor och kosmiskt stoft
    private static void spawnCosmicStars(Pane layer, boolean isBoss) {
        int count = isBoss ? 32 : 22;
        for (int i = 0; i < count; i++) {
            String color = (i % 3 == 0) ? "#bb9af7" : (i % 3 == 1 ? "#7dcfff" : "#ffffff");
            Circle star = new Circle(1.5 + RAND.nextDouble() * 2.2, Color.web(color, 0.8));
            star.setEffect(new DropShadow(8, Color.web(color)));
            star.setLayoutX(60 + RAND.nextDouble() * 1460);
            star.setLayoutY(40 + RAND.nextDouble() * 520);
            layer.getChildren().add(star);

            FadeTransition twinkle = new FadeTransition(Duration.seconds(1.2 + RAND.nextDouble() * 2.5), star);
            twinkle.setFromValue(0.1);
            twinkle.setToValue(1.0);
            twinkle.setAutoReverse(true);
            twinkle.setCycleCount(Animation.INDEFINITE);
            twinkle.setDelay(Duration.seconds(RAND.nextDouble() * 2.0));
            twinkle.play();
        }
    }
}
