package se.william.firstgameturnbasedcard.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Effect;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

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

    public static StackPane createHpBar(int currentHp, int maxHp, String barColorHex, double width) {
        double safeMax = Math.max(1, maxHp);
        double pct = Math.max(0.0, Math.min(1.0, currentHp / safeMax));
        double height = 16;

        // Dynamisk färgövergång för spelaren (grön -> guld/orange -> röd), behåller fiendens färg för fiender
        boolean isPlayerBar = barColorHex.equalsIgnoreCase("#9ece6a");
        String topColor;
        String bottomColor;
        String borderGlowColor;

        if (isPlayerBar) {
            if (pct > 0.55) {
                topColor = "#a3e635";     // Klar livsgrön
                bottomColor = "#15803d";  // Djup smaragd
                borderGlowColor = "#84cc16";
            } else if (pct > 0.28) {
                topColor = "#facc15";     // Varningsguld
                bottomColor = "#d97706";  // Varm bärnsten
                borderGlowColor = "#f59e0b";
            } else {
                topColor = "#fb7185";     // Kritisk korallröd
                bottomColor = "#be123c";  // Djup blodröd
                borderGlowColor = "#f43f5e";
            }
        } else {
            topColor = "#fb7185";
            bottomColor = "#9f1239";
            borderGlowColor = barColorHex;
        }

        StackPane container = new StackPane();
        container.setAlignment(Pos.CENTER_LEFT);
        container.setPrefSize(width, height);
        container.setMinSize(width, height);
        container.setMaxSize(width, height);
        container.setStyle("-fx-background-color: rgba(10, 12, 20, 0.92); "
                + "-fx-border-color: " + borderGlowColor + "88; "
                + "-fx-border-width: 1.2; "
                + "-fx-border-radius: 8; -fx-background-radius: 8;");

        double innerWidth = Math.max(0, (width - 2) * pct);
        if (innerWidth > 0) {
            Region fillBar = new Region();
            fillBar.setPrefSize(innerWidth, height - 2);
            fillBar.setMinSize(innerWidth, height - 2);
            fillBar.setMaxSize(innerWidth, height - 2);
            fillBar.setStyle("-fx-background-color: linear-gradient(to bottom, " + topColor + ", " + bottomColor + "); "
                    + "-fx-background-radius: 7;");
            StackPane.setMargin(fillBar, new Insets(0, 0, 0, 1));
            container.getChildren().add(fillBar);

            // Övre glanslinje (glossy highlight) för 3D-kristalldjup
            Region gloss = new Region();
            gloss.setPrefSize(innerWidth, (height - 2) * 0.42);
            gloss.setMaxSize(innerWidth, (height - 2) * 0.42);
            gloss.setMouseTransparent(true);
            gloss.setStyle("-fx-background-color: linear-gradient(to bottom, rgba(255, 255, 255, 0.34), rgba(255, 255, 255, 0.04)); "
                    + "-fx-background-radius: 7 7 0 0;");
            StackPane.setAlignment(gloss, Pos.TOP_LEFT);
            StackPane.setMargin(gloss, new Insets(1, 0, 0, 1));
            container.getChildren().add(gloss);
        }

        Label hpText = new Label(currentHp + " / " + maxHp + " HP");
        hpText.setPrefSize(width, height);
        hpText.setAlignment(Pos.CENTER);
        hpText.setStyle("-fx-font-size: 10.5px; -fx-font-weight: bold; -fx-text-fill: #ffffff;");
        hpText.setEffect(new DropShadow(4, Color.BLACK));
        container.getChildren().add(hpText);

        return container;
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

    public static HBox createCoinBadge(int goldAmount) {
        HBox badge = new HBox(6);
        badge.setAlignment(Pos.CENTER);
        badge.setPadding(new Insets(4, 12, 4, 10));
        badge.setStyle("-fx-background-color: rgba(22, 22, 30, 0.92); "
                + "-fx-border-color: #e0af6888; -fx-border-width: 1.4; "
                + "-fx-border-radius: 10; -fx-background-radius: 10;");

        ImageView coinIcon = loadImageView("/images/icons/icon_gold.png", 20, 20);
        if (coinIcon != null) {
            badge.getChildren().add(coinIcon);
        } else {
            javafx.scene.shape.Circle fallbackCoin = new javafx.scene.shape.Circle(8, Color.web("#fde047"));
            fallbackCoin.setStroke(Color.web("#b45309"));
            fallbackCoin.setStrokeWidth(1.5);
            badge.getChildren().add(fallbackCoin);
        }

        Label amountLbl = new Label(String.valueOf(goldAmount));
        amountLbl.setStyle("-fx-font-size: 13.5px; -fx-font-weight: bold; -fx-text-fill: #fde047;");
        badge.getChildren().add(amountLbl);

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
    public static void attachRichTooltip(javafx.scene.Node target, String title, String subtitle, String body, String accentHex) {
        String fontStack = "'Segoe UI', 'Inter', 'Helvetica Neue', Arial, sans-serif";

        VBox card = new VBox(5);
        card.setPadding(new Insets(10, 14, 10, 14));
        card.setMaxWidth(310);
        card.setMouseTransparent(true); // <--- VIKTIGT: Hindrar tooltipen från att stjäla hover-fokus!
        card.setStyle("-fx-font-family: " + fontStack + "; "
                + "-fx-background-color: linear-gradient(to bottom, rgba(24, 28, 46, 0.98), rgba(13, 15, 25, 0.99)); "
                + "-fx-border-color: " + accentHex + "; "
                + "-fx-border-width: 1.6; "
                + "-fx-border-radius: 12; "
                + "-fx-background-radius: 12;");
        card.setEffect(new DropShadow(16, Color.color(0, 0, 0, 0.9)));

        Label titleLbl = new Label(title);
        titleLbl.setWrapText(true);
        titleLbl.setStyle("-fx-font-family: " + fontStack + "; -fx-font-size: 14.5px; -fx-font-weight: bold; -fx-text-fill: " + accentHex + ";");
        card.getChildren().add(titleLbl);

        if (subtitle != null && !subtitle.isEmpty()) {
            Label subLbl = new Label(subtitle);
            subLbl.setWrapText(true);
            subLbl.setStyle("-fx-font-family: " + fontStack + "; -fx-font-size: 11.5px; -fx-font-weight: bold; -fx-text-fill: #94a3b8;");
            card.getChildren().add(subLbl);
        }

        if (body != null && !body.isEmpty()) {
            Label bodyLbl = new Label(body);
            bodyLbl.setWrapText(true);
            bodyLbl.setStyle("-fx-font-family: " + fontStack + "; -fx-font-size: 13.5px; -fx-line-spacing: 2px; -fx-text-fill: #f1f5f9;");
            card.getChildren().add(bodyLbl);
        }

        Tooltip tip = new Tooltip();
        tip.setGraphic(card);
        tip.setShowDelay(Duration.millis(220));
        tip.setHideDelay(Duration.millis(60));
        tip.setStyle("-fx-background-color: transparent; -fx-padding: 0; -fx-effect: null;");
        Tooltip.install(target, tip);
    }
    public static VBox createRichTooltipCard(String title, String subtitle, String body, String accentHex) {
        String fontStack = "'Segoe UI', 'Inter', 'Helvetica Neue', Arial, sans-serif";

        VBox card = new VBox(5);
        card.setPadding(new Insets(10, 14, 10, 14));
        card.setMaxWidth(310);
        card.setMouseTransparent(true);
        card.setStyle("-fx-font-family: " + fontStack + "; "
                + "-fx-background-color: linear-gradient(to bottom, rgba(24, 28, 46, 0.98), rgba(13, 15, 25, 0.99)); "
                + "-fx-border-color: " + accentHex + "; "
                + "-fx-border-width: 1.6; "
                + "-fx-border-radius: 12; "
                + "-fx-background-radius: 12;");
        card.setEffect(new DropShadow(16, Color.color(0, 0, 0, 0.9)));

        Label titleLbl = new Label(title);
        titleLbl.setWrapText(true);
        titleLbl.setStyle("-fx-font-family: " + fontStack + "; -fx-font-size: 14.5px; -fx-font-weight: bold; -fx-text-fill: " + accentHex + ";");
        card.getChildren().add(titleLbl);

        if (subtitle != null && !subtitle.isEmpty()) {
            Label subLbl = new Label(subtitle);
            subLbl.setWrapText(true);
            subLbl.setStyle("-fx-font-family: " + fontStack + "; -fx-font-size: 11.5px; -fx-font-weight: bold; -fx-text-fill: #94a3b8;");
            card.getChildren().add(subLbl);
        }

        if (body != null && !body.isEmpty()) {
            Label bodyLbl = new Label(body);
            bodyLbl.setWrapText(true);
            bodyLbl.setStyle("-fx-font-family: " + fontStack + "; -fx-font-size: 13.5px; -fx-line-spacing: 2px; -fx-text-fill: #f1f5f9;");
            card.getChildren().add(bodyLbl);
        }

        return card;
    }
    public static Pane createOrnatePanelBackground(double height, boolean topGoldLine) {
        return createOrnatePanelBackground(height, topGoldLine, se.william.firstgameturnbasedcard.model.Biome.SPACE);
    }

    public static Pane createOrnatePanelBackground(double height, boolean topGoldLine, se.william.firstgameturnbasedcard.model.Biome biome) {
        Pane wrapper = new Pane();
        wrapper.setMinHeight(height);
        wrapper.setPrefHeight(height);
        wrapper.setMaxHeight(height);
        wrapper.setMaxWidth(Double.MAX_VALUE);
        wrapper.setMouseTransparent(true);

        Canvas canvas = new Canvas(1920, height);
        canvas.widthProperty().bind(wrapper.widthProperty());
        canvas.heightProperty().bind(wrapper.heightProperty());
        canvas.setMouseTransparent(true);

        Rectangle clip = new Rectangle();
        clip.widthProperty().bind(wrapper.widthProperty());
        clip.heightProperty().bind(wrapper.heightProperty());
        wrapper.setClip(clip);

        Color primaryGlow = switch (biome) {
            case OCEAN -> Color.rgb(56, 189, 248, 0.16);
            case FOREST -> Color.rgb(74, 222, 128, 0.14);
            case FORGE -> Color.rgb(251, 146, 60, 0.16);
            case TEMPLE -> Color.rgb(250, 204, 21, 0.15);
            case MOUNTAIN -> Color.rgb(148, 163, 184, 0.15);
            default -> Color.rgb(168, 85, 247, 0.15);
        };
        Color secondaryGlow = switch (biome) {
            case OCEAN -> Color.rgb(45, 212, 191, 0.10);
            case FOREST -> Color.rgb(250, 204, 21, 0.08);
            case FORGE -> Color.rgb(239, 68, 68, 0.09);
            case TEMPLE -> Color.rgb(245, 158, 11, 0.09);
            case MOUNTAIN -> Color.rgb(125, 211, 252, 0.10);
            default -> Color.rgb(125, 207, 255, 0.09);
        };

        Runnable redraw = () -> {
            double w = canvas.getWidth();
            double h = canvas.getHeight();
            if (w <= 0 || h <= 0) return;

            GraphicsContext gc = canvas.getGraphicsContext2D();
            gc.clearRect(0, 0, w, h);

            javafx.scene.paint.RadialGradient centerGlow = new javafx.scene.paint.RadialGradient(
                    0, 0, 0.5, 0.4, 0.72, true, javafx.scene.paint.CycleMethod.NO_CYCLE,
                    new javafx.scene.paint.Stop(0.0, primaryGlow),
                    new javafx.scene.paint.Stop(0.55, secondaryGlow),
                    new javafx.scene.paint.Stop(1.0, Color.TRANSPARENT)
            );
            gc.setFill(centerGlow);
            gc.fillRect(0, 0, w, h);

            java.util.Random rng = new java.util.Random(42L);
            int particleCount = (int) (w * h / 3200);
            for (int i = 0; i < particleCount; i++) {
                double px = rng.nextDouble() * w;
                double py = rng.nextDouble() * h;
                double radius = 1.2 + rng.nextDouble() * 2.4;
                double alpha = 0.07 + rng.nextDouble() * 0.13;

                Color dotColor = (i % 3 == 0)
                        ? Color.color(secondaryGlow.getRed(), secondaryGlow.getGreen(), secondaryGlow.getBlue(), alpha)
                        : Color.color(primaryGlow.getRed(), primaryGlow.getGreen(), primaryGlow.getBlue(), alpha);

                if (biome == se.william.firstgameturnbasedcard.model.Biome.OCEAN && i % 2 == 0) {
                    gc.setStroke(dotColor);
                    gc.setLineWidth(1.0);
                    gc.strokeOval(px - radius, py - radius, radius * 2.2, radius * 2.2);
                } else {
                    gc.setFill(dotColor);
                    gc.fillOval(px - radius, py - radius, radius * 2, radius * 2);
                }
            }

            gc.setStroke(Color.color(primaryGlow.getRed(), primaryGlow.getGreen(), primaryGlow.getBlue(), 0.25));
            gc.setLineWidth(1.2);
            double innerY = topGoldLine ? 2.5 : h - 2.5;
            gc.strokeLine(0, innerY, w, innerY);
        };

        wrapper.widthProperty().addListener((_, _, _) -> redraw.run());
        wrapper.heightProperty().addListener((_, _, _) -> redraw.run());
        redraw.run();

        wrapper.getChildren().add(canvas);
        return wrapper;
    }

    public static String getBiomePanelCss(se.william.firstgameturnbasedcard.model.Biome biome, boolean isBottomBar) {
        String borderSide = isBottomBar ? "2 0 0 0" : "0 0 1.5 0";
        String accentHex = switch (biome) {
            case OCEAN -> "rgba(56, 189, 248, 0.65)";
            case FOREST -> "rgba(74, 222, 128, 0.60)";
            case FORGE -> "rgba(251, 146, 60, 0.65)";
            case TEMPLE -> "rgba(250, 204, 21, 0.65)";
            case MOUNTAIN -> "rgba(148, 163, 184, 0.65)";
            default -> "rgba(224, 175, 104, 0.65)";
        };
        return "-fx-background-color: linear-gradient(to bottom, rgba(11, 14, 24, 0.78), rgba(8, 10, 18, 0.88)); "
                + "-fx-border-color: " + accentHex + "; -fx-border-width: " + borderSide + ";";
    }
    public static String getTranslucentPanelCss(String borderHex, double borderWidth, double radius) {
        return "-fx-background-color: linear-gradient(to bottom, rgba(14, 17, 28, 0.42), rgba(9, 11, 19, 0.62)); "
                + "-fx-border-color: " + borderHex + "; "
                + "-fx-border-width: " + borderWidth + "; "
                + "-fx-border-radius: " + radius + "; "
                + "-fx-background-radius: " + radius + ";";
    }
    /**
     * Skapar en skarp mörk kontur (outline) runt en transparent PNG-sprite
     * kombinerat med en yttre skugga eller target-glöd.
     */
    // ... dina befintliga metoder (t.ex. loadImageView, createHpBar, attachRichTooltip) ...

    public static Effect createSpriteOutlineEffect(Color outerGlowColor, double outerRadius, double outerSpread) {
        return createSpriteOutlineEffect(outerGlowColor, outerRadius, outerSpread, 4.5, 0.85);
    }

    public static Effect createSpriteOutlineEffect(Color outerGlowColor, double outerRadius, double outerSpread,
                                                   double outlineRadius, double outlineSpread) {
        DropShadow darkOutline = new DropShadow();
        darkOutline.setColor(Color.rgb(4, 6, 12, 0.92));
        darkOutline.setRadius(outlineRadius);
        darkOutline.setSpread(outlineSpread);
        darkOutline.setOffsetX(0);
        darkOutline.setOffsetY(0);

        DropShadow outerShadow = new DropShadow();
        outerShadow.setColor(outerGlowColor);
        outerShadow.setRadius(outerRadius);
        outerShadow.setSpread(outerSpread);
        outerShadow.setOffsetX(0);
        outerShadow.setOffsetY(3);
        outerShadow.setInput(darkOutline);

        return outerShadow;
    }
}

