package se.william.firstgameturnbasedcard.ui;

import javafx.animation.*;
import javafx.scene.effect.BlendMode;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.StrokeLineCap;
import javafx.util.Duration;
import se.william.firstgameturnbasedcard.SoundManager;
import se.william.firstgameturnbasedcard.model.Biome;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class ArenaAtmosphereEffect {

    private static final Random RAND = new Random();

    public static Pane createForAct(int act, boolean isBoss) {
        return createForBiome(Biome.getStandardBiomeForAct(act), isBoss);
    }

    public static Pane createForBiome(Biome biome, boolean isBoss) {
        Pane layer = new Pane();
        layer.setMouseTransparent(true);

        List<Animation> activeAnimations = new ArrayList<>();

        switch (biome) {
            case OCEAN -> spawnOceanBubbles(layer, isBoss, activeAnimations);
            case FOREST -> spawnWildlandFireflies(layer, isBoss, activeAnimations);
            case FORGE -> spawnForgeEmbers(layer, isBoss, activeAnimations);
            case TEMPLE -> spawnRuinsSunshowers(layer, isBoss, activeAnimations);
            case MOUNTAIN -> spawnMountainSnow(layer, isBoss, activeAnimations);
            case SPACE -> spawnCosmicStars(layer, isBoss, activeAnimations);
        }

        // Stoppa och frigör alla animationer direkt när lagret tas bort från skärmen
        layer.sceneProperty().addListener((_, _, newScene) -> {
            if (newScene == null) {
                for (Animation anim : activeAnimations) {
                    anim.stop();
                }
                activeAnimations.clear();
                layer.getChildren().clear();
            }
        });

        return layer;
    }

    private static void spawnOceanBubbles(Pane layer, boolean isBoss, List<Animation> animations) {
        int count = isBoss ? 28 : 18;
        for (int i = 0; i < count; i++) {
            double radius = 3.0 + RAND.nextDouble() * 6.5;
            Circle bubble = new Circle(radius);
            bubble.setFill(Color.web("#7dcfff", 0.14 + RAND.nextDouble() * 0.16));
            bubble.setStroke(Color.web("#bae6fd", 0.45));
            bubble.setStrokeWidth(1.0);

            bubble.setLayoutX(80 + RAND.nextDouble() * 1420);
            bubble.setLayoutY(580 + RAND.nextDouble() * 160);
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
            animations.add(sway);
            animations.add(loop);
        }
    }

    private static void spawnWildlandFireflies(Pane layer, boolean isBoss, List<Animation> animations) {
        int count = isBoss ? 24 : 16;
        String glowHex = isBoss ? "#ff9e64" : "#fde047";

        for (int i = 0; i < count; i++) {
            double r = 2.5 + RAND.nextDouble() * 3.0;
            Circle mote = new Circle(r, Color.web(glowHex, 0.85));
            // Lättviktig glöd utan CPU-tung DropShadow
            mote.setBlendMode(BlendMode.ADD);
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
            animations.add(drift);
            animations.add(pulse);
        }
    }

    private static void spawnForgeEmbers(Pane layer, boolean isBoss, List<Animation> animations) {
        int count = isBoss ? 34 : 20;
        for (int i = 0; i < count; i++) {
            String emberColor = (i % 3 == 0) ? "#f97316" : (i % 3 == 1 ? "#fbbf24" : "#ef4444");
            Circle ember = new Circle(1.8 + RAND.nextDouble() * 2.8, Color.web(emberColor, 0.88));
            // Lättviktig glöd utan CPU-tung DropShadow
            ember.setBlendMode(BlendMode.ADD);

            ember.setLayoutX(80 + RAND.nextDouble() * 1440);
            ember.setLayoutY(600 + RAND.nextDouble() * 150);
            layer.getChildren().add(ember);

            double riseTime = (isBoss ? 3.5 : 5.0) + RAND.nextDouble() * 4.0;
            TranslateTransition rise = new TranslateTransition(Duration.seconds(riseTime), ember);
            rise.setFromY(0);
            rise.setToY(-580 - RAND.nextDouble() * 140);
            rise.setInterpolator(Interpolator.EASE_OUT);

            TranslateTransition sway = new TranslateTransition(Duration.seconds(1.2 + RAND.nextDouble() * 1.4), ember);
            sway.setFromX(-18);
            sway.setToX(18);
            sway.setAutoReverse(true);
            sway.setCycleCount(Animation.INDEFINITE);

            FadeTransition flicker = new FadeTransition(Duration.seconds(riseTime), ember);
            flicker.setFromValue(0.0);
            flicker.setToValue(0.95);
            flicker.setAutoReverse(true);
            flicker.setCycleCount(2);

            ParallelTransition loop = new ParallelTransition(rise, flicker);
            loop.setDelay(Duration.seconds(RAND.nextDouble() * 4.5));
            loop.setCycleCount(Animation.INDEFINITE);

            sway.play();
            loop.play();
            animations.add(sway);
            animations.add(loop);
        }
    }

    private static void spawnRuinsSunshowers(Pane layer, boolean isBoss, List<Animation> animations) {
        SoundManager.play(SoundManager.SoundEffect.THUNDER);
        int rainCount = isBoss ? 26 : 16;
        double windOffsetX = isBoss ? -160 : -95;

        for (int i = 0; i < rainCount; i++) {
            double dropLen = (isBoss ? 28 : 22) + RAND.nextDouble() * 14;
            Line drop = new Line(0, 0, windOffsetX * 0.05, dropLen);
            drop.setStroke(Color.web("#bae6fd", isBoss ? 0.36 : 0.26));
            drop.setStrokeWidth(2.2);
            drop.setStrokeLineCap(StrokeLineCap.ROUND);

            drop.setLayoutX(RAND.nextDouble() * 1750);
            drop.setLayoutY(-50 - RAND.nextDouble() * 180);
            layer.getChildren().add(drop);

            double fallTime = (isBoss ? 1.8 : 2.5) + RAND.nextDouble() * 1.1;
            TranslateTransition fall = new TranslateTransition(Duration.seconds(fallTime), drop);
            fall.setByX(windOffsetX);
            fall.setByY(780);
            fall.setInterpolator(Interpolator.LINEAR);
            fall.setDelay(Duration.seconds(RAND.nextDouble() * 2.5));
            fall.setCycleCount(Animation.INDEFINITE);
            fall.play();
            animations.add(fall);
        }

        Rectangle flashOverlay = new Rectangle(1800, 800);
        flashOverlay.setFill(Color.web("#e0f2fe"));
        flashOverlay.setOpacity(0.0);
        flashOverlay.setMouseTransparent(true);
        layer.getChildren().add(flashOverlay);

        Timeline lightningLoop = new Timeline(
                new KeyFrame(Duration.seconds(12), new KeyValue(flashOverlay.opacityProperty(), 0.0)),
                new KeyFrame(Duration.seconds(12.08), e -> {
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
        animations.add(lightningLoop);
    }

    private static void spawnMountainSnow(Pane layer, boolean isBoss, List<Animation> animations) {
        int count = isBoss ? 36 : 22;
        for (int i = 0; i < count; i++) {
            Circle flake = new Circle(1.8 + RAND.nextDouble() * 2.6, Color.web("#f8fafc", 0.75));
            flake.setLayoutX(RAND.nextDouble() * 1650);
            flake.setLayoutY(-30 - RAND.nextDouble() * 150);
            layer.getChildren().add(flake);
            double fallTime = (isBoss ? 4.5 : 6.5) + RAND.nextDouble() * 3.5;
            TranslateTransition fall = new TranslateTransition(Duration.seconds(fallTime), flake);
            fall.setByX(-60 - RAND.nextDouble() * 80);
            fall.setByY(760);
            fall.setInterpolator(Interpolator.LINEAR);
            fall.setDelay(Duration.seconds(RAND.nextDouble() * 4.0));
            fall.setCycleCount(Animation.INDEFINITE);
            fall.play();
            animations.add(fall);
        }
    }

    private static void spawnCosmicStars(Pane layer, boolean isBoss, List<Animation> animations) {
        int count = isBoss ? 32 : 22;
        for (int i = 0; i < count; i++) {
            String color = (i % 3 == 0) ? "#bb9af7" : (i % 3 == 1 ? "#7dcfff" : "#ffffff");
            Circle star = new Circle(1.5 + RAND.nextDouble() * 2.2, Color.web(color, 0.8));
            // Lättviktig glöd utan CPU-tung DropShadow
            star.setBlendMode(BlendMode.ADD);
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
            animations.add(twinkle);
        }
    }
}