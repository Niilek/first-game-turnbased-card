package se.william.firstgameturnbasedcard.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.TextAlignment;
import javafx.util.Duration;
import se.william.firstgameturnbasedcard.SoundManager;
import se.william.firstgameturnbasedcard.model.*;

public class PathChoiceScreen extends StackPane {

    private static final String FONT_STACK = "'Segoe UI', 'Inter', 'Helvetica Neue', Arial, sans-serif";
    private boolean selectionLocked = false;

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
        String bgFile = isBossNext ? nextTheme.getBossBgFileName() : nextTheme.getBgFileName();
        setStyle(UIUtils.getBackgroundImageStyle("/images/backgrounds/" + bgFile, nextAct)
                + " -fx-font-family: " + FONT_STACK + ";");

        Region darkBackdrop = new Region();
        darkBackdrop.setStyle("-fx-background-color: radial-gradient(center 50% 45%, radius 75%, rgba(12, 14, 24, 0.22), rgba(8, 10, 18, 0.58));");
        darkBackdrop.setMouseTransparent(true);

        Pane atmosphereLayer = ArenaAtmosphereEffect.createForBiome(nextBiome, isBossNext);
        atmosphereLayer.setMouseTransparent(true);

        // 2. HUVUDINNEHÅLL
        VBox mainLayout = new VBox(22);
        mainLayout.setAlignment(Pos.CENTER);
        mainLayout.setPadding(new Insets(20, 28, 24, 28));

        // --- TOPP-PANEL: SEKTOR, STATS & TIDSLINJE ---
        VBox topHeaderPanel = new VBox(14);
        topHeaderPanel.setAlignment(Pos.CENTER);
        topHeaderPanel.setPadding(new Insets(16, 28, 18, 28));
        topHeaderPanel.setMaxWidth(840);
        topHeaderPanel.setStyle(UIUtils.getTranslucentPanelCss("rgba(224, 175, 104, 0.55)", 1.5, 18));
        topHeaderPanel.setEffect(new DropShadow(24, Color.color(0, 0, 0, 0.88)));

        VBox sectorHeader = new VBox(4);
        sectorHeader.setAlignment(Pos.CENTER);
        if (justBeatBoss) {
            Label bossClearTitle = new Label("★ Act " + currentAct + " Boss Defeated — Sector Cleared ★");
            bossClearTitle.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #9ece6a; -fx-letter-spacing: 0.8px;");
            sectorHeader.getChildren().add(bossClearTitle);
        }

        String stepHeaderSuffix = showPreElitePrep
                ? "  •  PREPARE FOR NODE 2"
                : (isBossNext ? "  •  PREPARE FOR ACT " + nextAct + " BOSS" : "  •  NODE " + stepInAct + " OF 4");

        Label sectorTitle = new Label(nextTheme.getDisplayName().toUpperCase() + stepHeaderSuffix);
        sectorTitle.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #e0af68; -fx-letter-spacing: 1.2px;");
        sectorTitle.setEffect(new DropShadow(8, Color.BLACK));
        sectorHeader.getChildren().add(sectorTitle);
        topHeaderPanel.getChildren().add(sectorHeader);

        // Rad 2: Spelarens aktuella status
        HBox statusBar = new HBox(12);
        statusBar.setAlignment(Pos.CENTER);

        Label hpBadge = new Label("❤ " + player.getHp() + "/" + player.getMaxHealth() + " HP");
        hpBadge.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #f7768e; "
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

        statusBar.getChildren().addAll(hpBadge, statsPill, goldBadge, deckBtn);
        topHeaderPanel.getChildren().add(statusBar);

        // Rad 3: Tidslinje genom akten
        HBox timelineBox = createActTimelineNode(nextAct, stepInAct);
        topHeaderPanel.getChildren().add(timelineBox);

        // --- VÄGVALSKORT ---
        HBox pathCardsRow = new HBox(24);
        pathCardsRow.setAlignment(Pos.CENTER);

        int dodgeGain = GameBalance.BATTLE_VICTORY_DODGE_GAIN;
        EnemyType bossType = getBossForBiome(nextBiome);
        VBox battleCard = createPathCard(
                isBossNext ? bossType.getName().toUpperCase() : "STANDARD BATTLE",
                isBossNext ? "ACT " + nextAct + " BOSS" : "COMBAT",
                "/images/icons/icon_attack.png",
                "⚔",
                isBossNext ? bossType.getName() : null,
                isBossNext
                        ? "HP: " + bossType.getMaxHp() + "  |  Armor: " + bossType.getArmor() + "\nDefeat to evolve & claim a Boss Relic."
                        : "Face " + nextBiome.getDisplayName() + " foes.\nEarn Gold & +" + dodgeGain + "% Dodge.",
                isBossNext ? "/images/icons/tier_elite_plus.png" : "/images/icons/icon_gold.png",
                isBossNext ? "Boss Relic" : "Gold",
                isBossNext ? "/images/icons/tier_3.png" : "/images/icons/icon_dodge.png",
                isBossNext ? "Tier Card" : "+" + dodgeGain + "% Dodge",
                isBossNext ? "#e0af68" : "#f7768e",
                () -> {
                    encounter.setEliteBattle(false);
                    encounter.lvlIncrease();
                    onStartBattle.run();
                }
        );

        EnemyType eliteType = getEliteForBiome(nextBiome);
        CardType eliteCardReward = getEliteCardForBiome(nextBiome);

        VBox eliteCard = createPathCard(
                "ELITE: " + eliteType.getName().toUpperCase(),
                "HIGH RISK",
                "/images/icons/tier_elite.png",
                "★",
                eliteType.getName(),
                "HP: " + eliteType.getMaxHp() + "  |  Armor: " + eliteType.getArmor() + "\n+60% Gold & Choice of 3 Elite Cards.",
                "/images/icons/tier_elite.png",
                "3 Elite Twists",
                "/images/icons/icon_gold.png",
                "+60% Gold",
                "#bb9af7",
                () -> {
                    encounter.setEliteBattle(true);
                    encounter.lvlIncrease();
                    onStartBattle.run();
                }
        );

        Tooltip eliteTip = new Tooltip(
                "Elite Encounter: " + eliteType.getName() + " (HP " + eliteType.getMaxHp() + ", Armor " + eliteType.getArmor() + ")\n"
                        + "• +60% Bonus Gold reward\n"
                        + "• Choose 1 of 3 unique " + eliteType.getName() + " cards in post-battle draft"
        );
        eliteTip.setShowDelay(Duration.millis(120));
        Tooltip.install(eliteCard, eliteTip);

        String prepTargetText = showPreElitePrep
                ? "then choose your Node 2 path!"
                : "then face the Act " + nextAct + " Boss!";

        int healAmount = Math.max(1, (int) Math.round(player.getMaxHealth() * GameBalance.REST_HEAL_PERCENT));
        VBox restCard = createPathCard(
                "CAMPFIRE REST",
                showPreElitePrep ? "MID-ACT CAMP" : "BOSS PREPARATION",
                "/images/icons/icon_heart.png",
                "❤",
                null,
                "Recover +" + healAmount + " HP (35% Max HP),\n" + prepTargetText,
                "/images/icons/icon_heart.png",
                "+" + healAmount + " HP",
                "/images/icons/icon_attack.png",
                "Free Burn",
                "#9ece6a",
                () -> {
                    player.restoreHealth(healAmount);
                    onRest.run();
                }
        );

        VBox shopCard = createPathCard(
                "MERCHANT SHOP",
                showPreElitePrep ? "MID-ACT OUTPOST" : "BOSS PREPARATION",
                "/images/icons/icon_backpack.png",
                "🎒",
                null,
                "Buy potions, gear or upgrades,\n" + prepTargetText,
                "/images/icons/item_heal_potion.png",
                "Supplies",
                "/images/icons/tier_2.png",
                "Upgrades",
                "#7dcfff",
                onShop
        );
        if (showPreElitePrep || stepInAct == 4) {
            pathCardsRow.getChildren().addAll(restCard, shopCard);
        } else if (stepInAct == 2) {
            pathCardsRow.getChildren().addAll(battleCard, eliteCard);
        } else {
            pathCardsRow.getChildren().addAll(battleCard);
        }
        mainLayout.getChildren().addAll(topHeaderPanel, pathCardsRow);
        getChildren().addAll(darkBackdrop, atmosphereLayer, mainLayout);
    }
    private Label createMiniStatLabel(String text, String colorHex) {
        Label lbl = new Label(text);
        lbl.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 12.5px; -fx-font-weight: bold; -fx-text-fill: " + colorHex + ";");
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
    private CardType getEliteCardForBiome(Biome biome) {
        EnemyType elite = getEliteForBiome(biome);
        for (CardType card : CardType.values()) {
            if (card.getTier() == CardType.CardTier.ELITE && card.getSourceEnemy() == elite) {
                return card;
            }
        }
        return CardType.ELITE_LIONFISH;
    }
    private HBox createActTimelineNode(int nextAct, int stepInAct) {
        HBox timeline = new HBox(0);
        timeline.setAlignment(Pos.CENTER);
        timeline.setPadding(new Insets(7, 16, 7, 16));
        timeline.setStyle("-fx-background-color: rgba(14, 16, 26, 0.90); "
                + "-fx-border-color: #292e42; -fx-border-width: 1.4; "
                + "-fx-border-radius: 13; -fx-background-radius: 13;");
        for (int step = 1; step <= 4; step++) {
            boolean isBossStep = (step == 4);
            boolean isCompleted = (step < stepInAct);
            boolean isNext = (step == stepInAct);
            String stepText = isBossStep ? "★ ACT " + nextAct + " BOSS ★" : "Node " + step;
            String bgStyle = isNext
                    ? (isBossStep
                    ? "linear-gradient(to bottom, #f7768e, #be185d)"
                    : "linear-gradient(to bottom, #7aa2f7, #2563eb)")
                    : (isCompleted ? "rgba(158, 206, 106, 0.16)" : "#16161e");
            String textColor = isNext ? "#ffffff" : (isCompleted ? "#9ece6a" : "#565f89");
            String borderColor = isNext ? "#e0af68" : (isCompleted ? "#9ece6a88" : "#292e42");
            Label stepLbl = new Label(isCompleted ? "✓ " + stepText : stepText);
            stepLbl.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 12.5px; -fx-font-weight: bold; -fx-text-fill: " + textColor + "; "
                    + "-fx-background-color: " + bgStyle + "; -fx-border-color: " + borderColor + "; "
                    + "-fx-border-width: 1.6; -fx-padding: 6 14; -fx-background-radius: 9; -fx-border-radius: 9;");
            if (isNext) {
                DropShadow activeGlow = new DropShadow(14, Color.web(isBossStep ? "#f7768e" : "#7aa2f7"));
                activeGlow.setSpread(0.35);
                stepLbl.setEffect(activeGlow);
            }
            timeline.getChildren().add(stepLbl);
            if (step < 4) {
                Region connector = new Region();
                connector.setPrefSize(28, 3);
                connector.setMaxHeight(3);
                String lineColor = isCompleted ? "#9ece6a" : "#292e42";
                connector.setStyle("-fx-background-color: " + lineColor + "; -fx-background-radius: 2;");
                timeline.getChildren().add(connector);
            }
        }
        return timeline;
    }
    private VBox createPathCard(String titleText, String tagText, String iconPath, String fallbackGlyph,
                                String previewEnemyName, String descText,
                                String rewardIcon1, String rewardText1,
                                String rewardIcon2, String rewardText2,
                                String accentColor, Runnable onSelect) {
        VBox card = new VBox(12);
        card.setAlignment(Pos.TOP_CENTER);
        card.setPadding(new Insets(18, 18, 18, 18));
        card.setPrefSize(272, 356);
        card.setMinSize(272, 356);
        card.setMaxSize(272, 356);
        String baseStyle = "-fx-background-color: linear-gradient(to bottom, rgba(18, 22, 36, 0.48), rgba(11, 13, 22, 0.68)); "
                + "-fx-border-color: " + accentColor + "66; -fx-border-width: 1.5; -fx-border-radius: 18; -fx-background-radius: 18; -fx-cursor: hand;";
        String hoverStyle = "-fx-background-color: linear-gradient(to bottom, rgba(36, 42, 68, 0.98), rgba(18, 21, 36, 0.99)); "
                + "-fx-border-color: #fde047; "
                + "-fx-border-width: 2.5; -fx-border-radius: 18; -fx-background-radius: 18; -fx-cursor: hand;";
        DropShadow baseShadow = new DropShadow(16, Color.color(0, 0, 0, 0.82));
        DropShadow hoverShadow = new DropShadow(24, Color.web(accentColor, 0.68));
        hoverShadow.setSpread(0.2);
        card.setStyle(baseStyle);
        card.setEffect(baseShadow);
        Label tagLbl = new Label(tagText);
        tagLbl.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 10.5px; -fx-font-weight: bold; -fx-text-fill: " + accentColor + "; "
                + "-fx-background-color: rgba(13, 15, 24, 0.88); -fx-padding: 3 11; "
                + "-fx-background-radius: 8; -fx-border-color: " + accentColor + "55; -fx-border-radius: 8;");
        Label title = new Label(titleText);
        title.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #ffffff;");
        title.setEffect(new DropShadow(6, Color.BLACK));
        double medallionSize = 128;
        StackPane medallion = new StackPane();
        medallion.setPrefSize(medallionSize, medallionSize);
        medallion.setMinSize(medallionSize, medallionSize);
        medallion.setMaxSize(medallionSize, medallionSize);
        medallion.setStyle("-fx-background-color: radial-gradient(center 50% 45%, radius 65%, " + accentColor + "33, #111422); "
                + "-fx-border-color: " + accentColor + "; -fx-border-width: 2.2; "
                + "-fx-border-radius: 64; -fx-background-radius: 64;");
        medallion.setEffect(new DropShadow(14, Color.web(accentColor, 0.45)));
        Circle innerRing = new Circle(56, Color.TRANSPARENT);
        innerRing.setStroke(Color.web(accentColor, 0.28));
        innerRing.setStrokeWidth(1.2);
        medallion.getChildren().add(innerRing);
        if (previewEnemyName != null) {
            Node enemyPreview = SpriteLoader.loadEnemySprite(previewEnemyName, 112);
            CombatAnimator.startIdleAnimation(enemyPreview, false);
            medallion.getChildren().add(enemyPreview);
        } else {
            ImageView iv = UIUtils.loadImageView(iconPath, 68, 68);
            if (iv != null) {
                iv.setEffect(new DropShadow(10, Color.BLACK));
                medallion.getChildren().add(iv);
            } else {
                Label fallbackLbl = new Label(fallbackGlyph);
                fallbackLbl.setStyle("-fx-font-size: 40px; -fx-font-weight: bold; -fx-text-fill: " + accentColor + ";");
                medallion.getChildren().add(fallbackLbl);
            }
        }
        Label desc = new Label(descText);
        desc.setWrapText(true);
        desc.setTextAlignment(TextAlignment.CENTER);
        desc.setAlignment(Pos.CENTER);
        desc.setMinHeight(42);
        desc.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 12.5px; -fx-text-fill: #dce3f9;");
        HBox rewardPill = new HBox(7);
        rewardPill.setMaxWidth(Double.MAX_VALUE);
        rewardPill.setAlignment(Pos.CENTER);
        rewardPill.setStyle("-fx-background-color: rgba(12, 14, 22, 0.92); -fx-padding: 6 10; "
                + "-fx-background-radius: 10; -fx-border-color: " + accentColor + "44; -fx-border-radius: 10;");
        rewardPill.getChildren().addAll(
                buildRewardPart(rewardIcon1, rewardText1, accentColor),
                createDividerLbl(accentColor),
                buildRewardPart(rewardIcon2, rewardText2, accentColor)
        );
        card.getChildren().addAll(tagLbl, title, medallion, desc, rewardPill);
        card.setOnMouseEntered(_ -> {
            if (selectionLocked) return;
            SoundManager.play(SoundManager.SoundEffect.CARD_HOVER);
            card.setStyle(hoverStyle);
            card.setEffect(hoverShadow);
            card.setScaleX(1.04);
            card.setScaleY(1.04);
            card.setTranslateY(-4);
        });
        card.setOnMouseExited(_ -> {
            if (selectionLocked) return;
            card.setStyle(baseStyle);
            card.setEffect(baseShadow);
            card.setScaleX(1.0);
            card.setScaleY(1.0);
            card.setTranslateY(0);
        });
        card.setOnMouseClicked(_ -> {
            if (selectionLocked) return;
            selectionLocked = true;
            SoundManager.play(SoundManager.SoundEffect.CARD_PICK);
            try {
                onSelect.run();
            } catch (Throwable t) {
                selectionLocked = false;
                t.printStackTrace();
            }
        });
        return card;
    }
    private HBox buildRewardPart(String iconPath, String text, String accentColor) {
        HBox part = new HBox(4);
        part.setAlignment(Pos.CENTER);
        ImageView iv = UIUtils.loadImageView(iconPath, 15, 15);
        if (iv != null) {
            part.getChildren().add(iv);
        }
        Label lbl = new Label(text);
        lbl.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 11.5px; -fx-font-weight: bold; -fx-text-fill: " + accentColor + ";");
        part.getChildren().add(lbl);
        return part;
    }
    private Label createDividerLbl(String accentColor) {
        Label sep = new Label("|");
        sep.setStyle("-fx-font-size: 11px; -fx-text-fill: " + accentColor + "66;");
        return sep;
    }
}