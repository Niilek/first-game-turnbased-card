package se.william.firstgameturnbasedcard.ui;

import javafx.animation.Animation;
import javafx.animation.Interpolator;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Effect;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

import java.io.InputStream;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class UIUtils {

    private static final Map<String, Image> IMAGE_CACHE = new ConcurrentHashMap<>();
    private static final Image MISSING_IMAGE_SENTINEL = new javafx.scene.image.WritableImage(1, 1);
    private static final java.util.List<javafx.stage.Popup> ACTIVE_TOOLTIP_POPUPS = new java.util.ArrayList<>();

    public static void hideAndClearAllTooltips() {
        for (javafx.stage.Popup p : ACTIVE_TOOLTIP_POPUPS) {
            if (p != null && p.isShowing()) {
                p.hide();
            }
        }
        ACTIVE_TOOLTIP_POPUPS.clear();
    }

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
        if (resourcePath == null || resourcePath.isEmpty()) return null;

        boolean isBackground = resourcePath.contains("/backgrounds/");
        String cacheKey = resourcePath + (isBackground ? "@bg" : "@full");

        Image cached = IMAGE_CACHE.computeIfAbsent(cacheKey, key -> {
            try (InputStream is = UIUtils.class.getResourceAsStream(resourcePath)) {
                if (is != null) {
                    Image img = isBackground
                            ? new Image(is, 1920, 1080, true, true)
                            : new Image(is);
                    if (!img.isError()) {
                        return img;
                    }
                }
            } catch (Exception ignored) {
            }
            return MISSING_IMAGE_SENTINEL;
        });

        if (cached == MISSING_IMAGE_SENTINEL) {
            return null;
        }

        ImageView iv = new ImageView(cached);
        if (width > 0) iv.setFitWidth(width);
        if (height > 0) iv.setFitHeight(height);
        iv.setPreserveRatio(true);
        iv.setSmooth(true);
        return iv;
    }


    public static StackPane createHpBar(int currentHp, int maxHp, String barColor, double width) {
        double height = 18;
        double ratio = (maxHp <= 0) ? 0 : Math.max(0.0, Math.min(1.0, (double) currentHp / maxHp));
        double fillWidth = Math.max(0, (width - 2) * ratio);

        StackPane container = new StackPane();
        container.setPrefSize(width, height);
        container.setMinSize(width, height);
        container.setMaxSize(width, height);
        container.setAlignment(Pos.CENTER_LEFT);

        Region bg = new Region();
        bg.setPrefSize(width, height);
        bg.setStyle("-fx-background-color: linear-gradient(to bottom, rgba(5, 7, 13, 0.92), rgba(12, 15, 25, 0.84)); "
                + "-fx-background-radius: 9;");

        Pane fillClipLayer = new Pane();
        fillClipLayer.setPrefSize(width, height);
        fillClipLayer.setMinSize(width, height);
        fillClipLayer.setMaxSize(width, height);
        Rectangle clip = new Rectangle(1, 1, Math.max(0, fillWidth), height - 2);
        clip.setArcWidth(16);
        clip.setArcHeight(16);
        fillClipLayer.setClip(clip);

        Region fill = new Region();
        fill.setLayoutX(1);
        fill.setLayoutY(1);
        fill.setPrefSize(fillWidth, height - 2);
        fill.setStyle("-fx-background-color: linear-gradient(to bottom, "
                + "derive(" + barColor + ", -42%) 0%, "
                + "derive(" + barColor + ", -12%) 38%, "
                + "derive(" + barColor + ", -28%) 68%, "
                + "derive(" + barColor + ", -72%) 100%); "
                + "-fx-background-radius: 8;");
        fillClipLayer.getChildren().add(fill);

        if (fillWidth > 12) {
            Region coreGlow = new Region();
            coreGlow.setLayoutX(4);
            coreGlow.setLayoutY(height * 0.36);
            coreGlow.setPrefSize(Math.max(4, fillWidth - 8), height * 0.28);
            coreGlow.setStyle("-fx-background-color: radial-gradient(center 50% 50%, radius 75%, "
                    + "derive(" + barColor + ", 18%), transparent); "
                    + "-fx-opacity: 0.42;");
            fillClipLayer.getChildren().add(coreGlow);
        }

        if (fillWidth > 18) {
            double[][] bubbleSpecs = {
                    {0.10, 6.0,  1.2,  14.0, -1.6, 5.4},
                    {0.19, 12.2, 0.9, -12.0,  1.4, 6.2},
                    {0.28, 8.4,  1.4,  16.0, -1.8, 5.8},
                    {0.37, 11.5, 1.0, -15.0,  1.5, 6.8},
                    {0.46, 6.8,  1.3,  12.0,  1.7, 5.6},
                    {0.55, 12.0, 0.9, -14.0, -1.4, 6.5},
                    {0.64, 7.6,  1.5,  15.0, -1.6, 6.0},
                    {0.73, 11.2, 1.0, -13.0,  1.5, 7.1},
                    {0.82, 8.8,  1.3,  11.0, -1.4, 5.9},
                    {0.90, 10.6, 0.9, -12.0,  1.3, 6.6}
            };
            for (int i = 0; i < bubbleSpecs.length; i++) {
                double[] s = bubbleSpecs[i];
                double startX = 6 + (fillWidth - 12) * s[0];
                Circle bubble = new Circle(startX, s[1], s[2]);
                bubble.setFill(Color.web("#ffffff", 0.24));
                bubble.setEffect(new GaussianBlur(0.5));
                fillClipLayer.getChildren().add(bubble);

                double maxDriftX = Math.min(Math.abs(s[3]), Math.max(5.0, fillWidth * 0.16)) * Math.signum(s[3]);
                TranslateTransition drift = new TranslateTransition(Duration.seconds(s[5]), bubble);
                drift.setFromX(0);
                drift.setToX(maxDriftX);
                drift.setFromY(0);
                drift.setToY(s[4]);
                drift.setAutoReverse(true);
                drift.setInterpolator(Interpolator.EASE_BOTH);
                drift.setCycleCount(Animation.INDEFINITE);
                drift.setDelay(Duration.seconds(i * 0.45));
                drift.play();
                CombatAnimator.registerIdleAnimation(drift);
            }
        }

        if (ratio > 0.04 && ratio < 0.98) {
            Region meniscus = new Region();
            meniscus.setLayoutX(Math.max(1, fillWidth - 2.5));
            meniscus.setLayoutY(2);
            meniscus.setPrefSize(2.5, height - 4);
            meniscus.setStyle("-fx-background-color: rgba(255, 255, 255, 0.72); -fx-background-radius: 2;");
            fillClipLayer.getChildren().add(meniscus);
        }

        Region glassTubeOverlay = new Region();
        glassTubeOverlay.setPrefSize(width, height);
        glassTubeOverlay.setMouseTransparent(true);
        glassTubeOverlay.setStyle("-fx-background-color: linear-gradient(to bottom, "
                + "rgba(255, 255, 255, 0.26) 0%, "
                + "rgba(255, 255, 255, 0.06) 26%, "
                + "rgba(0, 0, 0, 0.0) 52%, "
                + "rgba(0, 0, 0, 0.28) 88%, "
                + "rgba(255, 255, 255, 0.14) 100%); "
                + "-fx-background-radius: 9; "
                + "-fx-border-color: rgba(255, 255, 255, 0.34); "
                + "-fx-border-width: 1.2; "
                + "-fx-border-radius: 9;");

        Label hpText = new Label(Math.max(0, currentHp) + " / " + maxHp + " HP");
        hpText.setMaxWidth(Double.MAX_VALUE);
        hpText.setAlignment(Pos.CENTER);
        hpText.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #ffffff;");
        DropShadow textShadow = new DropShadow(4, Color.rgb(4, 6, 12, 0.98));
        textShadow.setSpread(0.6);
        hpText.setEffect(textShadow);

        container.getChildren().addAll(bg, fillClipLayer, glassTubeOverlay, hpText);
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
        String tipText = getTooltipForIcon(iconPath);
        if (!tipText.isEmpty()) {
            Tooltip tip = new Tooltip(tipText);
            tip.setShowDelay(Duration.millis(150));
            tip.setStyle("-fx-font-size: 12px; -fx-background-color: #16161e; -fx-text-fill: #f8fafc; -fx-border-color: " + colorHex + "; -fx-border-width: 1;");
            Tooltip.install(badge, tip);
        }
        return badge;
    }
    public static HBox createCompactIconBadge(String iconPath, String fallbackSymbol, String text, String colorHex) {
        HBox badge = new HBox(4);
        badge.setAlignment(Pos.CENTER);
        badge.setMinWidth(Region.USE_PREF_SIZE);
        badge.setPadding(new Insets(1, 5, 1, 5));
        badge.setStyle("-fx-background-color: transparent;");

        DropShadow crispShadow = new DropShadow(5, Color.rgb(4, 6, 12, 0.95));
        crispShadow.setSpread(0.45);

        ImageView icon = loadImageView(iconPath, 18, 18);
        if (icon != null) {
            icon.setEffect(crispShadow);
            badge.getChildren().add(icon);
        } else {
            Label fallback = new Label(fallbackSymbol);
            fallback.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + colorHex + ";");
            fallback.setEffect(crispShadow);
            badge.getChildren().add(fallback);
        }

        Label valLbl = new Label(text);
        valLbl.setStyle("-fx-font-family: 'Segoe UI', 'Inter', 'Helvetica Neue', Arial, sans-serif; "
                + "-fx-font-size: 12.5px; -fx-font-weight: bold; -fx-text-fill: " + colorHex + ";");
        valLbl.setEffect(crispShadow);
        badge.getChildren().add(valLbl);

        String tipText = getTooltipForIcon(iconPath);
        if (!tipText.isEmpty()) {
            Tooltip tip = new Tooltip(tipText);
            tip.setShowDelay(Duration.millis(150));
            tip.setStyle("-fx-font-size: 12px; -fx-background-color: #16161e; -fx-text-fill: #f8fafc; -fx-border-color: " + colorHex + "; -fx-border-width: 1;");
            Tooltip.install(badge, tip);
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
            Circle fallbackCoin = new Circle(8, Color.web("#fde047"));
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
        if (resourcePath != null && !resourcePath.isEmpty()) {
            String cleanBase = resourcePath.replaceFirst("\\.(png|jpg|jpeg)$", "");
            for (String ext : new String[]{".png", ".jpg", ".jpeg"}) {
                try {
                    java.net.URL url = UIUtils.class.getResource(cleanBase + ext);
                    if (url != null) {
                        return "-fx-background-image: url('" + url.toExternalForm() + "'); "
                                + "-fx-background-size: cover; -fx-background-position: center;";
                    }
                } catch (Exception ignored) {
                }
            }
        }
        return getActBackgroundStyle(fallbackAct);
    }

    public static void attachRichTooltip(javafx.scene.Node target, String title, String subtitle, String body, String accentHex) {
        VBox card = createRichTooltipCard(title, subtitle, body, accentHex);
        card.setMouseTransparent(true);

        javafx.stage.Popup popup = new javafx.stage.Popup();
        popup.setAutoHide(false);
        popup.setAutoFix(false); // Vi sköter placeringen själva så den aldrig hamnar under musen
        popup.setConsumeAutoHidingEvents(false);
        popup.getContent().add(card);
        ACTIVE_TOOLTIP_POPUPS.add(popup);

        final double[] lastScreenPos = {0, 0};

        // Hjälpmetod som håller popupen helt innanför skärmens synliga yta
        java.util.function.BiConsumer<Double, Double> positionPopup = (screenX, screenY) -> {
            double offset = 18;
            double x = screenX + offset;
            double y = screenY + offset;

            javafx.geometry.Rectangle2D screenBounds = javafx.stage.Screen.getPrimary().getVisualBounds();
            var screens = javafx.stage.Screen.getScreensForRectangle(screenX, screenY, 1, 1);
            if (!screens.isEmpty()) {
                screenBounds = screens.get(0).getVisualBounds();
            }

            double popupW = popup.getWidth() > 1 ? popup.getWidth() : card.prefWidth(-1);
            double popupH = popup.getHeight() > 1 ? popup.getHeight() : card.prefHeight(popupW);
            double margin = 12;

            // Nära högerkant? Visa till vänster om muspekaren i stället
            if (x + popupW > screenBounds.getMaxX() - margin) {
                x = screenX - popupW - offset;
            }
            // Nära nederkant? Visa ovanför muspekaren i stället
            if (y + popupH > screenBounds.getMaxY() - margin) {
                y = screenY - popupH - offset;
            }
            // Säkerställ att den aldrig åker utanför vänster- eller överkant
            x = Math.max(screenBounds.getMinX() + margin, x);
            y = Math.max(screenBounds.getMinY() + margin, y);

            popup.setX(x);
            popup.setY(y);
        };

        javafx.animation.PauseTransition showTimer = new javafx.animation.PauseTransition(Duration.millis(140));
        showTimer.setOnFinished(_ -> {
            if (target.getScene() != null && target.getScene().getWindow() != null) {
                popup.show(target.getScene().getWindow(), lastScreenPos[0] + 18, lastScreenPos[1] + 18);
                // Kör efter visning när vi vet den exakta bredden/höjden
                positionPopup.accept(lastScreenPos[0], lastScreenPos[1]);
            }
        });

        target.addEventHandler(javafx.scene.input.MouseEvent.MOUSE_ENTERED, ev -> {
            lastScreenPos[0] = ev.getScreenX();
            lastScreenPos[1] = ev.getScreenY();
            showTimer.playFromStart();
        });

        target.addEventHandler(javafx.scene.input.MouseEvent.MOUSE_MOVED, ev -> {
            lastScreenPos[0] = ev.getScreenX();
            lastScreenPos[1] = ev.getScreenY();
            if (popup.isShowing()) {
                positionPopup.accept(ev.getScreenX(), ev.getScreenY());
            }
        });

        target.addEventHandler(javafx.scene.input.MouseEvent.MOUSE_EXITED, _ -> {
            showTimer.stop();
            popup.hide();
        });

        target.sceneProperty().addListener((_, _, newScene) -> {
            if (newScene == null) {
                showTimer.stop();
                popup.hide();
            }
        });
    }
    public static void attachCustomTooltip(javafx.scene.Node target, VBox card) {
        card.setMouseTransparent(true);

        javafx.stage.Popup popup = new javafx.stage.Popup();
        popup.setAutoHide(false);
        popup.setAutoFix(false);
        popup.setConsumeAutoHidingEvents(false);
        popup.getContent().add(card);
        ACTIVE_TOOLTIP_POPUPS.add(popup);

        final double[] lastScreenPos = {0, 0};

        java.util.function.BiConsumer<Double, Double> positionPopup = (screenX, screenY) -> {
            double offset = 18;
            double x = screenX + offset;
            double y = screenY + offset;

            javafx.geometry.Rectangle2D screenBounds = javafx.stage.Screen.getPrimary().getVisualBounds();
            var screens = javafx.stage.Screen.getScreensForRectangle(screenX, screenY, 1, 1);
            if (!screens.isEmpty()) {
                screenBounds = screens.get(0).getVisualBounds();
            }

            double popupW = popup.getWidth() > 1 ? popup.getWidth() : card.prefWidth(-1);
            double popupH = popup.getHeight() > 1 ? popup.getHeight() : card.prefHeight(popupW);
            double margin = 12;

            if (x + popupW > screenBounds.getMaxX() - margin) x = screenX - popupW - offset;
            if (y + popupH > screenBounds.getMaxY() - margin) y = screenY - popupH - offset;
            x = Math.max(screenBounds.getMinX() + margin, x);
            y = Math.max(screenBounds.getMinY() + margin, y);

            popup.setX(x);
            popup.setY(y);
        };

        javafx.animation.PauseTransition showTimer = new javafx.animation.PauseTransition(Duration.millis(140));
        showTimer.setOnFinished(_ -> {
            if (target.getScene() != null && target.getScene().getWindow() != null) {
                popup.show(target.getScene().getWindow(), lastScreenPos[0] + 18, lastScreenPos[1] + 18);
                positionPopup.accept(lastScreenPos[0], lastScreenPos[1]);
            }
        });

        target.addEventHandler(javafx.scene.input.MouseEvent.MOUSE_ENTERED, ev -> {
            lastScreenPos[0] = ev.getScreenX();
            lastScreenPos[1] = ev.getScreenY();
            showTimer.playFromStart();
        });
        target.addEventHandler(javafx.scene.input.MouseEvent.MOUSE_MOVED, ev -> {
            lastScreenPos[0] = ev.getScreenX();
            lastScreenPos[1] = ev.getScreenY();
            if (popup.isShowing()) positionPopup.accept(ev.getScreenX(), ev.getScreenY());
        });
        target.addEventHandler(javafx.scene.input.MouseEvent.MOUSE_EXITED, _ -> {
            showTimer.stop();
            popup.hide();
        });
        target.sceneProperty().addListener((_, _, newScene) -> {
            if (newScene == null) {
                showTimer.stop();
                popup.hide();
            }
        });
    }

    public static VBox createShieldBashTooltipCard(int activeBlock, String subTitle, String accentHex) {
        String fontStack = "'Segoe UI', 'Inter', 'Helvetica Neue', Arial, sans-serif";
        VBox card = new VBox(8);
        card.setPadding(new Insets(14, 18, 14, 18));
        card.setMaxWidth(Region.USE_PREF_SIZE);
        card.setStyle("-fx-font-family: " + fontStack + "; "
                + "-fx-background-color: linear-gradient(to bottom, rgba(22, 26, 44, 0.98), rgba(11, 14, 24, 0.99)); "
                + "-fx-border-color: " + accentHex + "; -fx-border-width: 2.0; "
                + "-fx-border-radius: 14; -fx-background-radius: 14;");
        card.setEffect(new DropShadow(20, Color.color(0, 0, 0, 0.94)));

        Label titleLbl = new Label("Shield Bash — Armor Shred (Block: " + activeBlock + ")");
        titleLbl.setMinWidth(Region.USE_PREF_SIZE);
        titleLbl.setStyle("-fx-font-size: 16.5px; -fx-font-weight: bold; -fx-text-fill: " + accentHex + ";");

        Label subLbl = new Label(subTitle);
        subLbl.setMinWidth(Region.USE_PREF_SIZE);
        subLbl.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #cbd5e1;");

        Region divider = new Region();
        divider.setPrefHeight(1.2);
        divider.setStyle("-fx-background-color: " + accentHex + "44;");

        VBox rows = new VBox(7);
        rows.getChildren().addAll(
                buildBashThresholdRow("0–4", "-1", "1", "-1", "1", accentHex),
                buildBashThresholdRow("5–9", "-2", "2", "-2", "2", accentHex),
                buildBashThresholdRow("10+", "-2", "3", "-3", "3", accentHex)
        );

        card.getChildren().addAll(titleLbl, subLbl, divider, rows);
        return card;
    }

    private static HBox buildBashThresholdRow(String blkRange, String t1Shred, String t1Turns, String t2Shred, String t2Turns, String accentHex) {
        HBox row = new HBox(5);
        row.setAlignment(Pos.CENTER_LEFT);

        Label dot = new Label("•");
        dot.setMinWidth(Region.USE_PREF_SIZE);
        dot.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + accentHex + ";");

        Label blkLbl = new Label(blkRange);
        blkLbl.setMinWidth(32);
        blkLbl.setStyle("-fx-font-size: 13.5px; -fx-font-weight: bold; -fx-text-fill: #7aa2f7;");

        Label arrowLbl = new Label(" → ");
        arrowLbl.setMinWidth(Region.USE_PREF_SIZE);
        arrowLbl.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #94a3b8;");

        Label t1Val = new Label(t1Shred + " (" + t1Turns);
        t1Val.setMinWidth(Region.USE_PREF_SIZE);
        t1Val.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #fde047;");

        Label t1End = new Label(")");
        t1End.setMinWidth(Region.USE_PREF_SIZE);
        t1End.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #fde047;");

        Label sep = new Label("  |  Reckless Assault: ");
        sep.setMinWidth(Region.USE_PREF_SIZE);
        sep.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #e2e8f0;");

        Label t2Val = new Label(t2Shred + " (" + t2Turns);
        t2Val.setMinWidth(Region.USE_PREF_SIZE);
        t2Val.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #fde047;");

        Label t2End = new Label(")");
        t2End.setMinWidth(Region.USE_PREF_SIZE);
        t2End.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #fde047;");

        row.getChildren().addAll(
                dot,
                blkLbl,
                inlineTooltipIcon("/images/icons/icon_block.png", "⛨", "#7aa2f7"),
                arrowLbl,
                inlineTooltipIcon("/images/icons/armor_break.png", "◈", "#c084fc"),
                t1Val,
                inlineTooltipIcon("/images/icons/turns_hourglass.png", "⏳", "#cbd5e1"),
                t1End,
                sep,
                inlineTooltipIcon("/images/icons/armor_break.png", "◈", "#fde047"),
                t2Val,
                inlineTooltipIcon("/images/icons/turns_hourglass.png", "⏳", "#cbd5e1"),
                t2End
        );
        return row;
    }

    private static javafx.scene.Node inlineTooltipIcon(String path, String fallback, String colorHex) {
        ImageView iv = loadImageView(path, 14, 14);
        if (iv != null) return iv;
        Label lbl = new Label(fallback);
        lbl.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: " + colorHex + ";");
        return lbl;
    }

    public static VBox createRichTooltipCard(String title, String subtitle, String body, String accentHex) {
        String fontStack = "'Segoe UI', 'Inter', 'Helvetica Neue', Arial, sans-serif";
        VBox card = new VBox(8);
        card.setPadding(new Insets(16, 20, 16, 20));
        card.setMaxWidth(430);
        card.setMouseTransparent(true);
        card.setStyle("-fx-font-family: " + fontStack + "; "
                + "-fx-background-color: linear-gradient(to bottom, rgba(22, 26, 44, 0.98), rgba(11, 14, 24, 0.99)); "
                + "-fx-border-color: " + accentHex + "; "
                + "-fx-border-width: 2.0; "
                + "-fx-border-radius: 14; "
                + "-fx-background-radius: 14;");
        card.setEffect(new DropShadow(20, Color.color(0, 0, 0, 0.94)));

        Label titleLbl = new Label(title);
        titleLbl.setWrapText(true);
        titleLbl.setStyle("-fx-font-family: " + fontStack + "; -fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: " + accentHex + ";");
        card.getChildren().add(titleLbl);

        if (subtitle != null && !subtitle.isEmpty()) {
            Label subLbl = new Label(subtitle);
            subLbl.setWrapText(true);
            subLbl.setStyle("-fx-font-family: " + fontStack + "; -fx-font-size: 12.5px; -fx-font-weight: bold; -fx-text-fill: #cbd5e1;");
            card.getChildren().add(subLbl);
        }

        if (body != null && !body.isEmpty()) {
            Region divider = new Region();
            divider.setPrefHeight(1.2);
            divider.setMaxWidth(Double.MAX_VALUE);
            divider.setStyle("-fx-background-color: " + accentHex + "44;");
            card.getChildren().add(divider);

            VBox linesBox = new VBox(7);
            for (String rawLine : body.split("\n")) {
                String trimmed = rawLine.trim();
                if (trimmed.isEmpty()) continue;

                // Rubrikrader (t.ex. "Passive Relics:" eller "Next Action:") får gul/accent-stil utan punkt
                if (trimmed.endsWith(":")) {
                    Label secLbl = new Label(trimmed);
                    secLbl.setWrapText(true);
                    secLbl.setStyle("-fx-font-family: " + fontStack + "; -fx-font-size: 13px; -fx-font-weight: bold; "
                            + "-fx-text-fill: #fde047; -fx-padding: 3 0 0 0;");
                    linesBox.getChildren().add(secLbl);
                    continue;
                }

                String content = trimmed.startsWith("•") ? trimmed.substring(1).trim() : trimmed;

                HBox bulletRow = new HBox(8);
                bulletRow.setAlignment(Pos.TOP_LEFT);

                Label bullet = new Label("•");
                bullet.setMinWidth(Region.USE_PREF_SIZE);
                bullet.setStyle("-fx-font-family: " + fontStack + "; -fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: " + accentHex + ";");

                Label textLbl = new Label(content);
                textLbl.setWrapText(true);
                textLbl.setMaxWidth(375);
                textLbl.setStyle("-fx-font-family: " + fontStack + "; -fx-font-size: 14.5px; -fx-font-weight: 500; -fx-line-spacing: 2px; -fx-text-fill: #f8fafc;");

                bulletRow.getChildren().addAll(bullet, textLbl);
                linesBox.getChildren().add(bulletRow);
            }
            card.getChildren().add(linesBox);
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
            case METROPOLIS -> Color.rgb(250, 204, 21, 0.16);
            case FORGE -> Color.rgb(251, 146, 60, 0.16);
            case TEMPLE -> Color.rgb(250, 204, 21, 0.15);
            case MOUNTAIN -> Color.rgb(148, 163, 184, 0.15);
            default -> Color.rgb(168, 85, 247, 0.15);
        };
        Color secondaryGlow = switch (biome) {
            case OCEAN -> Color.rgb(45, 212, 191, 0.10);
            case FOREST -> Color.rgb(250, 204, 21, 0.08);
            case METROPOLIS -> Color.rgb(56, 189, 248, 0.10);
            case FORGE -> Color.rgb(239, 68, 68, 0.09);
            case TEMPLE -> Color.rgb(245, 158, 11, 0.09);
            case MOUNTAIN -> Color.rgb(125, 211, 252, 0.10);
            default -> Color.rgb(125, 207, 255, 0.09);
        };Runnable redraw = () -> {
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
        String borderSide = isBottomBar ? "1.5 0 0 0" : "0 0 1.5 0";
        String accentHex = switch (biome) {
            case OCEAN -> "rgba(56, 189, 248, 0.50)";
            case FOREST -> "rgba(74, 222, 128, 0.45)";
            case METROPOLIS -> "rgba(250, 204, 21, 0.52)";
            case FORGE -> "rgba(251, 146, 60, 0.50)";
            case TEMPLE -> "rgba(250, 204, 21, 0.50)";
            case MOUNTAIN -> "rgba(148, 163, 184, 0.50)";
            default -> "rgba(224, 175, 104, 0.50)";
        };
        return "-fx-background-color: linear-gradient(to bottom, rgba(12, 16, 28, 0.34), rgba(8, 11, 20, 0.58)); "
                + "-fx-border-color: " + accentHex + "; -fx-border-width: " + borderSide + ";";
    }
    public static String getTranslucentPanelCss(String borderHex, double borderWidth, double radius) {
        return "-fx-background-color: linear-gradient(to bottom, rgba(16, 20, 34, 0.36), rgba(10, 13, 22, 0.54)); "
                + "-fx-border-color: " + borderHex + "; "
                + "-fx-border-width: " + borderWidth + "; "
                + "-fx-border-radius: " + radius + "; "
                + "-fx-background-radius: " + radius + ";";
    }
    public static String getGlassPillCss(String accentHex, double radius) {
        return "-fx-background-color: rgba(12, 16, 28, 0.54); "
                + "-fx-border-color: " + accentHex + "66; "
                + "-fx-border-width: 1.1; "
                + "-fx-border-radius: " + radius + "; "
                + "-fx-background-radius: " + radius + ";";
    }
    public static Effect createSpriteOutlineEffect(Color outerGlowColor, double outerRadius, double outerSpread) {
        return createSpriteOutlineEffect(outerGlowColor, outerRadius, outerSpread, 4.5, 0.85);
    }
    public static Effect createSpriteOutlineEffect(Color outerGlowColor, double outerRadius, double outerSpread,
                                                   double outlineRadius, double outlineSpread) {
        javafx.scene.effect.ColorAdjust popAdjust = new javafx.scene.effect.ColorAdjust();
        popAdjust.setContrast(0.03);
        popAdjust.setSaturation(0.03);
        popAdjust.setBrightness(0.0);

        DropShadow softContactEdge = new DropShadow();
        softContactEdge.setColor(Color.rgb(4, 6, 12, 0.25));
        softContactEdge.setRadius(Math.min(outlineRadius, 2.5));
        softContactEdge.setSpread(0.02);
        softContactEdge.setOffsetX(0);
        softContactEdge.setOffsetY(1.5);
        softContactEdge.setInput(popAdjust);

        DropShadow rimLight = new DropShadow();
        rimLight.setColor(outerGlowColor);
        rimLight.setRadius(Math.min(outerRadius, 5.5));
        rimLight.setSpread(0.02);
        rimLight.setOffsetX(0);
        rimLight.setOffsetY(0);
        rimLight.setInput(softContactEdge);
        return rimLight;
    }


}