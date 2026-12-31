package se.william.firstgameturnbasedcard.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.CacheHint;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.GaussianBlur;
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
    private static final double INTEL_CARD_W = 128;
    private static final double INTEL_CARD_H = 172;

    public record CombatViewRefs(
            Node heroVisualNode,
            Pane floatingTextLayer,
            Label bannerLabel,
            Map<Enemy, Node> enemyVisualMap
    ) {
    }

    public record ArenaBackdropCache(
            ImageView bgView,
            Pane depthLighting,
            Region floorMoodShadow,
            Pane atmosphereParticles,
            Pane fgProps,
            ImageView fgOverlay
    ) {
    }

    public static ArenaBackdropCache createBackdropCache(int currentAct, Biome currentBiome, boolean isBossFight) {
        ImageView bgView = SpriteLoader.loadActBackgroundImage(currentAct, isBossFight);
        if (bgView != null) {
            bgView.setPreserveRatio(false);
            bgView.setSmooth(true);
            bgView.setOpacity(0.96);

            ColorAdjust bgTone = new ColorAdjust();
            bgTone.setBrightness(-0.05);
            bgTone.setContrast(0.04);
            bgTone.setSaturation(-0.14);
            GaussianBlur bgDepthBlur = new GaussianBlur(2.3);
            bgDepthBlur.setInput(bgTone);
            bgView.setEffect(bgDepthBlur);
            bgView.setCache(true);
            bgView.setCacheHint(CacheHint.SPEED);
        }

        Pane depthLighting = ArenaAtmosphereEffect.createDepthLightingLayer(currentBiome, isBossFight);

        Region floorMoodShadow = new Region();
        floorMoodShadow.setMouseTransparent(true);
        floorMoodShadow.setStyle(
                "-fx-background-color: linear-gradient(to bottom, "
                        + "rgba(6, 8, 14, 0.34) 0%, "
                        + "rgba(6, 8, 14, 0.04) 42%, "
                        + "rgba(6, 8, 14, 0.28) 68%, "
                        + "rgba(6, 8, 14, 0.52) 100%);"
        );
        floorMoodShadow.setCache(true);
        floorMoodShadow.setCacheHint(CacheHint.SPEED);

        Pane atmosphereParticles = ArenaAtmosphereEffect.createForBiome(currentBiome, isBossFight);

        Pane fgProps = ArenaAtmosphereEffect.createForegroundPropsLayer(currentBiome, isBossFight);
        fgProps.setEffect(new GaussianBlur(1.6));

        ImageView fgOverlay = SpriteLoader.loadBiomeForegroundImage(currentBiome, isBossFight);
        if (fgOverlay != null) {
            fgOverlay.setPreserveRatio(false);
            fgOverlay.setSmooth(true);
            fgOverlay.setMouseTransparent(true);
            fgOverlay.setEffect(new GaussianBlur(1.4));
            fgOverlay.setCache(true);
            fgOverlay.setCacheHint(CacheHint.SPEED);
        }

        return new ArenaBackdropCache(bgView, depthLighting, floorMoodShadow, atmosphereParticles, fgProps, fgOverlay);
    }

    private static StackPane createHeroIntelCard(Player player, int currentAct) {
        String accentHex = "#9ece6a";
        StackPane card = new StackPane();
        card.setPrefSize(INTEL_CARD_W, INTEL_CARD_H);
        card.setMinSize(INTEL_CARD_W, INTEL_CARD_H);
        card.setMaxSize(INTEL_CARD_W, INTEL_CARD_H);
        card.setStyle("-fx-background-color: #16161e; -fx-border-color: " + accentHex + "; "
                + "-fx-border-width: 2.2; -fx-border-radius: 10; -fx-background-radius: 10;");
        card.setEffect(new DropShadow(12, Color.BLACK));
        card.setCache(true);
        card.setCacheHint(CacheHint.QUALITY);

        double innerW = INTEL_CARD_W - 4;
        double innerH = INTEL_CARD_H - 4;
        StackPane portraitHolder = buildCoverPortrait(
                SpriteLoader.loadHeroPortrait(player.getPlayerClass(), currentAct, innerW, innerH),
                innerW,
                innerH
        );

        card.getChildren().add(portraitHolder);
        Region vignette = new Region();
        vignette.setPrefSize(innerW, innerH);
        vignette.setStyle("-fx-background-color: linear-gradient(to bottom, rgba(12,16,28,0.58) 0%, rgba(12,16,28,0.02) 38%, rgba(12,16,28,0.06) 64%, rgba(10,13,22,0.78) 100%); -fx-background-radius: 8;");
        card.getChildren().add(vignette);
        VBox content = new VBox(4);
        content.setAlignment(Pos.TOP_CENTER);
        content.setPadding(new Insets(5, 5, 6, 5));
        Label nameLbl = new Label(player.getPlayerName());
        nameLbl.setMaxWidth(Double.MAX_VALUE);
        nameLbl.setAlignment(Pos.CENTER);
        nameLbl.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 10.5px; -fx-font-weight: bold; "
                + "-fx-text-fill: #f8fafc; -fx-background-color: rgba(12, 16, 28, 0.44); "
                + "-fx-padding: 2.5 5; -fx-background-radius: 6; -fx-border-color: " + accentHex + "55; -fx-border-radius: 6;");
        HBox subCornerRow = new HBox(4);
        subCornerRow.setAlignment(Pos.CENTER);
        HBox dodgeCorner = createMiniCornerPill("/images/icons/icon_dodge.png", "»", player.getBaseDodge() + "%", "#9ece6a");
        Region cornerGap = new Region();
        HBox.setHgrow(cornerGap, Priority.ALWAYS);
        HBox armorCorner = createMiniCornerPill("/images/icons/icon_armor.png", "⛨", String.valueOf(player.getBaseArmor()), "#7dcfff");
        subCornerRow.getChildren().addAll(dodgeCorner, cornerGap, armorCorner);
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        VBox bottomPills = new VBox(3);
        bottomPills.setAlignment(Pos.CENTER);
        if (player.getPoisonResistancePercent() > 0) {
            HBox resPill = createTranslucentStatPill("/images/icons/icon_poison_res.png", "🛡☠", player.getPoisonResistancePercent() + "%", "#bb9af7");
            bottomPills.getChildren().add(resPill);
        }
        if (!player.getUniqueItems().isEmpty()) {
            for (ItemType unique : player.getUniqueItems()) {
                String shortUniqueName = (unique == ItemType.RING_OF_REGEN) ? "Regen Ring" : unique.getItemName();
                Label uLbl = new Label("★ " + shortUniqueName + " (+" + unique.getEffectPower() + ")");
                uLbl.setStyle("-fx-font-size: 9px; -fx-text-fill: #fde047; -fx-font-weight: bold; "
                        + "-fx-background-color: rgba(12, 16, 28, 0.42); -fx-padding: 1.5 5; "
                        + "-fx-background-radius: 5; -fx-border-color: #e0af6855; -fx-border-radius: 5;");
                bottomPills.getChildren().add(uLbl);
            }
        }
        content.getChildren().addAll(nameLbl, subCornerRow, spacer, bottomPills);
        card.getChildren().add(content);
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
        if (player.getArmorPenetration() > 0) {
            tooltipBody.append("Armor Penetration: ").append(player.getArmorPenetration()).append("\n");
        }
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

    public static CombatViewRefs buildCombatLayout(
            BorderPane contentPane,
            Player player,
            EncounterLogic encounter,
            Enemy selectedTarget,
            Map<Enemy, Integer> enemyMaxHpMap,
            boolean isEnemyTurnRunning,
            String statusBannerText,
            ArenaBackdropCache backdropCache,
            Consumer<Enemy> onSelectTarget,
            IntConsumer onPlayCard,
            Runnable onOpenInventory,
            Runnable onEndTurn,
            Runnable onActivateDodgeBoost,
            Runnable onUseClassAbility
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

        // Återanvänd cachade bakgrunds- & partikellager så de aldrig ritas om vid kortspel/målval!
        ArenaBackdropCache backdrop = (backdropCache != null)
                ? backdropCache
                : createBackdropCache(currentAct, currentBiome, isBossFight);

        if (backdrop.bgView() != null) {
            backdrop.bgView().fitWidthProperty().bind(arenaStack.widthProperty());
            backdrop.bgView().fitHeightProperty().bind(arenaStack.heightProperty());
            arenaStack.getChildren().add(backdrop.bgView());
        }

        arenaStack.getChildren().add(backdrop.depthLighting());

        backdrop.floorMoodShadow().prefWidthProperty().bind(arenaStack.widthProperty());
        backdrop.floorMoodShadow().prefHeightProperty().bind(arenaStack.heightProperty());
        arenaStack.getChildren().add(backdrop.floorMoodShadow());

        arenaStack.getChildren().add(backdrop.atmosphereParticles());

        BorderPane arenaContent = new BorderPane();

        // 1. STRIDSFÄLTETS NODER
        HBox battlefield = new HBox(16);
        battlefield.setAlignment(Pos.BOTTOM_LEFT);
        battlefield.setPadding(new Insets(0, 40, 1, 220));
        battlefield.setMinWidth(0);
        battlefield.maxWidthProperty().bind(arenaStack.widthProperty());
        battlefield.setMinHeight(0);
        battlefield.setPickOnBounds(false);

        VBox heroVisualNode = CombatArenaComponents.createHeroArenaNode(player, currentAct, encounter.getEnemies());
        heroVisualNode.setViewOrder(-2.0);

        Region heroEnemyGap = new Region();
        heroEnemyGap.setMinWidth(100);
        heroEnemyGap.setPrefWidth(100);
        heroEnemyGap.setMouseTransparent(true);

        HBox enemiesRow = new HBox(14);
        enemiesRow.setAlignment(Pos.BOTTOM_LEFT);
        enemiesRow.setMaxHeight(Region.USE_PREF_SIZE);
        enemiesRow.setPickOnBounds(false);

        HBox portalsRow = new HBox(26);
        portalsRow.setAlignment(Pos.BOTTOM_CENTER);
        portalsRow.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        portalsRow.setTranslateY(-230);
        portalsRow.setTranslateX(140);
        portalsRow.setPickOnBounds(false);

        Map<Enemy, Node> enemyVisualMap = new HashMap<>();
        List<Enemy> aliveEnemies = new ArrayList<>();
        boolean tauntBlockerSeen = false;

        for (Enemy enemy : encounter.getEnemies()) {
            if (!enemy.isAlive()) continue;
            boolean isProtected = tauntBlockerSeen && enemy.getType() != EnemyType.ASTRAL_PORTAL;
            if (enemy.hasActiveTaunt()) {
                tauntBlockerSeen = true;
            }
            int auraBonus = encounter.getAllyDamageAuraBonus(enemy);
            int poisonAuraBonus = encounter.getAllyPoisonAuraBonus(enemy);
            VBox enemyNode = EnemyArenaNode.create(
                    enemy,
                    isBossFight,
                    selectedTarget,
                    enemyMaxHpMap,
                    isEnemyTurnRunning,
                    auraBonus,
                    poisonAuraBonus,
                    player.getArmorPenetration(),
                    isProtected,
                    onSelectTarget
            );
            enemyVisualMap.put(enemy, enemyNode);
            if (enemy.getType() == EnemyType.ASTRAL_PORTAL) {
                enemyNode.setScaleX(0.86);
                enemyNode.setScaleY(0.86);
                portalsRow.getChildren().add(enemyNode);
            } else {
                enemiesRow.getChildren().add(enemyNode);
                aliveEnemies.add(enemy);
            }
        }

        Region rightArenaSpacer = new Region();
        HBox.setHgrow(rightArenaSpacer, Priority.ALWAYS);
        rightArenaSpacer.setMouseTransparent(true);

        battlefield.getChildren().addAll(heroVisualNode, heroEnemyGap, enemiesRow, rightArenaSpacer);

        StackPane centerBattleStack = new StackPane(portalsRow, battlefield);
        centerBattleStack.setAlignment(Pos.BOTTOM_CENTER);
        centerBattleStack.setMinHeight(0);
        centerBattleStack.setPickOnBounds(false);

        if (encounter.isInAstralRift()) {
            int turns = encounter.getAstralRiftTurns();
            boolean meltNext = ((turns + 1) % 3 == 0);
            int turnsUntilMelt = 3 - ((turns + 1) % 3);
            String riftText = meltNext
                    ? "Starfire Dragon (Rift): RIFT MELT (-1 Armor, 2t) NEXT TURN!"
                    : "Starfire Dragon (Rift): Rift Melt in " + turnsUntilMelt + "t";
            String riftHex = meltNext ? "#c084fc" : "#94a3b8";

            HBox riftBadge = new HBox(6);
            riftBadge.setAlignment(Pos.CENTER);
            riftBadge.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
            riftBadge.setStyle("-fx-background-color: rgba(14, 18, 30, 0.90); -fx-padding: 5 14; "
                    + "-fx-background-radius: 10; -fx-border-color: " + riftHex + "; "
                    + "-fx-border-width: " + (meltNext ? "1.8" : "1.3") + "; -fx-border-radius: 10;");
            riftBadge.setEffect(new DropShadow(meltNext ? 12 : 6, meltNext ? Color.web("#c084fc", 0.55) : Color.BLACK));

            ImageView meltIcon = UIUtils.loadImageView("/images/icons/armor_break.png", 18, 18);
            if (meltIcon != null) {
                riftBadge.getChildren().add(meltIcon);
            }

            Label riftLbl = new Label(riftText);
            riftLbl.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: " + riftHex + ";");
            riftBadge.getChildren().add(riftLbl);

            UIUtils.attachRichTooltip(
                    riftBadge,
                    "Astral Rift — Off-Screen Strike",
                    meltNext ? "INCOMING NEXT TURN" : "CHARGING",
                    "Every 3rd turn during the Astral Rift phase, Starfire Dragon melts 1 Armor for 2 turns (0 damage).",
                    riftHex
            );
            StackPane.setAlignment(riftBadge, Pos.TOP_CENTER);
            StackPane.setMargin(riftBadge, new Insets(10, 0, 0, 140));
            centerBattleStack.getChildren().add(riftBadge);
        }

        arenaContent.setCenter(centerBattleStack);

        // 2. TOPP-SEKTOR: Intel-kort
        StackPane topHudStack = new StackPane();
        topHudStack.setPadding(new Insets(54, 40, 0, 220));
        topHudStack.setPickOnBounds(false);

        Label bannerLabel = new Label(statusBannerText != null ? statusBannerText : "");
        bannerLabel.setVisible(false);
        bannerLabel.setManaged(false);

        HBox alignedCardsRow = new HBox(20);
        alignedCardsRow.setAlignment(Pos.TOP_LEFT);
        alignedCardsRow.setPickOnBounds(false);

        StackPane heroIntelCard = createHeroIntelCard(player, currentAct);
        StackPane heroCardSlot = new StackPane(heroIntelCard);
        heroCardSlot.prefWidthProperty().bind(heroVisualNode.widthProperty());
        heroCardSlot.minWidthProperty().bind(heroVisualNode.widthProperty());
        heroCardSlot.maxWidthProperty().bind(heroVisualNode.widthProperty());
        heroCardSlot.setAlignment(Pos.TOP_CENTER);
        heroCardSlot.setPickOnBounds(false);
        attachIntelCardHoverZoom(heroCardSlot, heroIntelCard, "#9ece6a", false);

        Region topHeroEnemyGap = new Region();
        topHeroEnemyGap.setMinWidth(100);
        topHeroEnemyGap.setPrefWidth(100);

        HBox enemyCardsRow = new HBox(14);
        enemyCardsRow.setAlignment(Pos.TOP_LEFT);
        enemyCardsRow.setPickOnBounds(false);

        for (Enemy enemy : aliveEnemies) {
            VBox enemyNode = (VBox) enemyVisualMap.get(enemy);
            boolean isSel = (enemy == selectedTarget);
            boolean isBoss = enemy.isBoss();
            boolean isElite = !isBoss && enemy.getType().isElite();
            String accentHex = enemy.isSubmerged() ? "#38bdf8" : (isSel ? "#f7768e" : (isBoss ? "#fde047" : (isElite ? "#bb9af7" : "#7aa2f7")));
            int auraBonus = encounter.getAllyDamageAuraBonus(enemy);

            StackPane enemyIntelCard = createEnemyIntelCard(enemy, isSel, isEnemyTurnRunning, auraBonus, onSelectTarget);
            StackPane enemyCardSlot = new StackPane(enemyIntelCard);
            enemyCardSlot.prefWidthProperty().bind(enemyNode.widthProperty());
            enemyCardSlot.minWidthProperty().bind(enemyNode.widthProperty());
            enemyCardSlot.maxWidthProperty().bind(enemyNode.widthProperty());
            enemyCardSlot.setAlignment(Pos.TOP_CENTER);
            enemyCardSlot.setPickOnBounds(false);
            attachIntelCardHoverZoom(enemyCardSlot, enemyIntelCard, accentHex, isSel);
            enemyCardsRow.getChildren().add(enemyCardSlot);
        }

        Region topRightSpacer = new Region();
        HBox.setHgrow(topRightSpacer, Priority.ALWAYS);
        alignedCardsRow.getChildren().addAll(heroCardSlot, topHeroEnemyGap, enemyCardsRow, topRightSpacer);
        topHudStack.getChildren().add(alignedCardsRow);
        arenaContent.setTop(topHudStack);
// 3. BOTTENPANEL (Delegerad till CombatBottomBar)
        BorderPane bottomBar = CombatBottomBar.build(
                player,
                selectedTarget,
                encounter.getEnemies(),
                isEnemyTurnRunning,
                onPlayCard,
                onOpenInventory,
                onEndTurn,
                onActivateDodgeBoost,
                onUseClassAbility
        );
        bottomBar.minWidthProperty().bind(arenaStack.widthProperty());
        bottomBar.prefWidthProperty().bind(arenaStack.widthProperty());
        bottomBar.maxWidthProperty().bind(arenaStack.widthProperty());
        arenaContent.setBottom(bottomBar);
        // Hjältens botten-stats & rundbuffar: låses dynamiskt mot fotplattans vänsterkant i skärmkoordinater
        VBox heroSubHud = CombatBottomBar.createHeroBottomStatsAndBuffs(player, encounter.getEnemies());
        heroSubHud.setAlignment(Pos.TOP_RIGHT);
        for (javafx.scene.Node child : heroSubHud.getChildren()) {
            if (child instanceof HBox hbox) {
                hbox.setAlignment(Pos.CENTER_RIGHT);
            } else if (child instanceof VBox vbox) {
                vbox.setAlignment(Pos.TOP_RIGHT);
                for (javafx.scene.Node r : vbox.getChildren()) {
                    if (r instanceof HBox rb) rb.setAlignment(Pos.CENTER_RIGHT);
                }
            }
        }

        Pane subHudLayer = new Pane(heroSubHud);
        subHudLayer.setPickOnBounds(false);
        subHudLayer.setViewOrder(-1.5);

        heroSubHud.setManaged(false);
        Runnable syncSubHudPosition = () -> {
            heroSubHud.applyCss();
            heroSubHud.autosize();
            double hudWidth = heroSubHud.prefWidth(-1);
            if (hudWidth <= 0) {
                hudWidth = heroSubHud.getBoundsInLocal().getWidth();
            }
            heroSubHud.setLayoutX(235.0 - hudWidth);

            double totalH = subHudLayer.getHeight() > 0 ? subHudLayer.getHeight() : contentPane.getHeight();
            if (totalH > 0) {
                heroSubHud.setLayoutY(totalH - 192.0 + 8.0);
            }
        };

        // Beräkna och lås exakt X/Y direkt synkront före första bildrutan (eliminerar 1-frame-hoppet vid refreshScreen!)
        syncSubHudPosition.run();

        heroSubHud.widthProperty().addListener((_, _, _) -> syncSubHudPosition.run());
        subHudLayer.widthProperty().addListener((_, _, _) -> syncSubHudPosition.run());
        subHudLayer.heightProperty().addListener((_, _, _) -> syncSubHudPosition.run());

        arenaContent.setPickOnBounds(false);
        arenaContent.setViewOrder(-1.0);
        Pane floatingTextLayer = new Pane();
        floatingTextLayer.setMouseTransparent(true);
        floatingTextLayer.setViewOrder(-2.0);
        Pane fgProps = backdrop.fgProps();
        ImageView fgOverlay = backdrop.fgOverlay();
        if (fgOverlay != null) {
            fgOverlay.fitWidthProperty().bind(arenaStack.widthProperty());
            fgOverlay.fitHeightProperty().bind(arenaStack.heightProperty());
            if (ArenaAtmosphereEffect.shouldRenderPropsBehindOverlay(currentBiome, isBossFight)) {
                arenaStack.getChildren().addAll(arenaContent, subHudLayer, fgProps, fgOverlay, floatingTextLayer);
            } else {
                arenaStack.getChildren().addAll(arenaContent, fgOverlay, subHudLayer, fgProps, floatingTextLayer);
            }
        } else {
            arenaStack.getChildren().addAll(arenaContent, subHudLayer, fgProps, floatingTextLayer);
        }
        contentPane.setCenter(arenaStack);
        contentPane.setBottom(null);
        return new CombatViewRefs(heroVisualNode, floatingTextLayer, bannerLabel, enemyVisualMap);
    }

    private static StackPane createEnemyIntelCard(
            Enemy enemy,
            boolean isSelected,
            boolean isEnemyTurnRunning,
            int auraDamageBonus,
            Consumer<Enemy> onSelectTarget

    ) {
        boolean isBoss = enemy.isBoss();
        boolean isElite = !isBoss && enemy.getType().isElite();
        boolean isSubmerged = enemy.isSubmerged();
        String accentHex = isSubmerged ? "#38bdf8" : (isSelected ? "#f7768e" : (isBoss ? "#fde047" : (isElite ? "#bb9af7" : "#7aa2f7")));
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
        card.setCache(true);
        card.setCacheHint(CacheHint.QUALITY);
        double innerW = INTEL_CARD_W - 4;
        double innerH = INTEL_CARD_H - 4;
        StackPane portraitHolder = buildCoverPortrait(
                SpriteLoader.loadEnemyPortrait(enemy.getEnemyName(), innerW, innerH),
                innerW,
                innerH
        );
        card.getChildren().add(portraitHolder);
        Region vignette = new Region();
        vignette.setPrefSize(innerW, innerH);
        vignette.setStyle("-fx-background-color: linear-gradient(to bottom, rgba(12,16,28,0.58) 0%, rgba(12,16,28,0.02) 38%, rgba(12,16,28,0.06) 64%, rgba(10,13,22,0.78) 100%); -fx-background-radius: 8;");
        card.getChildren().add(vignette);
        VBox content = new VBox(4);
        content.setAlignment(Pos.TOP_CENTER);
        content.setPadding(new Insets(5, 5, 6, 5));
        Label nameLbl = new Label(enemy.getDisplayName());
        nameLbl.setMaxWidth(Double.MAX_VALUE);
        nameLbl.setAlignment(Pos.CENTER);
        nameLbl.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 10.5px; -fx-font-weight: bold; "
                + "-fx-text-fill: #f8fafc; -fx-text-alignment: center; -fx-background-color: rgba(12, 16, 28, 0.44); "
                + "-fx-padding: 2.5 5; -fx-background-radius: 6; -fx-border-color: " + accentHex + "55; -fx-border-radius: 6;");
        String dmgRange = (enemy.getType().getMinDamage() == enemy.getType().getMaxDamage())
                ? String.valueOf(enemy.getType().getMinDamage())
                : enemy.getType().getMinDamage() + "-" + enemy.getType().getMaxDamage();
        HBox subCornerRow = new HBox(4);
        subCornerRow.setAlignment(Pos.CENTER);
        HBox atkCorner = createMiniCornerPill("/images/icons/icon_attack.png", "⚔", dmgRange, "#f7768e");
        subCornerRow.getChildren().add(atkCorner);
        Region cornerGap = new Region();
        HBox.setHgrow(cornerGap, Priority.ALWAYS);
        subCornerRow.getChildren().add(cornerGap);
        int baseBlock = enemy.getType().getBlock();
        if (baseBlock > 0) {
            HBox blockCorner = createMiniCornerPill("/images/icons/icon_block.png", "◈", String.valueOf(baseBlock), "#7aa2f7");
            subCornerRow.getChildren().add(blockCorner);
        }
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        int baseArmor = enemy.getType().getArmor();
        int resPct = (int) Math.round(enemy.getPoisonResistance() * 100);
        HBox bottomPills = new HBox(4);
        bottomPills.setAlignment(Pos.CENTER);
        if (baseArmor > 0) {
            bottomPills.getChildren().add(
                    createTranslucentStatPill("/images/icons/icon_armor.png", "⛨", String.valueOf(baseArmor), "#7dcfff")
            );
        }
        if (resPct > 0) {
            bottomPills.getChildren().add(
                    createTranslucentStatPill("/images/icons/icon_poison_res.png", "🛡☠", resPct + "%", "#bb9af7")
            );
        }
        content.getChildren().addAll(nameLbl, subCornerRow, spacer, bottomPills);
        card.getChildren().add(content);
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
        String roleTag = isSubmerged ? "ABYSSAL LURE (PHASE 2)" : (isBoss ? "ACT BOSS" : (isElite ? "ELITE FOE" : "ENEMY INTEL"));
        StringBuilder details = new StringBuilder();
        details.append("Base Damage Range: ").append(dmgRange).append("\n");
        details.append("Base Armor: ").append(baseArmor).append("\n");
        details.append("Base Block: ").append(baseBlock).append("\n");
        details.append("Poison Resistance: ").append(resPct).append("%\n");
        details.append("Max Poison Cap: ").append(enemy.getMaxPoisonCap()).append("\n\n");
        details.append(EnemyArenaNode.buildEnemyIntentDetails(enemy, auraDamageBonus));
        UIUtils.attachRichTooltip(card, enemy.getDisplayName(), roleTag, details.toString(), accentHex);
        card.setOnMouseClicked(_ -> {
            if (!isEnemyTurnRunning) {
                onSelectTarget.accept(enemy);
            }
        });
        return card;
    }

    private static HBox createMiniCornerPill(String iconPath, String fallback, String valueText, String accentHex) {
        HBox pill = new HBox(3);
        pill.setAlignment(Pos.CENTER);
        pill.setMinWidth(Region.USE_PREF_SIZE);
        pill.setStyle("-fx-background-color: rgba(12, 16, 28, 0.38); -fx-padding: 1.5 5; "
                + "-fx-background-radius: 6; -fx-border-color: " + accentHex + "66; "
                + "-fx-border-width: 1.0; -fx-border-radius: 6;");
        pill.setEffect(new DropShadow(4, Color.BLACK));
        ImageView icon = UIUtils.loadImageView(iconPath, 11, 11);
        if (icon != null) {
            pill.getChildren().add(icon);
        } else {
            Label fb = new Label(fallback);
            fb.setStyle("-fx-font-size: 9.5px; -fx-font-weight: bold; -fx-text-fill: " + accentHex + ";");
            pill.getChildren().add(fb);
        }
        Label val = new Label(valueText);
        val.setStyle("-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: " + accentHex + ";");
        pill.getChildren().add(val);
        return pill;
    }

    private static HBox createTranslucentStatPill(String iconPath, String fallback, String valueText, String accentHex) {
        HBox pill = new HBox(3);
        pill.setAlignment(Pos.CENTER);
        pill.setMinWidth(Region.USE_PREF_SIZE);
        pill.setStyle("-fx-background-color: rgba(12, 16, 28, 0.36); -fx-padding: 1.5 6; "
                + "-fx-background-radius: 6; -fx-border-color: " + accentHex + "55; "
                + "-fx-border-width: 1.0; -fx-border-radius: 6;");
        pill.setEffect(new DropShadow(4, Color.BLACK));
        ImageView icon = UIUtils.loadImageView(iconPath, 12, 12);
        if (icon != null) {
            pill.getChildren().add(icon);
        } else {
            Label fb = new Label(fallback);
            fb.setStyle("-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: " + accentHex + ";");
            pill.getChildren().add(fb);
        }
        Label val = new Label(valueText);
        val.setStyle("-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: " + accentHex + ";");
        pill.getChildren().add(val);
        return pill;
    }

    public static VBox createHudActionTile(String iconPath, String fallbackGlyph, String labelText,
                                           String accentHex, boolean disabled, Runnable onClick) {
        return CombatBottomBar.createHudActionTile(iconPath, fallbackGlyph, labelText, accentHex, disabled, onClick);
    }

    private static StackPane buildCoverPortrait(Node portrait, double innerW, double innerH) {
        StackPane holder = new StackPane();
        holder.setPrefSize(innerW, innerH);
        holder.setMinSize(innerW, innerH);
        holder.setMaxSize(innerW, innerH);
        holder.setAlignment(Pos.CENTER);
        if (portrait instanceof ImageView iv && iv.getImage() != null) {
            double imgW = iv.getImage().getWidth();
            double imgH = iv.getImage().getHeight();
            if (imgW > 0 && imgH > 0) {
                double targetRatio = innerW / innerH;
                double imgRatio = imgW / imgH;
                double cropW = imgW;
                double cropH = imgH;
                double offsetX = 0;
                double offsetY = 0;
                if (imgRatio > targetRatio) {
                    cropW = imgH * targetRatio;
                    offsetX = (imgW - cropW) / 2.0;
                } else {
                    cropH = imgW / targetRatio;
                    offsetY = (imgH - cropH) * 0.25;
                }
                iv.setViewport(new javafx.geometry.Rectangle2D(offsetX, offsetY, cropW, cropH));
            }
            iv.setPreserveRatio(false);
            iv.setFitWidth(innerW);
            iv.setFitHeight(innerH);
            iv.setSmooth(true);
        }
        Rectangle clip = new Rectangle(innerW, innerH);
        clip.setArcWidth(14);
        clip.setArcHeight(14);
        holder.setClip(clip);
        holder.getChildren().add(portrait);
        return holder;
    }

    private static void attachIntelCardHoverZoom(StackPane slot, StackPane card, String accentHex, boolean isSelected) {
        card.setMouseTransparent(true);
        Region hitZone = new Region();
        hitZone.setPrefSize(INTEL_CARD_W, INTEL_CARD_H);
        hitZone.setMinSize(INTEL_CARD_W, INTEL_CARD_H);
        hitZone.setMaxSize(INTEL_CARD_W, INTEL_CARD_H);
        hitZone.setStyle("-fx-background-color: transparent; -fx-cursor: hand;");
        slot.getChildren().add(hitZone);
        javafx.animation.ScaleTransition scaleIn = new javafx.animation.ScaleTransition(javafx.util.Duration.millis(140), card);
        scaleIn.setToX(1.45);
        scaleIn.setToY(1.45);
        javafx.animation.TranslateTransition moveDown = new javafx.animation.TranslateTransition(javafx.util.Duration.millis(140), card);
        moveDown.setToY(38);
        javafx.animation.ScaleTransition scaleOut = new javafx.animation.ScaleTransition(javafx.util.Duration.millis(140), card);
        scaleOut.setToX(1.0);
        scaleOut.setToY(1.0);
        javafx.animation.TranslateTransition moveUp = new javafx.animation.TranslateTransition(javafx.util.Duration.millis(140), card);
        moveUp.setToY(0);
        DropShadow hoverGlow = new DropShadow(22, Color.web(isSelected ? "#f7768e" : "#fde047", 0.85));
        hoverGlow.setSpread(0.24);
        javafx.scene.effect.Effect originalEffect = card.getEffect();
        hitZone.setOnMouseEntered(_ -> {
            slot.setViewOrder(-10);
            card.setEffect(hoverGlow);
            scaleOut.stop();
            moveUp.stop();
            scaleIn.playFromStart();
            moveDown.playFromStart();
        });
        hitZone.setOnMouseExited(_ -> {
            slot.setViewOrder(0);
            card.setEffect(originalEffect);
            scaleIn.stop();
            moveDown.stop();
            scaleOut.stop();
            moveUp.stop();
            scaleOut.playFromStart();
            moveUp.playFromStart();
        });
        if (card.getOnMouseClicked() != null) {
            hitZone.setOnMouseClicked(card.getOnMouseClicked());
        }
    }
}