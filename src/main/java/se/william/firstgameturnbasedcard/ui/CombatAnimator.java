package se.william.firstgameturnbasedcard.ui;

import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.ParallelTransition;
import javafx.animation.PauseTransition;
import javafx.animation.RotateTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Effect;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.util.Duration;

import java.util.Random;import javafx.scene.effect.MotionBlur;
import javafx.scene.shape.Circle;
import javafx.scene.transform.Rotate;
import javafx.scene.transform.Scale;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import se.william.firstgameturnbasedcard.SoundManager;


public class CombatAnimator {

    private static final Random RAND = new Random();
    private static final java.util.List<Animation> ACTIVE_IDLE_ANIMATIONS = new java.util.ArrayList<>();
    private static final java.util.List<javafx.beans.binding.DoubleBinding> ACTIVE_BINDINGS = new java.util.ArrayList<>();

    public static void registerIdleAnimation(Animation anim) {
        if (anim != null) {
            ACTIVE_IDLE_ANIMATIONS.add(anim);
        }
    }

    public static void stopAllIdleAnimations() {
        for (Animation anim : ACTIVE_IDLE_ANIMATIONS) {
            if (anim != null) {
                anim.stop();
            }
        }
        ACTIVE_IDLE_ANIMATIONS.clear();

        for (javafx.beans.binding.DoubleBinding binding : ACTIVE_BINDINGS) {
            if (binding != null) {
                binding.dispose();
            }
        }
        ACTIVE_BINDINGS.clear();
    }
    public static void logMemoryDiagnostics(String context) {
        long usedMb = (Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory()) / (1024 * 1024);
        System.out.println("[PERF " + context + "] Active idle anims: " + ACTIVE_IDLE_ANIMATIONS.size()
                + " | Active bindings: " + ACTIVE_BINDINGS.size()
                + " | Used RAM: " + usedMb + " MB");
    }
    private static Node currentHeroSprite = null;
    private static boolean heroAnimationRunning = false;

    public static void registerCurrentHeroSprite(Node sprite) {
        currentHeroSprite = sprite;
        if (sprite != null) {
            sprite.setOpacity(heroAnimationRunning ? 0.0 : 1.0);
        }
    }

    public static Timeline activeHideTimer = null;

    public static void startIdleAnimation(Node spriteNode, boolean isFloating) {
        if (spriteNode == null) return;

        long now = System.currentTimeMillis();
        // Liten slumpvariation per figur så att flera fiender aldrig rör sig helt synkroniserat
        double jitter = 0.92 + RAND.nextDouble() * 0.16;
        double breathPeriod = 2100.0 * jitter;

        if (!isFloating) {
            // Jordad andning + subtilt tyngdpunkts-svaj förankrat längst ner vid fötterna
            Scale breathScale = new Scale(1.0, 1.0);
            Rotate weightShift = new Rotate(0.0);

            var pivotXBinding = javafx.beans.binding.Bindings.createDoubleBinding(
                    () -> spriteNode.getBoundsInLocal().getWidth() / 2.0, spriteNode.boundsInLocalProperty());
            var pivotYBinding = javafx.beans.binding.Bindings.createDoubleBinding(
                    () -> spriteNode.getBoundsInLocal().getHeight(), spriteNode.boundsInLocalProperty());

            breathScale.pivotXProperty().bind(pivotXBinding);
            breathScale.pivotYProperty().bind(pivotYBinding);
            weightShift.pivotXProperty().bind(pivotXBinding);
            weightShift.pivotYProperty().bind(pivotYBinding);

            ACTIVE_BINDINGS.add(pivotXBinding);
            ACTIVE_BINDINGS.add(pivotYBinding);

            spriteNode.getTransforms().addAll(breathScale, weightShift);

            Timeline groundedBreath = new Timeline(
                    new KeyFrame(Duration.ZERO,
                            new KeyValue(breathScale.yProperty(), 0.992),
                            new KeyValue(breathScale.xProperty(), 1.006)),
                    new KeyFrame(Duration.millis(breathPeriod),
                            new KeyValue(breathScale.yProperty(), 1.028, Interpolator.EASE_BOTH),
                            new KeyValue(breathScale.xProperty(), 0.988, Interpolator.EASE_BOTH))
            );
            groundedBreath.setAutoReverse(true);
            groundedBreath.setCycleCount(Animation.INDEFINITE);
            groundedBreath.play();
            groundedBreath.jumpTo(Duration.millis(now % (breathPeriod * 2)));
            registerIdleAnimation(groundedBreath);

            double shiftPeriod = 3300.0 * jitter;
            Timeline groundedSway = new Timeline(
                    new KeyFrame(Duration.ZERO,
                            new KeyValue(weightShift.angleProperty(), -1.35, Interpolator.EASE_BOTH)),
                    new KeyFrame(Duration.millis(shiftPeriod),
                            new KeyValue(weightShift.angleProperty(), 1.35, Interpolator.EASE_BOTH))
            );
            groundedSway.setAutoReverse(true);
            groundedSway.setCycleCount(Animation.INDEFINITE);
            groundedSway.play();
            groundedSway.jumpTo(Duration.millis((now + 900) % (shiftPeriod * 2)));
            registerIdleAnimation(groundedSway);
            return;
        }

        // Äkta flygande/svävande varelser (Starwisp, Dragon, Portals, Abyssal Jelly)
        ScaleTransition breathe = new ScaleTransition(Duration.millis(breathPeriod), spriteNode);
        breathe.setFromY(0.99);
        breathe.setToY(1.03);
        breathe.setFromX(1.01);
        breathe.setToX(0.985);
        breathe.setInterpolator(Interpolator.EASE_BOTH);
        breathe.setAutoReverse(true);
        breathe.setCycleCount(Animation.INDEFINITE);
        breathe.play();
        breathe.jumpTo(Duration.millis(now % (breathPeriod * 2)));

        double swayPeriod = 2700.0 * jitter;
        TranslateTransition sway = new TranslateTransition(Duration.millis(swayPeriod), spriteNode);
        sway.setFromX(-4.5);
        sway.setToX(4.5);
        sway.setInterpolator(Interpolator.EASE_BOTH);
        sway.setAutoReverse(true);
        sway.setCycleCount(Animation.INDEFINITE);
        sway.play();
        sway.jumpTo(Duration.millis(now % (swayPeriod * 2)));

        double hoverPeriod = 2150.0 * jitter;
        TranslateTransition hover = new TranslateTransition(Duration.millis(hoverPeriod), spriteNode);
        hover.setFromY(-6.5);
        hover.setToY(6.5);
        hover.setInterpolator(Interpolator.EASE_BOTH);
        hover.setAutoReverse(true);
        hover.setCycleCount(Animation.INDEFINITE);
        hover.play();
        hover.jumpTo(Duration.millis((now + 600) % (hoverPeriod * 2)));

        double tiltPeriod = 3100.0 * jitter;
        RotateTransition floatTilt = new RotateTransition(Duration.millis(tiltPeriod), spriteNode);
        floatTilt.setFromAngle(-3.2);
        floatTilt.setToAngle(3.2);
        floatTilt.setInterpolator(Interpolator.EASE_BOTH);
        floatTilt.setAutoReverse(true);
        floatTilt.setCycleCount(Animation.INDEFINITE);
        floatTilt.play();
        floatTilt.jumpTo(Duration.millis((now + 1200) % (tiltPeriod * 2)));

        registerIdleAnimation(breathe);
        registerIdleAnimation(sway);
        registerIdleAnimation(hover);
        registerIdleAnimation(floatTilt);
    }

    /**
     * Tydlig Dodge-reaktion: Hjälten kastar sig bakåt med rörelseoskärpa & vindstrimmor,
     * håller posen ett ögonblick så spelaren direkt ser att anfallet missade, och fjädrar tillbaka.
     */
    /**
     * Överdriven Dodge-reaktion: Hjälten kastar sig dubbelt så långt bakåt (-72 px, -20° lutning)
     * med en halvtransparent spök-efterbild på sin gamla plats och håller posen tydligt.
     */
    public static void playHeroDodgeAnimation(Pane vfxLayer, Node heroNode) {
        if (heroNode == null) return;

        Effect origEffect = heroNode.getEffect();
        MotionBlur blur = new MotionBlur(0, 18);
        if (origEffect != null) blur.setInput(origEffect);
        heroNode.setEffect(blur);

        // Skapa en lysande grön efterbild (afterimage) där hjälten nyss stod
        if (vfxLayer != null && heroNode instanceof javafx.scene.image.ImageView iv && iv.getImage() != null) {
            var bounds = heroNode.localToScene(heroNode.getBoundsInLocal());
            var pos = vfxLayer.sceneToLocal(bounds.getMinX(), bounds.getMinY());

            javafx.scene.image.ImageView ghost = new javafx.scene.image.ImageView(iv.getImage());
            ghost.setFitWidth(bounds.getWidth());
            ghost.setFitHeight(bounds.getHeight());
            ghost.setPreserveRatio(true);
            ghost.setLayoutX(pos.getX());
            ghost.setLayoutY(pos.getY());
            ghost.setOpacity(0.55);
            ghost.setMouseTransparent(true);

            ColorAdjust greenTint = new ColorAdjust();
            greenTint.setHue(0.45);
            greenTint.setSaturation(0.7);
            greenTint.setBrightness(0.25);
            ghost.setEffect(greenTint);
            vfxLayer.getChildren().add(ghost);

            FadeTransition ghostFade = new FadeTransition(Duration.millis(480), ghost);
            ghostFade.setFromValue(0.55);
            ghostFade.setToValue(0.0);
            ghostFade.setOnFinished(_ -> vfxLayer.getChildren().remove(ghost));
            ghostFade.play();

            CombatVfxEngine.playShockwaveRing(vfxLayer, pos.getX() + bounds.getWidth() * 0.5, pos.getY() + bounds.getHeight() * 0.5, "#9ece6a", 2.8, 3.6);
        }

        // Snabbt kast bakåt: -72 px och -20 graders lutning
        TranslateTransition evadeBack = new TranslateTransition(Duration.millis(110), heroNode);
        evadeBack.setFromX(0);
        evadeBack.setToX(-72);
        evadeBack.setInterpolator(Interpolator.EASE_OUT);

        RotateTransition leanBack = new RotateTransition(Duration.millis(110), heroNode);
        leanBack.setFromAngle(0);
        leanBack.setToAngle(-20);
        leanBack.setInterpolator(Interpolator.EASE_OUT);

        ParallelTransition dodgeOut = new ParallelTransition(evadeBack, leanBack);
        dodgeOut.setOnFinished(_ -> heroNode.setEffect(origEffect)); // Knivskarp i lutningen!

        // Håll den lutade undvikande-posen i 420 ms så man verkligen ser den
        PauseTransition holdPose = new PauseTransition(Duration.millis(420));

        TranslateTransition returnX = new TranslateTransition(Duration.millis(240), heroNode);
        returnX.setToX(0);
        returnX.setInterpolator(Interpolator.EASE_BOTH);

        RotateTransition returnAngle = new RotateTransition(Duration.millis(240), heroNode);
        returnAngle.setToAngle(0);
        returnAngle.setInterpolator(Interpolator.EASE_BOTH);

        new SequentialTransition(dodgeOut, holdPose, new ParallelTransition(returnX, returnAngle)).play();
    }

    /**
     * Tydlig Block-reaktion: En stor blå energisköld (vfx_shield.png + hex-barriär)
     * flammar upp framför hjälten vid träffen och absorberar slaget.
     */
    public static void playHeroBlockAnimation(Pane vfxLayer, Node heroNode) {
        if (heroNode == null) return;

        if (vfxLayer != null) {
            var bounds = heroNode.localToScene(heroNode.getBoundsInLocal());
            var pos = vfxLayer.sceneToLocal(bounds.getMaxX() - 12, bounds.getCenterY());

            // Rita en stor, tydlig energisköld framför hjälten
            Node shieldVisual;
            javafx.scene.image.ImageView shieldImg = UIUtils.loadImageView("/images/vfx/vfx_shield.png", 125, 125);
            if (shieldImg != null) {
                shieldImg.setLayoutX(pos.getX() - 62);
                shieldImg.setLayoutY(pos.getY() - 62);
                shieldImg.setEffect(new DropShadow(24, Color.web("#7aa2f7")));
                shieldVisual = shieldImg;
            } else {
                javafx.scene.shape.Polygon hexShield = new javafx.scene.shape.Polygon(
                        0.0, -56.0, 44.0, -30.0, 36.0, 30.0, 0.0, 58.0, -36.0, 30.0, -44.0, -30.0
                );
                hexShield.setFill(Color.web("#7aa2f7", 0.32));
                hexShield.setStroke(Color.web("#bae6fd"));
                hexShield.setStrokeWidth(4.5);
                hexShield.setLayoutX(pos.getX());
                hexShield.setLayoutY(pos.getY());
                hexShield.setEffect(new DropShadow(22, Color.web("#38bdf8")));
                shieldVisual = hexShield;
            }

            shieldVisual.setMouseTransparent(true);
            shieldVisual.setScaleX(0.65);
            shieldVisual.setScaleY(0.65);
            vfxLayer.getChildren().add(shieldVisual);

            ScaleTransition popShield = new ScaleTransition(Duration.millis(110), shieldVisual);
            popShield.setToX(1.15);
            popShield.setToY(1.15);
            popShield.setInterpolator(Interpolator.EASE_OUT);

            PauseTransition holdShield = new PauseTransition(Duration.millis(680));

            FadeTransition fadeShield = new FadeTransition(Duration.millis(280), shieldVisual);
            fadeShield.setFromValue(1.0);
            fadeShield.setToValue(0.0);

            SequentialTransition shieldSeq = new SequentialTransition(popShield, holdShield, fadeShield);
            shieldSeq.setOnFinished(_ -> vfxLayer.getChildren().remove(shieldVisual));
            shieldSeq.play();

            CombatVfxEngine.playShockwaveRing(vfxLayer, pos.getX(), pos.getY(), "#7aa2f7", 3.0, 4.5);
            CombatVfxEngine.spawnParticleBurst(vfxLayer, pos.getX(), pos.getY(), "#bae6fd", 12);
        }

        // Hjälten tar spjärn mot smällen
        TranslateTransition brace = new TranslateTransition(Duration.millis(90), heroNode);
        brace.setToX(-14);
        brace.setInterpolator(Interpolator.EASE_OUT);

        PauseTransition holdGuard = new PauseTransition(Duration.millis(520));

        TranslateTransition recover = new TranslateTransition(Duration.millis(180), heroNode);
        recover.setToX(0);

        new SequentialTransition(brace, holdGuard, recover).play();
    }

    /**
     * Virvlar upp dammpartiklar längs marken vid en snabb framstöt (t.ex. Shield Slam).
     */
    public static void spawnGroundDustPuff(Pane vfxLayer, Node actorNode, boolean movingRight) {
        if (vfxLayer == null || actorNode == null) return;
        var bounds = actorNode.localToScene(actorNode.getBoundsInLocal());
        var footPos = vfxLayer.sceneToLocal(bounds.getCenterX(), bounds.getMaxY() - 12);

        for (int i = 0; i < 7; i++) {
            Circle dust = new Circle(4.0 + RAND.nextDouble() * 5.0, Color.rgb(190, 185, 175, 0.42));
            dust.setLayoutX(footPos.getX() + (RAND.nextDouble() * 24 - 12));
            dust.setLayoutY(footPos.getY() + (RAND.nextDouble() * 8 - 4));
            dust.setMouseTransparent(true);
            vfxLayer.getChildren().add(dust);

            double dir = movingRight ? -1.0 : 1.0;
            TranslateTransition drift = new TranslateTransition(Duration.millis(360 + RAND.nextInt(140)), dust);
            drift.setByX(dir * (25 + RAND.nextDouble() * 35));
            drift.setByY(-10 - RAND.nextDouble() * 14);

            ScaleTransition expand = new ScaleTransition(Duration.millis(420), dust);
            expand.setToX(1.9);
            expand.setToY(1.9);

            FadeTransition fade = new FadeTransition(Duration.millis(420), dust);
            fade.setFromValue(0.45);
            fade.setToValue(0.0);

            ParallelTransition anim = new ParallelTransition(drift, expand, fade);
            anim.setOnFinished(_ -> vfxLayer.getChildren().remove(dust));
            anim.play();
        }
    }


    public static void startShadowPulseAnimation(Node shadowNode) {
        if (shadowNode == null) return;

        long now = System.currentTimeMillis();
        double period = 2050.0; // Matchar hover-perioden för naturlig skugga
        ScaleTransition pulse = new ScaleTransition(Duration.millis(period), shadowNode);
        pulse.setFromX(1.0);
        pulse.setToX(0.92);
        pulse.setFromY(1.0);
        pulse.setToY(0.88);
        pulse.setInterpolator(Interpolator.EASE_BOTH);
        pulse.setAutoReverse(true);
        pulse.setCycleCount(Animation.INDEFINITE);
        pulse.play();
        pulse.jumpTo(Duration.millis(now % (period * 2)));
        registerIdleAnimation(pulse);

        shadowNode.sceneProperty().addListener((_, _, newScene) -> {
            if (newScene == null) {
                pulse.stop();
            }
        });
    }

    public static void playHeroLungeAnimation(Node heroNode) {
        if (heroNode == null) return;

        TranslateTransition forward = new TranslateTransition(Duration.millis(110), heroNode);
        forward.setFromX(0);
        forward.setToX(48);

        RotateTransition tiltForward = new RotateTransition(Duration.millis(110), heroNode);
        tiltForward.setFromAngle(0);
        tiltForward.setToAngle(5);

        TranslateTransition back = new TranslateTransition(Duration.millis(165), heroNode);
        back.setFromX(48);
        back.setToX(0);

        RotateTransition tiltBack = new RotateTransition(Duration.millis(165), heroNode);
        tiltBack.setFromAngle(5);
        tiltBack.setToAngle(0);

        ParallelTransition strike = new ParallelTransition(forward, tiltForward);
        ParallelTransition recover = new ParallelTransition(back, tiltBack);
        new SequentialTransition(strike, recover).play();
    }
    /**
     * Tung attack- & Shield Bash-animation med:
     * 1. Anticipation (hukar sig och drar sig bakåt)
     * 2. Pose-swap (_bash / _attack) + snabb dash framåt med rörelseoskärpa & markspår
     * 3. Hit-stop (45 ms frysning vid träff) + återgång till idle-pose
     */
    public static void playHeroHeavyAttackAnimation(
            Pane vfxLayer,
            Node heroNode,
            Node targetNode,
            se.william.firstgameturnbasedcard.model.PlayerClass playerClass,
            int act,
            se.william.firstgameturnbasedcard.model.Biome biome,
            boolean isShieldBash
    ) {
        if (heroNode == null) return;

        javafx.scene.image.ImageView spriteIv = findHeroImageView(heroNode);
        javafx.scene.image.Image idleImg = (spriteIv != null) ? spriteIv.getImage() : null;

        boolean isRanged = (playerClass == se.william.firstgameturnbasedcard.model.PlayerClass.VENOMANCER);
        SpriteLoader.HeroPose chargePose = isShieldBash ? SpriteLoader.HeroPose.BASH : SpriteLoader.HeroPose.ATTACK;
        javafx.scene.image.Image chargeImg = SpriteLoader.loadHeroPoseImage(playerClass, act, chargePose);

        // ==========================================
        // VENOMANCER (RANGED SPIT): Ren 2-stegs-pose utan storlekshopp
        // ==========================================
        // ==========================================
        // VENOMANCER (RANGED SPIT): Ren 2-stegs-pose utan storlekshopp
        // ==========================================
        if (isRanged) {
            double baseTranslateY = heroNode.getTranslateY();

            TranslateTransition windUp = new TranslateTransition(Duration.millis(110), heroNode);
            windUp.setToX(-10);
            windUp.setInterpolator(Interpolator.EASE_OUT);
            windUp.setOnFinished(_ -> {
                if (spriteIv != null && chargeImg != null) {
                    spriteIv.setImage(chargeImg);
                }
            });

            TranslateTransition spitForward = new TranslateTransition(Duration.millis(130), heroNode);
            spitForward.setToX(22);
            spitForward.setInterpolator(Interpolator.EASE_OUT);

            PauseTransition spitHold = new PauseTransition(Duration.millis(260));

            TranslateTransition spitRecover = new TranslateTransition(Duration.millis(180), heroNode);
            spitRecover.setToX(0);
            spitRecover.setInterpolator(Interpolator.EASE_IN);
            spitRecover.setOnFinished(_ -> {
                heroNode.setTranslateX(0);
                heroNode.setTranslateY(baseTranslateY);
                if (spriteIv != null && idleImg != null) {
                    spriteIv.setImage(idleImg);
                }
            });

            new SequentialTransition(windUp, spitForward, spitHold, spitRecover).play();
            return;
        }


        // ==========================================
        // MELEE (IRON VANGUARD & PHANTOM DANCER): 3-stegs Charge -> Impact -> Returhopp
        // ==========================================
        javafx.scene.image.Image impactImg = SpriteLoader.loadHeroPoseImage(playerClass, act, SpriteLoader.HeroPose.IMPACT);

        double dashDistance = 165.0;
        if (targetNode != null) {
            var heroBounds = heroNode.localToScene(heroNode.getBoundsInLocal());
            var targetBounds = targetNode.localToScene(targetNode.getBoundsInLocal());
            if (heroBounds.getWidth() > 10 && targetBounds.getWidth() > 10) {
                double gap = targetBounds.getMinX() - heroBounds.getMaxX();
                dashDistance = Math.max(60.0, gap - 14.0);
            }
        }

        double chargeDurationMs = 220.0;

        // STEG 1: Anticipation (IDLE - hukar sig)
        TranslateTransition windUpX = new TranslateTransition(Duration.millis(110), heroNode);
        windUpX.setToX(-22);
        windUpX.setInterpolator(Interpolator.EASE_OUT);

        ScaleTransition crouch = new ScaleTransition(Duration.millis(110), heroNode);
        crouch.setToX(1.03);
        crouch.setToY(0.93);

        ParallelTransition anticipation = new ParallelTransition(windUpX, crouch);
        final double finalDashDist = dashDistance;
        anticipation.setOnFinished(_ -> {
            if (spriteIv != null && chargeImg != null) spriteIv.setImage(chargeImg);
            SoundManager.play(SoundManager.SoundEffect.CHARGE_RUN);
            spawnContinuousChargeTrail(vfxLayer, heroNode, biome, finalDashDist, chargeDurationMs);
        });

        // STEG 2: Charge framåt (ATTACK / BASH-POSE)
        TranslateTransition dashForward = new TranslateTransition(Duration.millis(chargeDurationMs), heroNode);
        dashForward.setToX(dashDistance);
        dashForward.setInterpolator(Interpolator.EASE_IN);

        RotateTransition leanForward = new RotateTransition(Duration.millis(chargeDurationMs), heroNode);
        leanForward.setToAngle(5.0);

        ParallelTransition chargePhase = new ParallelTransition(dashForward, leanForward);

        // STEG 3: Träff framme vid fienden (IMPACT-POSE + FREEZE)
        ScaleTransition impactSettle = new ScaleTransition(Duration.millis(55), heroNode);
        impactSettle.setToX(1.0);
        impactSettle.setToY(1.0);

        RotateTransition impactLevel = new RotateTransition(Duration.millis(55), heroNode);
        impactLevel.setToAngle(0.0);

        ParallelTransition impactPoseSnap = new ParallelTransition(impactSettle, impactLevel);

        chargePhase.setOnFinished(_ -> {
            if (spriteIv != null && impactImg != null) {
                spriteIv.setImage(impactImg);
            }
            if (targetNode != null) {
                SoundManager.play(isShieldBash
                        ? SoundManager.SoundEffect.SHIELD_BASH
                        : SoundManager.SoundEffect.ATTACK);
                playShakeAnimation(targetNode);
                spawnClawImpactStreaks(vfxLayer, targetNode, "#ef4444", isShieldBash);
            }
        });

        PauseTransition impactHold = new PauseTransition(Duration.millis(420));
        impactHold.setOnFinished(_ -> {
            if (spriteIv != null && chargeImg != null) {
                spriteIv.setImage(chargeImg);
            }
        });

        // STEG 4: Returhopp tillbaka (ATTACK-POSE -> IDLE)
        double returnDurationMs = 280.0;
        TranslateTransition recoverX = new TranslateTransition(Duration.millis(returnDurationMs), heroNode);
        recoverX.setToX(0);
        recoverX.setInterpolator(Interpolator.EASE_OUT);

        Timeline recoverHopY = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(heroNode.translateYProperty(), 0)),
                new KeyFrame(Duration.millis(returnDurationMs * 0.45),
                        new KeyValue(heroNode.translateYProperty(), -24, Interpolator.EASE_OUT)),
                new KeyFrame(Duration.millis(returnDurationMs),
                        new KeyValue(heroNode.translateYProperty(), 0, Interpolator.EASE_IN))
        );

        RotateTransition recoverAngle = new RotateTransition(Duration.millis(returnDurationMs), heroNode);
        recoverAngle.setToAngle(0);

        ParallelTransition recover = new ParallelTransition(recoverX, recoverHopY, recoverAngle);
        recover.setOnFinished(_ -> {
            heroNode.setTranslateX(0);
            heroNode.setTranslateY(0);
            heroNode.setRotate(0);
            heroNode.setScaleX(1.0);
            heroNode.setScaleY(1.0);
            if (spriteIv != null && idleImg != null) {
                spriteIv.setImage(idleImg);
            }
        });

        new SequentialTransition(anticipation, chargePhase, impactPoseSnap, impactHold, recover).play();
    }

    /**
     * Ritar 3 parallella, diagonala röda klösmärken som "ristas" snett nedåt över fienden!
     */
    public static void spawnClawImpactStreaks(Pane vfxLayer, Node targetNode, String colorHex, boolean isHeavyBash) {
        if (vfxLayer == null || targetNode == null) return;
        var bounds = targetNode.localToScene(targetNode.getBoundsInLocal());
        double hitX = bounds.getMinX() + (bounds.getWidth() * 0.36);
        var center = vfxLayer.sceneToLocal(hitX, bounds.getCenterY());

        int clawCount = isHeavyBash ? 4 : 3;
        javafx.scene.Group clawGroup = new javafx.scene.Group();
        clawGroup.setMouseTransparent(true);

        for (int i = 0; i < clawCount; i++) {
            double idxOffset = (i - (clawCount - 1) / 2.0);
            double offsetX = idxOffset * 18.0;
            double offsetY = idxOffset * -15.0;
            double lengthScale = 1.0 - (Math.abs(idxOffset) * 0.14);
            double halfSpan = (isHeavyBash ? 62.0 : 54.0) * lengthScale;
            double halfWidth = isHeavyBash ? 5.0 : 4.2;

            double cx = center.getX() + offsetX;
            double cy = center.getY() + offsetY;

            // Vinkelrätt offset för bredd på klösmärket
            double perpX = halfWidth * 0.7;
            double perpY = -halfWidth * 0.7;

            // Spetsig, böjd klösklinga (sylvass start & slut)
            javafx.scene.shape.Polygon claw = new javafx.scene.shape.Polygon(
                    cx - halfSpan, cy - halfSpan * 0.85,
                    cx + perpX + 6.0, cy + perpY - 6.0,
                    cx + halfSpan, cy + halfSpan * 0.85,
                    cx - perpX + 6.0, cy - perpY - 6.0
            );
            claw.setFill(Color.web("#dc2626")); // Djup klöröd
            claw.setStroke(Color.web("#fca5a5")); // Ljus röd kant
            claw.setStrokeWidth(1.4);
            claw.setEffect(new DropShadow(10, Color.web("#991b1b")));

            clawGroup.getChildren().add(claw);
        }

        // Rista fram klösmärkena uppifrån-vänster till nedåt-höger med en rörlig clip-rektangel!
        double boxSize = 220.0;
        javafx.scene.shape.Rectangle revealClip = new javafx.scene.shape.Rectangle(
                center.getX() - boxSize / 2.0,
                center.getY() - boxSize / 2.0,
                boxSize,
                0.0
        );
        clawGroup.setClip(revealClip);
        vfxLayer.getChildren().add(clawGroup);

        Timeline slashSwipe = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(revealClip.heightProperty(), 0.0)),
                new KeyFrame(Duration.millis(110), new KeyValue(revealClip.heightProperty(), boxSize, Interpolator.EASE_OUT))
        );

        PauseTransition holdMarks = new PauseTransition(Duration.millis(280));

        FadeTransition fadeMarks = new FadeTransition(Duration.millis(220), clawGroup);
        fadeMarks.setFromValue(1.0);
        fadeMarks.setToValue(0.0);

        SequentialTransition seq = new SequentialTransition(slashSwipe, holdMarks, fadeMarks);
        seq.setOnFinished(_ -> vfxLayer.getChildren().remove(clawGroup));
        seq.play();
    }


    /**
             * Lägger ut ett kontinuerligt spår av partiklar längs hela charge-sträckan!
             */
    private static void spawnContinuousChargeTrail(
            Pane vfxLayer,
            Node heroNode,
            se.william.firstgameturnbasedcard.model.Biome biome,
            double distance,
            double durationMs
    ) {
        if (vfxLayer == null || heroNode == null) return;
        int steps = 6;
        for (int s = 0; s < steps; s++) {
            double delay = (durationMs / steps) * s;
            PauseTransition stepTimer = new PauseTransition(Duration.millis(delay));
            stepTimer.setOnFinished(_ -> spawnBiomeGroundTrail(vfxLayer, heroNode, biome, true));
            stepTimer.play();
        }
    }


    /**
     * Skapar ett markspår av partiklar som anpassar färg och beteende efter arenans Biome!
     */
    public static void spawnBiomeGroundTrail(
            Pane vfxLayer,
            Node actorNode,
            se.william.firstgameturnbasedcard.model.Biome biome,
            boolean movingRight
    ) {
        if (vfxLayer == null || actorNode == null) return;
        var bounds = actorNode.localToScene(actorNode.getBoundsInLocal());
        var footPos = vfxLayer.sceneToLocal(bounds.getCenterX(), bounds.getMaxY() - 12);

        Color primaryColor = switch (biome != null ? biome : se.william.firstgameturnbasedcard.model.Biome.FOREST) {
            case OCEAN -> Color.rgb(125, 211, 252, 0.55);    // Vattenbubblor & havsskum
            case FOREST -> Color.rgb(163, 145, 113, 0.52);   // Skogsjord & mossa
            case FORGE -> Color.rgb(251, 146, 60, 0.72);     // Glödande smedjegnistor
            case TEMPLE, SPACE -> Color.rgb(192, 132, 252, 0.60); // Astralt stjärndamm
            case MOUNTAIN -> Color.rgb(203, 213, 225, 0.50); // Grus & klippdamm
        };

        boolean risesLikeBubbles = (biome == se.william.firstgameturnbasedcard.model.Biome.OCEAN
                || biome == se.william.firstgameturnbasedcard.model.Biome.FORGE);

        for (int i = 0; i < 10; i++) {
            double radius = (biome == se.william.firstgameturnbasedcard.model.Biome.FORGE)
                    ? (2.5 + RAND.nextDouble() * 3.0)
                    : (4.0 + RAND.nextDouble() * 5.5);

            Circle puff = new Circle(radius, primaryColor);
            puff.setLayoutX(footPos.getX() + (RAND.nextDouble() * 34 - 17));
            puff.setLayoutY(footPos.getY() + (RAND.nextDouble() * 10 - 5));
            puff.setMouseTransparent(true);
            vfxLayer.getChildren().add(puff);

            double dir = movingRight ? -1.0 : 1.0;
            TranslateTransition drift = new TranslateTransition(Duration.millis(380 + RAND.nextInt(160)), puff);
            drift.setByX(dir * (30 + RAND.nextDouble() * 45));
            drift.setByY(risesLikeBubbles ? (-22 - RAND.nextDouble() * 24) : (-8 - RAND.nextDouble() * 14));

            ScaleTransition expand = new ScaleTransition(Duration.millis(440), puff);
            expand.setToX(risesLikeBubbles ? 1.35 : 2.0);
            expand.setToY(risesLikeBubbles ? 1.35 : 2.0);

            FadeTransition fade = new FadeTransition(Duration.millis(440), puff);
            fade.setFromValue(0.75);
            fade.setToValue(0.0);

            ParallelTransition anim = new ParallelTransition(drift, expand, fade);
            anim.setOnFinished(_ -> vfxLayer.getChildren().remove(puff));
            anim.play();
        }
    }

    private static javafx.scene.image.ImageView findHeroImageView(Node node) {
        if (node == null) return null;
        if (node instanceof javafx.scene.image.ImageView iv) {
            return iv;
        }
        if (node.getUserData() instanceof javafx.scene.image.ImageView userIv) {
            return userIv;
        }
        if (node instanceof javafx.scene.Parent parent) {
            for (Node child : parent.getChildrenUnmodifiable()) {
                javafx.scene.image.ImageView found = findHeroImageView(child);
                if (found != null) return found;
            }
        }
        return null;
    }



    public static void playLungeAnimation(Node node) {
        if (node == null) return;

        // 1. Laddar upp bakåt
        TranslateTransition windUpX = new TranslateTransition(Duration.millis(110), node);
        windUpX.setFromX(0);
        windUpX.setToX(24);
        windUpX.setInterpolator(Interpolator.EASE_OUT);

        RotateTransition tiltWindUp = new RotateTransition(Duration.millis(110), node);
        tiltWindUp.setFromAngle(0);
        tiltWindUp.setToAngle(6);

        ParallelTransition windUp = new ParallelTransition(windUpX, tiltWindUp);

        // 2. Kastar sig långt fram mot hjälten i en liten båge
        TranslateTransition strikeX = new TranslateTransition(Duration.millis(130), node);
        strikeX.setFromX(24);
        strikeX.setToX(-135);
        strikeX.setInterpolator(Interpolator.EASE_IN);

        Timeline strikeArcY = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(node.translateYProperty(), node.getTranslateY())),
                new KeyFrame(Duration.millis(65), new KeyValue(node.translateYProperty(), node.getTranslateY() - 16, Interpolator.EASE_OUT)),
                new KeyFrame(Duration.millis(130), new KeyValue(node.translateYProperty(), node.getTranslateY(), Interpolator.EASE_IN))
        );

        RotateTransition tiltStrike = new RotateTransition(Duration.millis(130), node);
        tiltStrike.setFromAngle(6);
        tiltStrike.setToAngle(-9);

        ParallelTransition lungePhase = new ParallelTransition(strikeX, strikeArcY, tiltStrike);

        // 3. Återvänder till sin plats
        TranslateTransition recoverX = new TranslateTransition(Duration.millis(210), node);
        recoverX.setFromX(-135);
        recoverX.setToX(0);
        recoverX.setInterpolator(Interpolator.EASE_OUT);

        RotateTransition tiltBack = new RotateTransition(Duration.millis(210), node);
        tiltBack.setFromAngle(-9);
        tiltBack.setToAngle(0);

        ParallelTransition recoverPhase = new ParallelTransition(recoverX, tiltBack);
        new SequentialTransition(windUp, lungePhase, recoverPhase).play();
    }


    public static void playShakeAnimation(Node node) {
        if (node == null) return;

        Timeline tremor = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(node.translateXProperty(), 0)),
                new KeyFrame(Duration.millis(45), new KeyValue(node.translateXProperty(), 8, Interpolator.EASE_OUT)),
                new KeyFrame(Duration.millis(95), new KeyValue(node.translateXProperty(), -7, Interpolator.EASE_BOTH)),
                new KeyFrame(Duration.millis(145), new KeyValue(node.translateXProperty(), 5, Interpolator.EASE_BOTH)),
                new KeyFrame(Duration.millis(195), new KeyValue(node.translateXProperty(), -4, Interpolator.EASE_BOTH)),
                new KeyFrame(Duration.millis(240), new KeyValue(node.translateXProperty(), 2, Interpolator.EASE_BOTH)),
                new KeyFrame(Duration.millis(280), new KeyValue(node.translateXProperty(), 0, Interpolator.EASE_IN))
        );
        tremor.play();
    }

    public static void spawnPlayerCenterText(Pane floatingTextLayer, String text, String colorHex) {
        if (floatingTextLayer == null) return;

        HBox badge = buildFloatingBadge(text, colorHex);
        badge.setUserData("PLAYER_CENTER");

        long existing = floatingTextLayer.getChildren().stream()
                .filter(n -> "PLAYER_CENTER".equals(n.getUserData()))
                .count();

        double w = floatingTextLayer.getWidth() > 10 ? floatingTextLayer.getWidth() : 1580;
        double h = floatingTextLayer.getHeight() > 10 ? floatingTextLayer.getHeight() : 620;

        double estimatedWidth = Math.max(130, text.length() * 9.5 + 48);
        double staggerX = (existing % 2 == 0) ? 0 : 18;

        badge.setLayoutX((w * 0.40) - (estimatedWidth / 2.0) + staggerX);
        badge.setLayoutY((h * 0.46) - (existing * 44));

        floatingTextLayer.getChildren().add(badge);
        animateBadgeFloat(floatingTextLayer, badge);
    }
    public static void spawnComboText(Pane floatingTextLayer, Node targetNode, int blockGained, int dmgDealt) {
        if (floatingTextLayer == null || targetNode == null) return;

        Label blkIcon = new Label("⛨");
        blkIcon.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #7aa2f7;");
        Label blkTxt = new Label("+" + blockGained + " Block");
        blkTxt.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #7aa2f7;");

        Label sep = new Label("|");
        sep.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #94a3b8; -fx-padding: 0 4 0 4;");

        Label dmgIcon = new Label("⚔");
        dmgIcon.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #f7768e;");
        Label dmgTxt = new Label("-" + dmgDealt + " HP");
        dmgTxt.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #f7768e;");

        HBox badge = new HBox(5, blkIcon, blkTxt, sep, dmgIcon, dmgTxt);
        badge.setAlignment(Pos.CENTER);
        badge.setPadding(new Insets(5, 14, 5, 14));
        badge.setStyle(
                "-fx-background-color: rgba(16, 18, 28, 0.94); "
                        + "-fx-border-color: #bb9af7; "
                        + "-fx-border-width: 1.8; "
                        + "-fx-border-radius: 14; "
                        + "-fx-background-radius: 14;"
        );
        badge.setUserData(targetNode);

        long existingForTarget = floatingTextLayer.getChildren().stream()
                .filter(n -> targetNode.equals(n.getUserData()))
                .count();

        double estimatedWidth = 210.0;

        var bounds = targetNode.localToScene(targetNode.getBoundsInLocal());
        double centerX = bounds.getMinX() + (bounds.getWidth() / 2.0) - (estimatedWidth / 2.0);
        double startY = bounds.getMinY() - 34 - (existingForTarget * 38);

        var localPos = floatingTextLayer.sceneToLocal(centerX, startY);
        badge.setLayoutX(Math.max(12, localPos.getX()));
        badge.setLayoutY(Math.max(12, localPos.getY()));

        floatingTextLayer.getChildren().add(badge);
        animateBadgeFloat(floatingTextLayer, badge);
    }

    public static void spawnFloatingText(Pane floatingTextLayer, Node targetNode, String text, String colorHex) {
        if (floatingTextLayer == null || targetNode == null) return;

        HBox badge = buildFloatingBadge(text, colorHex);
        badge.setUserData(targetNode);

        long existingForTarget = floatingTextLayer.getChildren().stream()
                .filter(n -> targetNode.equals(n.getUserData()))
                .count();

        double estimatedWidth = Math.max(115, text.length() * 9.5 + 44);

        // Ren vertikal stapel centrerad rakt ovanför karaktären/HP-baren (ingen horisontell spridning)
        var bounds = targetNode.localToScene(targetNode.getBoundsInLocal());
        double centerX = bounds.getMinX() + (bounds.getWidth() / 2.0) - (estimatedWidth / 2.0);
        double startY = bounds.getMinY() - 34 - (existingForTarget * 38);

        var localPos = floatingTextLayer.sceneToLocal(centerX, startY);
        badge.setLayoutX(Math.max(12, localPos.getX()));
        badge.setLayoutY(Math.max(12, localPos.getY()));

        floatingTextLayer.getChildren().add(badge);
        animateBadgeFloat(floatingTextLayer, badge);
    }

    /**
     * Placerar block- och skadenummer i en prydlig vertikal stapel strax framför hjälten,
     * precis ovanför skölden (bounds.getMaxX() - 12).
     */
    public static void spawnHeroShieldZoneText(Pane floatingTextLayer, Node heroNode, String text, String colorHex) {
        if (floatingTextLayer == null || heroNode == null) return;

        HBox badge = buildFloatingBadge(text, colorHex);
        String zoneKey = "HERO_SHIELD_ZONE";
        badge.setUserData(zoneKey);

        long existingInZone = floatingTextLayer.getChildren().stream()
                .filter(n -> zoneKey.equals(n.getUserData()))
                .count();

        double estimatedWidth = Math.max(115, text.length() * 9.5 + 44);

        var bounds = heroNode.localToScene(heroNode.getBoundsInLocal());
        double shieldCenterX = bounds.getMaxX() - 12.0; // Samma X som skölden i playHeroBlockAnimation
        double shieldTopY = bounds.getCenterY() - 78.0 - (existingInZone * 38.0); // Precis ovanför skölden

        var localPos = floatingTextLayer.sceneToLocal(shieldCenterX - (estimatedWidth / 2.0), shieldTopY);
        badge.setLayoutX(Math.max(12, localPos.getX()));
        badge.setLayoutY(Math.max(12, localPos.getY()));

        floatingTextLayer.getChildren().add(badge);
        animateBadgeFloat(floatingTextLayer, badge);
    }

    private static HBox buildFloatingBadge(String text, String colorHex) {
        String lower = text.toLowerCase();
        String glyph = "✦";
        if (lower.contains("hp")) glyph = "⚔";
        else if (lower.contains("block")) glyph = "⛨";
        else if (lower.contains("poison")) glyph = "☠";
        else if (lower.contains("dodge")) glyph = "»";
        else if (lower.contains("resist")) glyph = "🛡";
        else if (lower.contains("energy")) glyph = "⚡";
        else if (lower.contains("armor")) glyph = "◈";
        else if (lower.contains("card")) glyph = "🃏";

        Label iconLbl = new Label(glyph);
        iconLbl.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: " + colorHex + ";");
        Label textLbl = new Label(text);
        textLbl.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #f8fafc;");
        HBox badge = new HBox(6, iconLbl, textLbl);
        badge.setAlignment(Pos.CENTER);
        badge.setPadding(new Insets(5, 13, 5, 11));
        badge.setStyle(
                "-fx-background-color: rgba(16, 18, 28, 0.94); "
                        + "-fx-border-color: " + colorHex + "; "
                        + "-fx-border-width: 1.8; "
                        + "-fx-border-radius: 14; "
                        + "-fx-background-radius: 14;"
        );
        badge.setEffect(new DropShadow(8, Color.color(0, 0, 0, 0.75)));
        return badge;
    }

    private static void animateBadgeFloat(Pane floatingTextLayer, HBox badge) {
        badge.setScaleX(0.75);
        badge.setScaleY(0.75);

        // Poppar in lite över 100% för tydligare läsbarhet vid träff
        ScaleTransition popOver = new ScaleTransition(Duration.millis(95), badge);
        popOver.setToX(1.12);
        popOver.setToY(1.12);
        popOver.setInterpolator(Interpolator.EASE_OUT);

        ScaleTransition settle = new ScaleTransition(Duration.millis(90), badge);
        settle.setToX(1.0);
        settle.setToY(1.0);
        settle.setInterpolator(Interpolator.EASE_IN);

        SequentialTransition popIn = new SequentialTransition(popOver, settle);

        // Glider sakta uppåt under 3.2 sekunder
        TranslateTransition floatUp = new TranslateTransition(Duration.millis(3200), badge);
        floatUp.setByY(-46);
        floatUp.setInterpolator(Interpolator.EASE_OUT);

        // Ligger helt tydlig i 2.3s så du hinner läsa exakta skadan innan den fadar
        PauseTransition holdVisible = new PauseTransition(Duration.millis(2300));
        FadeTransition fade = new FadeTransition(Duration.millis(900), badge);
        fade.setFromValue(1.0);
        fade.setToValue(0.0);

        ParallelTransition anim = new ParallelTransition(popIn, floatUp, new SequentialTransition(holdVisible, fade));
        anim.setOnFinished(_ -> floatingTextLayer.getChildren().remove(badge));
        anim.play();
    }
}