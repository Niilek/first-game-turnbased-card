package se.william.firstgameturnbasedcard.ui;

import javafx.animation.Animation;
import javafx.animation.ScaleTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.text.TextAlignment;
import javafx.util.Duration;
import se.william.firstgameturnbasedcard.SoundManager;
import se.william.firstgameturnbasedcard.model.*;

import java.util.ArrayList;
import java.util.List;

public class PathChoiceScreen extends StackPane {

    private static final String FONT_STACK = "'Segoe UI', 'Inter', 'Helvetica Neue', Arial, sans-serif";
    private boolean selectionLocked = false;
    private final VBox inspectorContainer = new VBox(12);

    private record MapNodeSpec(
            String title,
            String subtitle,
            String tag,
            String iconPath,
            String fallbackGlyph,
            String previewEnemyName,
            String description,
            String reward1Icon,
            String reward1Text,
            String reward2Icon,
            String reward2Text,
            String accentHex,
            boolean completed,
            boolean active,
            Runnable onSelect
    ) {}

    public PathChoiceScreen(Player player, EncounterLogic encounter, int currentAct,
                            Runnable onStartBattle, Runnable onRest, Runnable onShop) {
        this(player, encounter, currentAct, false, onStartBattle, onRest, onShop);
    }

    public PathChoiceScreen(Player player, EncounterLogic encounter, int currentAct, boolean showPreElitePrep,
                            Runnable onStartBattle, Runnable onRest, Runnable onShop) {
        encounter.resetEncounterFlags();

        int nextLevel = encounter.getLevel() + 1;
        int nextAct = ((nextLevel - 1) / 4) + 1;
        int stepInAct = ((nextLevel - 1) % 4) + 1;
        boolean justBeatBoss = (encounter.getLevel() > 0 && encounter.getLevel() % 4 == 0);
        boolean isBossNext = (stepInAct == 4);

        Biome nextBiome = Biome.getStandardBiomeForAct(nextAct);
        ActTheme nextTheme = ActTheme.forBiome(nextBiome);

        // 1. BAKGRUND & ATMOSFÄR
        String bgFile = "bg_title.png";
        setStyle(UIUtils.getBackgroundImageStyle("/images/backgrounds/" + bgFile, nextAct)
                + " -fx-font-family: " + FONT_STACK + ";");

        Region darkBackdrop = new Region();
        darkBackdrop.setStyle("-fx-background-color: radial-gradient(center 50% 45%, radius 75%, rgba(12, 14, 24, 0.22), rgba(8, 10, 18, 0.58));");
        darkBackdrop.setMouseTransparent(true);

        Pane atmosphereLayer = ArenaAtmosphereEffect.createForBiome(nextBiome, isBossNext);
        atmosphereLayer.setMouseTransparent(true);

        // 2. HUVUDLAYOUT (Utan yttre box — låter bakgrunden lysa igenom)
        VBox mainPanel = new VBox(16);
        mainPanel.setAlignment(Pos.CENTER);
        mainPanel.setPadding(new Insets(18, 28, 20, 28));
        mainPanel.setMaxWidth(1020);

        // --- DEL 1: EGEN TOPP-BOX MED GULDRAM ---
        VBox sectorHeader = new VBox(3);
        sectorHeader.setAlignment(Pos.CENTER);
        if (justBeatBoss) {
            Label bossClearTitle = new Label("★ Act " + currentAct + " Boss Defeated — Sector Cleared ★");
            bossClearTitle.setStyle("-fx-font-size: 12.5px; -fx-font-weight: bold; -fx-text-fill: #9ece6a; -fx-letter-spacing: 0.8px;");
            sectorHeader.getChildren().add(bossClearTitle);
        }

        String stepHeaderSuffix = showPreElitePrep
                ? "  •  OUTPOST BEFORE NODE 2"
                : (isBossNext ? "  •  FINAL APPROACH TO ACT " + nextAct + " BOSS" : "  •  EXPEDITION MAP (NODE " + stepInAct + "/4)");

        Label sectorTitle = new Label(nextTheme.getDisplayName().toUpperCase() + stepHeaderSuffix);
        sectorTitle.setStyle("-fx-font-size: 19px; -fx-font-weight: bold; -fx-text-fill: #e0af68; -fx-letter-spacing: 1.1px;");
        sectorTitle.setEffect(new DropShadow(8, Color.BLACK));
        sectorHeader.getChildren().add(sectorTitle);

        HBox statusBar = new HBox(12);
        statusBar.setAlignment(Pos.CENTER);

        Label hpBadge = new Label("❤ " + player.getHp() + "/" + player.getMaxHealth() + " HP");
        hpBadge.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #f7768e; "
                + "-fx-background-color: rgba(22, 22, 30, 0.92); -fx-border-color: #f7768e77; "
                + "-fx-border-width: 1.3; -fx-padding: 5 12; -fx-background-radius: 9; -fx-border-radius: 9;");

        HBox statsPill = new HBox(10);
        statsPill.setAlignment(Pos.CENTER);
        statsPill.setStyle("-fx-background-color: rgba(22, 22, 30, 0.92); -fx-border-color: #292e42; "
                + "-fx-border-width: 1.3; -fx-padding: 5 12; -fx-background-radius: 9; -fx-border-radius: 9;");
        statsPill.getChildren().addAll(
                UIUtils.createCompactIconBadge("/images/icons/icon_armor.png", "⛨", String.valueOf(player.getArmor()), "#7dcfff"),
                UIUtils.createCompactIconBadge("/images/icons/icon_dodge.png", "»", player.getEffectiveDodge() + "%", "#9ece6a"),
                createMiniStatLabel("⚡ " + player.getBaseEnergy(), "#e0af68")
        );

        Node goldBadge = UIUtils.createCoinBadge(player.getCredits());

        Button deckBtn = UIUtils.createStyledButton("🃏 Deck (" + player.getDeck().getPlayerDeck().size() + ")", "#7aa2f7");
        deckBtn.setOnAction(_ -> GameDialogs.showDeckViewerDialog(player));

        Button bagBtn = UIUtils.createCosmicButton("🎒 Bag (" + player.getInventory().size() + ")", "#1e2235", "#131624", "#e0af68");
        bagBtn.setOnAction(_ -> {
            SoundManager.play(SoundManager.SoundEffect.CARD_PICK);
            GameDialogs.openShopInventoryDialog(player, () -> {});
        });

        statusBar.getChildren().addAll(hpBadge, statsPill, goldBadge, deckBtn, bagBtn);

        VBox headerBox = new VBox(10);
        headerBox.setAlignment(Pos.CENTER);
        headerBox.setPadding(new Insets(12, 26, 14, 26));
        headerBox.setMaxWidth(972);
        headerBox.setStyle(UIUtils.getTranslucentPanelCss("rgba(224, 175, 104, 0.65)", 1.5, 16));
        headerBox.setEffect(new DropShadow(18, Color.color(0, 0, 0, 0.85)));
        headerBox.getChildren().addAll(sectorHeader, statusBar);


        // --- DEL 2: KARTA + INSPEKTOR SOM SEPARATA LUFTIGA GLASPANELER ---
        HBox mapAndDetailsRow = new HBox(22);
        mapAndDetailsRow.setAlignment(Pos.CENTER);

        Pane expeditionMap = buildBottomUpExpeditionMap(
                player, encounter, nextAct, stepInAct, showPreElitePrep, nextBiome,
                onStartBattle, onRest, onShop
        );

        inspectorContainer.setAlignment(Pos.TOP_CENTER);
        inspectorContainer.setPadding(new Insets(18, 18, 18, 18));
        inspectorContainer.setPrefSize(340, 490);
        inspectorContainer.setMinSize(340, 490);
        inspectorContainer.setMaxSize(340, 490);
        inspectorContainer.setStyle("-fx-background-color: rgba(12, 15, 25, 0.44); "
                + "-fx-border-color: rgba(224, 175, 104, 0.55); -fx-border-width: 1.5; "
                + "-fx-border-radius: 16; -fx-background-radius: 16;");
        inspectorContainer.setEffect(new DropShadow(18, Color.color(0, 0, 0, 0.85)));

        mapAndDetailsRow.getChildren().addAll(expeditionMap, inspectorContainer);
        mainPanel.getChildren().addAll(headerBox, mapAndDetailsRow);

        getChildren().addAll(darkBackdrop, atmosphereLayer, mainPanel);
    }

    private Pane buildBottomUpExpeditionMap(Player player, EncounterLogic encounter, int nextAct, int stepInAct,
                                            boolean showPreElitePrep, Biome nextBiome,
                                            Runnable onStartBattle, Runnable onRest, Runnable onShop) {
        double mapW = 610;
        double mapH = 490;

        Pane canvas = new Pane();
        canvas.setPrefSize(mapW, mapH);
        canvas.setMinSize(mapW, mapH);
        canvas.setMaxSize(mapW, mapH);
        canvas.setStyle("-fx-background-color: rgba(12, 15, 25, 0.44); "
                + "-fx-border-color: rgba(122, 162, 247, 0.50); -fx-border-width: 1.5; "
                + "-fx-border-radius: 16; -fx-background-radius: 16;");
        canvas.setEffect(new DropShadow(18, Color.color(0, 0, 0, 0.85)));

        Label directionHint = new Label("▲  ASCEND TOWARD ACT " + nextAct + " BOSS  ▲");
        directionHint.setStyle("-fx-font-size: 10.5px; -fx-font-weight: bold; -fx-text-fill: #94a3b8; -fx-letter-spacing: 1.0px;");
        directionHint.setLayoutX(185);
        directionHint.setLayoutY(10);
        canvas.getChildren().add(directionHint);

        int dodgeGain = GameBalance.BATTLE_VICTORY_DODGE_GAIN;
        int healAmount = Math.max(1, (int) Math.round(player.getMaxHealth() * GameBalance.REST_HEAL_PERCENT));
        EnemyType eliteType = getEliteForBiome(nextBiome);
        EnemyType bossType = getBossForBiome(nextBiome);

        // Specifikationer för alla noder i akten
        MapNodeSpec bossSpec = new MapNodeSpec(
                bossType.getName().toUpperCase(),
                "ACT " + nextAct + " BOSS",
                "BOSS ENCOUNTER",
                "/images/paths/path_boss.png", "★",
                bossType.getName(),
                "HP: " + bossType.getMaxHp() + "  |  Armor: " + bossType.getArmor()
                        + "\nDefeat to evolve & claim a permanent Boss Relic.",
                "/images/icons/tier_elite_plus.png", "Boss Relic",
                "/images/icons/tier_3.png", "High-Tier Card",
                "#f7768e",
                false,
                (stepInAct == 4),
                () -> {
                    encounter.setEliteBattle(false);
                    encounter.lvlIncrease();
                    onStartBattle.run();
                }
        );

        String prepTargetText = showPreElitePrep
                ? "then choose your Node 2 path!"
                : "then face the Act " + nextAct + " Boss!";
        MapNodeSpec bossRestSpec = new MapNodeSpec(
                "CAMPFIRE REST",
                "BOSS PREPARATION",
                "SAFE HAVEN",
                "/images/paths/path_rest.png", "❤",
                null,
                "Recover +" + healAmount + " HP (35% Max HP) & burn 1 card for free,\n" + prepTargetText,
                "/images/icons/icon_heart.png", "+" + healAmount + " HP",
                "/images/icons/icon_attack.png", "Free Burn",
                "#9ece6a",
                false,
                (stepInAct == 4),
                () -> {
                    player.restoreHealth(healAmount);
                    onRest.run();
                }
        );
        MapNodeSpec bossShopSpec = new MapNodeSpec(
                "MERCHANT SHOP",
                "BOSS PREPARATION",
                "OUTPOST",
                "/images/paths/path_shop.png", "🎒",
                null,
                "Buy potions, unique gear, card upgrades or burn cards,\n" + prepTargetText,
                "/images/icons/item_heal_potion.png", "Potions & Gear",
                "/images/icons/tier_2.png", "Upgrades",
                "#7dcfff",
                false,
                (stepInAct == 4),
                onShop
        );
        MapNodeSpec node3Spec = new MapNodeSpec(
                "STANDARD BATTLE",
                "NODE 3 • " + nextBiome.getDisplayName().toUpperCase(),
                "COMBAT",
                "/images/paths/path_battle.png", "⚔",
                null,
                "Face " + nextBiome.getDisplayName() + " foes before the final outpost.\nEarn Gold & +" + dodgeGain + "% Dodge.",
                "/images/icons/icon_gold.png", "Gold",
                "/images/icons/icon_dodge.png", "+" + dodgeGain + "% Dodge",
                "#7aa2f7",
                (stepInAct > 3),
                (stepInAct == 3),
                () -> {
                    encounter.setEliteBattle(false);
                    encounter.lvlIncrease();
                    onStartBattle.run();
                }
        );
        boolean node2Active = (stepInAct == 2 && !showPreElitePrep);
        MapNodeSpec node2BattleSpec = new MapNodeSpec(
                "STANDARD BATTLE",
                "NODE 2 • SAFE ROUTE",
                "COMBAT",
                "/images/paths/path_battle.png", "⚔",
                null,
                "Standard " + nextBiome.getDisplayName() + " encounter.\nLower risk while building your deck & Dodge.",
                "/images/icons/icon_gold.png", "Gold",
                "/images/icons/icon_dodge.png", "+" + dodgeGain + "% Dodge",
                "#7aa2f7",
                (stepInAct > 2),
                node2Active,
                () -> {
                    encounter.setEliteBattle(false);
                    encounter.lvlIncrease();
                    onStartBattle.run();
                }
        );
        MapNodeSpec node2EliteSpec = new MapNodeSpec(
                "ELITE: " + eliteType.getName().toUpperCase(),
                "NODE 2 • HIGH RISK",
                "ELITE",
                "/images/paths/path_elite.png", "★",
                eliteType.getName(),
                "HP: " + eliteType.getMaxHp() + "  |  Armor: " + eliteType.getArmor()
                        + "\n+60% Gold, +5 Max HP & Elite Card / Potion draft!",
                "/images/icons/tier_elite.png", "Elite Spoils",
                "/images/icons/icon_gold.png", "+60% Gold",
                "#bb9af7",
                (stepInAct > 2),
                node2Active,
                () -> {
                    encounter.setEliteBattle(true);
                    encounter.lvlIncrease();
                    onStartBattle.run();
                }
        );
        MapNodeSpec node1Spec = new MapNodeSpec(
                "VANGUARD SKIRMISH",
                "NODE 1 • SECTOR ENTRY",
                "COMBAT",
                "/images/paths/path_battle.png", "⚔",
                null,
                "Enter " + nextBiome.getDisplayName() + ".\nEarn Gold & +" + dodgeGain + "% Dodge.",
                "/images/icons/icon_gold.png", "Gold",
                "/images/icons/icon_dodge.png", "+" + dodgeGain + "% Dodge",
                "#7aa2f7",
                (stepInAct > 1),
                (stepInAct == 1),
                () -> {
                    encounter.setEliteBattle(false);
                    encounter.lvlIncrease();
                    onStartBattle.run();
                }
        );
// Koordinater nerifrån (Y=425) uppåt mot Bossen (Y=62)
        double centerX = mapW / 2.0;
        double leftX = centerX - 135;
        double rightX = centerX + 135;
        boolean hasMidOutpost = (nextAct >= 2);
        double yBoss = 62;
        double yBossPrep = 148;
        double yNode3 = 236;
        double yNode2 = hasMidOutpost ? 314 : 330;
        double yMidPrep = 382;
        double yNode1 = hasMidOutpost ? 444 : 426;
        List<MapNodeSpec> activeSpecs = new ArrayList<>();
// Rita väglinjer först (under noderna)
        if (hasMidOutpost) {
// Node 1 -> Mid Rest/Shop -> Node 2 Battle/Elite
            drawPathEdge(canvas, centerX, yNode1, leftX, yMidPrep, stepInAct >= 2 && !showPreElitePrep);
            drawPathEdge(canvas, centerX, yNode1, rightX, yMidPrep, stepInAct >= 2 && !showPreElitePrep);
            drawPathEdge(canvas, leftX, yMidPrep, leftX, yNode2, stepInAct > 2);
            drawPathEdge(canvas, leftX, yMidPrep, rightX, yNode2, stepInAct > 2);
            drawPathEdge(canvas, rightX, yMidPrep, leftX, yNode2, stepInAct > 2);
            drawPathEdge(canvas, rightX, yMidPrep, rightX, yNode2, stepInAct > 2);
        } else {
// Akt 1: direkt från Node 1 till förgreningen Node 2 (Battle / Elite)
            drawPathEdge(canvas, centerX, yNode1, leftX, yNode2, stepInAct > 2);
            drawPathEdge(canvas, centerX, yNode1, rightX, yNode2, stepInAct > 2);
        }
// Node 2 -> Node 3 -> Boss Prep (Rest / Shop) -> Boss
        drawPathEdge(canvas, leftX, yNode2, centerX, yNode3, stepInAct > 3);
        drawPathEdge(canvas, rightX, yNode2, centerX, yNode3, stepInAct > 3);
        drawPathEdge(canvas, centerX, yNode3, leftX, yBossPrep, false);
        drawPathEdge(canvas, centerX, yNode3, rightX, yBossPrep, false);
        drawPathEdge(canvas, leftX, yBossPrep, centerX, yBoss, false);
        drawPathEdge(canvas, rightX, yBossPrep, centerX, yBoss, false);
// Placera ut noderna på kartan
        placeMapNode(canvas, node1Spec, centerX, yNode1, activeSpecs);
        if (hasMidOutpost) {
            boolean midPrepDone = (stepInAct > 2) || (stepInAct == 2 && !showPreElitePrep);
            MapNodeSpec midRestSpec = new MapNodeSpec(
                    "CAMPFIRE REST", "MID-ACT OUTPOST", "SAFE HAVEN",
                    "/images/paths/path_rest.png", "❤", null,
                    "Recover +" + healAmount + " HP (35% Max HP) & burn 1 card before Node 2.",
                    "/images/icons/icon_heart.png", "+" + healAmount + " HP",
                    "/images/icons/icon_attack.png", "Free Burn",
                    "#9ece6a", midPrepDone, showPreElitePrep,
                    () -> {
                        player.restoreHealth(healAmount);
                        onRest.run();
                    }
            );
            MapNodeSpec midShopSpec = new MapNodeSpec(
                    "MERCHANT SHOP", "MID-ACT OUTPOST", "OUTPOST",
                    "/images/paths/path_shop.png", "🎒", null,
                    "Stock up on potions, relics & upgrades before Node 2.",
                    "/images/icons/item_heal_potion.png", "Potions & Gear",
                    "/images/icons/tier_2.png", "Upgrades",
                    "#7dcfff", midPrepDone, showPreElitePrep,
                    onShop
            );
            placeMapNode(canvas, midRestSpec, leftX, yMidPrep, activeSpecs);
            placeMapNode(canvas, midShopSpec, rightX, yMidPrep, activeSpecs);
        }
        placeMapNode(canvas, node2BattleSpec, leftX, yNode2, activeSpecs);
        placeMapNode(canvas, node2EliteSpec, rightX, yNode2, activeSpecs);
        placeMapNode(canvas, node3Spec, centerX, yNode3, activeSpecs);
        placeMapNode(canvas, bossRestSpec, leftX, yBossPrep, activeSpecs);
        placeMapNode(canvas, bossShopSpec, rightX, yBossPrep, activeSpecs);
        placeMapNode(canvas, bossSpec, centerX, yBoss, activeSpecs);
// Visa första aktiva noden i högerpanelen direkt vid start
        if (!activeSpecs.isEmpty()) {
            updateInspectorPanel(activeSpecs.get(0));
        }
        return canvas;
    }
    private void drawPathEdge(Pane canvas, double x1, double y1, double x2, double y2, boolean traversed) {
        Line line = new Line(x1, y1, x2, y2);
        line.setStroke(traversed ? Color.web("#9ece6a", 0.90) : Color.web("#cbd5e1", 0.55));
        line.setStrokeWidth(traversed ? 3.2 : 2.2);
        if (!traversed) {
            line.getStrokeDashArray().addAll(7.0, 6.0);
        }
        line.setMouseTransparent(true);
        canvas.getChildren().add(line);
    }
    private void placeMapNode(Pane canvas, MapNodeSpec spec, double centerX, double centerY, List<MapNodeSpec> activeSpecs) {
        if (spec.active()) {
            activeSpecs.add(spec);
        }
        double circleSize = spec.active() ? 58 : 48;
        VBox nodeBox = new VBox(3);
        nodeBox.setAlignment(Pos.CENTER);
        nodeBox.setPrefWidth(150);
        StackPane medallion = new StackPane();
        medallion.setPrefSize(circleSize, circleSize);
        medallion.setMinSize(circleSize, circleSize);
        medallion.setMaxSize(circleSize, circleSize);
        String borderColor = spec.active() ? "#fde047" : (spec.completed() ? "#9ece6a" : spec.accentHex() + "66");
        String bgFill = spec.active()
                ? "radial-gradient(center 50% 45%, radius 65%, " + spec.accentHex() + "55, #141829)"
                : (spec.completed() ? "rgba(22, 34, 28, 0.92)" : "rgba(15, 18, 30, 0.88)");
        medallion.setStyle("-fx-background-color: " + bgFill + "; "
                + "-fx-border-color: " + borderColor + "; "
                + "-fx-border-width: " + (spec.active() ? "2.6" : "1.6") + "; "
                + "-fx-border-radius: " + (circleSize / 2) + "; "
                + "-fx-background-radius: " + (circleSize / 2) + ";");
        if (spec.active()) {
            DropShadow glow = new DropShadow(16, Color.web("#fde047", 0.75));
            glow.setSpread(0.25);
            medallion.setEffect(glow);
            ScaleTransition pulse = new ScaleTransition(Duration.seconds(1.05), medallion);
            pulse.setFromX(1.0);
            pulse.setFromY(1.0);
            pulse.setToX(1.09);
            pulse.setToY(1.09);
            pulse.setAutoReverse(true);
            pulse.setCycleCount(Animation.INDEFINITE);
            pulse.play();
        } else if (!spec.completed()) {
            medallion.setOpacity(0.65);
        }
        double iconDim = spec.active() ? 32 : 24;
        ImageView iv = UIUtils.loadImageView(spec.iconPath(), iconDim, iconDim);
        if (iv != null) {
            medallion.getChildren().add(iv);
        } else {
            Label fb = new Label(spec.fallbackGlyph());
            fb.setStyle("-fx-font-size: " + (spec.active() ? "22px" : "17px") + "; -fx-font-weight: bold; -fx-text-fill: " + spec.accentHex() + ";");
            medallion.getChildren().add(fb);
        }
        String captionText = spec.completed() ? "✓ " + spec.title() : spec.title();
        Label caption = new Label(captionText);
        caption.setStyle("-fx-font-size: " + (spec.active() ? "10.5px" : "9.5px") + "; -fx-font-weight: bold; "
                + "-fx-text-fill: " + (spec.active() ? "#fde047" : (spec.completed() ? "#9ece6a" : "#94a3b8")) + "; "
                + "-fx-background-color: rgba(11, 13, 22, 0.88); -fx-padding: 1 7; -fx-background-radius: 6;");
        nodeBox.getChildren().addAll(medallion, caption);
        nodeBox.setLayoutX(centerX - 75);
        nodeBox.setLayoutY(centerY - (circleSize / 2.0));
        nodeBox.setOnMouseEntered(_ -> {
            updateInspectorPanel(spec);
            if (spec.active() && !selectionLocked) {
                SoundManager.play(SoundManager.SoundEffect.CARD_HOVER);
                nodeBox.setScaleX(1.06);
                nodeBox.setScaleY(1.06);
            }
        });
        nodeBox.setOnMouseExited(_ -> {
            nodeBox.setScaleX(1.0);
            nodeBox.setScaleY(1.0);
        });
        if (spec.active()) {
            nodeBox.setStyle("-fx-cursor: hand;");
            nodeBox.setOnMouseClicked(_ -> {
                if (selectionLocked) return;
                selectionLocked = true;
                SoundManager.play(SoundManager.SoundEffect.CARD_PICK);
                try {
                    spec.onSelect().run();
                } catch (Throwable t) {
                    selectionLocked = false;
                    t.printStackTrace();
                }
            });
        }
        canvas.getChildren().add(nodeBox);
    }
    private void updateInspectorPanel(MapNodeSpec spec) {
        inspectorContainer.getChildren().clear();
        Label tagLbl = new Label(spec.tag());
        tagLbl.setStyle("-fx-font-size: 10.5px; -fx-font-weight: bold; -fx-text-fill: " + spec.accentHex() + "; "
                + "-fx-background-color: rgba(18, 22, 36, 0.95); -fx-padding: 3 12; "
                + "-fx-background-radius: 8; -fx-border-color: " + spec.accentHex() + "66; -fx-border-radius: 8;");
        Label titleLbl = new Label(spec.title());
        titleLbl.setWrapText(true);
        titleLbl.setTextAlignment(TextAlignment.CENTER);
        titleLbl.setStyle("-fx-font-size: 17px; -fx-font-weight: bold; -fx-text-fill: #f8fafc;");
        titleLbl.setEffect(new DropShadow(6, Color.BLACK));
        Label subLbl = new Label(spec.subtitle());
        subLbl.setStyle("-fx-font-size: 11.5px; -fx-font-weight: bold; -fx-text-fill: #94a3b8;");
        StackPane previewMedallion = new StackPane();
        previewMedallion.setPrefSize(134, 134);
        previewMedallion.setMinSize(134, 134);
        previewMedallion.setMaxSize(134, 134);
        previewMedallion.setStyle("-fx-background-color: radial-gradient(center 50% 45%, radius 65%, " + spec.accentHex() + "33, #111422); "
                + "-fx-border-color: " + spec.accentHex() + "; -fx-border-width: 2.2; "
                + "-fx-border-radius: 67; -fx-background-radius: 67;");
        previewMedallion.setEffect(new DropShadow(14, Color.web(spec.accentHex(), 0.45)));
        Circle innerRing = new Circle(58, Color.TRANSPARENT);
        innerRing.setStroke(Color.web(spec.accentHex(), 0.28));
        innerRing.setStrokeWidth(1.2);
        previewMedallion.getChildren().add(innerRing);
        if (spec.previewEnemyName() != null) {
            Node enemyPreview = SpriteLoader.loadEnemySprite(spec.previewEnemyName(), 114);
            CombatAnimator.startIdleAnimation(enemyPreview, false);
            previewMedallion.getChildren().add(enemyPreview);
        } else {
            ImageView iv = UIUtils.loadImageView(spec.iconPath(), 66, 66);
            if (iv != null) {
                iv.setEffect(new DropShadow(10, Color.BLACK));
                previewMedallion.getChildren().add(iv);
            } else {
                Label fb = new Label(spec.fallbackGlyph());
                fb.setStyle("-fx-font-size: 40px; -fx-font-weight: bold; -fx-text-fill: " + spec.accentHex() + ";");
                previewMedallion.getChildren().add(fb);
            }
        }
        Label descLbl = new Label(spec.description());
        descLbl.setWrapText(true);
        descLbl.setTextAlignment(TextAlignment.CENTER);
        descLbl.setMinHeight(54);
        descLbl.setStyle("-fx-font-size: 12.5px; -fx-text-fill: #dce3f9;");
        HBox rewardPill = new HBox(8);
        rewardPill.setMaxWidth(Double.MAX_VALUE);
        rewardPill.setAlignment(Pos.CENTER);
        rewardPill.setStyle("-fx-background-color: rgba(16, 20, 32, 0.95); -fx-padding: 7 10; "
                + "-fx-background-radius: 10; -fx-border-color: " + spec.accentHex() + "55; -fx-border-radius: 10;");
        rewardPill.getChildren().addAll(
                buildRewardPart(spec.reward1Icon(), spec.reward1Text(), spec.accentHex()),
                createDividerLbl(spec.accentHex()),
                buildRewardPart(spec.reward2Icon(), spec.reward2Text(), spec.accentHex())
        );
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        if (spec.active()) {
            Button enterBtn = UIUtils.createCosmicButton("Enter " + spec.title() + " ➔", "#1e3a2f", "#13261f", "#fde047");
            enterBtn.setMaxWidth(Double.MAX_VALUE);
            enterBtn.setOnAction(_ -> {
                if (selectionLocked) return;
                selectionLocked = true;
                SoundManager.play(SoundManager.SoundEffect.CARD_PICK);
                spec.onSelect().run();
            });
            inspectorContainer.getChildren().addAll(tagLbl, titleLbl, subLbl, previewMedallion, descLbl, rewardPill, spacer, enterBtn);
        } else {
            String statusText = spec.completed() ? "✓ ALREADY CLEARED" : "🔒 UPCOMING NODE ON ROUTE";
            Label statusFooter = new Label(statusText);
            statusFooter.setMaxWidth(Double.MAX_VALUE);
            statusFooter.setAlignment(Pos.CENTER);
            statusFooter.setStyle("-fx-font-size: 11.5px; -fx-font-weight: bold; "
                    + "-fx-text-fill: " + (spec.completed() ? "#9ece6a" : "#94a3b8") + "; "
                    + "-fx-background-color: rgba(18, 22, 34, 0.9); -fx-padding: 8 12; "
                    + "-fx-background-radius: 10; -fx-border-color: #292e42; -fx-border-radius: 10;");
            inspectorContainer.getChildren().addAll(tagLbl, titleLbl, subLbl, previewMedallion, descLbl, rewardPill, spacer, statusFooter);
        }
    }
    private Label createMiniStatLabel(String text, String colorHex) {
        Label lbl = new Label(text);
        lbl.setStyle("-fx-font-size: 12.5px; -fx-font-weight: bold; -fx-text-fill: " + colorHex + ";");
        return lbl;
    }
    private EnemyType getBossForBiome(Biome biome) {
        for (EnemyType type : EnemyType.values()) {
            if (type.getBiome() == biome && type.isBoss()) {
                return type;
            }
        }
        return EnemyType.ANGLERFISH;
    }
    private EnemyType getEliteForBiome(Biome biome) {
        for (EnemyType type : EnemyType.values()) {
            if (type.getBiome() == biome && type.isElite()) {
                return type;
            }
        }
        return EnemyType.LIONFISH;
    }
    private HBox buildRewardPart(String iconPath, String text, String accentColor) {
        HBox part = new HBox(4);
        part.setAlignment(Pos.CENTER);
        ImageView iv = UIUtils.loadImageView(iconPath, 15, 15);
        if (iv != null) {
            part.getChildren().add(iv);
        }
        Label lbl = new Label(text);
        lbl.setStyle("-fx-font-size: 11.5px; -fx-font-weight: bold; -fx-text-fill: " + accentColor + ";");
        part.getChildren().add(lbl);
        return part;
    }
    private Label createDividerLbl(String accentColor) {
        Label sep = new Label("|");
        sep.setStyle("-fx-font-size: 11px; -fx-text-fill: " + accentColor + "66;");
        return sep;
    }
}