package se.william.firstgameturnbasedcard.ui;

import javafx.scene.control.Button;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;

import java.io.InputStream;

public class UIUtils {
    public static Button createStyledButton(String label, String accentHex) {
        Button b = new Button(label);
        String baseCss = "-fx-background-color: #1f2335; -fx-text-fill: " + accentHex + "; -fx-border-color: " + accentHex + "; -fx-border-width: 2; -fx-border-radius: 10; -fx-background-radius: 10; -fx-font-weight: bold; -fx-font-size: 13px; -fx-padding: 9 16; -fx-cursor: hand;";
        b.setStyle(baseCss);
        b.setEffect(new DropShadow(8, Color.web(accentHex, 0.4)));
        b.setOnMouseEntered(ev -> b.setStyle(baseCss.replace("#1f2335", "#292e42")));
        b.setOnMouseExited(ev -> b.setStyle(baseCss));
        return b;
    }
    public static String getActBackgroundStyle(int act) {
        return switch (act) {
            case 1 -> "-fx-background-color: linear-gradient(to bottom, #0f2027, #203a43, #16161e);";
            case 2 -> "-fx-background-color: linear-gradient(to bottom, #132a13, #1b3a2b, #16161e);";
            case 3 -> "-fx-background-color: linear-gradient(to bottom, #2b2d42, #3d405b, #16161e);";
            default -> "-fx-background-color: linear-gradient(to bottom, #0b091a, #1d1135, #16161e);";
        };
    }
    public static ImageView loadImageView(String resourcePath, double width, double height) {
        try {
            InputStream is = UIUtils.class.getResourceAsStream(resourcePath);
            if (is != null) {
                ImageView iv = new ImageView(new Image(is));
                if (width > 0) iv.setFitWidth(width);
                if (height > 0) iv.setFitHeight(height);
                iv.setPreserveRatio(true);
                return iv;
            }
        } catch (Exception ignored) {
        }
        return null;
    }
    public static StackPane createHpBar(int current, int max, String barColor, double width) {
        StackPane stack = new StackPane();
        stack.setPrefHeight(19);
        stack.setMaxWidth(width);

        javafx.scene.control.ProgressBar pb = new javafx.scene.control.ProgressBar(Math.max(0, Math.min(1.0, (double) current / Math.max(1, max))));
        pb.setPrefWidth(width);
        pb.setPrefHeight(19);
        pb.setStyle("-fx-accent: " + barColor + "; -fx-control-inner-background: #16161e;");

        javafx.scene.control.Label txt = new javafx.scene.control.Label(current + " / " + max + " HP");
        txt.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: white;");
        txt.setEffect(new DropShadow(4, Color.BLACK));

        stack.getChildren().addAll(pb, txt);
        return stack;
    }

    public static javafx.scene.control.Label createDefenseBadge(String text, String colorHex) {
        javafx.scene.control.Label l = new javafx.scene.control.Label(text);
        l.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + colorHex + "; -fx-background-color: #16161e; -fx-padding: 4 9; -fx-background-radius: 6;");
        return l;
    }

    public static javafx.scene.control.Label createStatLabel(String text, String colorHex) {
        javafx.scene.control.Label l = new javafx.scene.control.Label(text);
        l.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: " + colorHex + ";");
        return l;
    }

    public static javafx.scene.layout.HBox createCoinBadge(int credits) {
        javafx.scene.shape.Circle coinIcon = new javafx.scene.shape.Circle(8, Color.web("#e0af68"));
        coinIcon.setStroke(Color.web("#ff9e64"));
        coinIcon.setStrokeWidth(2);

        javafx.scene.control.Label amountLbl = new javafx.scene.control.Label(String.valueOf(credits));
        amountLbl.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #e0af68;");

        javafx.scene.layout.HBox badge = new javafx.scene.layout.HBox(8, coinIcon, amountLbl);
        badge.setAlignment(javafx.geometry.Pos.CENTER);
        badge.setStyle("-fx-background-color: #1f2335; -fx-border-color: #e0af68; -fx-border-width: 1.5; -fx-border-radius: 12; -fx-background-radius: 12; -fx-padding: 5 14;");
        return badge;
    }

    public static Button createCosmicButton(String text, String topColor, String bottomColor, String borderColor) {
        Button btn = new Button(text);
        String normalStyle = "-fx-background-color: linear-gradient(to bottom, " + topColor + ", " + bottomColor + "); "
                + "-fx-text-fill: #f8fafc; -fx-font-size: 13px; -fx-font-weight: bold; "
                + "-fx-padding: 9 16; -fx-background-radius: 10; "
                + "-fx-border-color: " + borderColor + "; -fx-border-width: 1.5; -fx-border-radius: 10; -fx-cursor: hand;";
        String hoverStyle = "-fx-background-color: linear-gradient(to bottom, " + borderColor + ", " + topColor + "); "
                + "-fx-text-fill: #ffffff; -fx-font-size: 13px; -fx-font-weight: bold; "
                + "-fx-padding: 9 16; -fx-background-radius: 10; "
                + "-fx-border-color: #fde047; -fx-border-width: 2; -fx-border-radius: 10; -fx-cursor: hand;";

        btn.setStyle(normalStyle);
        btn.setEffect(new javafx.scene.effect.DropShadow(8, javafx.scene.paint.Color.color(0, 0, 0, 0.6)));
        btn.setOnMouseEntered(e -> {
            btn.setStyle(hoverStyle);
            btn.setScaleX(1.03);
            btn.setScaleY(1.03);
        });
        btn.setOnMouseExited(e -> {
            btn.setStyle(normalStyle);
            btn.setScaleX(1.0);
            btn.setScaleY(1.0);
        });
        return btn;
    }



}

