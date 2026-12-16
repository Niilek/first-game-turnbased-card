package se.william.firstgameturnbasedcard.ui;

import javafx.scene.control.Button;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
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

}

