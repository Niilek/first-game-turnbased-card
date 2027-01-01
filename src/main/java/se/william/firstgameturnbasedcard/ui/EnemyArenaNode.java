package se.william.firstgameturnbasedcard.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.CacheHint;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Rectangle;
import se.william.firstgameturnbasedcard.model.Enemy;
import se.william.firstgameturnbasedcard.model.EnemyType;
import se.william.firstgameturnbasedcard.model.GameBalance;

import java.util.Map;
import java.util.function.Consumer;

public class EnemyArenaNode {

    private static final String FONT_STACK = "'Segoe UI', 'Inter', 'Helvetica Neue', Arial, sans-serif";

    public static VBox create(
            Enemy enemy,
            boolean isBossFight,
            Enemy selectedTarget,
            Map<Enemy, Integer> enemyMaxHpMap,
            boolean isEnemyTurnRunning,
            int auraDamageBonus,
            int playerArmorPen,
            Consumer<Enemy> onSelectTarget
    ) {
        return create(enemy, isBossFight, selectedTarget, enemyMaxHpMap, isEnemyTurnRunning, auraDamageBonus, 0, playerArmorPen, false, onSelectTarget);
    }

    public static VBox create(
            Enemy enemy,
            boolean isBossFight,
            Enemy selectedTarget,
            Map<Enemy, Integer> enemyMaxHpMap,
            boolean isEnemyTurnRunning,
            int auraDamageBonus,
            int poisonAuraBonus,
            int playerArmorPen,
            boolean isProtectedByTaunt,
            Consumer<Enemy> onSelectTarget
    ) {
        boolean isBoss = enemy.isBoss();
        boolean isElite = !isBoss && enemy.getType().isElite();
        boolean isSubmerged = enemy.isSubmerged();
        boolean isAnkylosaurus = (enemy.getType() == EnemyType.ANKYLOSAURUS);
        boolean isTideColossus = (enemy.getType() == EnemyType.TIDE_COLOSSUS);
        boolean isSelected = (enemy == selectedTarget);
        VBox box = new VBox(5);
        box.setAlignment(Pos.BOTTOM_CENTER);
        box.setPickOnBounds(true);
        box.setStyle("-fx-background-color: transparent; -fx-cursor: " + (isProtectedByTaunt ? "not-allowed" : "hand") + ";");

        double targetHeight = isSubmerged ? 245
                : (enemy.getType() == EnemyType.STARFIRE_DRAGON ? 350
                : (isTideColossus ? 320 : (isBoss ? 300 : (isElite ? 255 : 225))));
        String spriteKey = enemy.getEnemyName();
        if (isSubmerged) {
            if (enemy.getType() == EnemyType.ANGLERFISH) {
                spriteKey = "anglerfish_submerged";
            } else if (enemy.getType() == EnemyType.ANKYLOSAURUS) {
                spriteKey = "ankylosaurus_submerged";
            }
        }
        Node sprite = SpriteLoader.loadEnemySprite(spriteKey, targetHeight);
        Node displaySprite = sprite;
        if (enemy.getType() == EnemyType.STARFIRE_DRAGON) {
            StackPane scaledWrapper = new StackPane(sprite);
            scaledWrapper.setAlignment(Pos.BOTTOM_CENTER);
            scaledWrapper.setPickOnBounds(false);
            scaledWrapper.setMinSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
            scaledWrapper.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
            scaledWrapper.setScaleX(1.32);
            scaledWrapper.setScaleY(1.32);
            scaledWrapper.setTranslateY(14);
            displaySprite = scaledWrapper;
        }

        if (isSubmerged) {
            sprite.setEffect(UIUtils.createSpriteOutlineEffect(Color.web("#38bdf8", 0.62), 11, 0.12, 1.2, 0.12));
        } else if (isTideColossus && (enemy.isOverheated() || enemy.isCriticalHeat())) {
            sprite.setEffect(UIUtils.createSpriteOutlineEffect(Color.web("#38bdf8", 0.82), 14, 0.16, 1.4, 0.14));
        } else if (enemy.getType() == EnemyType.FORGE_COLOSSUS && (enemy.isOverheated() || enemy.isCriticalHeat())) {
            sprite.setEffect(UIUtils.createSpriteOutlineEffect(Color.web("#ff9e64", 0.80), 14, 0.16, 1.4, 0.14));
        } else {
            Color biomeRim = UIUtils.getBiomeRimLightColor(enemy.getType().getBiome());
            sprite.setEffect(UIUtils.createSpriteOutlineEffect(biomeRim, 9, 0.08, 1.2, 0.12));
        }

        sprite.setCache(true);
        sprite.setCacheHint(CacheHint.SPEED);

        double shadowRx = isBoss ? 110 : (isElite ? 82 : 68);
        double shadowRy = isBoss ? 20 : 14;

        Ellipse groundShadow = new Ellipse(shadowRx, shadowRy);
        groundShadow.setFill(Color.rgb(0, 0, 0, isTideColossus ? 0.25 : 0.66));
        groundShadow.setEffect(new GaussianBlur(12));
        groundShadow.setTranslateX(8);
        groundShadow.setMouseTransparent(true);
        StackPane.setMargin(groundShadow, new Insets(0, 0, 7, 0));// Lyfter skuggan under/lätt bakom fötterna

        StackPane spriteContainer = new StackPane(groundShadow, displaySprite);
        spriteContainer.setAlignment(Pos.BOTTOM_CENTER);
        // Gör så att tomrummet runt/ovanför spriten inte äter muspekaren
        spriteContainer.setPickOnBounds(false);

        // Endast äkta flygande/svävande varelser flyter i luften; alla andra står stadigt på marken
        boolean isFloating = !isSubmerged && isFloatingEnemy(enemy.getType());
        if (!isFloating) {
            double sinkY = switch (enemy.getType()) {
                case ANKYLOSAURUS -> 24;
                case TIDE_COLOSSUS -> 26;
                case ENRAGED_BEAR, VELOCIRAPTOR, MOSS_GOLEM, SABRE_TOOTH, CLOCKWORK_SCARAB, STEAM_HOUND,
                     SIEGE_DRILL, SUNSTONE_SPHINX -> 18;
                default -> 8;
            };
            sprite.setTranslateY(sinkY);
        }
        CombatAnimator.startIdleAnimation(sprite, isFloating);

        // 1. INTENT-BRICKA (döljs för Astral Portal eftersom den inte attackerar själv)
        VBox topHeader = new VBox(3);
        topHeader.setAlignment(Pos.CENTER);
        // Rita alltid intent & heat FRAMFÖR fiendens svävande sprite
        topHeader.setViewOrder(-1);

        HBox intentBadge = null;
        if (enemy.getType() != EnemyType.ASTRAL_PORTAL) {
            intentBadge = buildEnemyIntentBadge(enemy, auraDamageBonus, poisonAuraBonus);
            intentBadge.setMouseTransparent(false);
            intentBadge.setMaxWidth(Region.USE_PREF_SIZE);
            intentBadge.setOnMouseClicked(ev -> {
                ev.consume();
                if (!isEnemyTurnRunning) {
                    onSelectTarget.accept(enemy);
                }
            });
            topHeader.getChildren().add(intentBadge);
        }

        // 2. DEBUFF- & AURA-RAD UNDER INTENT
        HBox statusIconRow = new HBox(4);
        statusIconRow.setAlignment(Pos.CENTER);
        statusIconRow.setMouseTransparent(false);
        statusIconRow.setPickOnBounds(false);

        if (enemy.getArmorShredTurns() > 0 && enemy.getArmorShred() > 0) {
            HBox shredPill = createSmallDebuffPill(
                    "/images/icons/armor_break.png",
                    "⛨",
                    "-" + enemy.getArmorShred() + " (" + enemy.getArmorShredTurns() + "t)",
                    "#c084fc"
            );
            statusIconRow.getChildren().add(shredPill);
        }

        if (enemy.getWeakenedTurns() > 0 && enemy.getWeakenedPercent() > 0) {
            HBox weakenPill = createSmallDebuffPill(
                    "/images/icons/icon_weaken.png",
                    "↓",
                    "-" + enemy.getWeakenedPercent() + "% (" + enemy.getWeakenedTurns() + "t)",
                    "#f59e0b"
            );
            statusIconRow.getChildren().add(weakenPill);
        }

        if (enemy.getPoisonAuraBonus() > 0) {
            HBox sporePill = createSmallDebuffPill(
                    "/images/icons/icon_poison.png",
                    "☠",
                    "+1 Ally Poison",
                    "#9ece6a"
            );
            UIUtils.attachRichTooltip(
                    sporePill,
                    "Toxic Spore Aura",
                    "PASSIVE AURA",
                    "Allies apply +1 additional Poison on their attacks while Spore Puff is alive.",
                    "#9ece6a"
            );
            statusIconRow.getChildren().add(sporePill);
        }
        if (enemy.getThorns() > 0 && enemy.isAlive()) {
            HBox thornsPill = createSmallDebuffPill(
                    "/images/icons/icon_thorns.png",
                    "❖",
                    "Thorns " + enemy.getThorns(),
                    "#ff9e64"
            );
            UIUtils.attachRichTooltip(
                    thornsPill,
                    "Toxic Spines (Thorns)",
                    "DAMAGE REFLECT",
                    "Reflects " + enemy.getThorns() + " damage back to you every time you hit this enemy with an attack.",
                    "#ff9e64"
            );
            statusIconRow.getChildren().add(thornsPill);
        }

        if (enemy.hasActiveTaunt()) {
            HBox tauntPill = createSmallDebuffPill(
                    "/images/icons/icon_block.png",
                    "🛡",
                    "TAUNT",
                    "#38bdf8"
            );
            UIUtils.attachRichTooltip(
                    tauntPill,
                    "Taunt Active",
                    "FRONT-LINE PROTECTOR",
                    "Must be targeted first while it has Block (" + enemy.getBlock() + " remaining).",
                    "#38bdf8"
            );
            statusIconRow.getChildren().add(tauntPill);
        }
        if (isProtectedByTaunt) {
            HBox protectedPill = createSmallDebuffPill(
                    "/images/icons/icon_block.png",
                    "🔒",
                    "PROTECTED",
                    "#94a3b8"
            );
            UIUtils.attachRichTooltip(
                    protectedPill,
                    "Protected by Taunt",
                    "BACKLINE TARGET",
                    "Cannot be directly targeted while a front-line Tank has active Block.",
                    "#94a3b8"
            );
            statusIconRow.getChildren().add(protectedPill);
        }

        if (enemy.getType() == EnemyType.THORNBACK_BEETLE && enemy.isAlive()) {
            HBox enragePill = createSmallDebuffPill(
                    "/images/icons/icon_attack.png",
                    "▲",
                    "+1 Enrage/t",
                    "#ff9e64"
            );
            UIUtils.attachRichTooltip(
                    enragePill,
                    "Enrage Carapace",
                    "PASSIVE AURA",
                    "Grants +1 permanent attack damage to Ankylosaurus or Sabre Tooth at the end of each turn while alive.",
                    "#ff9e64"
            );
            statusIconRow.getChildren().add(enragePill);
        }
// 3. PASSIVA MEKANIKER & PERMANENT SKADESKALNING
        if (enemy.isAlive()) {
            if (enemy.getType() == EnemyType.ASTRAL_PORTAL) {
                HBox passivePill = createSmallDebuffPill("/images/icons/icon_energy.png", "✦", "RIFT PORTAL", "#bb9af7");
                UIUtils.attachRichTooltip(
                        passivePill,
                        "Astral Portal",
                        "PASSIVE MECHANIC",
                        "• Summons a Star wisp at the end of its turn.\n"
                                + "• OVERFLOW: If 4 enemies are already on the board, grants +1 permanent DMG to all allies instead.",
                        "#bb9af7"
                );
                statusIconRow.getChildren().add(passivePill);
            } else if (enemy.getType() == EnemyType.STARFIRE_DRAGON && !enemy.isSubmerged()) {
                HBox passivePill = createSmallDebuffPill("/images/icons/icon_energy.png", "✦", "PASSIVE", "#bb9af7");
                UIUtils.attachRichTooltip(
                        passivePill,
                        "Astral Rift & Melt",
                        "BOSS PASSIVE",
                        "• At 50% HP: Retreats into the Astral Rift and summons 3 Astral Portals.\n"
                                + "• Rift Melt: Every 3 turns in the Rift, melts -1 of your Armor (2t).",
                        "#bb9af7"
                );
                statusIconRow.getChildren().add(passivePill);
            } else if ((enemy.getType() == EnemyType.ANGLERFISH || enemy.getType() == EnemyType.ANKYLOSAURUS)
                    && enemy.getBossPhase() == 1) {
                boolean isAnkylo = (enemy.getType() == EnemyType.ANKYLOSAURUS);
                HBox passivePill = createSmallDebuffPill("/images/icons/icon_block.png", "✦", "PASSIVE", "#38bdf8");
                UIUtils.attachRichTooltip(
                        passivePill,
                        isAnkylo ? "Armored Shell Phase" : "Abyssal Lure Phase",
                        "BOSS PASSIVE",
                        isAnkylo
                                ? "• At 50% HP: Locks inside its shell, gains Block, and charges +4 DMG per turn until the shell is broken."
                                : "• At 50% HP: Submerges into the abyss, gains Block, and charges +3 DMG per turn until the Lure is destroyed.",
                        "#38bdf8"
                );
                statusIconRow.getChildren().add(passivePill);
            } else if (enemy.getType() == EnemyType.NEBULA_MANTIS) {
                HBox passivePill = createSmallDebuffPill("/images/icons/icon_attack.png", "✦", "APEX", "#f7768e");
                UIUtils.attachRichTooltip(
                        passivePill,
                        "Apex Predator",
                        "ELITE PASSIVE",
                        "• Gains +2 permanent DMG each time an ally dies during combat.",
                        "#f7768e"
                );
                statusIconRow.getChildren().add(passivePill);
            } else if (enemy.getType() == EnemyType.ARCH_MECHANIC || enemy.getType() == EnemyType.SOLAR_ARCHON) {
                HBox passivePill = createSmallDebuffPill("/images/icons/icon_energy.png", "✦", "OVERCLOCK", "#ff9e64");
                UIUtils.attachRichTooltip(
                        passivePill,
                        "Overclock Ally",
                        "ELITE PASSIVE",
                        "• Periodically empowers an ally with +5 Block and +1 permanent DMG.",
                        "#ff9e64"
                );
                statusIconRow.getChildren().add(passivePill);
            }

            // Visar tydligt när en fiende har fått permanent bonusskada (t.ex. från Surge, Overflow, Enrage eller Overclock)
            if (enemy.getPermanentDamageBonus() > 0) {
                HBox dmgBonusPill = createSmallDebuffPill(
                        "/images/icons/icon_attack.png",
                        "⚔",
                        "+" + enemy.getPermanentDamageBonus() + " DMG",
                        "#ff9e64"
                );
                UIUtils.attachRichTooltip(
                        dmgBonusPill,
                        "Empowered Attacks",
                        "PERMANENT BONUS",
                        "• Deals +" + enemy.getPermanentDamageBonus() + " permanent bonus damage on all attacks for the rest of combat.",
                        "#ff9e64"
                );
                statusIconRow.getChildren().add(dmgBonusPill);
            }
        }

        if (enemy.getType() == EnemyType.FORGE_COLOSSUS || enemy.getType() == EnemyType.TIDE_COLOSSUS) {
            boolean isTide = (enemy.getType() == EnemyType.TIDE_COLOSSUS);
            boolean isOverheated = enemy.isOverheated();
            boolean isCritical = enemy.isCriticalHeat();

            String heatColor = isOverheated
                    ? "#f7768e"
                    : (isCritical ? (isTide ? "#38bdf8" : "#ff9e64") : (isTide ? "#7dcfff" : "#e0af68"));

            String stateLabel = isTide ? "SURGE" : "HEAT";
            String overheatLabel = isTide ? "TIDAL SURGE!" : "OVERHEAT!";
            String heatText = isOverheated
                    ? overheatLabel + " (+" + enemy.getOverheatBonusDamage() + " dmg)"
                    : stateLabel + " " + enemy.getHeat() + "/" + enemy.getMaxHeat()
                    + (isCritical ? " (+" + enemy.getOverheatBonusDamage() + " dmg)" : "");

            HBox heatPill = createSmallDebuffPill(
                    isTide ? "/images/icons/icon_tidal_gauge.png" : "/images/icons/icon_pressure_gauge.png",
                    isTide ? "🌊" : "🔥",
                    heatText,
                    heatColor
            );
            heatPill.setPadding(new Insets(3, 10, 3, 10));
            heatPill.setMouseTransparent(false);
            heatPill.setPickOnBounds(true);
            heatPill.setMaxWidth(Region.USE_PREF_SIZE);
            heatPill.getChildren().forEach(child -> {
                child.setMouseTransparent(true);
                if (child instanceof Label lbl) {
                    lbl.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 10.5px; -fx-font-weight: bold; -fx-text-fill: " + heatColor + ";");
                }
            });
            heatPill.setOnMouseClicked(ev -> {
                ev.consume();
                if (!isEnemyTurnRunning) {
                    onSelectTarget.accept(enemy);
                }
            });

            String tipTitle = isTide ? "Tidal Pressure" : "Furnace Pressure";
            String hTip = isTide
                    ? "Builds +1 Surge each turn and +1 per hit taken.\n"
                    + "• At " + Enemy.CRITICAL_HEAT + "+ Surge: Critical (+2 dmg). Break Block to force an early Surge (-2 Armor, 2t)!\n"
                    + "• At " + enemy.getMaxHeat() + " Surge: TIDAL SURGE! Unleashes boosted attack & summons a Crested Gryphon."
                    : "Builds +1 Heat each turn and +1 per hit taken.\n"
                    + "• At " + Enemy.CRITICAL_HEAT + "+ Heat: Critical (+2 dmg). Break Block to force an early Steam Vent (-2 Armor, 2t)!\n"
                    + "• At " + enemy.getMaxHeat() + " Heat: OVERHEAT! Unleashes boosted attack before venting.";

            UIUtils.attachRichTooltip(
                    heatPill,
                    tipTitle,
                    isOverheated ? (isTide ? "SURGING" : "OVERHEATED") : (isCritical ? "CRITICAL" : "BUILDING"),
                    hTip,
                    heatColor
            );
            statusIconRow.getChildren().add(heatPill);
        }

        if (!statusIconRow.getChildren().isEmpty()) {
            topHeader.getChildren().add(statusIconRow);
        }

        // HP-MÄTARE
        int curHp = isSubmerged ? enemy.getLureHp() : enemy.getHp();
        int maxHp = isSubmerged ? Math.max(1, enemy.getLureMaxHp()) : Math.max(curHp, enemyMaxHpMap.getOrDefault(enemy, curHp));
        double hpPct = Math.max(0.0, Math.min(1.0, (double) curHp / maxHp));
        double barW = isBoss ? 152 : 124;

        StackPane hpTrack = new StackPane();
        hpTrack.setAlignment(Pos.CENTER_LEFT);
        hpTrack.setPrefSize(barW, 19);
        hpTrack.setMaxSize(barW, 19);
        hpTrack.setStyle("-fx-background-color: rgba(10, 12, 20, 0.85); -fx-border-color: rgba(255,255,255,0.22); "
                + "-fx-border-width: 1; -fx-border-radius: 7; -fx-background-radius: 7;");

        String barColor = isSubmerged ? "#38bdf8" : (isBoss ? "#e0af68" : (isElite ? "#bb9af7" : "#f7768e"));
        Rectangle hpFill = new Rectangle(Math.max(0, (barW - 2) * hpPct), 17);
        hpFill.setArcWidth(6);
        hpFill.setArcHeight(6);
        hpFill.setFill(Color.web(barColor));

        DropShadow hpOutline = new DropShadow(5, Color.rgb(4, 6, 12, 0.98));
        hpOutline.setSpread(0.5);

        String hpStr = isSubmerged
                ? ((isAnkylosaurus ? "SHELL: " : "LURE: ") + curHp + "/" + maxHp)
                : (curHp + "/" + maxHp);
        Label hpText = new Label(hpStr);
        hpText.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #ffffff;");
        hpText.setEffect(hpOutline);
        StackPane.setAlignment(hpText, Pos.CENTER);

        hpTrack.getChildren().addAll(hpFill, hpText);

        HBox statsRow = new HBox(4);
        statsRow.setAlignment(Pos.CENTER);
        statsRow.setMinHeight(27);
        statsRow.setPrefHeight(27);
        statsRow.setMaxHeight(27);

        if (!isSubmerged) {
            statsRow.getChildren().add(
                    createTranslucentStatPill("/images/icons/icon_block.png", "⛨", String.valueOf(enemy.getBlock()), "#7aa2f7")
            );

            int rawEffectiveArmor = enemy.getArmor();
            int displayArmor = (rawEffectiveArmor > 0 && playerArmorPen > 0)
                    ? Math.max(0, rawEffectiveArmor - playerArmorPen)
                    : rawEffectiveArmor;

            boolean isShredded = enemy.getArmorShred() > 0;
            boolean isPierced = (rawEffectiveArmor > 0 && playerArmorPen > 0);
            String armorColor = (isShredded || isPierced) ? "#ff9e64" : "#7dcfff";
            statsRow.getChildren().add(
                    createTranslucentStatPill("/images/icons/icon_armor.png", "◈", String.valueOf(displayArmor), armorColor)
            );
        }

        if (enemy.getPoison() > 0) {
            HBox poisonPill = createTranslucentStatPill("/images/icons/icon_poison.png", "☠", enemy.getPoison() + "/" + enemy.getMaxPoisonCap(), "#9ece6a");
            String pTip = "Deals " + enemy.getPoison() + " true damage at turn start, then decays by "
                    + GameBalance.ENEMY_POISON_DECAY_PER_TURN + ".";
            UIUtils.attachRichTooltip(poisonPill, "Poison Stacks", "TRUE DAMAGE OVER TIME", pTip, "#9ece6a");
            statsRow.getChildren().add(poisonPill);
        }

        String borderColor = isSubmerged ? "#38bdf8"
                : (isSelected ? "#f7768e"
                : (enemy.hasActiveTaunt() ? "#38bdf8" : "rgba(255, 255, 255, 0.16)"));
        double borderWidth = (isSelected || isSubmerged || enemy.hasActiveTaunt()) ? 1.8 : 1.0;


        statsRow.setMinHeight(27);
        statsRow.setPrefHeight(27);
        statsRow.setMaxHeight(27);

        VBox pedestalPlate = new VBox(4, hpTrack, statsRow);
        pedestalPlate.setUserData("PEDESTAL_PLATE");
        pedestalPlate.setOpacity(isProtectedByTaunt ? 0.72 : 1.0);
        pedestalPlate.setAlignment(Pos.CENTER);
        pedestalPlate.setPadding(new Insets(4, 8, 5, 8));
        pedestalPlate.setMaxWidth(Region.USE_PREF_SIZE);
        pedestalPlate.setStyle("-fx-background-color: rgba(12, 16, 28, 0.45); "
                + "-fx-border-color: " + borderColor + "; "
                + "-fx-border-width: " + borderWidth + "; "
                + "-fx-border-radius: 9; -fx-background-radius: 9;");

        String roleTag = isSubmerged
                ? (isAnkylosaurus ? "SHELL LOCK (PHASE 2)" : "ABYSSAL LURE (PHASE 2)")
                : (isBoss ? "ACT BOSS" : (isElite ? "ELITE FOE" : "ENEMY INTENT"));
        String accent = isSubmerged ? "#38bdf8" : (isBoss ? "#fde047" : (isElite ? "#bb9af7" : "#f7768e"));
        if (intentBadge != null) {
            UIUtils.attachRichTooltip(intentBadge, enemy.getDisplayName(), roleTag, buildEnemyIntentDetails(enemy, auraDamageBonus), accent);
        }
        UIUtils.attachRichTooltip(pedestalPlate, enemy.getDisplayName(), roleTag, buildEnemyStatusDetails(enemy, playerArmorPen), accent);

        box.getChildren().addAll(topHeader, spriteContainer, pedestalPlate);

        box.setOnMouseClicked(_ -> {
            if (!isEnemyTurnRunning) {
                onSelectTarget.accept(enemy);
            }
        });
        return box;
    }

    private static HBox createSmallDebuffPill(String iconPath, String fallback, String text, String accentHex) {
        DropShadow crispShadow = new DropShadow(5, Color.rgb(4, 6, 12, 0.98));
        crispShadow.setSpread(0.5);

        HBox pill = new HBox(4);
        pill.setAlignment(Pos.CENTER);
        pill.setPadding(new Insets(3, 9, 3, 8));
        pill.setStyle("-fx-background-color: rgba(12, 16, 28, 0.45); "
                + "-fx-border-color: " + accentHex + "99; "
                + "-fx-border-width: 1.2; -fx-border-radius: 9; -fx-background-radius: 9;");

        ImageView iv = UIUtils.loadImageView(iconPath, 16, 16);
        if (iv != null) {
            iv.setEffect(crispShadow);
            pill.getChildren().add(iv);
        } else {
            Label fb = new Label(fallback);
            fb.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: " + accentHex + ";");
            fb.setEffect(crispShadow);
            pill.getChildren().add(fb);
        }

        Label lbl = new Label(text);
        lbl.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: " + accentHex + ";");
        lbl.setEffect(crispShadow);
        pill.getChildren().add(lbl);
        return pill;
    }


    private static HBox createTranslucentStatPill(String iconPath, String fallback, String valueText, String accentHex) {
        HBox pill = new HBox(4);
        pill.setAlignment(Pos.CENTER);
        pill.setMinWidth(Region.USE_PREF_SIZE);
        pill.setPadding(new Insets(1, 5, 1, 5));
        pill.setStyle("-fx-background-color: transparent;");

        DropShadow crispShadow = new DropShadow(5, Color.rgb(4, 6, 12, 0.98));
        crispShadow.setSpread(0.5);

        ImageView icon = UIUtils.loadImageView(iconPath, 18, 18);
        if (icon != null) {
            icon.setEffect(crispShadow);
            pill.getChildren().add(icon);
        } else {
            Label fb = new Label(fallback);
            fb.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + accentHex + ";");
            fb.setEffect(crispShadow);
            pill.getChildren().add(fb);
        }
        Label val = new Label(valueText);
        val.setMinWidth(Region.USE_PREF_SIZE);
        val.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + accentHex + ";");
        val.setEffect(crispShadow);
        pill.getChildren().add(val);
        return pill;
    }

    public static HBox buildEnemyIntentBadge(Enemy enemy, int auraDamageBonus, int poisonAuraBonus) {
        Enemy.IntentType intent = enemy.getNextIntent();
        if (intent == null) intent = Enemy.IntentType.ATTACK;
        int effectiveAura = (enemy.getDamageAuraBonus() > 0) ? 0 : auraDamageBonus;
        int val = enemy.getIntentValue();
        int sec = enemy.getIntentSecondary();

        String iconPath = switch (intent) {
            case LURE_CHARGE -> "/images/icons/icon_energy.png";
            case DEFEND, BUFF_ALLIES -> "/images/icons/icon_block.png";
            case BUFF_ARMOR -> "/images/icons/icon_armor.png";
            case POISON_ATTACK -> "/images/icons/icon_poison.png";
            case STARFIRE_BLAST -> "/images/icons/armor_break.png";
            default -> "/images/icons/icon_attack.png";
        };

        String hex = switch (intent) {
            case LURE_CHARGE, BUFF_ALLIES -> "#38bdf8";
            case DEFEND -> "#7aa2f7";
            case BUFF_ARMOR -> "#7dcfff";
            case BUFF_DAMAGE, HEAVY_STRIKE -> "#ff9e64";
            case POISON_ATTACK -> "#9ece6a";
            case STARFIRE_BLAST -> "#c084fc";
            case COMBO_STRIKE -> "#bb9af7";
            default -> "#f7768e";
        };

        String borderHex = (poisonAuraBonus > 0 && enemy.isAttackIntent()) ? "#9ece6a" : hex;

        DropShadow crispShadow = new DropShadow(5, Color.rgb(4, 6, 12, 0.98));
        crispShadow.setSpread(0.5);

        HBox badge = new HBox(5);
        badge.setAlignment(Pos.CENTER);
        badge.setPadding(new Insets(4, 11, 4, 10));
        badge.setMaxWidth(Region.USE_PREF_SIZE);
        badge.setStyle("-fx-background-color: rgba(12, 16, 28, 0.45); "
                + "-fx-border-color: " + borderHex + "bb; -fx-border-width: 1.4; "
                + "-fx-border-radius: 10; -fx-background-radius: 10;");

        ImageView mainIcon = UIUtils.loadImageView(iconPath, 18, 18);
        if (mainIcon != null) {
            mainIcon.setEffect(crispShadow);
            badge.getChildren().add(mainIcon);
        }

        switch (intent) {
            case LURE_CHARGE ->
                    badge.getChildren().add(makeIntentLabel("Charge +" + val + " (" + enemy.getLureChargeStacks() + ")", hex));
            case DEFEND -> {
                badge.getChildren().add(makeIntentLabel("+" + val, hex));
                if (sec > 0) {
                    badge.getChildren().add(makeIntentLabel("+" + sec, "#7dcfff"));
                    badge.getChildren().add(makeInlineIntentIcon("/images/icons/icon_armor.png", "Arm"));
                }
            }
            case BUFF_ARMOR -> {
                badge.getChildren().add(makeIntentLabel("+" + val + " Armor", hex));
                if (sec > 0) {
                    badge.getChildren().add(makeIntentLabel("+", "#7aa2f7"));
                    badge.getChildren().add(makeInlineIntentIcon("/images/icons/icon_block.png", "Blk"));
                    badge.getChildren().add(makeIntentLabel(String.valueOf(sec), "#7aa2f7"));
                }
            }
            case BUFF_DAMAGE -> {
                badge.getChildren().add(makeIntentLabel("+" + val + " DMG", hex));
                if (sec > 0) {
                    badge.getChildren().add(makeIntentLabel("+", "#7aa2f7"));
                    badge.getChildren().add(makeInlineIntentIcon("/images/icons/icon_block.png", "Blk"));
                    badge.getChildren().add(makeIntentLabel(String.valueOf(sec), "#7aa2f7"));
                }
            }
            case BUFF_ALLIES -> {
                badge.getChildren().add(makeIntentLabel("Allies +" + val, hex));
                badge.getChildren().add(makeInlineIntentIcon("/images/icons/icon_block.png", "Blk"));
            }
            case MULTI_STRIKE -> badge.getChildren().add(makeIntentLabel((val + effectiveAura) + " x" + sec, hex));
            case HEAVY_STRIKE -> {
                badge.getChildren().add(makeIntentLabel(String.valueOf(val + effectiveAura), hex));
                boolean hasShred = (enemy.getType() != EnemyType.ANGLERFISH && sec > 0);
                if (hasShred) {
                    badge.getChildren().add(makeIntentLabel("-" + sec, "#c084fc"));
                    badge.getChildren().add(makeInlineIntentIcon("/images/icons/armor_break.png", "Arm"));
                }
            }
            case POISON_ATTACK -> {
                badge.getChildren().add(makeIntentLabel((val + effectiveAura) + " + " + (sec + poisonAuraBonus), hex));
                badge.getChildren().add(makeInlineIntentIcon("/images/icons/icon_poison.png", "Psn"));
            }
            case STARFIRE_BLAST -> {
                badge.getChildren().add(makeIntentLabel((val + effectiveAura) + " -2/-" + sec, hex));
                badge.getChildren().add(makeInlineIntentIcon("/images/icons/armor_break.png", "Arm"));
            }
            case COMBO_STRIKE -> {
                badge.getChildren().add(makeIntentLabel((val + effectiveAura) + " +", hex));
                badge.getChildren().add(makeInlineIntentIcon("/images/icons/icon_block.png", "Blk"));
                badge.getChildren().add(makeIntentLabel(String.valueOf(sec), "#7aa2f7"));
            }
            default -> badge.getChildren().add(makeIntentLabel(String.valueOf(val + effectiveAura), hex));
        }

        if (poisonAuraBonus > 0 && enemy.isAttackIntent() && intent != Enemy.IntentType.POISON_ATTACK) {
            badge.getChildren().add(makeIntentLabel("+" + poisonAuraBonus, "#9ece6a"));
            badge.getChildren().add(makeInlineIntentIcon("/images/icons/icon_poison.png", "Psn"));
        }

        return badge;
    }

    private static Label makeIntentLabel(String txt, String colorHex) {
        DropShadow crispShadow = new DropShadow(5, Color.rgb(4, 6, 12, 0.98));
        crispShadow.setSpread(0.5);

        Label lbl = new Label(txt);
        lbl.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + colorHex + ";");
        lbl.setEffect(crispShadow);
        return lbl;
    }

    private static Node makeInlineIntentIcon(String path, String fallback) {
        DropShadow crispShadow = new DropShadow(5, Color.rgb(4, 6, 12, 0.98));
        crispShadow.setSpread(0.5);

        ImageView iv = UIUtils.loadImageView(path, 17, 17);
        if (iv != null) {
            iv.setEffect(crispShadow);
            return iv;
        }
        return makeIntentLabel(fallback, "#cbd5e1");
    }


    public static String buildEnemyIntentDetails(Enemy enemy) {
        return buildEnemyIntentDetails(enemy, 0);
    }

    public static String buildEnemyIntentDetails(Enemy enemy, int auraDamageBonus) {
        Enemy.IntentType intent = enemy.getNextIntent();
        if (intent == null) intent = Enemy.IntentType.ATTACK;
        boolean isAnkylosaurus = (enemy.getType() == EnemyType.ANKYLOSAURUS);
        int effectiveAura = (enemy.getDamageAuraBonus() > 0) ? 0 : auraDamageBonus;
        int val = enemy.getIntentValue();
        int sec = enemy.getIntentSecondary();
        String baseDesc = switch (intent) {
            case LURE_CHARGE -> isAnkylosaurus
                    ? "Locked inside its armored shell!\nBreak the Shell (" + enemy.getLureHp() + "/" + enemy.getLureMaxHp()
                    + " HP) to force Ankylosaurus open.\nEach turn locked adds +" + val + " charge damage (current bonus: +" + enemy.getLureChargeStacks() + ")."
                    : "Submerged in the abyss!\nDestroy the Lure (" + enemy.getLureHp() + "/" + enemy.getLureMaxHp()
                    + " HP) to force Anglerfish to surface.\nEach turn submerged adds +" + val + " Eruption damage (current bonus: +" + enemy.getLureChargeStacks() + ").";
            case DEFEND -> "Next Action: Gain " + val + " Block" + (sec > 0 ? " and +" + sec + " Armor." : ".");
            case BUFF_ARMOR -> "Next Action: Gain +" + val + " permanent Armor"
                    + (sec > 0 ? " and +" + sec + " Block (activates Taunt)." : ".");
            case BUFF_DAMAGE -> "Next Action: Power up for +" + val + " permanent attack damage"
                    + (sec > 0 ? " and +" + sec + " Block." : ".");
            case BUFF_ALLIES -> "Next Action: Rally allies for +" + val + " Block"
                    + (sec > 0 ? " and empower an ally (+1 permanent damage)." : ".");
            case COMBO_STRIKE ->
                    "Next Action: Combo Strike — Deals " + (val + effectiveAura) + " damage and gains +" + sec + " Block.";
            case MULTI_STRIKE -> "Next Action: Strike " + sec + " times for " + (val + effectiveAura) + " damage each.";
            case HEAVY_STRIKE -> {
                boolean hasShred = (enemy.getType() != EnemyType.ANGLERFISH && sec > 0);
                String desc = "Next Action: Heavy strike for " + (val + effectiveAura) + " damage"
                        + (hasShred ? " and applies -" + sec + " Armor Shred (2t)." : ".");
                if (isAnkylosaurus && enemy.getBossPhase() != 3 && enemy.getBlock() > 0) {
                    int reduced = Math.max(1, (val + effectiveAura) - 4);
                    desc += "\n• Armored Slam: Break its Block to reduce this strike to " + reduced + " damage.";
                }
                yield desc;
            }
            case POISON_ATTACK ->
                    "Next Action: Deal " + (val + effectiveAura) + " damage and apply " + sec + " Poison.";
            // I buildEnemyIntentDetails(...):
            case STARFIRE_BLAST -> "Next Action: Starfire Blast!\n"
                    + "• First melts 2 Armor (3t) before impact.\n"
                    + "• Deals " + (val + effectiveAura) + " damage.\n"
                    + "• If it breaks through Block, melts " + sec + " Armor (3t) instead.";
            default -> "Next Action: Attack for " + (val + effectiveAura) + " damage.";
        };
        if (effectiveAura > 0 && intent != Enemy.IntentType.LURE_CHARGE && intent != Enemy.IntentType.DEFEND && intent != Enemy.IntentType.BUFF_ARMOR) {
            baseDesc += "\n• Luminous Aura: +" + effectiveAura + " bonus damage from ally.";
        }
        if (enemy.getWeakenedTurns() > 0 && enemy.getWeakenedPercent() > 0) {
            baseDesc += "\n• Weakened: -" + enemy.getWeakenedPercent() + "% attack damage & -"
                    + enemy.getWeakenedPercent() + "% Poison Resist (" + enemy.getWeakenedTurns() + " turns left).";
        }
        return baseDesc;
    }

    public static String buildEnemyStatusDetails(Enemy enemy) {
        return buildEnemyStatusDetails(enemy, 0);
    }

    public static String buildEnemyStatusDetails(Enemy enemy, int playerArmorPen) {
        StringBuilder sb = new StringBuilder();
        boolean isAnkylosaurus = (enemy.getType() == EnemyType.ANKYLOSAURUS);
        if (enemy.isSubmerged()) {
            if (isAnkylosaurus) {
                sb.append("Shell Lock Boss Phase:\n");
                sb.append("• Shell HP: ").append(enemy.getLureHp()).append("/").append(enemy.getLureMaxHp()).append("\n");
                sb.append("• Real Boss HP: ").append(enemy.getHp()).append("/").append(enemy.getType().getMaxHp()).append("\n");
                sb.append("• Charged Bonus: +").append(enemy.getLureChargeStacks()).append(" dmg\n");
                sb.append("• Break the shell to force Ankylosaurus open!");
            } else {
                sb.append("Submerged Boss Phase:\n");
                sb.append("• Lure HP: ").append(enemy.getLureHp()).append("/").append(enemy.getLureMaxHp()).append("\n");
                sb.append("• Real Boss HP: ").append(enemy.getHp()).append("/").append(enemy.getType().getMaxHp()).append("\n");
                sb.append("• Charged Eruption Bonus: +").append(enemy.getLureChargeStacks()).append(" dmg\n");
                sb.append("• Defeat the Lure to bring Anglerfish back to the surface!");
            }
            return sb.toString();
        }
        sb.append("Current Block: ").append(enemy.getBlock()).append("\n");
        int rawArmor = enemy.getArmor();
        int afterPen = (rawArmor > 0 && playerArmorPen > 0) ? Math.max(0, rawArmor - playerArmorPen) : rawArmor;
        sb.append("Effective Armor: ").append(afterPen);
        if (rawArmor != afterPen || enemy.getArmorShred() > 0) {
            sb.append(" (Base ").append(enemy.getType().getArmor());
            if (enemy.getArmorShred() > 0) {
                sb.append(", Shred -").append(enemy.getArmorShred())
                        .append(" for ").append(enemy.getArmorShredTurns()).append("t");
            }
            if (rawArmor > 0 && playerArmorPen > 0) {
                sb.append(", Pierced -").append(Math.min(rawArmor, playerArmorPen));
            }
            sb.append(")");
        }
        sb.append("\n");
        if (enemy.getWeakenedTurns() > 0 && enemy.getWeakenedPercent() > 0) {
            sb.append("Weakened: -").append(enemy.getWeakenedPercent())
                    .append("% attack damage (").append(enemy.getWeakenedTurns()).append("t)\n");
        }
        if (enemy.getDamageAuraBonus() > 0) {

            sb.append("Luminous Aura: Allies deal +1 bonus attack damage while alive.\n");
        }
        if (enemy.getType() == EnemyType.THORNBACK_BEETLE) {
            sb.append("Enrage Carapace: Grants +1 permanent damage per turn to Ankylosaurus or Sabre Tooth.\n");
        }
        if (enemy.getType() == EnemyType.FORGE_COLOSSUS || enemy.getType() == EnemyType.TIDE_COLOSSUS) {
            boolean isTide = (enemy.getType() == EnemyType.TIDE_COLOSSUS);
            sb.append(isTide ? "Tidal Pressure: " : "Furnace Pressure: ")
                    .append(enemy.getHeat()).append("/").append(enemy.getMaxHeat());
            if (enemy.isOverheated()) {
                sb.append(isTide ? " (SURGE! +" : " (OVERHEAT! +")
                        .append(enemy.getOverheatBonusDamage()).append(" dmg)\n");
            } else if (enemy.isCriticalHeat()) {
                sb.append(" (CRITICAL! +").append(enemy.getOverheatBonusDamage())
                        .append(isTide ? " dmg — break Block to surge!)\n" : " dmg — break Block to vent!)\n");
            } else {
                sb.append("\n");
            }
        }

        if (enemy.getThorns() > 0) {
            sb.append("Thorns: ").append(enemy.getThorns())
                    .append(" (reflects ").append(enemy.getThorns()).append(" dmg per hit taken)\n");
        }
        int resPct = (int) Math.round(enemy.getPoisonResistance() * 100);
        sb.append("Poison Resistance: ").append(resPct).append("%\n");
        sb.append("Active Poison: ").append(enemy.getPoison()).append("/").append(enemy.getMaxPoisonCap());
        return sb.toString();
    }

    private static boolean isFloatingEnemy(EnemyType type) {
        return switch (type) {
            case ABYSSAL_JELLY, LUMINOUS_MINNOW, TIDE_ORACLE, STAR_WISP, NEBULA_MANTIS, STARFIRE_DRAGON,
                 ASTRAL_PORTAL -> true;
            default -> false;
        };
    }
}