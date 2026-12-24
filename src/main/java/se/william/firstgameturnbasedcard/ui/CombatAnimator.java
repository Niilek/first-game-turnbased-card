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

    public static void startIdleAnimation(Node spriteNode, boolean isFloating) {
        if (spriteNode == null) return;

        // Använd ett stabilt frö per nod-position eller konstant så att rytmen bevaras vid omritning
        long now = System.currentTimeMillis();

        // 1. Mjuk andning (fast period på 1800 ms)
        double breathPeriod = 1800.0;
        ScaleTransition breathe = new ScaleTransition(Duration.millis(breathPeriod), spriteNode);
        breathe.setFromY(1.0);
        breathe.setToY(1.028);
        breathe.setFromX(1.0);
        breathe.setToX(0.990);
        breathe.setInterpolator(Interpolator.EASE_BOTH);
        breathe.setAutoReverse(true);
        breathe.setCycleCount(Animation.INDEFINITE);
        breathe.play();
        breathe.jumpTo(Duration.millis(now % (breathPeriod * 2)));

        // 2. Lätt sidledsgung (fast period på 2400 ms)
        double swayX = isFloating ? 4.5 : 2.2;
        double swayPeriod = 2400.0;
        TranslateTransition sway = new TranslateTransition(Duration.millis(swayPeriod), spriteNode);
        sway.setFromX(-swayX);
        sway.setToX(swayX);
        sway.setInterpolator(Interpolator.EASE_BOTH);
        sway.setAutoReverse(true);
        sway.setCycleCount(Animation.INDEFINITE);
        sway.play();
        sway.jumpTo(Duration.millis(now % (swayPeriod * 2)));

        // 3. Svävande upp/ner-rörelse (fast period på 2050 ms)
        TranslateTransition hover = null;
        if (isFloating) {
            double hoverPeriod = 2050.0;
            hover = new TranslateTransition(Duration.millis(hoverPeriod), spriteNode);
            hover.setFromY(-5.5);
            hover.setToY(5.5);
            hover.setInterpolator(Interpolator.EASE_BOTH);
            hover.setAutoReverse(true);
            hover.setCycleCount(Animation.INDEFINITE);
            hover.play();
            hover.jumpTo(Duration.millis(now % (hoverPeriod * 2)));
        }

        final TranslateTransition finalHover = hover;
        spriteNode.sceneProperty().addListener((_, _, newScene) -> {
            if (newScene == null) {
                breathe.stop();
                sway.stop();
                if (finalHover != null) finalHover.stop();
            }
        });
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

    public static void playShakeAnimation(Node node) {
        if (node == null) return;

        TranslateTransition shake = new TranslateTransition(Duration.millis(52), node);
        shake.setFromX(0);
        shake.setByX(11);
        shake.setCycleCount(4);
        shake.setAutoReverse(true);

        // Squash & stretch: trycks ihop kort och fjädrar tillbaka till normal storlek
        ScaleTransition squash = new ScaleTransition(Duration.millis(65), node);
        squash.setToX(1.08);
        squash.setToY(0.90);
        squash.setInterpolator(Interpolator.EASE_OUT);

        ScaleTransition rebound = new ScaleTransition(Duration.millis(115), node);
        rebound.setToX(1.0);
        rebound.setToY(1.0);
        rebound.setInterpolator(Interpolator.EASE_IN);

        SequentialTransition squashStretch = new SequentialTransition(squash, rebound);

        Effect originalEffect = node.getEffect();
        ColorAdjust hitFlash = new ColorAdjust();
        hitFlash.setHue(-0.06);
        hitFlash.setSaturation(0.50);
        hitFlash.setBrightness(0.32);
        if (originalEffect != null) {
            hitFlash.setInput(originalEffect);
        }
        node.setEffect(hitFlash);

        PauseTransition flashTimer = new PauseTransition(Duration.millis(180));
        flashTimer.setOnFinished(_ -> node.setEffect(originalEffect));

        new ParallelTransition(shake, squashStretch, flashTimer).play();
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
        double staggerX = (existingForTarget % 2 == 0) ? 0 : 16;

        var bounds = targetNode.localToScene(targetNode.getBoundsInLocal());
        double centerX = bounds.getMinX() + (bounds.getWidth() / 2.0) - (estimatedWidth / 2.0) + staggerX;
        double startY = bounds.getMinY() - 28 - (existingForTarget * 42);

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
        double staggerX = (existingForTarget == 0) ? 0 : ((existingForTarget % 2 == 1) ? -22 : 22);

        var bounds = targetNode.localToScene(targetNode.getBoundsInLocal());
        double centerX = bounds.getMinX() + (bounds.getWidth() / 2.0) - (estimatedWidth / 2.0) + staggerX;
        double startY = bounds.getMinY() - 28 - (existingForTarget * 42);

        var localPos = floatingTextLayer.sceneToLocal(centerX, startY);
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