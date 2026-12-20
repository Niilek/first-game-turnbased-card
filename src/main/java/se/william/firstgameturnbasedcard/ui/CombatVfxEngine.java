package se.william.firstgameturnbasedcard.ui;

import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.ParallelTransition;
import javafx.animation.PauseTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.scene.CacheHint;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Arc;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.transform.Rotate;
import javafx.util.Duration;
import se.william.firstgameturnbasedcard.model.CardType;

import java.util.Random;

public final class CombatVfxEngine {

    private static final Random RAND = new Random();

    private CombatVfxEngine() {}

    public static void playCardActionVfx(Pane layer, CardType card,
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

        // 1. Kortet glider mjukt upp en kort bit från handen och tonar ut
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

        TranslateTransition glideUp = new TranslateTransition(Duration.millis(560), castCard);
        glideUp.setFromY(0);
        glideUp.setToY(-75);
        glideUp.setInterpolator(Interpolator.EASE_OUT);

        ScaleTransition subtleGrow = new ScaleTransition(Duration.millis(560), castCard);
        subtleGrow.setFromX(1.0);
        subtleGrow.setFromY(1.0);
        subtleGrow.setToX(1.06);
        subtleGrow.setToY(1.06);
        subtleGrow.setInterpolator(Interpolator.EASE_OUT);

        FadeTransition dissolveFade = new FadeTransition(Duration.millis(560), castCard);
        dissolveFade.setFromValue(0.95);
        dissolveFade.setToValue(0.0);
        dissolveFade.setInterpolator(Interpolator.EASE_IN);

        ParallelTransition cardDissolve = new ParallelTransition(glideUp, subtleGrow, dissolveFade);
        cardDissolve.setOnFinished(e -> layer.getChildren().remove(castCard));
        cardDissolve.play();

        PauseTransition castWindup = new PauseTransition(Duration.millis(210));
        castWindup.setOnFinished(e -> {
            if (onLaunch != null) onLaunch.run();
            triggerHeroAction(layer, card, heroSceneX, heroSceneY, targetSceneX, targetSceneY, accentHex, onImpact, onSequenceComplete);
        });
        castWindup.play();
    }

    private static void triggerHeroAction(Pane layer, CardType card,
                                          Double heroSceneX, Double heroSceneY,
                                          Double targetSceneX, Double targetSceneY,
                                          String accentHex,
                                          Runnable onImpact,
                                          Runnable onSequenceComplete) {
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
            spawnParticleBurst(layer, heroX - 38, heroY + 10, accentHex, 10);
            PauseTransition buffWindup = new PauseTransition(Duration.millis(200));
            buffWindup.setOnFinished(ev -> {
                if (onImpact != null) onImpact.run();
                scheduleUnlock(360, onSequenceComplete);
            });
            buffWindup.play();
            return;
        }

        var localTarget = layer.sceneToLocal(targetSceneX, targetSceneY);
        double targetX = localTarget.getX();
        double targetY = localTarget.getY();

        boolean isShieldBash = (card == CardType.UTILITY_SHIELD_BASH_1 || card == CardType.UTILITY_SHIELD_BASH_2);
        boolean isRanged = (card.getCategory() == CardType.CardCategory.POISON
                || card == CardType.POISON_DARTS_1
                || card == CardType.UTILITY_WIND_STRIKE_1
                || card == CardType.UTILITY_WIND_STRIKE_2
                || card == CardType.POISON_CATALYST);

        String vfxColor = (card == CardType.UTILITY_WIND_STRIKE_1 || card == CardType.UTILITY_WIND_STRIKE_2)
                ? "#7dcfff" : accentHex;

        if (isShieldBash) {
            // SHIELD BASH: Eterisk energisköld flyter fram och stöter rakt in i fienden
            Node shield = createSpectralShield("#7aa2f7");
            playShieldBashRush(layer, shield, heroX, heroY, targetX, targetY, () -> {
                playShockwaveRing(layer, targetX, targetY, "#7aa2f7", 3.6, 5.5);
                playShockwaveRing(layer, targetX, targetY, "#ffffff", 2.2, 3.0);
                spawnParticleBurst(layer, targetX, targetY, "#7aa2f7", 16);
                if (onImpact != null) onImpact.run();
                scheduleUnlock(380, onSequenceComplete);
            });
        } else if (isRanged) {
            // RANGED: Glödande energipil -> dubbel chockvåg & gnistor vid träff
            Node arrow = createArrowProjectile(vfxColor);
            playRangedArrowFlight(layer, arrow, heroX, heroY, targetX, targetY, () -> {
                playShockwaveRing(layer, targetX, targetY, vfxColor, 3.4, 5.0);
                playShockwaveRing(layer, targetX, targetY, "#ffffff", 2.1, 2.5);
                spawnParticleBurst(layer, targetX, targetY, vfxColor, 16);
                if (onImpact != null) onImpact.run();
                scheduleUnlock(380, onSequenceComplete);
            });
        } else {
            // MELEE: Trefas-sving runt hjaltet med svepande huggspår
            Node sword = createMeleeSword(vfxColor, card.getEnergyCost() <= 1);
            playMeleeSwordSweep(layer, sword, heroX, heroY, targetX, targetY, vfxColor, () -> {
                spawnParticleBurst(layer, targetX, targetY, vfxColor, 14);
                if (onImpact != null) onImpact.run();
                scheduleUnlock(380, onSequenceComplete);
            });
        }
    }

    private static void scheduleUnlock(double delayMs, Runnable onSequenceComplete) {
        if (onSequenceComplete == null) return;
        PauseTransition holdForRead = new PauseTransition(Duration.millis(delayMs));
        holdForRead.setOnFinished(e -> onSequenceComplete.run());
        holdForRead.play();
    }

    // =========================================================================
    // 1. MELEE: TREFAS-SVING RUNT HJALTET (MED PNG-FALLBACK)
    // =========================================================================

    private static Node createMeleeSword(String colorHex, boolean isDagger) {
        String imgPath = isDagger ? "/images/vfx/vfx_dagger.png" : "/images/vfx/vfx_sword.png";
        double targetW = isDagger ? 56.0 : 82.0;
        double targetH = isDagger ? 24.0 : 32.0;

        ImageView sprite = UIUtils.loadImageView(imgPath, targetW, targetH);
        if (sprite != null) {
            sprite.setMouseTransparent(true);
            return sprite;
        }

        Group sword = new Group();
        sword.setMouseTransparent(true);

        double bladeLen = isDagger ? 38.0 : 58.0;
        double bladeWidth = isDagger ? 6.5 : 8.5;

        Polygon aura = new Polygon(
                bladeLen + 8, 0.0,
                -4.0, -bladeWidth - 5.0,
                -4.0, bladeWidth + 5.0
        );
        aura.setFill(Color.web(colorHex, 0.28));

        Polygon blade = new Polygon(
                bladeLen, 0.0,
                -2.0, -bladeWidth,
                -2.0, bladeWidth
        );
        blade.setFill(Color.WHITE);
        blade.setStroke(Color.web(colorHex));
        blade.setStrokeWidth(2.6);

        Line fuller = new Line(2.0, 0.0, bladeLen - 12.0, 0.0);
        fuller.setStroke(Color.web(colorHex, 0.75));
        fuller.setStrokeWidth(2.0);
        Line guard = new Line(-3.0, -bladeWidth - 6.0, -3.0, bladeWidth + 6.0);
        guard.setStroke(Color.web(colorHex));
        guard.setStrokeWidth(4.5);
        guard.setStrokeLineCap(StrokeLineCap.ROUND);
        Line hilt = new Line(-5.0, 0.0, -20.0, 0.0);
        hilt.setStroke(Color.web("#e0af68"));
        hilt.setStrokeWidth(4.0);
        hilt.setStrokeLineCap(StrokeLineCap.ROUND);
        sword.getChildren().addAll(aura, hilt, guard, blade, fuller);
        return sword;
    }
    private static void playMeleeSwordSweep(Pane layer, Node sword,
                                            double startX, double startY,
                                            double targetX, double targetY,
                                            String colorHex, Runnable onImpact) {
        double lungeStartX = startX + 24;
        double lungeStartY = startY - 12;
        double strikePosX = targetX - 58;
        double strikePosY = targetY - 18;
        sword.setLayoutX(lungeStartX);
        sword.setLayoutY(lungeStartY);
        sword.setOpacity(0.0);
        Rotate hiltPivot = new Rotate(12, -15, 0);
        sword.getTransforms().add(hiltPivot);
        layer.getChildren().add(sword);
// Fas 1: Flyt fram och höj klingan bakåt (-78°) inför hugget
        FadeTransition fadeIn = new FadeTransition(Duration.millis(110), sword);
        fadeIn.setFromValue(0.0);
        fadeIn.setToValue(1.0);
        TranslateTransition glideForward = new TranslateTransition(Duration.millis(320), sword);
        glideForward.setToX(strikePosX - lungeStartX);
        glideForward.setToY(strikePosY - lungeStartY);
        glideForward.setInterpolator(Interpolator.EASE_OUT);
        Timeline windUpAngle = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(hiltPivot.angleProperty(), 12)),
                new KeyFrame(Duration.millis(320), new KeyValue(hiltPivot.angleProperty(), -78, Interpolator.EASE_OUT))
        );
        ParallelTransition phase1Approach = new ParallelTransition(fadeIn, glideForward, windUpAngle);
// Fas 2: Snabb sving (-78° -> +65°) genom fienden
        Timeline sweepAngle = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(hiltPivot.angleProperty(), -78)),
                new KeyFrame(Duration.millis(175), new KeyValue(hiltPivot.angleProperty(), 65, Interpolator.EASE_IN))
        );
        TranslateTransition cutDrive = new TranslateTransition(Duration.millis(175), sword);
        cutDrive.setByX(26);
        cutDrive.setByY(18);
        cutDrive.setInterpolator(Interpolator.EASE_IN);
        ParallelTransition phase2Sweep = new ParallelTransition(sweepAngle, cutDrive);
// Fas 3: Uppföljning och mjuk borttoning
        Timeline followAngle = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(hiltPivot.angleProperty(), 65)),
                new KeyFrame(Duration.millis(160), new KeyValue(hiltPivot.angleProperty(), 82, Interpolator.EASE_OUT))
        );
        FadeTransition fadeOut = new FadeTransition(Duration.millis(160), sword);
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
        Arc outerTrail = new Arc(targetX - 10, targetY, 74, 54, 115, 135);
        outerTrail.setType(ArcType.OPEN);
        outerTrail.setFill(Color.TRANSPARENT);
        outerTrail.setStroke(Color.web(colorHex, 0.85));
        outerTrail.setStrokeWidth(14.0);
        outerTrail.setStrokeLineCap(StrokeLineCap.ROUND);
        outerTrail.setRotate(-15);
        outerTrail.setMouseTransparent(true);
        Arc innerEdge = new Arc(targetX - 10, targetY, 76, 56, 115, 135);
        innerEdge.setType(ArcType.OPEN);
        innerEdge.setFill(Color.TRANSPARENT);
        innerEdge.setStroke(Color.WHITE);
        innerEdge.setStrokeWidth(4.5);
        innerEdge.setStrokeLineCap(StrokeLineCap.ROUND);
        innerEdge.setRotate(-15);
        innerEdge.setMouseTransparent(true);
        layer.getChildren().addAll(outerTrail, innerEdge);
        ScaleTransition expandOuter = new ScaleTransition(Duration.millis(280), outerTrail);
        expandOuter.setFromX(0.75);
        expandOuter.setFromY(0.75);
        expandOuter.setToX(1.22);
        expandOuter.setToY(1.22);
        FadeTransition fadeOuter = new FadeTransition(Duration.millis(310), outerTrail);
        fadeOuter.setFromValue(0.95);
        fadeOuter.setToValue(0.0);
        ScaleTransition expandInner = new ScaleTransition(Duration.millis(280), innerEdge);
        expandInner.setFromX(0.75);
        expandInner.setFromY(0.75);
        expandInner.setToX(1.25);
        expandInner.setToY(1.25);
        FadeTransition fadeInner = new FadeTransition(Duration.millis(270), innerEdge);
        fadeInner.setFromValue(1.0);
        fadeInner.setToValue(0.0);
        ParallelTransition trailAnim = new ParallelTransition(expandOuter, fadeOuter, expandInner, fadeInner);
        trailAnim.setOnFinished(e -> layer.getChildren().removeAll(outerTrail, innerEdge));
        trailAnim.play();
    }
    // =========================================================================
// 2. SHIELD BASH: ETERISK ENERGISKÖLD SOM STÖTER FRAM (MED PNG-FALLBACK)
// =========================================================================
    private static Node createSpectralShield(String colorHex) {
        ImageView sprite = UIUtils.loadImageView("/images/vfx/vfx_shield.png", 64, 64);
        if (sprite != null) {
            sprite.setMouseTransparent(true);
            return sprite;
        }
        Group shield = new Group();
        shield.setMouseTransparent(true);
        Polygon aura = new Polygon(
                0.0, -34.0,
                28.0, -20.0,
                22.0, 18.0,
                0.0, 36.0,
                -22.0, 18.0,
                -28.0, -20.0
        );
        aura.setFill(Color.web(colorHex, 0.32));
        Polygon body = new Polygon(
                0.0, -28.0,
                22.0, -16.0,
                17.0, 14.0,
                0.0, 30.0,
                -17.0, 14.0,
                -22.0, -16.0
        );
        body.setFill(Color.web("#16161e", 0.85));
        body.setStroke(Color.web(colorHex));
        body.setStrokeWidth(3.5);
        Line crest = new Line(0.0, -20.0, 0.0, 22.0);
        crest.setStroke(Color.WHITE);
        crest.setStrokeWidth(3.0);
        shield.getChildren().addAll(aura, body, crest);
        return shield;
    }
    private static void playShieldBashRush(Pane layer, Node shield,
                                           double startX, double startY,
                                           double targetX, double targetY,
                                           Runnable onImpact) {
        shield.setLayoutX(startX + 16);
        shield.setLayoutY(startY);
        shield.setOpacity(0.0);
        shield.setScaleX(0.75);
        shield.setScaleY(0.75);
        layer.getChildren().add(shield);
        FadeTransition fadeIn = new FadeTransition(Duration.millis(110), shield);
        fadeIn.setFromValue(0.0);
        fadeIn.setToValue(1.0);
        ScaleTransition grow = new ScaleTransition(Duration.millis(420), shield);
        grow.setToX(1.22);
        grow.setToY(1.22);
        TranslateTransition rush = new TranslateTransition(Duration.millis(420), shield);
        rush.setToX(targetX - (startX + 16));
        rush.setToY(targetY - startY);
        rush.setInterpolator(Interpolator.EASE_IN);
        ParallelTransition charge = new ParallelTransition(fadeIn, grow, rush);
        charge.setOnFinished(e -> {
            layer.getChildren().remove(shield);
            if (onImpact != null) onImpact.run();
        });
        charge.play();
    }
// =========================================================================
// 3. RANGED: GLÖDANDE ENERGIPIL MED CHOCKVÅG & GNISTOR (MED PNG-FALLBACK)
// =========================================================================
private static Node createArrowProjectile(String colorHex) {
    ImageView sprite = UIUtils.loadImageView("/images/vfx/vfx_arrow.png", 76, 24);
    if (sprite != null) {
        sprite.setMouseTransparent(true);
        return sprite;
    }
    Group arrow = new Group();
    arrow.setMouseTransparent(true);
    Line outerGlow = new Line(-95, 0, 26, 0);
    outerGlow.setStroke(Color.web(colorHex, 0.30));
    outerGlow.setStrokeWidth(14.0);
    outerGlow.setStrokeLineCap(StrokeLineCap.ROUND);
    Line trail = new Line(-88, 0, -18, 0);
    trail.setStroke(Color.web(colorHex, 0.72));
    trail.setStrokeWidth(5.5);
    trail.setStrokeLineCap(StrokeLineCap.ROUND);
    Line shaft = new Line(-28, 0, 14, 0);
    shaft.setStroke(Color.WHITE);
    shaft.setStrokeWidth(3.2);
    shaft.setStrokeLineCap(StrokeLineCap.ROUND);
    Polygon head = new Polygon(
            30.0, 0.0,
            10.0, -9.0,
            14.0, 0.0,
            10.0, 9.0
    );
    head.setFill(Color.WHITE);
    head.setStroke(Color.web(colorHex));
    head.setStrokeWidth(2.4);
    Polygon fletching = new Polygon(
            -18.0, 0.0,
            -32.0, -7.5,
            -26.0, 0.0,
            -32.0, 7.5
    );
    fletching.setFill(Color.web(colorHex));
    arrow.getChildren().addAll(outerGlow, trail, fletching, shaft, head);
    return arrow;
}
    private static void playRangedArrowFlight(Pane layer, Node arrow,
                                              double startX, double startY,
                                              double targetX, double targetY,
                                              Runnable onArrive) {
        arrow.setLayoutX(startX);
        arrow.setLayoutY(startY);
        arrow.setOpacity(0.0);
        double angleDeg = Math.toDegrees(Math.atan2(targetY - startY, targetX - startX));
        arrow.setRotate(angleDeg);
        layer.getChildren().add(arrow);
        FadeTransition fadeIn = new FadeTransition(Duration.millis(110), arrow);
        fadeIn.setFromValue(0.0);
        fadeIn.setToValue(1.0);
        TranslateTransition move = new TranslateTransition(Duration.millis(520), arrow);
        move.setToX(targetX - startX);
        move.setToY(targetY - startY);
        move.setInterpolator(Interpolator.EASE_IN);
        ParallelTransition flight = new ParallelTransition(fadeIn, move);
        flight.setOnFinished(e -> {
            layer.getChildren().remove(arrow);
            if (onArrive != null) onArrive.run();
        });
        flight.play();
    }
    // =========================================================================
// 4. CHOCKVÅGOR & GNISTOR
// =========================================================================
    public static void playShockwaveRing(Pane layer, double centerX, double centerY,
                                         String colorHex, double maxScale, double strokeWidth) {
        Circle ring = new Circle(centerX, centerY, 20, Color.TRANSPARENT);
        ring.setStroke(Color.web(colorHex, 0.88));
        ring.setStrokeWidth(strokeWidth);
        ring.setMouseTransparent(true);
        layer.getChildren().add(ring);
        ScaleTransition expand = new ScaleTransition(Duration.millis(340), ring);
        expand.setToX(maxScale);
        expand.setToY(maxScale);
        expand.setInterpolator(Interpolator.EASE_OUT);
        FadeTransition fade = new FadeTransition(Duration.millis(340), ring);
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
            spark.setMouseTransparent(true);
            layer.getChildren().add(spark);
            double angle = (2 * Math.PI / count) * i + (RAND.nextDouble() * 0.4);
            double dist = 42 + RAND.nextDouble() * 54;
            TranslateTransition move = new TranslateTransition(Duration.millis(300 + RAND.nextInt(120)), spark);
            move.setToX(Math.cos(angle) * dist);
            move.setToY(Math.sin(angle) * dist);
            move.setInterpolator(Interpolator.EASE_OUT);
            FadeTransition fade = new FadeTransition(Duration.millis(340), spark);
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