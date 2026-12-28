package se.william.firstgameturnbasedcard.ui;

import javafx.animation.*;
import javafx.scene.CacheHint;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.effect.BlendMode;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.*;
import javafx.scene.transform.Rotate;
import javafx.util.Duration;
import se.william.firstgameturnbasedcard.model.CardType;
import se.william.firstgameturnbasedcard.model.PlayerClass;

import java.util.Random;

public final class CombatVfxEngine {

    private static final Random RAND = new Random();

    private CombatVfxEngine() {}

    public static void playCardActionVfx(Pane layer, CardType card,
                                         se.william.firstgameturnbasedcard.model.PlayerClass playerClass,
                                         Double cardStartSceneX, Double cardStartSceneY,
                                         Double heroSceneX, Double heroSceneY,
                                         Double targetSceneX, Double targetSceneY,
                                         Runnable onLaunch,
                                         Runnable onImpact,
                                         Runnable onSequenceComplete) {
        if (layer == null || card == null) {
            if (onLaunch != null) onLaunch.run();
            if (onImpact != null) onImpact.run();
            if (onSequenceComplete != null) onSequenceComplete.run();
            return;
        }

        double w = layer.getWidth();
        double h = layer.getHeight();
        if (w <= 10 || h <= 10) {
            if (onLaunch != null) onLaunch.run();
            if (onImpact != null) onImpact.run();
            if (onSequenceComplete != null) onSequenceComplete.run();
            return;
        }

        String accentHex = getCategoryColor(card);

        // 1. Kortet glider mjukt upp från handen och tonar ut
        CardView castCard = new CardView(card, true);
        castCard.setMouseTransparent(true);
        castCard.setCache(true);
        castCard.setCacheHint(CacheHint.SPEED);

        double startX = (w / 2.0) - 64;
        double startY = h - 140;
        if (cardStartSceneX != null && cardStartSceneY != null) {
            var localStart = layer.sceneToLocal(cardStartSceneX, cardStartSceneY);
            startX = localStart.getX() - 64;
            startY = localStart.getY() - 89;
        }

        castCard.setLayoutX(startX);
        castCard.setLayoutY(startY);
        layer.getChildren().add(castCard);

        TranslateTransition glideUp = new TranslateTransition(Duration.millis(480), castCard);
        glideUp.setFromY(0);
        glideUp.setToY(-75);
        glideUp.setInterpolator(Interpolator.EASE_OUT);

        ScaleTransition subtleGrow = new ScaleTransition(Duration.millis(480), castCard);
        subtleGrow.setFromX(1.0);
        subtleGrow.setFromY(1.0);
        subtleGrow.setToX(1.08);
        subtleGrow.setToY(1.08);
        subtleGrow.setInterpolator(Interpolator.EASE_OUT);

        FadeTransition dissolveFade = new FadeTransition(Duration.millis(480), castCard);
        dissolveFade.setFromValue(0.95);
        dissolveFade.setToValue(0.0);
        dissolveFade.setInterpolator(Interpolator.EASE_IN);

        ParallelTransition cardDissolve = new ParallelTransition(glideUp, subtleGrow, dissolveFade);
        cardDissolve.setOnFinished(e -> layer.getChildren().remove(castCard));
        cardDissolve.play();

        PauseTransition castWindup = new PauseTransition(Duration.millis(180));
        castWindup.setOnFinished(e -> {
            if (onLaunch != null) onLaunch.run();
            triggerHeroAction(layer, card, heroSceneX, heroSceneY, targetSceneX, targetSceneY, accentHex, onImpact, onSequenceComplete, playerClass);
        });
        castWindup.play();
    }

    private static void triggerHeroAction(Pane layer, CardType card,
                                          Double heroSceneX, Double heroSceneY,
                                          Double targetSceneX, Double targetSceneY,
                                          String accentHex,
                                          Runnable onImpact,
                                          Runnable onSequenceComplete, PlayerClass playerClass) {
        double heroX = layer.getWidth() * 0.24;
        double heroY = layer.getHeight() * 0.52;
        if (heroSceneX != null && heroSceneY != null) {
            var localHero = layer.sceneToLocal(heroSceneX, heroSceneY);
            heroX = localHero.getX() + 38;
            heroY = localHero.getY() - 10;
        }

        boolean isOffensive = card.requiresTarget() || card == CardType.POISON_DARTS_1;

        if (!isOffensive || targetSceneX == null || targetSceneY == null) {
            playShockwaveRing(layer, heroX - 38, heroY + 10, accentHex, 3.0, 4.5);
            spawnParticleBurst(layer, heroX - 38, heroY + 10, accentHex, 12);
            PauseTransition buffWindup = new PauseTransition(Duration.millis(200));
            buffWindup.setOnFinished(_ -> {
                if (onImpact != null) onImpact.run();
                scheduleUnlock(350, onSequenceComplete);
            });
            buffWindup.play();
            return;
        }

        var localTarget = layer.sceneToLocal(targetSceneX, targetSceneY);
        double targetX = localTarget.getX();
        double targetY = localTarget.getY();

        boolean isShieldBash = (card == CardType.UTILITY_SHIELD_BASH_1 || card == CardType.UTILITY_SHIELD_BASH_2);
        boolean isRanged = (playerClass == se.william.firstgameturnbasedcard.model.PlayerClass.VENOMANCER)
                || (card.getCategory() == CardType.CardCategory.POISON)
                || (card == CardType.POISON_DARTS_1)
                || (card == CardType.POISON_DARTS_2)
                || (card == CardType.UTILITY_WIND_STRIKE_1)
                || (card == CardType.UTILITY_WIND_STRIKE_2)
                || (card == CardType.POISON_CATALYST);

        boolean isOverheadMagic = card.name().contains("MAGIC") || card.name().contains("ARCANE") || card.name().contains("METEOR");

        String vfxColor = (card == CardType.UTILITY_WIND_STRIKE_1 || card == CardType.UTILITY_WIND_STRIKE_2)
                ? "#7dcfff" : accentHex;

        if (isOverheadMagic) {
            playOverheadMagicStrike(layer, targetX, targetY, vfxColor, () -> {
                playShockwaveRing(layer, targetX, targetY, vfxColor, 3.8, 5.5);
                spawnParticleBurst(layer, targetX, targetY, vfxColor, 18);
                if (onImpact != null) onImpact.run();
                scheduleUnlock(380, onSequenceComplete);
            });
        } else if (isShieldBash) {
            PauseTransition chargeImpactDelay = new PauseTransition(Duration.millis(720));
            chargeImpactDelay.setOnFinished(_ -> {
                if (onImpact != null) onImpact.run();
                scheduleUnlock(280, onSequenceComplete);
            });
            chargeImpactDelay.play();
        } else if (isRanged) {
            final double startX = heroX + 78;
            final double startY = heroY - 52;
            PauseTransition spitWindup = new PauseTransition(Duration.millis(160));
            spitWindup.setOnFinished(_ -> {
                String venomHex = "#9ece6a";
                Node venomOrb = createArrowProjectile(venomHex);
                playRangedArrowFlight(layer, venomOrb, startX, startY, targetX, targetY, () -> {
                    playShockwaveRing(layer, targetX, targetY, venomHex, 3.6, 5.2);
                    playShockwaveRing(layer, targetX, targetY, "#4ade80", 2.2, 3.0);
                    spawnParticleBurst(layer, targetX, targetY, venomHex, 20);
                    if (onImpact != null) onImpact.run();
                    scheduleUnlock(360, onSequenceComplete);
                });
            });
            spitWindup.play();
        } else {
            PauseTransition meleeChargeDelay = new PauseTransition(Duration.millis(720));
            meleeChargeDelay.setOnFinished(_ -> {
                if (onImpact != null) onImpact.run();
                scheduleUnlock(280, onSequenceComplete);
            });
            meleeChargeDelay.play();
        }
    }

    private static void scheduleUnlock(double delayMs, Runnable onSequenceComplete) {
        if (onSequenceComplete == null) return;
        PauseTransition holdForRead = new PauseTransition(Duration.millis(delayMs));
        holdForRead.setOnFinished(e -> onSequenceComplete.run());
        holdForRead.play();
    }

    /**
     * Applicerar dynamisk glöd och färgton på neutralt silvervita PNG-sprites.
     */
    private static void applyDynamicTintAndGlow(ImageView iv, String colorHex) {
        Color color = Color.web(colorHex);
        // Beräkna hue-skifte relativt standardblått (#0000FF) eftersom basbilderna har svag isblå ton
        double targetHue = color.getHue(); // 0..360
        double hueShift = ((targetHue - 210.0 + 540.0) % 360.0 - 180.0) / 180.0;

        ColorAdjust adjust = new ColorAdjust();
        adjust.setHue(hueShift);
        adjust.setSaturation(0.45);
        adjust.setBrightness(0.08);

        DropShadow outerGlow = new DropShadow(22, color);
        outerGlow.setSpread(0.35);
        outerGlow.setInput(adjust);

        iv.setEffect(outerGlow);
        iv.setCache(true);
        iv.setCacheHint(CacheHint.SPEED);
    }

    // =========================================================================
    // 1. MELEE: TREFAS-SVING RUNT HJALTET (MED PNG-SPRITE + FALLBACK)
    // =========================================================================

    private static Node createMeleeSword(String colorHex, boolean isCombo) {
        double targetW = isCombo ? 124.0 : 112.0;
        double targetH = isCombo ? 54.0 : 48.0;

        ImageView sprite = UIUtils.loadImageView("/images/vfx/vfx_sword.png", targetW, targetH);
        if (sprite != null) {
            sprite.setMouseTransparent(true);
            applyDynamicTintAndGlow(sprite, colorHex);
            return sprite;
        }

        Group sword = new Group();
        sword.setMouseTransparent(true);
        double bladeLen = 68.0;
        double bladeWidth = 9.0;
        Polygon aura = new Polygon(bladeLen + 8, 0.0, -4.0, -bladeWidth - 5.0, -4.0, bladeWidth + 5.0);
        aura.setFill(Color.web(colorHex, 0.28));
        Polygon blade = new Polygon(bladeLen, 0.0, -2.0, -bladeWidth, -2.0, bladeWidth);
        blade.setFill(Color.WHITE);
        blade.setStroke(Color.web(colorHex));
        blade.setStrokeWidth(2.6);
        Line guard = new Line(-3.0, -bladeWidth - 6.0, -3.0, bladeWidth + 6.0);
        guard.setStroke(Color.web(colorHex));
        guard.setStrokeWidth(4.5);
        Line hilt = new Line(-5.0, 0.0, -22.0, 0.0);
        hilt.setStroke(Color.web("#e0af68"));
        hilt.setStrokeWidth(4.0);
        sword.getChildren().addAll(aura, hilt, guard, blade);
        return sword;
    }

    private static void playMeleeSwordSweep(Pane layer, Node sword,
                                            double startX, double startY,
                                            double targetX, double targetY,
                                            String colorHex, Runnable onImpact) {
        double lungeStartX = startX + 35;
        double lungeStartY = startY - 14;
        double strikePosX = targetX - 75;
        double strikePosY = targetY - 22;
        sword.setLayoutX(lungeStartX);
        sword.setLayoutY(lungeStartY);
        sword.setOpacity(0.0);
// Rotera runt hjaltet (vänster del av svärdet)
        Rotate hiltPivot = new Rotate(10, 12, 24);
        sword.getTransforms().add(hiltPivot);
        layer.getChildren().add(sword);
// Fas 1: Svärdet fadar in, glider fram mot fienden och laddar bakåt (-78°)
        FadeTransition fadeIn = new FadeTransition(Duration.millis(120), sword);
        fadeIn.setFromValue(0.0);
        fadeIn.setToValue(1.0);
        TranslateTransition glideForward = new TranslateTransition(Duration.millis(290), sword);
        glideForward.setToX(strikePosX - lungeStartX);
        glideForward.setToY(strikePosY - lungeStartY);
        glideForward.setInterpolator(Interpolator.EASE_OUT);
        Timeline windUpAngle = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(hiltPivot.angleProperty(), 10)),
                new KeyFrame(Duration.millis(290), new KeyValue(hiltPivot.angleProperty(), -78, Interpolator.EASE_OUT))
        );
        ParallelTransition phase1Approach = new ParallelTransition(fadeIn, glideForward, windUpAngle);
// Fas 2: Blixtsnabbt hugg (-78° -> +62°) genom fienden
        Timeline sweepAngle = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(hiltPivot.angleProperty(), -78)),
                new KeyFrame(Duration.millis(150), new KeyValue(hiltPivot.angleProperty(), 62, Interpolator.EASE_IN))
        );
        TranslateTransition cutDrive = new TranslateTransition(Duration.millis(150), sword);
        cutDrive.setByX(28);
        cutDrive.setByY(18);
        cutDrive.setInterpolator(Interpolator.EASE_IN);
        ParallelTransition phase2Sweep = new ParallelTransition(sweepAngle, cutDrive);
// Fas 3: Uppföljning & mjuk borttoning
        Timeline followAngle = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(hiltPivot.angleProperty(), 62)),
                new KeyFrame(Duration.millis(150), new KeyValue(hiltPivot.angleProperty(), 80, Interpolator.EASE_OUT))
        );
        FadeTransition fadeOut = new FadeTransition(Duration.millis(150), sword);
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.0);
        ParallelTransition phase3FollowThrough = new ParallelTransition(followAngle, fadeOut);
        phase1Approach.setOnFinished(e -> {
            spawnSweepingSlashTrail(layer, targetX, targetY, colorHex);
            if (onImpact != null) onImpact.run();
        });
        phase3FollowThrough.setOnFinished(e -> layer.getChildren().remove(sword));
        new SequentialTransition(phase1Approach, phase2Sweep, phase3FollowThrough).play();
    }

    private static void spawnSweepingSlashTrail(Pane layer, double targetX, double targetY, String colorHex) {
        Arc outerTrail = new Arc(targetX - 10, targetY, 78, 56, 115, 135);
        outerTrail.setType(ArcType.OPEN);
        outerTrail.setFill(Color.TRANSPARENT);
        outerTrail.setStroke(Color.web(colorHex, 0.88));
        outerTrail.setStrokeWidth(15.0);
        outerTrail.setStrokeLineCap(StrokeLineCap.ROUND);
        outerTrail.setBlendMode(BlendMode.ADD);
        outerTrail.setRotate(-15);
        outerTrail.setMouseTransparent(true);
        Arc innerEdge = new Arc(targetX - 10, targetY, 80, 58, 115, 135);
        innerEdge.setType(ArcType.OPEN);
        innerEdge.setFill(Color.TRANSPARENT);
        innerEdge.setStroke(Color.WHITE);
        innerEdge.setStrokeWidth(4.5);
        innerEdge.setStrokeLineCap(StrokeLineCap.ROUND);
        innerEdge.setBlendMode(BlendMode.ADD);
        innerEdge.setRotate(-15);
        innerEdge.setMouseTransparent(true);
        layer.getChildren().addAll(outerTrail, innerEdge);
        ScaleTransition expandOuter = new ScaleTransition(Duration.millis(260), outerTrail);
        expandOuter.setFromX(0.75);
        expandOuter.setFromY(0.75);
        expandOuter.setToX(1.24);
        expandOuter.setToY(1.24);
        FadeTransition fadeOuter = new FadeTransition(Duration.millis(290), outerTrail);
        fadeOuter.setFromValue(0.95);
        fadeOuter.setToValue(0.0);
        ScaleTransition expandInner = new ScaleTransition(Duration.millis(260), innerEdge);
        expandInner.setFromX(0.75);
        expandInner.setFromY(0.75);
        expandInner.setToX(1.26);
        expandInner.setToY(1.26);
        FadeTransition fadeInner = new FadeTransition(Duration.millis(250), innerEdge);
        fadeInner.setFromValue(1.0);
        fadeInner.setToValue(0.0);
        ParallelTransition trailAnim = new ParallelTransition(expandOuter, fadeOuter, expandInner, fadeInner);
        trailAnim.setOnFinished(e -> layer.getChildren().removeAll(outerTrail, innerEdge));
        trailAnim.play();
    }

    // =========================================================================
// 2. SHIELD BASH: ETERISK ENERGISKÖLD SOM STÖTER FRAM
// =========================================================================
    private static Node createSpectralShield(String colorHex) {
        ImageView sprite = UIUtils.loadImageView("/images/vfx/vfx_shield.png", 92, 92);
        if (sprite != null) {
            sprite.setMouseTransparent(true);
            applyDynamicTintAndGlow(sprite, colorHex);
            return sprite;
        }
        Group shield = new Group();
        shield.setMouseTransparent(true);
        Polygon body = new Polygon(0.0, -32.0, 25.0, -18.0, 20.0, 16.0, 0.0, 34.0, -20.0, 16.0, -25.0, -18.0);
        body.setFill(Color.web("#16161e", 0.85));
        body.setStroke(Color.web(colorHex));
        body.setStrokeWidth(3.5);
        shield.getChildren().add(body);
        return shield;
    }

    private static void playShieldBashRush(Pane layer, Node shield,
                                           double startX, double startY,
                                           double targetX, double targetY,
                                           Runnable onImpact) {
        shield.setLayoutX(startX + 16);
        shield.setLayoutY(startY - 24);
        shield.setOpacity(0.0);
        shield.setScaleX(0.75);
        shield.setScaleY(0.75);
        layer.getChildren().add(shield);
        FadeTransition fadeIn = new FadeTransition(Duration.millis(110), shield);
        fadeIn.setFromValue(0.0);
        fadeIn.setToValue(1.0);
        ScaleTransition grow = new ScaleTransition(Duration.millis(380), shield);
        grow.setToX(1.22);
        grow.setToY(1.22);
        TranslateTransition rush = new TranslateTransition(Duration.millis(380), shield);
        rush.setToX((targetX - 35) - (startX + 16));
        rush.setToY((targetY - 24) - (startY - 24));
        rush.setInterpolator(Interpolator.EASE_IN);
        ParallelTransition charge = new ParallelTransition(fadeIn, grow, rush);
        charge.setOnFinished(e -> {
            layer.getChildren().remove(shield);
            if (onImpact != null) onImpact.run();
        });
        charge.play();
    }

    // =========================================================================
// 3. RANGED: GLÖDANDE ENERGIPIL MED SPÅR & GNISTOR
// =========================================================================
    private static Node createArrowProjectile(String colorHex) {
        Group container = new Group();
        container.setMouseTransparent(true);
// Glödande fartsvans bakom pilen
        Line trail = new Line(-55, 18, 25, 18);
        trail.setStroke(Color.web(colorHex, 0.78));
        trail.setStrokeWidth(5.5);
        trail.setStrokeLineCap(StrokeLineCap.ROUND);
        trail.setBlendMode(BlendMode.ADD);
        ImageView sprite = UIUtils.loadImageView("/images/vfx/vfx_arrow.png", 112, 36);
        if (sprite != null) {
            sprite.setMouseTransparent(true);
            applyDynamicTintAndGlow(sprite, colorHex);
            container.getChildren().addAll(trail, sprite);
            return container;
        }
        Line shaft = new Line(-28, 18, 20, 18);
        shaft.setStroke(Color.WHITE);
        shaft.setStrokeWidth(3.2);
        Polygon head = new Polygon(36.0, 18.0, 14.0, 9.0, 18.0, 18.0, 14.0, 27.0);
        head.setFill(Color.WHITE);
        head.setStroke(Color.web(colorHex));
        container.getChildren().addAll(trail, shaft, head);
        return container;
    }

    private static void playRangedArrowFlight(Pane layer, Node arrow,
                                              double startX, double startY,
                                              double targetX, double targetY,
                                              Runnable onArrive) {
        arrow.setLayoutX(startX);
        arrow.setLayoutY(startY - 18);
        arrow.setOpacity(0.0);
        double angleDeg = Math.toDegrees(Math.atan2(targetY - startY, targetX - startX));
        arrow.setRotate(angleDeg);
        layer.getChildren().add(arrow);
        FadeTransition fadeIn = new FadeTransition(Duration.millis(100), arrow);
        fadeIn.setFromValue(0.0);
        fadeIn.setToValue(1.0);
        TranslateTransition move = new TranslateTransition(Duration.millis(420), arrow);
        move.setToX((targetX - 35) - startX);
        move.setToY((targetY - 18) - (startY - 18));
        move.setInterpolator(Interpolator.EASE_IN);
        ParallelTransition flight = new ParallelTransition(fadeIn, move);
        flight.setOnFinished(e -> {
            layer.getChildren().remove(arrow);
            if (onArrive != null) onArrive.run();
        });
        flight.play();
    }

    // =========================================================================
// 4. OVERHEAD MAGIC: RUNCIRKEL OVANFÖR FIENDEN + ENERGIBLIXT (STEG 2-REDO)
// =========================================================================
    private static void playOverheadMagicStrike(Pane layer, double targetX, double targetY,
                                                String colorHex, Runnable onImpact) {
        double sigilY = targetY - 65; // Placeras snyggt i höjd med axlar/övre torso utan att täcka statusbrickan
        Node sigil;
        ImageView sprite = UIUtils.loadImageView("/images/vfx/vfx_magic.png", 104, 104);
        if (sprite != null) {
            sprite.setMouseTransparent(true);
            applyDynamicTintAndGlow(sprite, colorHex);
            sprite.setLayoutX(targetX - 52);
            sprite.setLayoutY(sigilY - 52);
            sigil = sprite;
        } else {
            Circle fallback = new Circle(targetX, sigilY, 38, Color.TRANSPARENT);
            fallback.setStroke(Color.web(colorHex));
            fallback.setStrokeWidth(3.5);
            sigil = fallback;
        }
        sigil.setOpacity(0.0);
        sigil.setScaleX(0.5);
        sigil.setScaleY(0.5);
        layer.getChildren().add(sigil);
// Fas 1: Runcirkeln fadar in, expanderar och roterar
        FadeTransition fadeIn = new FadeTransition(Duration.millis(180), sigil);
        fadeIn.setToValue(0.95);
        ScaleTransition expand = new ScaleTransition(Duration.millis(260), sigil);
        expand.setToX(1.05);
        expand.setToY(1.05);
        RotateTransition spin = new RotateTransition(Duration.millis(520), sigil);
        spin.setByAngle(140);
        ParallelTransition summonPhase = new ParallelTransition(fadeIn, expand);
// Fas 2: Energistråle slår ner från runcirkeln in i fienden
        Line beam = new Line(targetX, sigilY, targetX, targetY + 12);
        beam.setStroke(Color.WHITE);
        beam.setStrokeWidth(8.0);
        beam.setStrokeLineCap(StrokeLineCap.ROUND);
        beam.setBlendMode(BlendMode.ADD);
        beam.setOpacity(0.0);
        layer.getChildren().add(beam);
        FadeTransition beamFlash = new FadeTransition(Duration.millis(110), beam);
        beamFlash.setFromValue(0.0);
        beamFlash.setToValue(1.0);
// Fas 3: Allt tonar ut efter nedslaget
        FadeTransition beamFade = new FadeTransition(Duration.millis(180), beam);
        beamFade.setToValue(0.0);
        FadeTransition sigilFade = new FadeTransition(Duration.millis(220), sigil);
        sigilFade.setToValue(0.0);
        ParallelTransition cleanupPhase = new ParallelTransition(beamFade, sigilFade);
        summonPhase.setOnFinished(e -> {
            beamFlash.play();
            if (onImpact != null) onImpact.run();
        });
        beamFlash.setOnFinished(e -> cleanupPhase.play());
        cleanupPhase.setOnFinished(e -> layer.getChildren().removeAll(sigil, beam));
        spin.play();
        summonPhase.play();
    }

    // =========================================================================
// 5. CHOCKVÅGOR & GNISTOR
// =========================================================================
    public static void playShockwaveRing(Pane layer, double centerX, double centerY,
                                         String colorHex, double maxScale, double strokeWidth) {
        Circle ring = new Circle(centerX, centerY, 20, Color.TRANSPARENT);
        ring.setStroke(Color.web(colorHex, 0.88));
        ring.setStrokeWidth(strokeWidth);
        ring.setBlendMode(BlendMode.ADD);
        ring.setMouseTransparent(true);
        layer.getChildren().add(ring);
        ScaleTransition expand = new ScaleTransition(Duration.millis(320), ring);
        expand.setToX(maxScale);
        expand.setToY(maxScale);
        expand.setInterpolator(Interpolator.EASE_OUT);
        FadeTransition fade = new FadeTransition(Duration.millis(320), ring);
        fade.setFromValue(0.95);
        fade.setToValue(0.0);
        ParallelTransition anim = new ParallelTransition(expand, fade);
        anim.setOnFinished(e -> layer.getChildren().remove(ring));
        anim.play();
    }

    public static void spawnParticleBurst(Pane layer, double centerX, double centerY, String colorHex, int count) {
        for (int i = 0; i < count; i++) {
            double radius = 3.0 + RAND.nextDouble() * 3.0;
            Circle spark = new Circle(radius, Color.web(i % 2 == 0 ? colorHex : "#ffffff"));
            spark.setLayoutX(centerX);
            spark.setLayoutY(centerY);
            spark.setBlendMode(BlendMode.ADD);
            spark.setMouseTransparent(true);
            layer.getChildren().add(spark);
            double angle = (2 * Math.PI / count) * i + (RAND.nextDouble() * 0.4);
            double dist = 42 + RAND.nextDouble() * 54;
            TranslateTransition move = new TranslateTransition(Duration.millis(280 + RAND.nextInt(120)), spark);
            move.setToX(Math.cos(angle) * dist);
            move.setToY(Math.sin(angle) * dist);
            move.setInterpolator(Interpolator.EASE_OUT);
            FadeTransition fade = new FadeTransition(Duration.millis(320), spark);
            fade.setFromValue(1.0);
            fade.setToValue(0.0);
            ParallelTransition pAnim = new ParallelTransition(move, fade);
            pAnim.setOnFinished(e -> layer.getChildren().remove(spark));
            pAnim.play();
        }
    }

    private static String getCategoryColor(CardType card) {
        return switch (card.getCategory()) {
            case ATTACK -> "#f7768e";
            case BLOCK -> "#7aa2f7";
            case COMBO -> "#bb9af7";
            case POISON -> "#9ece6a";
            case UTILITY, UTILITY_TARGET -> "#e0af68";
        };
    }
}