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
import java.util.Random;

public class CombatAnimator {

    private static final Random RAND = new Random();

    /**
     * Startar en subtil, evig andningsanimation (scaleY 1.0 -> 1.025)
     * samt mjuk svävning/guppning (+/- 5 px) för simmande eller flygande varelser.
     */
    public static void startIdleAnimation(Node spriteNode, boolean isFloating) {
        if (spriteNode == null) return;

        // Slumpmässig fördröjning och liten tidsvariation så att flera fiender inte andas helt i takt
        double delayMs = RAND.nextInt(700);
        double breathDurationMs = 1550 + RAND.nextInt(450);

        ScaleTransition breathe = new ScaleTransition(Duration.millis(breathDurationMs), spriteNode);
        breathe.setFromY(1.0);
        breathe.setToY(1.025);
        breathe.setFromX(1.0);
        breathe.setToX(0.992); // Subtil volymkompensation när karaktären sträcker på sig
        breathe.setInterpolator(Interpolator.EASE_BOTH);
        breathe.setAutoReverse(true);
        breathe.setCycleCount(Animation.INDEFINITE);
        breathe.setDelay(Duration.millis(delayMs));
        breathe.play();

        if (isFloating) {
            TranslateTransition hover = new TranslateTransition(Duration.millis(1850 + RAND.nextInt(400)), spriteNode);
            hover.setFromY(-5.0);
            hover.setToY(5.0);
            hover.setInterpolator(Interpolator.EASE_BOTH);
            hover.setAutoReverse(true);
            hover.setCycleCount(Animation.INDEFINITE);
            hover.setDelay(Duration.millis(delayMs));
            hover.play();
        }
    }

    // Hjältens utfall åt höger vid attack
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

    // Fiendens utfall åt vänster (liten uppladdning + snabbt hugg)
    public static void playLungeAnimation(Node node) {
        if (node == null) return;

        TranslateTransition windUp = new TranslateTransition(Duration.millis(90), node);
        windUp.setFromX(0);
        windUp.setToX(16);

        TranslateTransition strike = new TranslateTransition(Duration.millis(115), node);
        strike.setFromX(16);
        strike.setToX(-48);

        RotateTransition tiltStrike = new RotateTransition(Duration.millis(115), node);
        tiltStrike.setFromAngle(0);
        tiltStrike.setToAngle(-6);

        TranslateTransition recover = new TranslateTransition(Duration.millis(165), node);
        recover.setFromX(-48);
        recover.setToX(0);

        RotateTransition tiltBack = new RotateTransition(Duration.millis(165), node);
        tiltBack.setFromAngle(-6);
        tiltBack.setToAngle(0);

        ParallelTransition lungePhase = new ParallelTransition(strike, tiltStrike);
        ParallelTransition recoverPhase = new ParallelTransition(recover, tiltBack);
        new SequentialTransition(windUp, lungePhase, recoverPhase).play();
    }

    // Träff-skakning + kort röd/ljus träffblixt som bevarar befintlig glöd efteråt
    public static void playShakeAnimation(Node node) {
        if (node == null) return;

        TranslateTransition shake = new TranslateTransition(Duration.millis(55), node);
        shake.setFromX(0);
        shake.setByX(12);
        shake.setCycleCount(4);
        shake.setAutoReverse(true);

        Effect originalEffect = node.getEffect();
        ColorAdjust hitFlash = new ColorAdjust();
        hitFlash.setHue(-0.06);
        hitFlash.setSaturation(0.50);
        hitFlash.setBrightness(0.32);
        if (originalEffect != null) {
            hitFlash.setInput(originalEffect);
        }
        node.setEffect(hitFlash);

        PauseTransition flashTimer = new PauseTransition(Duration.millis(175));
        flashTimer.setOnFinished(e -> node.setEffect(originalEffect));

        new ParallelTransition(shake, flashTimer).play();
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
                "-fx-background-color: rgba(16, 18, 28, 0.95); "
                        + "-fx-border-color: #bb9af7; "
                        + "-fx-border-width: 1.8; "
                        + "-fx-border-radius: 14; "
                        + "-fx-background-radius: 14;"
        );
        badge.setEffect(new DropShadow(12, Color.color(0, 0, 0, 0.85)));
        badge.setUserData(targetNode);

        long existingForTarget = floatingTextLayer.getChildren().stream()
                .filter(n -> targetNode.equals(n.getUserData()))
                .count();

        badge.applyCss();
        badge.layout();
        double badgeWidth = Math.max(150, badge.prefWidth(-1));

        var bounds = targetNode.localToScene(targetNode.getBoundsInLocal());
        double centerX = bounds.getMinX() + (bounds.getWidth() / 2.0) - (badgeWidth / 2.0);
        double startY = bounds.getMinY() - 28 - (existingForTarget * 38);

        var localPos = floatingTextLayer.sceneToLocal(centerX, startY);
        badge.setLayoutX(Math.max(12, localPos.getX()));
        badge.setLayoutY(Math.max(12, localPos.getY()));

        floatingTextLayer.getChildren().add(badge);

        badge.setScaleX(0.75);
        badge.setScaleY(0.75);
        ScaleTransition popIn = new ScaleTransition(Duration.millis(140), badge);
        popIn.setToX(1.0);
        popIn.setToY(1.0);

        TranslateTransition floatUp = new TranslateTransition(Duration.millis(1700), badge);
        floatUp.setByY(-46);

        PauseTransition holdVisible = new PauseTransition(Duration.millis(950));
        FadeTransition fade = new FadeTransition(Duration.millis(750), badge);
        fade.setFromValue(1.0);
        fade.setToValue(0.0);

        ParallelTransition anim = new ParallelTransition(popIn, floatUp, new SequentialTransition(holdVisible, fade));
        anim.setOnFinished(e -> floatingTextLayer.getChildren().remove(badge));
        anim.play();
    }

    public static void spawnFloatingText(Pane floatingTextLayer, Node targetNode, String text, String colorHex) {
        if (floatingTextLayer == null || targetNode == null) return;

        String lower = text.toLowerCase();
        String glyph = "✦";
        if (lower.contains("hp")) glyph = "⚔";
        else if (lower.contains("block")) glyph = "⛨";
        else if (lower.contains("poison")) glyph = "☠";
        else if (lower.contains("dodge")) glyph = "»";
        else if (lower.contains("resist")) glyph = "🛡";
        else if (lower.contains("energy")) glyph = "⚡";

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
        badge.setEffect(new DropShadow(12, Color.color(0, 0, 0, 0.85)));
        badge.setUserData(targetNode);
        long existingForTarget = floatingTextLayer.getChildren().stream()
                .filter(n -> targetNode.equals(n.getUserData()))
                .count();
        badge.applyCss();
        badge.layout();
        double badgeWidth = Math.max(110, badge.prefWidth(-1));
        var bounds = targetNode.localToScene(targetNode.getBoundsInLocal());
        double centerX = bounds.getMinX() + (bounds.getWidth() / 2.0) - (badgeWidth / 2.0);
        double startY = bounds.getMinY() - 28 - (existingForTarget * 38);
        var localPos = floatingTextLayer.sceneToLocal(centerX, startY);
        badge.setLayoutX(Math.max(12, localPos.getX()));
        badge.setLayoutY(Math.max(12, localPos.getY()));
        floatingTextLayer.getChildren().add(badge);
        badge.setScaleX(0.75);
        badge.setScaleY(0.75);
        ScaleTransition popIn = new ScaleTransition(Duration.millis(140), badge);
        popIn.setToX(1.0);
        popIn.setToY(1.0);
        TranslateTransition floatUp = new TranslateTransition(Duration.millis(1700), badge);
        floatUp.setByY(-46);
        PauseTransition holdVisible = new PauseTransition(Duration.millis(950));
        FadeTransition fade = new FadeTransition(Duration.millis(750), badge);
        fade.setFromValue(1.0);
        fade.setToValue(0.0);
        SequentialTransition fadeSequence = new SequentialTransition(holdVisible, fade);
        ParallelTransition anim = new ParallelTransition(popIn, floatUp, fadeSequence);
        anim.setOnFinished(e -> floatingTextLayer.getChildren().remove(badge));
        anim.play();
    }
    // Spelar upp kortet: flyger till mitten (Block/Utility) eller mot fienden (Attack/Combo) och visar rullen
    public static void playCardCastAnimation(Pane floatingTextLayer, se.william.firstgameturnbasedcard.model.CardType card,
                                             Double startSceneX, Double startSceneY,
                                             Double targetSceneX, Double targetSceneY,
                                             String resultText, String resultColorHex,
                                             Runnable onImpact) {
        if (floatingTextLayer == null || card == null) return;
        floatingTextLayer.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        double w = floatingTextLayer.getWidth();
        double h = floatingTextLayer.getHeight();
        if (w <= 10 || h <= 10) return;
        CardView flyingCard = new CardView(card, true);
        flyingCard.setMouseTransparent(true);
        flyingCard.applyCss();
        flyingCard.layout();
        double startX = (w / 2.0) - 66;
        double startY = h - 40;
        if (startSceneX != null && startSceneY != null) {
            var localStart = floatingTextLayer.sceneToLocal(startSceneX, startSceneY);
            startX = localStart.getX() - 66;
            startY = localStart.getY() - 92;
        }
        double endX = (w / 2.0) - 66;
        double endY = (h / 2.0) - 92;
        boolean isOffensive = (card.getCategory() == se.william.firstgameturnbasedcard.model.CardType.CardCategory.ATTACK
                || card.getCategory() == se.william.firstgameturnbasedcard.model.CardType.CardCategory.COMBO
                || card.getCategory() == se.william.firstgameturnbasedcard.model.CardType.CardCategory.POISON
                || card.getCategory() == se.william.firstgameturnbasedcard.model.CardType.CardCategory.UTILITY_TARGET);
        if (isOffensive && targetSceneX != null && targetSceneY != null) {
            var localTarget = floatingTextLayer.sceneToLocal(targetSceneX, targetSceneY);
            endX = localTarget.getX() - 66;
            endY = localTarget.getY() - 92;
        }
        flyingCard.setLayoutX(startX);
        flyingCard.setLayoutY(startY);
        floatingTextLayer.getChildren().add(flyingCard);
        TranslateTransition liftUp = new TranslateTransition(Duration.millis(180), flyingCard);
        liftUp.setToX(0);
        liftUp.setToY(-75);
        ScaleTransition grow = new ScaleTransition(Duration.millis(180), flyingCard);
        grow.setToX(1.15);
        grow.setToY(1.15);
        ParallelTransition phase1Lift = new ParallelTransition(liftUp, grow);
        TranslateTransition throwToTarget = new TranslateTransition(Duration.millis(320), flyingCard);
        throwToTarget.setToX(endX - startX);
        throwToTarget.setToY(endY - startY);
        ScaleTransition shrink = new ScaleTransition(Duration.millis(320), flyingCard);
        shrink.setToX(0.5);
        shrink.setToY(0.5);
        FadeTransition fadeOut = new FadeTransition(Duration.millis(320), flyingCard);
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.0);
        ParallelTransition phase2Cast = new ParallelTransition(throwToTarget, shrink, fadeOut);
        final double exactCenterX = w / 2.0;
        final double exactCenterY = (h / 2.0) - 20;
        phase2Cast.setOnFinished(e -> {
            floatingTextLayer.getChildren().remove(flyingCard);
            if (!isOffensive && resultText != null && !resultText.isEmpty()) {
                spawnDirectBadge(floatingTextLayer, exactCenterX, exactCenterY, resultText, resultColorHex);
            }
            if (onImpact != null) {
                onImpact.run();
            }
        });
        new SequentialTransition(phase1Lift, phase2Cast).play();
    }
    private static void spawnDirectBadge(Pane layer, double centerX, double centerY, String text, String colorHex) {
        String lower = text.toLowerCase();
        String glyph = "✦";
        if (lower.contains("block")) glyph = "⛨";
        else if (lower.contains("energy")) glyph = "⚡";
        else if (lower.contains("card")) glyph = "🃏";
        Label iconLbl = new Label(glyph);
        iconLbl.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: " + colorHex + ";");
        Label textLbl = new Label(text);
        textLbl.setStyle("-fx-font-size: 17px; -fx-font-weight: bold; -fx-text-fill: #f8fafc;");
        HBox badge = new HBox(7, iconLbl, textLbl);
        badge.setAlignment(Pos.CENTER);
        badge.setPadding(new Insets(6, 15, 6, 13));
        badge.setStyle("-fx-background-color: rgba(16, 18, 28, 0.95); -fx-border-color: " + colorHex + "; "
                + "-fx-border-width: 2; -fx-border-radius: 14; -fx-background-radius: 14;");
        badge.setEffect(new DropShadow(12, Color.color(0, 0, 0, 0.85)));
        badge.applyCss();
        badge.layout();
        double w = Math.max(120, badge.prefWidth(-1));
        badge.setLayoutX(centerX - (w / 2.0));
        badge.setLayoutY(centerY);
        layer.getChildren().add(badge);
        TranslateTransition floatUp = new TranslateTransition(Duration.millis(1400), badge);
        floatUp.setByY(-45);
        PauseTransition hold = new PauseTransition(Duration.millis(750));
        FadeTransition fade = new FadeTransition(Duration.millis(650), badge);
        fade.setFromValue(1.0);
        fade.setToValue(0.0);
        ParallelTransition anim = new ParallelTransition(floatUp, new SequentialTransition(hold, fade));
        anim.setOnFinished(e -> layer.getChildren().remove(badge));
        anim.play();
    }
}