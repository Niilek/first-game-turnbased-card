package se.william.firstgameturnbasedcard.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import se.william.firstgameturnbasedcard.model.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

public class CombatViewBuilder {

    private static final String FONT_STACK = "'Segoe UI', 'Inter', 'Helvetica Neue', Arial, sans-serif";
    private static final double INTEL_CARD_W = 124;
    private static final double INTEL_CARD_H = 166;

    public record CombatViewRefs(
            Node heroVisualNode,
            Pane floatingTextLayer,
            Label bannerLabel,
            Map<Enemy, Node> enemyVisualMap
    ) {
    }

    public static CombatViewRefs buildCombatLayout(
            BorderPane contentPane,
            Player player,
            EncounterLogic encounter,
            Enemy selectedTarget,
            Map<Enemy, Integer> enemyMaxHpMap,
            boolean isEnemyTurnRunning,
            String statusBannerText,
            Consumer<Enemy> onSelectTarget,
            IntConsumer onPlayCard,
            Runnable onOpenInventory,
            Runnable onEndTurn,
            Runnable onActivateDodgeBoost
    ) {
        int currentAct = encounter.getCurrentAct();
        Biome currentBiome = encounter.getCurrentBiome();
        boolean isBossFight = (encounter.getLevel() % 4 == 0);

        // --- FULL-BLEED 2D ARENA ---
        StackPane arenaStack = new StackPane();
        arenaStack.setMinSize(0, 0);
        Rectangle arenaClip = new Rectangle();
        arenaClip.widthProperty().bind(arenaStack.widthProperty());
        arenaClip.heightProperty().bind(arenaStack.heightProperty());
        arenaStack.setClip(arenaClip);

        arenaStack.setStyle(UIUtils.getActBackgroundStyle(currentAct));

        ImageView bgView = SpriteLoader.loadActBackgroundImage(currentAct, isBossFight);
        if (bgView != null) {
            bgView.fitWidthProperty().bind(arenaStack.widthProperty());
            bgView.fitHeightProperty().bind(arenaStack.heightProperty());
            bgView.setPreserveRatio(false);
            bgView.setOpacity(0.92);
            arenaStack.getChildren().add(bgView);
        }

        arenaStack.getChildren().add(ArenaAtmosphereEffect.createForAct(currentAct, isBossFight));

        BorderPane arenaContent = new BorderPane();

        // 1. BYGG STRIDSFÄLTETS NODER FÖRST (så att toppkorten kan binda exakt bredd till varje figur)
        HBox battlefield = new HBox(20);
        battlefield.setAlignment(Pos.BOTTOM_CENTER);
        battlefield.setPadding(new Insets(0, 75, 14, 175));

        VBox heroVisualNode = CombatArenaComponents.createHeroArenaNode(player, currentAct);
        Region arenaGap = new Region();
        HBox.setHgrow(arenaGap, Priority.ALWAYS);

        HBox enemiesRow = new HBox(14);
        enemiesRow.setAlignment(Pos.BOTTOM_CENTER);
        enemiesRow.setMaxHeight(Region.USE_PREF_SIZE);

        Map<Enemy, Node> enemyVisualMap = new HashMap<>();
        List<Enemy> aliveEnemies = new ArrayList<>();
        for (Enemy enemy : encounter.getEnemies()) {
            if (enemy.isAlive()) {
                VBox enemyNode = CombatArenaComponents.createEnemyArenaNode(
                        enemy,
                        isBossFight,
                        selectedTarget,
                        enemyMaxHpMap,
                        isEnemyTurnRunning,
                        onSelectTarget
                );
                enemyVisualMap.put(enemy, enemyNode);
                enemiesRow.getChildren().add(enemyNode);
                aliveEnemies.add(enemy);
            }
        }
        battlefield.getChildren().addAll(heroVisualNode, arenaGap, enemiesRow);
        arenaContent.setCenter(battlefield);

        // 2. TOPP-SEKTOR: Korten bundna 1:1 till varje figurs exakta bredd på arenan
        StackPane topHudStack = new StackPane();
        topHudStack.setPadding(new Insets(64, 75, 0, 175));
        topHudStack.setPickOnBounds(false);

        Label bannerLabel = new Label(statusBannerText != null ? statusBannerText : "");
        bannerLabel.setVisible(false);
        bannerLabel.setManaged(false);

        HBox alignedCardsRow = new HBox(20);
        alignedCardsRow.setAlignment(Pos.TOP_CENTER);
        alignedCardsRow.setPickOnBounds(false);

        StackPane heroCardSlot = new StackPane(createHeroIntelCard(player, currentAct));
        heroCardSlot.prefWidthProperty().bind(heroVisualNode.widthProperty());
        heroCardSlot.minWidthProperty().bind(heroVisualNode.widthProperty());
        heroCardSlot.maxWidthProperty().bind(heroVisualNode.widthProperty());
        heroCardSlot.setAlignment(Pos.TOP_CENTER);
        heroCardSlot.setPickOnBounds(false);

        Region topArenaGap = new Region();
        HBox.setHgrow(topArenaGap, Priority.ALWAYS);

        HBox enemyCardsRow = new HBox(14);
        enemyCardsRow.setAlignment(Pos.TOP_CENTER);
        enemyCardsRow.setPickOnBounds(false);

        for (Enemy enemy : aliveEnemies) {
            VBox enemyNode = (VBox) enemyVisualMap.get(enemy);
            StackPane enemyCardSlot = new StackPane(
                    createEnemyIntelCard(enemy, enemy == selectedTarget, isEnemyTurnRunning, onSelectTarget)
            );
            enemyCardSlot.prefWidthProperty().bind(enemyNode.widthProperty());
            enemyCardSlot.minWidthProperty().bind(enemyNode.widthProperty());
            enemyCardSlot.maxWidthProperty().bind(enemyNode.widthProperty());
            enemyCardSlot.setAlignment(Pos.TOP_CENTER);
            enemyCardSlot.setPickOnBounds(false);
            enemyCardsRow.getChildren().add(enemyCardSlot);
        }

        alignedCardsRow.getChildren().addAll(heroCardSlot, topArenaGap, enemyCardsRow);
        topHudStack.getChildren().add(alignedCardsRow);
        arenaContent.setTop(topHudStack);

        // 3. HALVGENOMSKINLIG BOTTENPANEL
        String accentBorder = getBiomeAccentHex(currentBiome);
        BorderPane bottomBar = new BorderPane();
        bottomBar.setPrefHeight(168);
        bottomBar.setMaxHeight(168);
        bottomBar.setPadding(new Insets(6, 20, 6, 20));
        bottomBar.setMaxWidth(Double.MAX_VALUE);
        bottomBar.setStyle("-fx-font-family: " + FONT_STACK + "; "
                + "-fx-background-color: linear-gradient(to bottom, rgba(11, 14, 24, 0.46), rgba(8, 10, 18, 0.74)); "
                + "-fx-border-color: " + accentBorder + "66; -fx-border-width: 1.5 0 0 0;");

        HBox leftBottomBox = new HBox(12);
        leftBottomBox.setAlignment(Pos.CENTER);
        leftBottomBox.setPadding(new Insets(5, 12, 5, 12));
        leftBottomBox.setMaxHeight(Region.USE_PREF_SIZE);
        leftBottomBox.setStyle("-fx-background-color: rgba(14, 17, 28, 0.68); "
                + "-fx-border-color: " + accentBorder + "44; -fx-border-width: 1.2; "
                + "-fx-border-radius: 14; -fx-background-radius: 14;");
        leftBottomBox.getChildren().addAll(
                CombatArenaComponents.createEnergyOrbNode(player),
                CombatArenaComponents.createDrawPileNode(player, () -> GameDialogs.showDeckViewerDialog(player))
        );
        BorderPane.setAlignment(leftBottomBox, Pos.CENTER_LEFT);
        bottomBar.setLeft(leftBottomBox);

        Pane fanHand = CombatArenaComponents.createFanHandNode(player, isEnemyTurnRunning, onPlayCard);
        fanHand.setDisable(isEnemyTurnRunning);
        BorderPane.setAlignment(fanHand, Pos.CENTER);
        bottomBar.setCenter(fanHand);

        HBox rightSection = new HBox(16);
        rightSection.setAlignment(Pos.CENTER_RIGHT);
        rightSection.setPadding(new Insets(0, 12, 0, 0));

        VBox goldColumn = new VBox(3);
        goldColumn.setAlignment(Pos.CENTER);

        ImageView goldIcon = UIUtils.loadImageView("/images/icons/icon_gold.png", 52, 52);
        Label goldValLbl = new Label(String.valueOf(player.getCredits()));
        goldValLbl.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #fde047;");
        goldValLbl.setEffect(new DropShadow(6, Color.BLACK));

        if (goldIcon != null) {
            goldIcon.setEffect(new DropShadow(10, Color.BLACK));
            goldColumn.getChildren().addAll(goldIcon, goldValLbl);
        } else {
            goldColumn.getChildren().add(goldValLbl);
        }

        boolean itemUsed = player.hasUsedItemThisBattle();
        int itemCount = player.getInventory().size();
        boolean bagDisabled = isEnemyTurnRunning || itemUsed || itemCount == 0;

        VBox bagNode = createHudActionTile(
                "/images/icons/icon_backpack.png",
                "🎒",
                itemUsed ? "USED" : "ITEMS (" + itemCount + ")",
                "#38bdf8",
                bagDisabled,
                onOpenInventory
        );

        VBox endTurnNode = createHudActionTile(
                "/images/icons/icon_end_turn.png",
                "⏳",
                "END TURN",
                "#f7768e",
                isEnemyTurnRunning,
                onEndTurn
        );

        rightSection.getChildren().addAll(endTurnNode, bagNode);

        if (player.isHasDodgeBoost() && !player.isUsedDodgeBoost()) {
            VBox dodgeNode = createHudActionTile(
                    "/images/icons/icon_dodge.png",
                    "»",
                    "2X DODGE",
                    "#bb9af7",
                    isEnemyTurnRunning,
                    onActivateDodgeBoost
            );
            rightSection.getChildren().add(dodgeNode);
        }

        rightSection.getChildren().add(goldColumn);
        bottomBar.setRight(rightSection);
        arenaContent.setBottom(bottomBar);

        Pane floatingTextLayer = new Pane();
        floatingTextLayer.setMouseTransparent(true);

        arenaStack.getChildren().addAll(arenaContent, floatingTextLayer);
        contentPane.setCenter(arenaStack);
        contentPane.setBottom(null);

        return new CombatViewRefs(heroVisualNode, floatingTextLayer, bannerLabel, enemyVisualMap);
    }
    /**
     * Hero Intel-kort i exakt samma CardView-stil som spelets Elite-kort.
     */
    /**
     * Hero Intel-kort i exakt samma CardView-stil som spelets Elite-kort.
     */
    private static StackPane createHeroIntelCard(Player player, int currentAct) {
        String accentHex = "#9ece6a";
        StackPane card = new StackPane();
        card.setPrefSize(INTEL_CARD_W, INTEL_CARD_H);
        card.setMinSize(INTEL_CARD_W, INTEL_CARD_H);
        card.setMaxSize(INTEL_CARD_W, INTEL_CARD_H);
        card.setStyle("-fx-background-color: #16161e; -fx-border-color: " + accentHex + "; "
                + "-fx-border-width: 2.2; -fx-border-radius: 10; -fx-background-radius: 10;");
        card.setEffect(new DropShadow(12, Color.BLACK));

        // 1. Porträttbild med bevarade proportioner (ingen vertikal uttänjning)
        double innerW = INTEL_CARD_W - 4;
        double innerH = INTEL_CARD_H - 4;
        StackPane portraitHolder = new StackPane();
        portraitHolder.setPrefSize(innerW, innerH);
        portraitHolder.setMinSize(innerW, innerH);
        portraitHolder.setMaxSize(innerW, innerH);
        portraitHolder.setAlignment(Pos.CENTER);

        Node portrait = SpriteLoader.loadHeroPortrait(currentAct, innerW, innerH);
        if (portrait instanceof ImageView iv && iv.getImage() != null) {
            iv.setPreserveRatio(true);
            double imgW = iv.getImage().getWidth();
            double imgH = iv.getImage().getHeight();
            double imgAspect = imgW / Math.max(1.0, imgH);
            double cardAspect = innerW / innerH;
            // Fyll hela kortet utan att dra ut bilden (cover-skalning)
            if (imgAspect > cardAspect) {
                iv.setFitHeight(innerH);
                iv.setFitWidth(0);
            } else {
                iv.setFitWidth(innerW);
                iv.setFitHeight(0);
            }
        }
        StackPane.setAlignment(portrait, Pos.CENTER);

        Rectangle clip = new Rectangle(innerW, innerH);
        clip.setArcWidth(14);
        clip.setArcHeight(14);
        portraitHolder.setClip(clip);
        portraitHolder.getChildren().add(portrait);
        card.getChildren().add(portraitHolder);


        // 2. CardView-vinjett
        Region vignette = new Region();
        vignette.setPrefSize(INTEL_CARD_W - 4, INTEL_CARD_H - 4);
        vignette.setStyle("-fx-background-color: linear-gradient(to bottom, rgba(16,18,28,0.82) 0%, rgba(16,18,28,0.12) 45%, rgba(16,18,28,0.88) 100%); -fx-background-radius: 8;");
        card.getChildren().add(vignette);

        // 3. Namnbox i toppen + Stat-box i botten
        VBox content = new VBox(4);
        content.setAlignment(Pos.TOP_CENTER);
        content.setPadding(new Insets(5, 5, 5, 5));

        Label nameLbl = new Label(player.getPlayerName());
        nameLbl.setMaxWidth(Double.MAX_VALUE);
        nameLbl.setAlignment(Pos.CENTER);
        nameLbl.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 11px; -fx-font-weight: bold; "
                + "-fx-text-fill: #f8fafc; -fx-background-color: rgba(16,18,28,0.90); "
                + "-fx-padding: 3 5; -fx-background-radius: 6; -fx-border-color: " + accentHex + "66; -fx-border-radius: 6;");

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        VBox effectBox = new VBox(3);
        effectBox.setAlignment(Pos.CENTER);
        effectBox.setPadding(new Insets(4, 5, 4, 5));
        effectBox.setStyle("-fx-background-color: rgba(16, 18, 28, 0.90); -fx-border-color: " + accentHex + "88; "
                + "-fx-border-width: 1.1; -fx-border-radius: 7; -fx-background-radius: 7;");

        HBox row1 = new HBox(4);
        row1.setAlignment(Pos.CENTER);
        row1.getChildren().addAll(
                CombatArenaComponents.createCompactStatPill("/images/icons/icon_dodge.png", "»", player.getBaseDodge() + "%", "#9ece6a"),
                CombatArenaComponents.createCompactStatPill("/images/icons/icon_armor.png", "⛨", String.valueOf(player.getBaseArmor()), "#7dcfff")
        );
        effectBox.getChildren().add(row1);

        if (player.getPoisonResistancePercent() > 0) {
            HBox row2 = new HBox(4);
            row2.setAlignment(Pos.CENTER);
            row2.getChildren().add(
                    CombatArenaComponents.createCompactStatPill("/images/icons/icon_poison_res.png", "🛡☠", player.getPoisonResistancePercent() + "%", "#bb9af7")
            );
            effectBox.getChildren().add(row2);
        }

        if (!player.getUniqueItems().isEmpty()) {
            for (ItemType unique : player.getUniqueItems()) {
                Label uLbl = new Label("★ " + unique.getItemName() + " (+" + unique.getEffectPower() + ")");
                uLbl.setStyle("-fx-font-size: 9px; -fx-text-fill: #e0af68; -fx-font-weight: bold;");
                effectBox.getChildren().add(uLbl);
            }
        }

        content.getChildren().addAll(nameLbl, spacer, effectBox);
        card.getChildren().add(content);

        // 4. Evolutions-badge (Act-tier) i nedre högra hörnet
        String actTierIcon = switch (currentAct) {
            case 1 -> "/images/icons/tier_1.png";
            case 2 -> "/images/icons/tier_2.png";
            case 3 -> "/images/icons/tier_3.png";
            default -> "/images/icons/tier_elite_plus.png";
        };
        ImageView tierBadge = UIUtils.loadImageView(actTierIcon, 24, 24);
        if (tierBadge != null) {
            tierBadge.setEffect(new DropShadow(8, Color.BLACK));
            StackPane.setAlignment(tierBadge, Pos.BOTTOM_RIGHT);
            StackPane.setMargin(tierBadge, new Insets(0, -6, -6, 0));
            card.getChildren().add(tierBadge);
        }

        StringBuilder tooltipBody = new StringBuilder();
        tooltipBody.append("Base Dodge Floor: ").append(player.getBaseDodge()).append("% (Max: ").append(player.getMaxDodge()).append("%)\n");
        tooltipBody.append("Base Armor: ").append(player.getBaseArmor()).append("\n");
        tooltipBody.append("Poison Resistance: ").append(player.getPoisonResistancePercent()).append("%");
        if (!player.getUniqueItems().isEmpty()) {
            tooltipBody.append("\n\nPassive Relics:");
            for (ItemType unique : player.getUniqueItems()) {
                tooltipBody.append("\n★ ").append(unique.getItemName()).append(" (+").append(unique.getEffectPower()).append(")");
            }
        }
        UIUtils.attachRichTooltip(card, player.getPlayerName() + " — Base Profile", "PERMANENT STATS & RELICS", tooltipBody.toString(), accentHex);

        return card;
    }

    /**
     * Klickbart Enemy Intel-kort i exakt samma CardView-stil som spelets Elite-kort,
     * inklusive Tier-badge i hörnet, Bas-skada, Base Armor, Base Block och Poison Resistance.
     */
    private static StackPane createEnemyIntelCard(Enemy enemy, boolean isSelected, boolean isEnemyTurnRunning, Consumer<Enemy> onSelectTarget) {
        boolean isBoss = enemy.isBoss();
        boolean isElite = !isBoss && enemy.getType().isElite();
        String accentHex = isSelected ? "#f7768e" : (isBoss ? "#fde047" : (isElite ? "#bb9af7" : "#7aa2f7"));

        StackPane card = new StackPane();
        card.setPrefSize(INTEL_CARD_W, INTEL_CARD_H);
        card.setMinSize(INTEL_CARD_W, INTEL_CARD_H);
        card.setMaxSize(INTEL_CARD_W, INTEL_CARD_H);
        card.setStyle("-fx-background-color: #16161e; -fx-border-color: " + accentHex + "; "
                + "-fx-border-width: " + (isSelected ? "2.8" : "2.0") + "; "
                + "-fx-border-radius: 10; -fx-background-radius: 10; -fx-cursor: hand;");
        DropShadow shadow = isSelected
                ? new DropShadow(16, Color.web("#f7768e", 0.85))
                : new DropShadow(12, Color.BLACK);
        if (isSelected) shadow.setSpread(0.22);
        card.setEffect(shadow);

        // 1. Porträttbild med bevarade proportioner (ingen vertikal uttänjning)
        double innerW = INTEL_CARD_W - 4;
        double innerH = INTEL_CARD_H - 4;
        StackPane portraitHolder = new StackPane();
        portraitHolder.setPrefSize(innerW, innerH);
        portraitHolder.setMinSize(innerW, innerH);
        portraitHolder.setMaxSize(innerW, innerH);
        portraitHolder.setAlignment(Pos.CENTER);

        Node portrait = SpriteLoader.loadEnemyPortrait(enemy.getEnemyName(), innerW, innerH); // använd loadHeroPortrait i createHeroIntelCard
        if (portrait instanceof ImageView iv && iv.getImage() != null) {
            iv.setPreserveRatio(true);
            double imgW = iv.getImage().getWidth();
            double imgH = iv.getImage().getHeight();
            double imgAspect = imgW / Math.max(1.0, imgH);
            double cardAspect = innerW / innerH;
            // Fyll hela kortet utan att dra ut bilden (cover-skalning)
            if (imgAspect > cardAspect) {
                iv.setFitHeight(innerH);
                iv.setFitWidth(0);
            } else {
                iv.setFitWidth(innerW);
                iv.setFitHeight(0);
            }
        }
        StackPane.setAlignment(portrait, Pos.CENTER);

        Rectangle clip = new Rectangle(innerW, innerH);
        clip.setArcWidth(14);
        clip.setArcHeight(14);
        portraitHolder.setClip(clip);
        portraitHolder.getChildren().add(portrait);
        card.getChildren().add(portraitHolder);


        // 2. CardView-vinjett
        Region vignette = new Region();
        vignette.setPrefSize(INTEL_CARD_W - 4, INTEL_CARD_H - 4);
        vignette.setStyle("-fx-background-color: linear-gradient(to bottom, rgba(16,18,28,0.82) 0%, rgba(16,18,28,0.12) 45%, rgba(16,18,28,0.88) 100%); -fx-background-radius: 8;");
        card.getChildren().add(vignette);

        // 3. Namnbox i toppen + Stat-box i botten
        VBox content = new VBox(4);
        content.setAlignment(Pos.TOP_CENTER);
        content.setPadding(new Insets(5, 5, 5, 5));

        Label nameLbl = new Label(enemy.getEnemyName());
        nameLbl.setWrapText(true);
        nameLbl.setMaxWidth(Double.MAX_VALUE);
        nameLbl.setAlignment(Pos.CENTER);
        nameLbl.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 10.5px; -fx-font-weight: bold; -fx-line-spacing: -1.5px; "
                + "-fx-text-fill: #f8fafc; -fx-text-alignment: center; -fx-background-color: rgba(16,18,28,0.90); "
                + "-fx-padding: 3 5; -fx-background-radius: 6; -fx-border-color: " + accentHex + "66; -fx-border-radius: 6;");

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        VBox effectBox = new VBox(3);
        effectBox.setAlignment(Pos.CENTER);
        effectBox.setPadding(new Insets(4, 5, 4, 5));
        effectBox.setStyle("-fx-background-color: rgba(16, 18, 28, 0.90); -fx-border-color: " + accentHex + "88; "
                + "-fx-border-width: 1.1; -fx-border-radius: 7; -fx-background-radius: 7;");

        String dmgRange = (enemy.getType().getMinDamage() == enemy.getType().getMaxDamage())
                ? String.valueOf(enemy.getType().getMinDamage())
                : enemy.getType().getMinDamage() + "-" + enemy.getType().getMaxDamage();

        HBox row1 = new HBox(4);
        row1.setAlignment(Pos.CENTER);
        row1.getChildren().add(
                CombatArenaComponents.createCompactStatPill("/images/icons/icon_attack.png", "⚔", dmgRange, "#f7768e")
        );

        int baseArmor = enemy.getType().getArmor();
        if (baseArmor > 0) {
            row1.getChildren().add(
                    CombatArenaComponents.createCompactStatPill("/images/icons/icon_armor.png", "⛨", String.valueOf(baseArmor), "#7dcfff")
            );
        }
        effectBox.getChildren().add(row1);

        int baseBlock = enemy.getType().getBlock();
        int resPct = (int) Math.round(enemy.getPoisonResistance() * 100);
        if (baseBlock > 0 || resPct > 0) {
            HBox row2 = new HBox(4);
            row2.setAlignment(Pos.CENTER);
            if (baseBlock > 0) {
                row2.getChildren().add(
                        CombatArenaComponents.createCompactStatPill("/images/icons/icon_block.png", "◈", String.valueOf(baseBlock), "#7aa2f7")
                );
            }
            if (resPct > 0) {
                row2.getChildren().add(
                        CombatArenaComponents.createCompactStatPill("/images/icons/icon_poison_res.png", "🛡☠", resPct + "%", "#bb9af7")
                );
            }
            effectBox.getChildren().add(row2);
        }
        content.getChildren().addAll(nameLbl, spacer, effectBox);
        card.getChildren().add(content);
// 4. Tier-badge i nedre högra hörnet
        String tierFile = isBoss ? "tier_elite_plus.png"
                : (isElite ? "tier_elite.png"
                : (enemy.getType().getCp() > enemy.getType().getAct() ? "tier_2.png" : "tier_1.png"));
        ImageView tierBadge = UIUtils.loadImageView("/images/icons/" + tierFile, isBoss ? 27 : 24, isBoss ? 27 : 24);
        if (tierBadge != null) {
            tierBadge.setEffect(new DropShadow(8, isBoss ? Color.web("#fde047") : Color.BLACK));
            StackPane.setAlignment(tierBadge, Pos.BOTTOM_RIGHT);
            StackPane.setMargin(tierBadge, new Insets(0, -6, -6, 0));
            card.getChildren().add(tierBadge);
        }
        String roleTag = isBoss ? "ACT BOSS" : (isElite ? "ELITE FOE" : "ENEMY INTEL");
        StringBuilder details = new StringBuilder();
        details.append("Base Damage Range: ").append(dmgRange).append("\n");
        details.append("Base Armor: ").append(baseArmor).append("\n");
        details.append("Base Block: ").append(baseBlock).append("\n");
        details.append("Base Poison Resistance: ").append(resPct).append("%\n");
        details.append("Max Poison Cap: ").append(enemy.getMaxPoisonCap()).append("\n\n");
        details.append(EnemyArenaNode.buildEnemyIntentDetails(enemy));
        UIUtils.attachRichTooltip(card, enemy.getEnemyName(), roleTag, details.toString(), accentHex);
        card.setOnMouseClicked(_ -> {
            if (!isEnemyTurnRunning) {
                onSelectTarget.accept(enemy);
            }
        });
        return card;
    }

    private static String getBiomeAccentHex(Biome biome) {
        return switch (biome) {
            case OCEAN -> "#38bdf8";
            case FOREST -> "#4ade80";
            case FORGE -> "#fb923c";
            case TEMPLE -> "#facc15";
            case MOUNTAIN -> "#94a3b8";
            default -> "#e0af68";
        };
    }

    public static VBox createHudActionTile(String iconPath, String fallbackGlyph, String labelText,
                                           String accentHex, boolean disabled, Runnable onClick) {
        VBox tile = new VBox(5);
        tile.setAlignment(Pos.CENTER);
        tile.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        tile.setStyle("-fx-background-color: transparent; "
                + "-fx-opacity: " + (disabled ? "0.45" : "1.0") + "; "
                + "-fx-cursor: " + (disabled ? "default" : "hand") + ";");
        String borderColor = disabled ? "#475569" : accentHex;
        String baseCircleStyle = "-fx-background-color: radial-gradient(center 50% 45%, radius 65%, " + accentHex + "33, rgba(12, 15, 26, 0.94)); "
                + "-fx-border-color: " + borderColor + "; -fx-border-width: 2.2; "
                + "-fx-border-radius: 34; -fx-background-radius: 34;";
        String hoverCircleStyle = "-fx-background-color: radial-gradient(center 50% 45%, radius 65%, " + accentHex + "55, rgba(18, 22, 38, 0.98)); "
                + "-fx-border-color: #fde047; -fx-border-width: 2.6; "
                + "-fx-border-radius: 34; -fx-background-radius: 34;";
        DropShadow baseShadow = new DropShadow(12, Color.color(0, 0, 0, 0.85));
        DropShadow hoverShadow = new DropShadow(20, Color.web(accentHex, 0.78));
        hoverShadow.setSpread(0.22);
        StackPane iconCircle = new StackPane();
        iconCircle.setPrefSize(68, 68);
        iconCircle.setMinSize(68, 68);
        iconCircle.setMaxSize(68, 68);
        iconCircle.setStyle(baseCircleStyle);
        iconCircle.setEffect(baseShadow);
        ImageView iconView = UIUtils.loadImageView(iconPath, 42, 42);
        if (iconView != null) {
            iconView.setEffect(new DropShadow(8, Color.BLACK));
            iconCircle.getChildren().add(iconView);
        } else {
            Label glyph = new Label(fallbackGlyph);
            glyph.setStyle("-fx-font-size: 28px; -fx-text-fill: " + accentHex + ";");
            iconCircle.getChildren().add(glyph);
        }
        Label lbl = new Label(labelText);
        lbl.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 11px; -fx-font-weight: bold; "
                + "-fx-text-fill: " + (disabled ? "#94a3b8" : accentHex) + "; -fx-letter-spacing: 0.4px;");
        lbl.setEffect(new DropShadow(6, Color.BLACK));
        tile.getChildren().addAll(iconCircle, lbl);
        if (!disabled) {
            tile.setOnMouseEntered(_ -> {
                iconCircle.setStyle(hoverCircleStyle);
                iconCircle.setEffect(hoverShadow);
                tile.setScaleX(1.06);
                tile.setScaleY(1.06);
            });
            tile.setOnMouseExited(_ -> {
                iconCircle.setStyle(baseCircleStyle);
                iconCircle.setEffect(baseShadow);
                tile.setScaleX(1.0);
                tile.setScaleY(1.0);
            });
            tile.setOnMouseClicked(_ -> onClick.run());
        }
        return tile;
    }
}