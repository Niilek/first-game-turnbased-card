package se.william.firstgameturnbasedcard.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.CacheHint;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import se.william.firstgameturnbasedcard.model.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

import javafx.scene.effect.BlendMode;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.effect.GaussianBlur;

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
                SpriteLoader.loadHeroPortrait(currentAct, innerW, innerH),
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

        ImageView bgView = SpriteLoader.loadActBackgroundImage(currentAct, isBossFight);
        if (bgView != null) {
            bgView.fitWidthProperty().bind(arenaStack.widthProperty());
            bgView.fitHeightProperty().bind(arenaStack.heightProperty());
            bgView.setPreserveRatio(false);
            bgView.setSmooth(true);
            bgView.setOpacity(0.96);

            // Subtilt skärpedjup: mjukar upp bakgrunden en aning så figurerna kliver fram
            ColorAdjust bgTone = new ColorAdjust();
            bgTone.setBrightness(-0.05);
            bgTone.setContrast(0.04);
            bgTone.setSaturation(-0.14);
            GaussianBlur bgDepthBlur = new GaussianBlur(2.3);
            bgDepthBlur.setInput(bgTone);
            bgView.setEffect(bgDepthBlur);

            arenaStack.getChildren().add(bgView);
        }

        // Vinjett + andande akt-ljus (varmt lavasken i Forge, solgläntor i Forest, djuphavsljus i Ocean)
        Pane depthLighting = ArenaAtmosphereEffect.createDepthLightingLayer(currentBiome, isBossFight);
        arenaStack.getChildren().add(depthLighting);

        // Riktad inomhus-/golvskugga: mörkar ner golvplanet där figurerna står så bakgrundsljuset strålar fram
        Region floorMoodShadow = new Region();
        floorMoodShadow.setMouseTransparent(true);
        floorMoodShadow.prefWidthProperty().bind(arenaStack.widthProperty());
        floorMoodShadow.prefHeightProperty().bind(arenaStack.heightProperty());
        floorMoodShadow.setStyle(
                "-fx-background-color: linear-gradient(to bottom, "
                        + "rgba(6, 8, 14, 0.34) 0%, "
                        + "rgba(6, 8, 14, 0.04) 42%, "
                        + "rgba(6, 8, 14, 0.28) 68%, "
                        + "rgba(6, 8, 14, 0.52) 100%);"
        );
        arenaStack.getChildren().add(floorMoodShadow);

        // Partiklar (bubblor, eldflugor, gnistor, stjärnor/svart hål)
        arenaStack.getChildren().add(ArenaAtmosphereEffect.createForBiome(currentBiome, isBossFight));

        // Partiklar (bubblor, eldflugor, gnistor, stjärnor/svart hål)
        arenaStack.getChildren().add(ArenaAtmosphereEffect.createForBiome(currentBiome, isBossFight));

        BorderPane arenaContent = new BorderPane();
        // 1. BYGG STRIDSFÄLTETS NODER FÖRST
        HBox battlefield = new HBox(20);
        battlefield.setAlignment(Pos.BOTTOM_LEFT);
        // Ändra sista siffran (vänster-padding) från 175 till 290:
        battlefield.setPadding(new Insets(0, 75, 32, 290));
        battlefield.setPickOnBounds(false); // <--- VIKTIGT! Släpper igenom klick till portalerna

        VBox heroVisualNode = CombatArenaComponents.createHeroArenaNode(player, currentAct, encounter.getEnemies());


        // Fast lucka mellan hjälte och främsta fiende
        Region heroEnemyGap = new Region();
        heroEnemyGap.setMinWidth(140);
        heroEnemyGap.setPrefWidth(140);
        heroEnemyGap.setMouseTransparent(true); // <--- Släpper igenom klick

        HBox enemiesRow = new HBox(14);
        enemiesRow.setAlignment(Pos.BOTTOM_LEFT);
        enemiesRow.setMaxHeight(Region.USE_PREF_SIZE);
        enemiesRow.setPickOnBounds(false); // <--- Släpper igenom klick mellan fiender

        // Eget bakgrundslager för Astral Portals (svävar bakom förgrundens fiender)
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

        // Spacer EFTER fienderna så att de fylls på bakåt (åt höger)
        Region rightArenaSpacer = new Region();
        HBox.setHgrow(rightArenaSpacer, Priority.ALWAYS);
        rightArenaSpacer.setMouseTransparent(true); // <--- Släpper igenom klick till portalerna

        battlefield.getChildren().addAll(heroVisualNode, heroEnemyGap, enemiesRow, rightArenaSpacer);

        // Lägg portal-lagret BAKOM battlefield, och förgrunds-overlayen FRAMFÖR striden (men bakom HUD och kort!)
        StackPane centerBattleStack = new StackPane(portalsRow, battlefield);
        centerBattleStack.setAlignment(Pos.BOTTOM_CENTER);
        centerBattleStack.setPickOnBounds(false);

        // Off-screen intent-badge för Starfire Dragon under Astral Rift (Fas 2)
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

        // 2. TOPP-SEKTOR: Korten bundna 1:1 till varje figurs exakta bredd på arenan
        StackPane topHudStack = new StackPane();
        // Ändra sista siffran från 175 till samma siffra (290) så att hjältens Intel-kort linjerar rakt ovanför:
        topHudStack.setPadding(new Insets(62, 75, 0, 290));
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
        topHeroEnemyGap.setMinWidth(140);
        topHeroEnemyGap.setPrefWidth(140);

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

        // 3. LUFTIG HALVGENOMSKINLIG BOTTENPANEL
        BorderPane bottomBar = new BorderPane();
        bottomBar.setPrefHeight(168);
        bottomBar.setMaxHeight(168);
        bottomBar.setPadding(new Insets(6, 26, 6, 26));
        bottomBar.setMaxWidth(Double.MAX_VALUE);
        bottomBar.setStyle("-fx-font-family: " + FONT_STACK + "; "
                + "-fx-background-color: linear-gradient(to top, rgba(10, 14, 24, 0.86) 0%, rgba(10, 14, 24, 0.58) 88%, rgba(10, 14, 24, 0.0) 100%); "
                + "-fx-border-color: rgba(122, 162, 247, 0.38); "
                + "-fx-border-width: 1.5 0 0 0;");

        HBox leftBottomBox = new HBox(18);
        leftBottomBox.setAlignment(Pos.CENTER);
        leftBottomBox.setPadding(new Insets(0, 6, 0, 6));
        leftBottomBox.setMaxHeight(Region.USE_PREF_SIZE);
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
        rightSection.setPadding(new Insets(0, 8, 0, 0));

        VBox goldColumn = new VBox(5);
        goldColumn.setAlignment(Pos.CENTER);

        ImageView goldIcon = UIUtils.loadImageView("/images/icons/icon_gold.png", 74, 74);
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
                    "2X DODGE", "#bb9af7",
                    isEnemyTurnRunning,
                    onActivateDodgeBoost
            );
            rightSection.getChildren().add(dodgeNode);
        }
        VBox classAbilityNode = createClassAbilityTile(
                player,
                selectedTarget,
                encounter.getEnemies(),
                isEnemyTurnRunning,
                onUseClassAbility
        );
        if (classAbilityNode != null) {
            rightSection.getChildren().add(classAbilityNode);
        }

        rightSection.getChildren().add(goldColumn);
        bottomBar.setRight(rightSection);
        arenaContent.setBottom(bottomBar);
        arenaContent.setPickOnBounds(false);
        arenaContent.setViewOrder(-1.0); // Lyfter hela UI:t (Intel-kort, spelkort & bottomBar) framför fgOverlay!

        Pane floatingTextLayer = new Pane();
        floatingTextLayer.setMouseTransparent(true);
        floatingTextLayer.setViewOrder(-2.0); // Skadetext flyger allra längst fram
        //foreground props
        Pane fgProps = ArenaAtmosphereEffect.createForegroundPropsLayer(currentBiome, isBossFight);
        fgProps.setEffect(new GaussianBlur(1.6));

        ImageView fgOverlay = SpriteLoader.loadBiomeForegroundImage(currentBiome, isBossFight);
        if (fgOverlay != null) {
            fgOverlay.fitWidthProperty().bind(arenaStack.widthProperty());
            fgOverlay.fitHeightProperty().bind(arenaStack.heightProperty());
            fgOverlay.setPreserveRatio(false);
            fgOverlay.setSmooth(true);
            fgOverlay.setMouseTransparent(true);
            fgOverlay.setEffect(new GaussianBlur(1.4));

            if (ArenaAtmosphereEffect.shouldRenderPropsBehindOverlay(currentBiome, isBossFight)) {
                arenaStack.getChildren().addAll(arenaContent, fgProps, fgOverlay, floatingTextLayer);
            } else {
                arenaStack.getChildren().addAll(arenaContent, fgOverlay, fgProps, floatingTextLayer);
            }
        } else {
            arenaStack.getChildren().addAll(arenaContent, fgProps, floatingTextLayer);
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

    private static HBox createTranslucentStatPill(String iconPath, String fallback, String valueText, String
            accentHex) {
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
        VBox tile = new VBox(5);
        tile.setAlignment(Pos.CENTER);
        tile.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        tile.setStyle("-fx-background-color: transparent; "
                + "-fx-opacity: " + (disabled ? "0.42" : "1.0") + "; "
                + "-fx-cursor: " + (disabled ? "default" : "hand") + ";");
        String borderColor = disabled ? "rgba(148, 163, 184, 0.35)" : accentHex;
        String baseCircleStyle = "-fx-background-color: rgba(14, 18, 30, 0.42); "
                + "-fx-border-color: " + borderColor + "; -fx-border-width: 1.8; "
                + "-fx-border-radius: 34; -fx-background-radius: 34;";
        String hoverCircleStyle = "-fx-background-color: rgba(20, 26, 42, 0.62); "
                + "-fx-border-color: #fde047; -fx-border-width: 2.2; "
                + "-fx-border-radius: 34; -fx-background-radius: 34;";
        DropShadow baseShadow = new DropShadow(10, Color.color(0, 0, 0, 0.75));
        DropShadow hoverShadow = new DropShadow(18, Color.web(accentHex, 0.72));
        hoverShadow.setSpread(0.18);
        Region outerRing = new Region();
        outerRing.setPrefSize(76, 76);
        outerRing.setMinSize(76, 76);
        outerRing.setMaxSize(76, 76);
        outerRing.setMouseTransparent(true);
        outerRing.setStyle("-fx-background-color: transparent; "
                + "-fx-border-color: " + (disabled ? "rgba(148, 163, 184, 0.18)" : accentHex + "55") + "; "
                + "-fx-border-width: 1.3; -fx-border-radius: 38;");
        StackPane iconCircle = new StackPane();
        iconCircle.setPrefSize(66, 66);
        iconCircle.setMinSize(66, 66);
        iconCircle.setMaxSize(66, 66);
        iconCircle.setStyle(baseCircleStyle);
        iconCircle.setEffect(baseShadow);
        Circle innerClip = new Circle(31, 31, 31);
        iconCircle.setClip(innerClip);
        ImageView iconView = UIUtils.loadImageView(iconPath, 52, 52);
        if (iconView != null) {
            iconView.setEffect(new DropShadow(6, Color.BLACK));
            iconCircle.getChildren().add(iconView);
        } else {
            Label glyph = new Label(fallbackGlyph);
            glyph.setStyle("-fx-font-size: 32px; -fx-text-fill: " + accentHex + ";");
            iconCircle.getChildren().add(glyph);
        }
        StackPane orbHolder = new StackPane(outerRing, iconCircle);
        Label lbl = new Label(labelText);
        lbl.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 11px; -fx-font-weight: bold; "
                + "-fx-text-fill: " + (disabled ? "#94a3b8" : accentHex) + "; -fx-letter-spacing: 0.6px;");
        lbl.setEffect(new DropShadow(6, Color.BLACK));
        tile.getChildren().addAll(orbHolder, lbl);
        if (!disabled) {
            tile.setOnMouseEntered(_ -> {
                iconCircle.setStyle(hoverCircleStyle);
                iconCircle.setEffect(hoverShadow);
                outerRing.setStyle("-fx-background-color: transparent; -fx-border-color: #fde04799; -fx-border-width: 1.5; -fx-border-radius: 38;");
                tile.setScaleX(1.06);
                tile.setScaleY(1.06);
            });
            tile.setOnMouseExited(_ -> {
                iconCircle.setStyle(baseCircleStyle);
                iconCircle.setEffect(baseShadow);
                outerRing.setStyle("-fx-background-color: transparent; -fx-border-color: " + accentHex + "55; -fx-border-width: 1.3; -fx-border-radius: 38;");
                tile.setScaleX(1.0);
                tile.setScaleY(1.0);
            });
            tile.setOnMouseClicked(_ -> onClick.run());
        }
        return tile;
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


    private static void attachIntelCardHoverZoom(StackPane slot, StackPane card, String accentHex,
                                                 boolean isSelected) {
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
    private static VBox createClassAbilityTile(
            Player player,
            Enemy selectedTarget,
            List<Enemy> allEnemies,
            boolean isEnemyTurnRunning,
            Runnable onUseClassAbility
    ) {
        PlayerClass pClass = player.getPlayerClass();
        if (pClass == null) return null;

        String iconPath;
        String fallback;
        String labelText;
        boolean canUse;
        String tooltipTitle;
        String tooltipSub;
        String tooltipBody;

        switch (pClass) {
            case IRON_VANGUARD -> {
                var preview = ClassAbilityResolver.previewBlockToThorns(player);
                iconPath = "/images/icons/icon_shieldbash.png";
                fallback = "🛡";
                canUse = !isEnemyTurnRunning && preview.canUse();

                if (!preview.canUse()) {
                    labelText = "NEED 6 BLK";
                } else if (preview.nextThreshold() > 0) {
                    labelText = "-" + preview.thornsGain() + " BLK → +" + preview.thornsGain() + " THN";
                } else {
                    labelText = "MAX: +" + preview.thornsGain() + " THN";
                }

                tooltipTitle = "Iron Retaliation";
                tooltipSub = "CLASS ABILITY • THRESHOLDS: 6 / 10 / 14 BLOCK";
                String nextStepInfo = (preview.nextThreshold() > 0)
                        ? "\nNext tier at " + preview.nextThreshold() + " Block."
                        : "\nMaximum tier reached!";
                tooltipBody = (preview.canUse()
                        ? "Spend " + preview.thornsGain() + " Block to gain +" + preview.thornsGain() + " Thorns this turn."
                        : "Reach 6 Block to unlock (+1 Thorns for 1 Block).")
                        + "\n\nTiers: 6 Blk (+1) • 10 Blk (+3) • 14 Blk (+5)"
                        + nextStepInfo;
            }
            case PHANTOM_DANCER -> {
                iconPath = "/images/icons/wind_swirl.png";
                fallback = "🌪";
                canUse = !isEnemyTurnRunning && ClassAbilityResolver.canUsePhantomDancerAbility(player, selectedTarget);
                labelText = player.hasUsedClassAbilityThisBattle() ? "USED" : "PREPARE";
                tooltipTitle = "Preparation";
                tooltipSub = "CLASS ABILITY • 1x PER BATTLE";
                tooltipBody = "Deal " + GameBalance.WIND_STRIKE_T1_BASE_DMG + " damage and apply max Weaken without spending Combat Dodge.\nRequires a Wind Strike card in your deck or hand.";
            }
            case VENOMANCER -> {
                iconPath = "/images/icons/icon_poison.png";
                fallback = "☠";
                canUse = !isEnemyTurnRunning && ClassAbilityResolver.canUseVenomancerAbility(player, selectedTarget, allEnemies);
                labelText = player.isVenomSplashActive() ? "ACTIVE" : (player.hasUsedClassAbilityThisBattle() ? "USED" : "SPLASH ☠");
                tooltipTitle = "Toxic Splash";
                tooltipSub = "CLASS ABILITY • 1x PER BATTLE";
                tooltipBody = "For this turn, every direct attack also applies +1 Poison to all other alive enemies.";
            }

            default -> {
                return null;
            }
        }

        VBox tile = createHudActionTile(
                iconPath,
                fallback,
                labelText,
                pClass.getAccentColor(),
                !canUse,
                onUseClassAbility
        );
        UIUtils.attachRichTooltip(tile, tooltipTitle, tooltipSub, tooltipBody, pClass.getAccentColor());
        return tile;
    }



}
