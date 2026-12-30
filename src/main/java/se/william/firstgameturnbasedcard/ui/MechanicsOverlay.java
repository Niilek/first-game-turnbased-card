package se.william.firstgameturnbasedcard.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.Window;
import se.william.firstgameturnbasedcard.model.GameBalance;

public class MechanicsOverlay {

    private static final String FONT_STACK = "'Segoe UI', 'Inter', 'Helvetica Neue', Arial, sans-serif";
    private static boolean showingClassesTab = false;

    public static void show() {
        Stage stage = new Stage();
        stage.initStyle(StageStyle.TRANSPARENT);
        stage.initModality(Modality.APPLICATION_MODAL);

        Window owner = Window.getWindows().stream().filter(Window::isShowing).findFirst().orElse(null);
        if (owner != null) {
            stage.initOwner(owner);
        }

        double width = 820;
        double height = 660;

        VBox container = new VBox(14);
        container.setAlignment(Pos.TOP_CENTER);
        container.setPadding(new Insets(22, 28, 20, 28));
        container.setPrefSize(width, height);
        container.setMaxSize(width, height);
        container.setStyle("-fx-font-family: " + FONT_STACK + "; "
                + "-fx-background-color: linear-gradient(to bottom, #1f2335, #141622); "
                + "-fx-border-color: #e0af68; -fx-border-width: 2; -fx-border-radius: 16; -fx-background-radius: 16;");
        container.setEffect(new DropShadow(24, Color.BLACK));

        Label titleLbl = new Label("Combat & Class Codex");
        titleLbl.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 25px; -fx-font-weight: bold; -fx-text-fill: #e0af68;");

        Label subLbl = new Label("Complete reference for Core Stats, Class Abilities & Progression");
        subLbl.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 14px; -fx-text-fill: #cbd5e1;");

        VBox headerBox = new VBox(4, titleLbl, subLbl);
        headerBox.setAlignment(Pos.CENTER);

        Button statsTabBtn = new Button("⚔ Core Stats");
        Button classesTabBtn = new Button("★ Classes");
        HBox tabBar = new HBox(12, statsTabBtn, classesTabBtn);
        tabBar.setAlignment(Pos.CENTER);
        tabBar.setMaxWidth(440);
        HBox.setHgrow(statsTabBtn, Priority.ALWAYS);
        HBox.setHgrow(classesTabBtn, Priority.ALWAYS);
        statsTabBtn.setMaxWidth(Double.MAX_VALUE);
        classesTabBtn.setMaxWidth(Double.MAX_VALUE);

        VBox entriesBox = new VBox(12);
        entriesBox.setPadding(new Insets(4, 8, 4, 4));

        Runnable refreshTabs = () -> {
            String activeTabCss = "-fx-font-family: " + FONT_STACK + "; -fx-font-size: 14px; -fx-font-weight: bold; "
                    + "-fx-text-fill: #11131d; -fx-background-color: #e0af68; -fx-border-color: #fde047; "
                    + "-fx-border-width: 1.5; -fx-border-radius: 9; -fx-background-radius: 9; -fx-padding: 8 16; -fx-cursor: hand;";
            String inactiveTabCss = "-fx-font-family: " + FONT_STACK + "; -fx-font-size: 14px; -fx-font-weight: bold; "
                    + "-fx-text-fill: #cbd5e1; -fx-background-color: #16161e; -fx-border-color: #475569; "
                    + "-fx-border-width: 1.3; -fx-border-radius: 9; -fx-background-radius: 9; -fx-padding: 8 16; -fx-cursor: hand;";

            statsTabBtn.setStyle(showingClassesTab ? inactiveTabCss : activeTabCss);
            classesTabBtn.setStyle(showingClassesTab ? activeTabCss : inactiveTabCss);

            entriesBox.getChildren().clear();
            if (!showingClassesTab) {
                entriesBox.getChildren().addAll(
                        createMechanicRow(
                                "/images/icons/icon_dodge.png", "»", "#9ece6a",
                                "Dodge (Evade Hits & Poison)",
                                new String[][]{
                                        {"Full Evade:", "Gives a % chance to avoid physical hits and Poison completely (cap " + GameBalance.PLAYER_START_MAX_DODGE + "% → " + GameBalance.PLAYER_ABSOLUTE_MAX_DODGE + "%)."},
                                        {"Run Progression:", "Each victory grants +5% Saved Dodge. Cash in 15% between fights for permanent stats, or 35% for +1 Base Energy."}
                                }
                        ),
                        createMechanicRow(
                                "/images/icons/icon_armor.png", "⛨", "#7dcfff",
                                "Armor & Armor Penetration",
                                new String[][]{
                                        {"First Defense:", "Reduces physical damage FIRST on every hit for the entire battle (max " + GameBalance.PLAYER_MAX_ARMOR + ")."},
                                        {"Poison Resist:", "Each point of Armor also grants +" + GameBalance.ARMOR_POISON_RESIST_PER_POINT + "% Poison Resistance (max " + GameBalance.MAX_PLAYER_POISON_RESIST + "%)."},
                                        {"Armor Pen:", "Ignores an equal amount of enemy Armor when dealing physical damage."}
                                }
                        ),
                        createMechanicRow(
                                "/images/icons/icon_block.png", "◈", "#7aa2f7",
                                "Block & Enemy Taunt",
                                new String[][]{
                                        {"Temporary Shield:", "Absorbs remaining damage AFTER Armor, then resets to 0 at the start of your next turn."},
                                        {"Enemy Taunt:", "Frontline enemies with active Taunt & Block protect allies behind them until their Block breaks."}
                                }
                        ),
                        createMechanicRow(
                                "/images/icons/icon_poison.png", "☠", "#9ece6a",
                                "Poison & Critical Hits",
                                new String[][]{
                                        {"Poison (True DoT):", "Ignores Block & Armor, ticking down by 1/turn (Act caps: 6 → 8 → 10 → 15)."},
                                        {"Critical Hits:", "Base " + GameBalance.BASE_CRIT_CHANCE + "% chance (max " + GameBalance.MAX_CRIT_CHANCE + "%) to deal " + (int) Math.round(GameBalance.CRIT_DAMAGE_MULTIPLIER * 100) + "%+ damage."}
                                }
                        )
                );
            } else {
                entriesBox.getChildren().addAll(
                        createMechanicRow(
                                "/images/icons/icon_shieldbash.png", "🛡", "#7dcfff",
                                "Iron Vanguard (Armor & Shield Bash)",
                                new String[][]{
                                        {"Shield Charge (1x/turn):", "Spend 3 / 4 / 5 Block (at 8 / 12 / 16 Block) for +20% / +30% / +40% Crit until your next critical hit."},
                                        {"Shifting Armor (⇄):", "Armor cards grant +1/+2 battle Armor once, then Block +3%/+4%/+6% battle Crit on repeat plays."},
                                        {"Shield Bash:", "Consumes 50% Block for heavy damage + Armor Shred (-1 to -4), refunding Block on kill."}
                                }
                        ),
                        createMechanicRow(
                                "/images/icons/wind_swirl.png", "🌪", "#bb9af7",
                                "Phantom Dancer (Dodge & Wind)",
                                new String[][]{
                                        {"Preparation (1x/battle):", "Deal " + GameBalance.WIND_STRIKE_T1_BASE_DMG + " damage & apply max Weaken without spending Combat Dodge."},
                                        {"Wind Cushion:", "Gain +2 Start Block while Effective Dodge < 25% (+1 Start Block under 33%)."},
                                        {"Wind Charges (max 6):", "Direct attacks build charges (+1 passive Block per 3 charges) consumed by Wind Strike / Gale Tempest."}
                                }
                        ),
                        createMechanicRow(
                                "/images/icons/icon_poison.png", "☠", "#9ece6a",
                                "Venomancer (Poison & Siphon)",
                                new String[][]{
                                        {"Toxic Splash (1x/battle):", "For this turn, direct attacks apply Poison equal to Energy cost + Venom Charges to all other foes."},
                                        {"Toxic Siphon (Passive):", "At turn end, gain Block equal to half of total board Poison (up to +" + GameBalance.VENOMANCER_TOXIC_SIPHON_MAX_BLOCK + " Block)."},
                                        {"Venom Charges (max 5):", "Direct attacks spend 1 charge for +1 Poison & +1% Crit/charge (crits spend 2 charges for 2 Poison!)."}
                                }
                        )
                );
            }
        };

        statsTabBtn.setOnAction(_ -> {
            showingClassesTab = false;
            refreshTabs.run();
        });
        classesTabBtn.setOnAction(_ -> {
            showingClassesTab = true;
            refreshTabs.run();
        });
        refreshTabs.run();

        ScrollPane scroll = new ScrollPane(entriesBox);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent; -fx-border-color: transparent;");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        Button closeBtn = UIUtils.createCosmicButton("Got it!", "#292e42", "#1a1b26", "#e0af68");
        closeBtn.setPrefWidth(180);
        closeBtn.setOnAction(_ -> stage.close());

        container.getChildren().addAll(headerBox, tabBar, scroll, closeBtn);
        StackPane root = new StackPane(container);
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color: rgba(10, 11, 18, 0.80);");
        Scene scene = new Scene(root);
        scene.setFill(Color.TRANSPARENT);
        stage.setScene(scene);
        if (owner != null) {
            stage.setX(owner.getX() + (owner.getWidth() - (width + 40)) / 2.0);
            stage.setY(owner.getY() + (owner.getHeight() - (height + 40)) / 2.0);
        }
        stage.showAndWait();
    }
    private static HBox createMechanicRow(String iconPath, String fallback, String accentHex, String title, String[][] bullets) {
        HBox row = new HBox(14);
        row.setAlignment(Pos.TOP_LEFT);
        row.setPadding(new Insets(14, 16, 14, 16));
        row.setStyle("-fx-background-color: #16161e; -fx-border-color: " + accentHex + "66; "
                + "-fx-border-width: 1.5; -fx-border-radius: 12; -fx-background-radius: 12;");
        StackPane iconBox = new StackPane();
        iconBox.setPrefSize(44, 44);
        iconBox.setMinSize(44, 44);
        iconBox.setStyle("-fx-background-color: #1f2335; -fx-border-color: " + accentHex + "aa; "
                + "-fx-border-width: 1.4; -fx-border-radius: 10; -fx-background-radius: 10;");
        ImageView iv = UIUtils.loadImageView(iconPath, 28, 28);
        if (iv != null) {
            iconBox.getChildren().add(iv);
        } else {
            Label fb = new Label(fallback);
            fb.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: " + accentHex + ";");
            iconBox.getChildren().add(fb);
        }
        VBox textCol = new VBox(6);
        Label titleLbl = new Label(title);
        titleLbl.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: " + accentHex + ";");
        VBox bulletsCol = new VBox(6);
        for (String[] pair : bullets) {
            Text bulletDot = new Text("• ");
            bulletDot.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 14px; -fx-font-weight: bold; -fx-fill: " + accentHex + ";");
            Text lead = new Text(pair[0] + " ");
            lead.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 14px; -fx-font-weight: bold; -fx-fill: #ffffff;");
            Text body = new Text(pair[1]);
            body.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 14px; -fx-fill: #cbd5e1;");
            TextFlow flow = new TextFlow(bulletDot, lead, body);
            flow.setLineSpacing(2.5);
            bulletsCol.getChildren().add(flow);
        }
        textCol.getChildren().addAll(titleLbl, bulletsCol);
        HBox.setHgrow(textCol, Priority.ALWAYS);
        row.getChildren().addAll(iconBox, textCol);
        return row;
    }
}