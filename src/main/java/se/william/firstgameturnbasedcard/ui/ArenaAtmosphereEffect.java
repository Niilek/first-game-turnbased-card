package se.william.firstgameturnbasedcard.ui;

import javafx.animation.*;
import javafx.scene.CacheHint;
import javafx.scene.effect.BlendMode;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polygon;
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
            case OCEAN -> {
                spawnOceanBubbles(layer, isBoss, activeAnimations);
                if (isBoss) {
                    spawnOceanVentLife(layer, true, activeAnimations);
                }
            }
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

    /**
     * Skapar en lättviktig vinjett och en långsamt andande ljusglöd
     * anpassad efter aktuell Biome för extra djup bakom karaktärerna.
     */
    public static Pane createDepthLightingLayer(Biome biome, boolean isBoss) {
        Pane layer = new Pane();
        layer.setMouseTransparent(true);

        // 1. Statisk kantvinjett som ramar in arenan och får figurerna att "poppa"
        Region vignette = new Region();
        vignette.prefWidthProperty().bind(layer.widthProperty());
        vignette.prefHeightProperty().bind(layer.heightProperty());
        vignette.setStyle(
                "-fx-background-color: radial-gradient(" +
                        "center 50% 48%, radius 75%, " +
                        "rgba(0,0,0,0.0) 0%, " +
                        "rgba(0,0,0,0.18) 65%, " +
                        "rgba(6,8,16,0.58) 100%);"
        );

        // 2. Andande ljusglöd anpassad efter akt/biome (BlendMode.ADD)
        String glowCss = switch (biome) {
            case OCEAN ->
                    "radial-gradient(center 50% 5%, radius 55%, rgba(56,189,248,0.28) 0%, rgba(14,165,233,0.08) 45%, transparent 75%)";
            case FOREST ->
                    "radial-gradient(center 52% 8%, radius 55%, rgba(250,204,21,0.13) 0%, rgba(132,204,22,0.03) 45%, transparent 75%)";
            case FORGE ->
                    "radial-gradient(center 50% 85%, radius 58%, rgba(249,115,22,0.32) 0%, rgba(234,88,12,0.08) 50%, transparent 78%)";
            case SPACE ->
                    "radial-gradient(center 50% 25%, radius 52%, rgba(168,85,247,0.26) 0%, rgba(56,189,248,0.07) 48%, transparent 75%)";
            case TEMPLE ->
                    "radial-gradient(center 50% 10%, radius 55%, rgba(253,224,71,0.22) 0%, rgba(56,189,248,0.06) 45%, transparent 75%)";
            case MOUNTAIN ->
                    "radial-gradient(center 50% 15%, radius 55%, rgba(226,232,240,0.22) 0%, rgba(148,163,184,0.06) 45%, transparent 75%)";
        };

        Region ambientGlow = new Region();
        ambientGlow.prefWidthProperty().bind(layer.widthProperty());
        ambientGlow.prefHeightProperty().bind(layer.heightProperty());

        ambientGlow.setStyle("-fx-background-color: " + glowCss + ";");

        double minOp = isBoss ? 0.45 : 0.30;
        double maxOp = isBoss ? 0.90 : 0.65;
        FadeTransition breathe = new FadeTransition(Duration.seconds(isBoss ? 4.2 : 6.0), ambientGlow);
        breathe.setFromValue(minOp);
        breathe.setToValue(maxOp);
        breathe.setAutoReverse(true);
        breathe.setCycleCount(Animation.INDEFINITE);
        breathe.play();

        layer.getChildren().addAll(vignette, ambientGlow);

        // Städa upp animationen automatiskt när skärmen byts
        layer.sceneProperty().addListener((_, _, newScene) -> {
            if (newScene == null) {
                breathe.stop();
                layer.getChildren().clear();
            }
        });

        return layer;
    }

    /**
     * Hjälpmetod för en mjuk, pulserande RadialGradient-glöd bunden till procentuella koordinater.
     */
    private static void addAnchoredGlow(Pane layer, double pctX, double pctY, double radius,
                                        String hexColor, double minOp, double maxOp, double seconds,
                                        List<Animation> animations) {
        Circle glow = new Circle(radius);
        glow.setFill(new RadialGradient(
                0, 0, 0.5, 0.5, 0.5, true, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web(hexColor, 0.55)),
                new Stop(0.45, Color.web(hexColor, 0.18)),
                new Stop(1.0, Color.web(hexColor, 0.0))
        ));

        glow.setMouseTransparent(true);
        glow.centerXProperty().bind(layer.widthProperty().multiply(pctX));
        glow.centerYProperty().bind(layer.heightProperty().multiply(pctY));
        layer.getChildren().add(glow);

        FadeTransition pulse = new FadeTransition(Duration.seconds(seconds), glow);
        pulse.setFromValue(minOp);
        pulse.setToValue(maxOp);
        pulse.setAutoReverse(true);
        pulse.setCycleCount(Animation.INDEFINITE);
        pulse.setDelay(Duration.seconds(RAND.nextDouble() * 1.5));
        pulse.play();
        animations.add(pulse);
    }

    // =========================================================================
    // ACT 1: OCEAN — Riktade bubblor ur undervattensvents & black smokers
    // =========================================================================
    private static void spawnOceanBubbles(Pane layer, boolean isBoss, List<Animation> animations) {
        int count = isBoss ? 30 : 22;
        for (int i = 0; i < count; i++) {
            boolean fromVent = (i % 3 != 0); // 2/3 av bubblorna kommer direkt ur ventsen
            double radius = fromVent ? (2.4 + RAND.nextDouble() * 4.8) : (3.0 + RAND.nextDouble() * 5.8);
            Circle bubble = new Circle(radius);
            bubble.setFill(Color.web("#7dcfff", 0.16 + RAND.nextDouble() * 0.18));
            bubble.setStroke(Color.web("#bae6fd", 0.48));
            bubble.setStrokeWidth(1.0);

            if (fromVent) {
                double pctX;
                double pctY;
                if (isBoss) {
                    // Vänster och höger "black smoker"-skorsten i bg_oceanboss
                    boolean rightVent = (i % 2 == 0);
                    pctX = rightVent ? (0.76 + (RAND.nextDouble() - 0.5) * 0.035) : (0.19 + (RAND.nextDouble() - 0.5) * 0.035);
                    pctY = rightVent ? 0.64 : 0.66;
                } else {
                    // Undervattensventen i mitten av bg_ocean
                    pctX = 0.55 + (RAND.nextDouble() - 0.5) * 0.045;
                    pctY = 0.58;
                }
                bubble.layoutXProperty().bind(layer.widthProperty().multiply(pctX));
                bubble.layoutYProperty().bind(layer.heightProperty().multiply(pctY));
            } else {
                bubble.layoutXProperty().bind(layer.widthProperty().multiply(0.08 + RAND.nextDouble() * 0.84));
                bubble.layoutYProperty().bind(layer.heightProperty().multiply(0.75 + RAND.nextDouble() * 0.18));
            }

            layer.getChildren().add(bubble);

            double riseTime = (fromVent ? 3.8 : 6.2) + RAND.nextDouble() * 4.2;
            TranslateTransition rise = new TranslateTransition(Duration.seconds(riseTime), bubble);
            rise.setFromY(0);
            rise.setToY(-(fromVent ? 380 : 540) - RAND.nextDouble() * 140);
            rise.setInterpolator(Interpolator.LINEAR);

            TranslateTransition sway = new TranslateTransition(Duration.seconds(1.5 + RAND.nextDouble() * 1.1), bubble);
            double swayAmp = fromVent ? (8 + RAND.nextDouble() * 10) : 12;
            sway.setFromX(-swayAmp);
            sway.setToX(swayAmp);
            sway.setAutoReverse(true);
            sway.setCycleCount(Animation.INDEFINITE);

            FadeTransition fade = new FadeTransition(Duration.seconds(riseTime), bubble);
            fade.setFromValue(0.0);
            fade.setToValue(fromVent ? 0.90 : 0.78);
            fade.setAutoReverse(true);
            fade.setCycleCount(2);

            ParallelTransition loop = new ParallelTransition(rise, fade);
            loop.setDelay(Duration.seconds(RAND.nextDouble() * 4.5));
            loop.setCycleCount(Animation.INDEFINITE);

            sway.play();
            loop.play();
            animations.add(sway);
            animations.add(loop);
        }
    }
    private static void spawnOceanVentLife(Pane layer, boolean isBoss, List<Animation> animations) {
        // Ungefärliga positioner (pctX, pctY) för de 3 hydrotermiska skorstenarna i Ocean-bakgrunden
        double[][] vents = {
                {0.200, 0.450, 22.0}, // Vänster skorsten (bakom Traveler)
                {0.630, 0.230, 16.0}, // Mitten-bakgrundsvulkan (strax till höger om Anglerfish-kortet)
                {0.800, 0.520, 24.0}  // Höger skorsten (mynningen på stora vulkanen till höger)
        };

        for (int i = 0; i < vents.length; i++) {
            double vx = vents[i][0];
            double vy = vents[i][1];
            double radius = vents[i][2];

            // 1. Pulserande glöd i mynningen av varje hydrotermisk skorsten
            Circle ventGlow = new Circle(radius, Color.web(isBoss ? "#ff9e64" : "#38bdf8", 0.35));
            ventGlow.setEffect(new GaussianBlur(radius * 1.1));
            ventGlow.setBlendMode(javafx.scene.effect.BlendMode.ADD); // Smälter in mjukt i röken istället för att täcka den
            ventGlow.setMouseTransparent(true);
            ventGlow.layoutXProperty().bind(layer.widthProperty().multiply(vx));
            ventGlow.layoutYProperty().bind(layer.heightProperty().multiply(vy));
            layer.getChildren().add(ventGlow);

            FadeTransition glowPulse = new FadeTransition(Duration.seconds(2.2 + i * 0.7), ventGlow);
            glowPulse.setFromValue(0.10); // Lägsta styrka i pulsen
            glowPulse.setToValue(0.45);   // Högsta styrka i pulsen (tidigare 0.85)
            glowPulse.setAutoReverse(true);
            glowPulse.setCycleCount(Animation.INDEFINITE);
            glowPulse.play();
            animations.add(glowPulse);

            // 2. Stigande ström av varma bubblor och glödgnistor från skorstenen
            int streamCount = isBoss ? 6 : 4;
            for (int b = 0; b < streamCount; b++) {
                boolean isEmber = isBoss && (b % 2 == 0);
                Circle particle = new Circle(isEmber ? 2.2 : 3.0, Color.web(isEmber ? "#fb923c" : "#7dd3fc", 0.75));
                particle.setEffect(new GaussianBlur(1.5));
                particle.setMouseTransparent(true);
                particle.layoutXProperty().bind(layer.widthProperty().multiply(vx).add((RAND.nextDouble() - 0.5) * 16));
                particle.layoutYProperty().bind(layer.heightProperty().multiply(vy));
                layer.getChildren().add(particle);

                TranslateTransition rise = new TranslateTransition(Duration.seconds(3.0 + RAND.nextDouble() * 2.2), particle);
                rise.setFromY(0);
                rise.setToY(-95 - RAND.nextDouble() * 65);
                rise.setByX((RAND.nextDouble() - 0.5) * 26);
                rise.setCycleCount(Animation.INDEFINITE);

                FadeTransition fade = new FadeTransition(rise.getDuration(), particle);
                fade.setFromValue(0.75);
                fade.setToValue(0.0);
                fade.setCycleCount(Animation.INDEFINITE);

                Duration startOffset = Duration.seconds(RAND.nextDouble() * 3.0);
                rise.play();
                fade.play();
                rise.jumpTo(startOffset);
                fade.jumpTo(startOffset);
                animations.add(rise);
                animations.add(fade);
            }
        }
    }

    // =========================================================================
    // ACT 2: FOREST — Diagonala solstrålar + eldflugor i ljusgläntan
    // =========================================================================
    private static void spawnWildlandFireflies(Pane layer, boolean isBoss, List<Animation> animations) {
        // 2 mjuka, sneda solstrålar genom lövverket
        double[] beamStarts = {0.33, 0.49};
        for (int i = 0; i < beamStarts.length; i++) {
            double startPct = beamStarts[i];
            Polygon beam = new Polygon(0, 0, 75, 0, 210, 520, 70, 520);
            beam.setFill(Color.web("#fef08a", isBoss ? 0.032 : 0.025));
            beam.setEffect(new GaussianBlur(45)); // Mjukar upp kanterna så det blir ett naturligt skogsdis

            beam.setMouseTransparent(true);
            beam.layoutXProperty().bind(layer.widthProperty().multiply(startPct));
            beam.setLayoutY(-20);
            layer.getChildren().add(beam);

            FadeTransition beamPulse = new FadeTransition(Duration.seconds(5.5 + i * 1.4), beam);
            beamPulse.setFromValue(0.35);
            beamPulse.setToValue(1.0);
            beamPulse.setAutoReverse(true);
            beamPulse.setCycleCount(Animation.INDEFINITE);
            beamPulse.play();
            animations.add(beamPulse);
        }

        int count = isBoss ? 26 : 18;
        String glowHex = isBoss ? "#ff9e64" : "#fde047";

        for (int i = 0; i < count; i++) {
            boolean inGlade = (i % 3 != 0);
            double pctX = inGlade ? (0.30 + RAND.nextDouble() * 0.40) : (0.08 + RAND.nextDouble() * 0.84);
            double pctY = inGlade ? (0.20 + RAND.nextDouble() * 0.45) : (0.15 + RAND.nextDouble() * 0.55);

            double r = 2.2 + RAND.nextDouble() * 3.0;
            Circle mote = new Circle(r, Color.web(glowHex, 0.85));

            mote.layoutXProperty().bind(layer.widthProperty().multiply(pctX));
            mote.layoutYProperty().bind(layer.heightProperty().multiply(pctY));
            layer.getChildren().add(mote);

            TranslateTransition drift = new TranslateTransition(Duration.seconds(4 + RAND.nextDouble() * 4), mote);
            drift.setByX((RAND.nextDouble() - 0.5) * 85);
            drift.setByY((RAND.nextDouble() - 0.5) * 55);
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

    // =========================================================================
    // ACT 3: FORGE — Riktade gnistor ur lavan & eldtornen + kristallglöd
    // =========================================================================
    private static void spawnForgeEmbers(Pane layer, boolean isBoss, List<Animation> animations) {
        // Pulserande glöd över de två orange kristallerna (olika positioner i vanlig vs boss-arena)
        if (isBoss) {
            addAnchoredGlow(layer, 0.30, 0.50, 96, "#fb923c", 0.35, 0.88, 3.4, animations);
            addAnchoredGlow(layer, 0.77, 0.45, 110, "#fbbf24", 0.32, 0.85, 4.0, animations);
        } else {
            addAnchoredGlow(layer, 0.21, 0.53, 88, "#fb923c", 0.35, 0.85, 3.6, animations);
            addAnchoredGlow(layer, 0.77, 0.24, 102, "#fbbf24", 0.30, 0.80, 4.2, animations);
        }

        int count = isBoss ? 36 : 24;
        for (int i = 0; i < count; i++) {
            String emberColor = (i % 3 == 0) ? "#f97316" : (i % 3 == 1 ? "#fbbf24" : "#ef4444");
            Circle ember = new Circle(1.8 + RAND.nextDouble() * 2.8, Color.web(emberColor, 0.90));


            // Fördela gnistorna mellan eldtornen och lavan under bron
            boolean fromTower = (i % 4 == 0);
            double pctX;
            double pctY;
            if (fromTower) {
                pctX = (i % 8 == 0) ? (0.50 + (RAND.nextDouble() - 0.5) * 0.04) : (0.63 + (RAND.nextDouble() - 0.5) * 0.04);
                pctY = 0.24;
            } else {
                pctX = 0.14 + RAND.nextDouble() * 0.72;
                pctY = 0.66 + RAND.nextDouble() * 0.12;
            }

            ember.layoutXProperty().bind(layer.widthProperty().multiply(pctX));
            ember.layoutYProperty().bind(layer.heightProperty().multiply(pctY));
            layer.getChildren().add(ember);

            double riseTime = (fromTower ? 3.0 : (isBoss ? 3.6 : 4.8)) + RAND.nextDouble() * 3.5;
            TranslateTransition rise = new TranslateTransition(Duration.seconds(riseTime), ember);
            rise.setFromY(0);
            rise.setToY(-(fromTower ? 220 : 480) - RAND.nextDouble() * 140);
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

    // =========================================================================
    // TEMPLE / MOUNTAIN
    // =========================================================================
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
                new KeyFrame(Duration.seconds(12.08), _ -> {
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

    // =========================================================================
    // ACT 4: SPACE — Subtilt stoft som sakta dras in mot svarta hålet
    // =========================================================================
    private static void spawnCosmicStars(Pane layer, boolean isBoss, List<Animation> animations) {
        double holeY = isBoss ? 0.30 : 0.21;

        // 1. Bakgrundsstjärnor som blinkar stilla
        int twinkleCount = isBoss ? 14 : 10;
        for (int i = 0; i < twinkleCount; i++) {
            String color = (i % 2 == 0) ? "#7dcfff" : "#ffffff";
            Circle star = new Circle(1.0 + RAND.nextDouble() * 1.3, Color.web(color, 0.72));
            star.layoutXProperty().bind(layer.widthProperty().multiply(0.05 + RAND.nextDouble() * 0.90));
            star.layoutYProperty().bind(layer.heightProperty().multiply(0.04 + RAND.nextDouble() * 0.58));
            layer.getChildren().add(star);

            FadeTransition twinkle = new FadeTransition(Duration.seconds(2.0 + RAND.nextDouble() * 2.8), star);
            twinkle.setFromValue(0.10);
            twinkle.setToValue(0.80);
            twinkle.setAutoReverse(true);
            twinkle.setCycleCount(Animation.INDEFINITE);
            twinkle.setDelay(Duration.seconds(RAND.nextDouble() * 2.5));
            twinkle.play();
            animations.add(twinkle);
        }

        // 2. Färre och mer subtila partiklar som sakta sugs inåt
        int vortexCount = isBoss ? 12 : 8;
        for (int i = 0; i < vortexCount; i++) {
            String color = (i % 3 == 0) ? "#fbbf24" : (i % 3 == 1 ? "#bb9af7" : "#7dcfff");
            Circle mote = new Circle(1.3 + RAND.nextDouble() * 1.4, Color.web(color, 0.65));
            layer.getChildren().add(mote);

            double angle = RAND.nextDouble() * Math.PI * 2;
            double startDistPctX = 0.14 + RAND.nextDouble() * 0.26;
            double startDistPctY = 0.10 + RAND.nextDouble() * 0.18;

            double startX = 0.50 + Math.cos(angle) * startDistPctX;
            double startY = holeY + Math.sin(angle) * startDistPctY;

            // Långsammare rörelse + större variation i hastighet
            double dur = 4.2 + RAND.nextDouble() * 3.4;

            mote.layoutXProperty().bind(layer.widthProperty().multiply(startX));
            mote.layoutYProperty().bind(layer.heightProperty().multiply(startY));

            double approxW = 1580.0;
            double approxH = 620.0;
            // Dra bara ~75-85% av vägen så de inte klumpar ihop sig exakt i samma pixel
            double pullFactor = 0.72 + RAND.nextDouble() * 0.18;
            double dx = (0.50 - startX) * approxW * pullFactor;
            double dy = (holeY - startY) * approxH * pullFactor;

            TranslateTransition pull = new TranslateTransition(Duration.seconds(dur), mote);
            pull.setFromX(0);
            pull.setFromY(0);
            pull.setToX(dx);
            pull.setToY(dy);
            pull.setInterpolator(Interpolator.EASE_IN);

            ScaleTransition shrink = new ScaleTransition(Duration.seconds(dur), mote);
            shrink.setFromX(1.0);
            shrink.setFromY(1.0);
            shrink.setToX(0.15);
            shrink.setToY(0.15);
            shrink.setInterpolator(Interpolator.EASE_IN);

            FadeTransition fade = new FadeTransition(Duration.seconds(dur), mote);
            fade.setFromValue(0.0);
            fade.setToValue(0.75);
            fade.setAutoReverse(true);
            fade.setCycleCount(2);

            ParallelTransition loop = new ParallelTransition(pull, shrink, fade);
            loop.setDelay(Duration.seconds(RAND.nextDouble() * 4.5));
            loop.setCycleCount(Animation.INDEFINITE);
            loop.play();
            animations.add(loop);
        }
    }

    /**
     * Lägger in valfria högupplösta förgrundsdetaljer (props) i skärmens nedre hörn.
     * Lägg filerna i src/main/resources/images/props/ (transparent PNG).
     * Om en fil saknas hoppas den bara över utan fel.
     */
    public static Pane createForegroundPropsLayer(Biome biome, boolean isBoss) {
        Pane layer = new Pane();
        layer.setMouseTransparent(true);

        switch (biome) {
            case OCEAN -> {
                addCornerProp(layer, "/images/props/prop_coral_left.png", 0.01, 0.72, 175, false, false, null);
                addCornerProp(layer, "/images/props/prop_starfish_right.png", 0.87, 0.76, 130, false, false, null);
            }
            case FOREST -> {
                ImageView topCanopy = UIUtils.loadImageView("/images/props/prop_vines_top.png", 0, 0);
                if (topCanopy != null) {
                    topCanopy.setPreserveRatio(true);
                    topCanopy.setSmooth(true);
                    topCanopy.setMouseTransparent(true);
                    topCanopy.setFitHeight(0); // VIKTIGT: låt bredden ensam styra skalan!
                    topCanopy.fitWidthProperty().bind(layer.widthProperty());
                    topCanopy.setLayoutX(0);
                    topCanopy.setLayoutY(-350);

                    javafx.scene.effect.DropShadow canopyGlow = new javafx.scene.effect.DropShadow(16, Color.web("#38bdf8", 0.30));
                    canopyGlow.setSpread(0.10);
                    topCanopy.setEffect(canopyGlow);

                    layer.getChildren().add(topCanopy);
                }
                // Svampar nere till höger med mjukt pulserande bioluminiscent sken
                addCornerProp(layer, "/images/props/prop_mushrooms_right.png", 0.88, 0.74, 135, false, false, "#fbbf24");
            }

            case FORGE -> {
                addCornerProp(layer, "/images/props/prop_chain_left.png", 0.52, 0.82, 175, false, false, null);
                if (!layer.getChildren().isEmpty()) {
                    javafx.scene.effect.ColorAdjust chainTone = new javafx.scene.effect.ColorAdjust();
                    chainTone.setBrightness(0.1); // Sänk för mörkare järn (t.ex. -0.25 till -0.45)
                    chainTone.setContrast(0.04);
                    layer.getChildren().getLast().setEffect(chainTone);
                }
            addCornerProp(layer, "/images/props/prop_anvil_shards_right.png", 0.04, 0.60, 175, false, false, null);
                if (!layer.getChildren().isEmpty()) {
                    javafx.scene.effect.ColorAdjust chainTone = new javafx.scene.effect.ColorAdjust();
                    chainTone.setBrightness(-0.05); // Sänk för mörkare järn (t.ex. -0.25 till -0.45)
                    chainTone.setContrast(0.04);
                    layer.getChildren().getLast().setEffect(chainTone);
                }
            }
            case SPACE -> {
                addCornerProp(layer, "/images/props/prop_crystal_left.png", 0.02, 0.68, 155, true, false, "#c084fc");
                addCornerProp(layer, "/images/props/prop_rune_rock_right.png", 0.88, 0.70, 145, true, false, "#38bdf8");
            }
            default -> {}
        }

        return layer;
    }
    public static boolean shouldRenderPropsBehindOverlay(Biome biome, boolean isBoss) {
        return switch (biome) {
            case FORGE -> false; // Ändra till true för banor där props ska ligga bakom overlayen
            default -> false;
        };
    }

    private static void addCornerProp(Pane layer, String path, double pctX, double pctY,
                                      double targetHeight, boolean floating, boolean swaying, String glowHex) {
        javafx.scene.image.ImageView iv = UIUtils.loadImageView(path, 0, targetHeight);
        if (iv == null) return;

        iv.setPreserveRatio(true);
        iv.setSmooth(true);
        iv.setMouseTransparent(true);
        iv.setCache(true);
        iv.setCacheHint(CacheHint.QUALITY);
        iv.layoutXProperty().bind(layer.widthProperty().multiply(pctX));
        iv.layoutYProperty().bind(layer.heightProperty().multiply(pctY));

        layer.getChildren().add(iv);

        List<Animation> propAnims = new ArrayList<>();

        if (floating) {
            TranslateTransition hover = new TranslateTransition(Duration.seconds(2.8 + RAND.nextDouble()), iv);
            hover.setFromY(-5);
            hover.setToY(5);
            hover.setInterpolator(Interpolator.EASE_BOTH);
            hover.setAutoReverse(true);
            hover.setCycleCount(Animation.INDEFINITE);
            hover.play();
            propAnims.add(hover);
        }

        if (swaying) {
            // Subtil vindrörelse i sidled för hängande lianer
            TranslateTransition sway = new TranslateTransition(Duration.seconds(4.2 + RAND.nextDouble() * 1.4), iv);
            sway.setFromX(-4);
            sway.setToX(4);
            sway.setInterpolator(Interpolator.EASE_BOTH);
            sway.setAutoReverse(true);
            sway.setCycleCount(Animation.INDEFINITE);
            sway.play();
            propAnims.add(sway);
        }

        if (glowHex != null) {
            javafx.scene.effect.DropShadow glow = new javafx.scene.effect.DropShadow(16, Color.web(glowHex, 0.45));
            glow.setSpread(0.15);
            iv.setEffect(glow);

            Timeline pulse = new Timeline(
                    new KeyFrame(Duration.ZERO, new KeyValue(glow.radiusProperty(), 10), new KeyValue(glow.colorProperty(), Color.web(glowHex, 0.25))),
                    new KeyFrame(Duration.seconds(2.6), new KeyValue(glow.radiusProperty(), 22), new KeyValue(glow.colorProperty(), Color.web(glowHex, 0.72)))
            );
            pulse.setAutoReverse(true);
            pulse.setCycleCount(Animation.INDEFINITE);
            pulse.play();
            propAnims.add(pulse);
        }

        if (!propAnims.isEmpty()) {
            iv.sceneProperty().addListener((_, _, newScene) -> {
                if (newScene == null) {
                    propAnims.forEach(Animation::stop);
                }
            });
        }
    }

    private static void addCornerProp(Pane layer, String path, double pctX, double pctY, double targetHeight, boolean floating) {
        javafx.scene.image.ImageView iv = UIUtils.loadImageView(path, 0, targetHeight);
        if (iv == null) return;

        iv.setPreserveRatio(true);
        iv.setSmooth(true);
        iv.setMouseTransparent(true);
        iv.setCache(true);
        iv.setCacheHint(CacheHint.QUALITY);
        iv.layoutXProperty().bind(layer.widthProperty().multiply(pctX));
        iv.layoutYProperty().bind(layer.heightProperty().multiply(pctY));

        layer.getChildren().add(iv);

        if (floating) {
            TranslateTransition hover = new TranslateTransition(Duration.seconds(2.8 + RAND.nextDouble()), iv);
            hover.setFromY(-5);
            hover.setToY(5);
            hover.setInterpolator(Interpolator.EASE_BOTH);
            hover.setAutoReverse(true);
            hover.setCycleCount(Animation.INDEFINITE);
            hover.play();

            iv.sceneProperty().addListener((_, _, newScene) -> {
                if (newScene == null) hover.stop();
            });
        }
    }
}