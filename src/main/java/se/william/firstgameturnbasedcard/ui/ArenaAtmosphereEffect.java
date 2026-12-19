package se.william.firstgameturnbasedcard.ui;

import javafx.animation.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.util.Duration;
import se.william.firstgameturnbasedcard.SoundManager;

import java.util.Random;

public class ArenaAtmosphereEffect {

    private static final Random RAND = new Random();

    public static Pane createForAct(int act, boolean isBoss) {
        Pane layer = new Pane();
        layer.setMouseTransparent(true); // Blockerar aldrig musklick på fiender eller kort

        switch (act) {
            case 1 -> spawnOceanBubbles(layer, isBoss);
            case 2 -> spawnWildlandFireflies(layer, isBoss);
            case 3 -> spawnRuinsSunshowers(layer, isBoss);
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

    // ACT 3: Långsamt, tungt urtidsregn med avlägsna blixtar och åska
    private static void spawnRuinsSunshowers(Pane layer, boolean isBoss) {
        SoundManager.play(SoundManager.SoundEffect.THUNDER);
        // 1. Glesare, större och långsammare regnstråk
        int rainCount = isBoss ? 26 : 16;
        double windOffsetX = isBoss ? -160 : -95;

        for (int i = 0; i < rainCount; i++) {
            double dropLen = (isBoss ? 28 : 22) + RAND.nextDouble() * 14;
            Line drop = new Line(0, 0, windOffsetX * 0.05, dropLen);
            drop.setStroke(Color.web("#bae6fd", isBoss ? 0.36 : 0.26));
            drop.setStrokeWidth(2.2); // Tjockare, tydligare droppar
            drop.setStrokeLineCap(javafx.scene.shape.StrokeLineCap.ROUND);

            drop.setLayoutX(RAND.nextDouble() * 1750);
            drop.setLayoutY(-50 - RAND.nextDouble() * 180);
            layer.getChildren().add(drop);

            double fallTime = (isBoss ? 1.8 : 2.5) + RAND.nextDouble() * 1.1; // Betydligt långsammare
            TranslateTransition fall = new TranslateTransition(Duration.seconds(fallTime), drop);
            fall.setByX(windOffsetX);
            fall.setByY(780);
            fall.setInterpolator(Interpolator.LINEAR);
            fall.setDelay(Duration.seconds(RAND.nextDouble() * 2.5));
            fall.setCycleCount(Animation.INDEFINITE);
            fall.play();
        }

        // 2. Avlägsen blixt som triggar ett mjukt åskmuller
        javafx.scene.shape.Rectangle flashOverlay = new javafx.scene.shape.Rectangle(1800, 800);
        flashOverlay.setFill(Color.web("#e0f2fe"));
        flashOverlay.setOpacity(0.0);
        flashOverlay.setMouseTransparent(true);
        layer.getChildren().add(flashOverlay);

        Timeline lightningLoop = new Timeline(
                new KeyFrame(Duration.seconds(12), new KeyValue(flashOverlay.opacityProperty(), 0.0)),
                new KeyFrame(Duration.seconds(12.08), e -> {
                    // Spelar åskljudet (stoppar automatiskt om spelaren lämnat Act 3)
                    if (layer.getScene() != null) {
                        SoundManager.play(SoundManager.SoundEffect.THUNDER);
                    }
                }, new KeyValue(flashOverlay.opacityProperty(), isBoss ? 0.16 : 0.10)),
                new KeyFrame(Duration.seconds(12.18), new KeyValue(flashOverlay.opacityProperty(), 0.02)),
                new KeyFrame(Duration.seconds(12.26), new KeyValue(flashOverlay.opacityProperty(), isBoss ? 0.12 : 0.07)),
                new KeyFrame(Duration.seconds(12.65), new KeyValue(flashOverlay.opacityProperty(), 0.0))
        );
        lightningLoop.setCycleCount(Animation.INDEFINITE);
        lightningLoop.play();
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
