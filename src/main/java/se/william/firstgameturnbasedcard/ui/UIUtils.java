package se.william.firstgameturnbasedcard.ui;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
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
                iv.setSmooth(true);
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

    public static Label createDefenseBadge(String text, String colorHex) {
        Label l = new Label(text);
        l.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + colorHex + "; -fx-background-color: #16161e; -fx-padding: 4 9; -fx-background-radius: 6;");
        return l;
    }

    public static HBox createIconBadge(String iconPath, String fallbackSymbol, String text, String colorHex) {
        HBox badge = new HBox(6);
        badge.setAlignment(Pos.CENTER);
        badge.setStyle("-fx-background-color: rgba(22, 22, 30, 0.92); -fx-padding: 5 10; -fx-background-radius: 8; -fx-border-color: " + colorHex + "66; -fx-border-width: 1.5; -fx-border-radius: 8;");

        ImageView icon = loadImageView(iconPath, 22, 22);
        if (icon != null) {
            badge.getChildren().add(icon);
        } else {
            Label fallback = new Label(fallbackSymbol);
            fallback.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: " + colorHex + ";");
            badge.getChildren().add(fallback);
        }

        Label valLbl = new Label(text);
        valLbl.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + colorHex + ";");
        badge.getChildren().add(valLbl);

        // Automatisk Tooltip baserat på vilken ikon det är
        String tipText = getTooltipForIcon(iconPath);
        if (!tipText.isEmpty()) {
            javafx.scene.control.Tooltip tip = new javafx.scene.control.Tooltip(tipText);
            tip.setShowDelay(javafx.util.Duration.millis(150));
            tip.setStyle("-fx-font-size: 12px; -fx-background-color: #16161e; -fx-text-fill: #f8fafc; -fx-border-color: " + colorHex + "; -fx-border-width: 1;");
            javafx.scene.control.Tooltip.install(badge, tip);
        }

        return badge;
    }

    public static HBox createCompactIconBadge(String iconPath, String fallbackSymbol, String text, String colorHex) {
        HBox badge = new HBox(4);
        badge.setAlignment(Pos.CENTER);
        badge.setMinWidth(javafx.scene.layout.Region.USE_PREF_SIZE);
        badge.setStyle("-fx-background-color: rgba(16, 18, 28, 0.90); -fx-padding: 2 6; -fx-background-radius: 6; -fx-border-color: " + colorHex + "66; -fx-border-width: 1; -fx-border-radius: 6;");

        ImageView icon = loadImageView(iconPath, 15, 15);
        if (icon != null) {
            badge.getChildren().add(icon);
        } else {
            Label fallback = new Label(fallbackSymbol);
            fallback.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: " + colorHex + ";");
            badge.getChildren().add(fallback);
        }

        Label valLbl = new Label(text);
        valLbl.setStyle("-fx-font-size: 11.5px; -fx-font-weight: bold; -fx-text-fill: " + colorHex + ";");
        badge.getChildren().add(valLbl);

        String tipText = getTooltipForIcon(iconPath);
        if (!tipText.isEmpty()) {
            javafx.scene.control.Tooltip tip = new javafx.scene.control.Tooltip(tipText);
            tip.setShowDelay(javafx.util.Duration.millis(150));
            tip.setStyle("-fx-font-size: 12px; -fx-background-color: #16161e; -fx-text-fill: #f8fafc; -fx-border-color: " + colorHex + "; -fx-border-width: 1;");
            javafx.scene.control.Tooltip.install(badge, tip);
        }

        return badge;
    }

    private static String getTooltipForIcon(String iconPath) {
        if (iconPath == null) return "";
        if (iconPath.contains("dodge")) return "Dodge: Chance to completely evade incoming attacks.";
        if (iconPath.contains("armor")) return "Armor: Permanently reduces incoming damage each hit.";
        if (iconPath.contains("block")) return "Block: Absorbs incoming damage. Resets at start of turn.";
        if (iconPath.contains("poison_res")) return "Poison Resistance: Chance to resist Poison stacks.";
        if (iconPath.contains("poison")) return "Poison: Deals damage at start of turn, ignoring Block & Armor.";
        if (iconPath.contains("attack")) return "Attack: Incoming damage this turn.";
        return "";
    }


    public static Label createStatLabel(String text, String colorHex) {
        Label l = new Label(text);
        l.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: " + colorHex + ";");
        return l;
    }

    public static HBox createCoinBadge(int credits) {
        javafx.scene.shape.Circle coinIcon = new javafx.scene.shape.Circle(8, Color.web("#e0af68"));
        coinIcon.setStroke(Color.web("#ff9e64"));
        coinIcon.setStrokeWidth(2);

        Label amountLbl = new Label(String.valueOf(credits));
        amountLbl.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #e0af68;");

        HBox badge = new HBox(8, coinIcon, amountLbl);
        badge.setAlignment(Pos.CENTER);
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
        btn.setEffect(new DropShadow(8, Color.color(0, 0, 0, 0.6)));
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

    public static Button createCosmicButton(String text, String iconPath, String topColor, String bottomColor, String borderColor) {
        Button btn = createCosmicButton(text, topColor, bottomColor, borderColor);
        if (iconPath != null) {
            ImageView icon = loadImageView(iconPath, 18, 18);
            if (icon != null) {
                btn.setGraphic(icon);
                btn.setGraphicTextGap(8);
            }
        }
        return btn;
    }

    public static String getBackgroundImageStyle(String resourcePath, int fallbackAct) {
        try {
            java.net.URL url = UIUtils.class.getResource(resourcePath);
            if (url != null) {
                return "-fx-background-image: url('" + url.toExternalForm() + "'); "
                        + "-fx-background-size: cover; -fx-background-position: center;";
            }
        } catch (Exception ignored) {
        }
        return getActBackgroundStyle(fallbackAct);
    }


}
