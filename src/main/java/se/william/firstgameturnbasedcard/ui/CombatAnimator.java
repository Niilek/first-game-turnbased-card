package se.william.firstgameturnbasedcard.ui;

import javafx.animation.FadeTransition;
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

public class CombatAnimator {

    // Hjältens utfall åt höger vid attack
    public static void playHeroLungeAnimation(Node heroNode) {
        if (heroNode == null) return;

        TranslateTransition forward = new TranslateTransition(Duration.millis(110), heroNode);
        forward.setFromX(0);
        forward.setToX(42);

        RotateTransition tiltForward = new RotateTransition(Duration.millis(110), heroNode);
        tiltForward.setFromAngle(0);
        tiltForward.setToAngle(6);

        TranslateTransition back = new TranslateTransition(Duration.millis(160), heroNode);
        back.setFromX(42);
        back.setToX(0);

        RotateTransition tiltBack = new RotateTransition(Duration.millis(160), heroNode);
        tiltBack.setFromAngle(6);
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
        windUp.setToX(14);

        TranslateTransition strike = new TranslateTransition(Duration.millis(115), node);
        strike.setFromX(14);
        strike.setToX(-44);

        RotateTransition tiltStrike = new RotateTransition(Duration.millis(115), node);
        tiltStrike.setFromAngle(0);
        tiltStrike.setToAngle(-7);

        TranslateTransition recover = new TranslateTransition(Duration.millis(165), node);
        recover.setFromX(-44);
        recover.setToX(0);

        RotateTransition tiltBack = new RotateTransition(Duration.millis(165), node);
        tiltBack.setFromAngle(-7);
        tiltBack.setToAngle(0);

        ParallelTransition lungePhase = new ParallelTransition(strike, tiltStrike);
        ParallelTransition recoverPhase = new ParallelTransition(recover, tiltBack);
        new SequentialTransition(windUp, lungePhase, recoverPhase).play();
    }

    // Träff-skakning + kort röd träffblixt
    public static void playShakeAnimation(Node node) {
        if (node == null) return;

        TranslateTransition shake = new TranslateTransition(Duration.millis(55), node);
        shake.setFromX(0);
        shake.setByX(12);
        shake.setCycleCount(4);
        shake.setAutoReverse(true);

        Effect originalEffect = node.getEffect();
        ColorAdjust hitFlash = new ColorAdjust();
        hitFlash.setHue(-0.08);
        hitFlash.setSaturation(0.55);
        hitFlash.setBrightness(0.22);
        node.setEffect(hitFlash);

        PauseTransition flashTimer = new PauseTransition(Duration.millis(170));
        flashTimer.setOnFinished(e -> node.setEffect(originalEffect));

        new ParallelTransition(shake, flashTimer).play();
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
}
