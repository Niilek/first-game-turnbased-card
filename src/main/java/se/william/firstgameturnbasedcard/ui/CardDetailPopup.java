package se.william.firstgameturnbasedcard.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Popup;
import javafx.stage.Window;
import se.william.firstgameturnbasedcard.model.CardType;
import se.william.firstgameturnbasedcard.model.GameBalance;
import se.william.firstgameturnbasedcard.model.Player;

import java.util.ArrayList;
import java.util.List;import se.william.firstgameturnbasedcard.model.Enemy;


public final class CardDetailPopup {

    private static final String FONT_STACK = "'Segoe UI', 'Inter', 'Helvetica Neue', Arial, sans-serif";
    private static Popup activePopup;

    private CardDetailPopup() {}

    public static void show(Node anchorNode, CardType card, Player playerContext) {
        show(anchorNode, card, playerContext, null);
    }

    public static void show(Node anchorNode, CardType card, Player playerContext, Enemy targetContext) {
        if (anchorNode == null || anchorNode.getScene() == null || card == null) return;
        Window window = anchorNode.getScene().getWindow();
        if (window == null) return;

        hide();

        Popup popup = new Popup();
        popup.setAutoHide(true);
        popup.setHideOnEscape(true);
        activePopup = popup;

        String accentHex = CardView.getCardFrameColor(card);

        HBox root = new HBox(24);
        root.setAlignment(Pos.CENTER_LEFT);
        root.setPadding(new Insets(22, 28, 22, 26));
        root.setStyle("-fx-font-family: " + FONT_STACK + "; "
                + "-fx-background-color: rgba(12, 16, 28, 0.97); "
                + "-fx-border-color: " + accentHex + "; "
                + "-fx-border-width: 2.2; "
                + "-fx-border-radius: 16; "
                + "-fx-background-radius: 16;");
        DropShadow shadow = new DropShadow(30, Color.rgb(0, 0, 0, 0.90));
        shadow.setSpread(0.20);
        root.setEffect(shadow);

        // Vänster: Stor förhandsvisning av kortet
        boolean armorShifted = playerContext != null && playerContext.hasUsedArmorCardThisBattle();
        int bonusDmg = playerContext != null ? playerContext.getPermanentBonusDamage() : 0;
        if (card.isPoisonJabChainCard() && targetContext != null && targetContext.isAlive()) {
            int maxHybrid = switch (card) {
                case POISON_JAB_1 -> 2;
                case POISON_JAB_2 -> 3;
                default -> 4;
            };
            bonusDmg += Math.min(maxHybrid, targetContext.getPoison() / 2);
        }
        CardView previewCard = new CardView(card, true, armorShifted, bonusDmg);

        previewCard.setMouseTransparent(true);
        previewCard.setScaleX(1.45);
        previewCard.setScaleY(1.45);

        StackPane cardHolder = new StackPane(previewCard);
        cardHolder.setPrefSize(192, 264);
        cardHolder.setMinSize(192, 264);
        cardHolder.setMaxSize(192, 264);

        // Höger: Luftig punktlista med större typsnitt
        VBox infoCol = new VBox(12);
        infoCol.setAlignment(Pos.TOP_LEFT);
        infoCol.setPrefWidth(370);
        infoCol.setMaxWidth(370);

        Label titleLbl = new Label(card.getCardName());
        titleLbl.setStyle("-fx-font-size: 21px; -fx-font-weight: bold; -fx-text-fill: #f8fafc;");

        Label subLbl = new Label(buildSubtitle(card));
        subLbl.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: " + accentHex + "; -fx-letter-spacing: 0.7px;");

        infoCol.getChildren().addAll(titleLbl, subLbl, createDivider(accentHex));

        // Punktlista: en mekanik per rad
        VBox mechanicsList = new VBox(8);
        for (String bullet : buildMechanicBullets(card)) {
            HBox row = new HBox(9);
            row.setAlignment(Pos.TOP_LEFT);

            Label dot = new Label("•");
            dot.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: " + accentHex + ";");

            Label lineLbl = new Label(bullet);
            lineLbl.setWrapText(true);
            lineLbl.setStyle("-fx-font-size: 14.5px; -fx-font-weight: 600; -fx-text-fill: #f1f5f9;");
            row.getChildren().addAll(dot, lineLbl);
            mechanicsList.getChildren().add(row);
        }
        infoCol.getChildren().add(mechanicsList);

        // Live-beräkning i strid
        String liveCalc = buildLiveCombatPreview(card, playerContext, targetContext);
        if (liveCalc != null) {
            VBox liveBox = new VBox(4);
            liveBox.setPadding(new Insets(10, 12, 10, 12));
            liveBox.setStyle("-fx-background-color: rgba(24, 32, 52, 0.88); "
                    + "-fx-border-color: " + accentHex + "77; -fx-border-width: 1.2; "
                    + "-fx-border-radius: 9; -fx-background-radius: 9;");
            Label liveHeader = new Label("CURRENT COMBAT VALUE");
            liveHeader.setStyle("-fx-font-size: 10.5px; -fx-font-weight: bold; -fx-text-fill: #fde047; -fx-letter-spacing: 0.6px;");
            Label liveVal = new Label(liveCalc);
            liveVal.setWrapText(true);
            liveVal.setStyle("-fx-font-size: 13.5px; -fx-font-weight: bold; -fx-text-fill: #f8fafc;");
            liveBox.getChildren().addAll(liveHeader, liveVal);
            infoCol.getChildren().add(liveBox);
        }

        // Kontextuell symbolnyckel
        List<String[]> legendEntries = buildContextualLegend(card);
        if (!legendEntries.isEmpty()) {
            infoCol.getChildren().add(createDivider("rgba(148, 163, 184, 0.35)"));
            VBox legendBox = new VBox(6);
            Label legendTitle = new Label("SYMBOLS ON THIS CARD");
            legendTitle.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #94a3b8; -fx-letter-spacing: 0.6px;");
            legendBox.getChildren().add(legendTitle);

            for (String[] entry : legendEntries) {
                HBox row = new HBox(9);
                row.setAlignment(Pos.CENTER_LEFT);
                Label glyph = new Label(entry[0]);
                glyph.setMinWidth(22);
                glyph.setAlignment(Pos.CENTER);
                glyph.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + entry[1] + ";");
                Label text = new Label(entry[2]);
                text.setWrapText(true);
                text.setStyle("-fx-font-size: 13px; -fx-text-fill: #cbd5e1;");
                row.getChildren().addAll(glyph, text);
                legendBox.getChildren().add(row);
            }
            infoCol.getChildren().add(legendBox);
        }

        Label closeHint = new Label("Click anywhere or press ESC to close");
        closeHint.setStyle("-fx-font-size: 11.5px; -fx-text-fill: #64748b; -fx-padding: 4 0 0 0;");
        infoCol.getChildren().add(closeHint);

        root.getChildren().addAll(cardHolder, infoCol);

        root.setOnMouseClicked(e -> {
            if (e.getButton() == MouseButton.PRIMARY || e.getButton() == MouseButton.SECONDARY) {
                hide();
            }
        });
        root.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                hide();
            }
        });

        popup.getContent().add(root);

        double centerX = window.getX() + (window.getWidth() - 640) / 2.0;
        double centerY = window.getY() + (window.getHeight() - 360) / 2.0;
        popup.show(window, centerX, centerY);
        root.requestFocus();
    }

    public static void hide() {
        if (activePopup != null) {
            activePopup.hide();
            activePopup = null;
        }
    }

    private static List<String> buildMechanicBullets(CardType card) {
        String raw = !card.getDescription().isEmpty()
                ? card.getDescription()
                : CardView.buildCardEffectText(card);

        // Dela upp långa meningar vid '&', '.', ';' eller '\n' till separata punkter
        String[] parts = raw.split("\\s*(?:\\n|\\.(?=\\s)|;|\\s+&\\s+)\\s*");
        List<String> bullets = new ArrayList<>();
        for (String p : parts) {
            String cleaned = p.trim();
            if (!cleaned.isEmpty()) {
                cleaned = Character.toUpperCase(cleaned.charAt(0)) + cleaned.substring(1);
                bullets.add(cleaned);
            }
        }
        return bullets;
    }

    private static Region createDivider(String colorHex) {
        Region line = new Region();
        line.setPrefHeight(1.2);
        line.setMaxWidth(Double.MAX_VALUE);
        line.setStyle("-fx-background-color: " + colorHex + "55;");
        return line;
    }

    private static String buildSubtitle(CardType card) {
        String tierStr = switch (card.getTier()) {
            case STARTER -> "STARTER CARD";
            case TIER_1 -> "TIER I";
            case TIER_2 -> "TIER II";
            case TIER_3 -> "TIER III (UPGRADE)";
            case TIER_4 -> null;
            case ELITE -> "ELITE TROPHY CARD";
            case ELITE_EVOLVED -> "ELITE+ TROPHY CARD";
        };
        return tierStr + "  •  COST: " + card.getEnergyCost() + " ENERGY";
    }

    private static String buildLiveCombatPreview(CardType card, Player p, Enemy target) {
        if (p == null) return null;

        if (card.isPoisonJabChainCard()) {
            int maxHybrid = switch (card) {
                case POISON_JAB_1 -> 2;
                case POISON_JAB_2 -> 3;
                default -> 4;
            };
            int poisonBonus = (target != null && target.isAlive())
                    ? Math.min(maxHybrid, target.getPoison() / 2)
                    : 0;
            int totalDmg = card.getDamage() + p.getPermanentBonusDamage() + poisonBonus;
            return "Deals " + totalDmg + " physical damage (+" + poisonBonus + " from target Poison, max +" + maxHybrid + ").";
        }
        if (card.isShieldBashChainCard()) {
            double ratio = (card == CardType.UTILITY_SHIELD_BASH_1)
                    ? GameBalance.SHIELD_BASH_T1_BLOCK_RATIO
                    : GameBalance.SHIELD_BASH_T2_BLOCK_RATIO;
            double armorMult = (card == CardType.UTILITY_SHIELD_BASH_1)
                    ? GameBalance.SHIELD_BASH_T1_ARMOR_MULT
                    : GameBalance.SHIELD_BASH_T2_ARMOR_MULT;
            int dmg = (int) Math.round(p.getBlock() * ratio) + (int) Math.round(p.getEffectiveArmor() * armorMult) + p.getPermanentBonusDamage();
            int shred = p.getBlock() >= GameBalance.SHIELD_BASH_HIGH_BLOCK_THRESHOLD
                    ? (card == CardType.UTILITY_SHIELD_BASH_1 ? GameBalance.SHIELD_BASH_T1_HIGH_SHRED : GameBalance.SHIELD_BASH_T2_HIGH_SHRED)
                    : (p.getBlock() >= GameBalance.SHIELD_BASH_MID_BLOCK_THRESHOLD
                    ? (card == CardType.UTILITY_SHIELD_BASH_1 ? GameBalance.SHIELD_BASH_T1_MID_SHRED : GameBalance.SHIELD_BASH_T2_MID_SHRED)
                    : GameBalance.SHIELD_BASH_LOW_SHRED);
            return "Deals " + dmg + " damage & applies -" + shred + " Armor Shred (consumes " + (int) Math.ceil(p.getBlock() * 0.5) + " Block).";
        }
        if (card.isWindStrikeChainCard()) {
            boolean isT1 = (card == CardType.UTILITY_WIND_STRIKE_1);
            int baseDmg = (isT1 ? GameBalance.WIND_STRIKE_T1_BASE_DMG : GameBalance.WIND_STRIKE_T2_BASE_DMG) + p.getPermanentBonusDamage();
            int perChg = isT1 ? GameBalance.WIND_STRIKE_T1_DMG_PER_CHARGE : GameBalance.WIND_STRIKE_T2_DMG_PER_CHARGE;
            int maxChg = isT1 ? GameBalance.WIND_STRIKE_T1_MAX_CHARGES : GameBalance.WIND_STRIKE_T2_MAX_CHARGES;
            int usedChg = Math.min(p.getWindCharges(), maxChg);
            int totalDmg = baseDmg + (usedChg * perChg);
            int maxConsume = isT1 ? GameBalance.WIND_STRIKE_T1_MAX_CONSUME : GameBalance.WIND_STRIKE_T2_MAX_CONSUME;
            int usedDodge = Math.min(p.getAvailableDodgeAboveBase(), maxConsume);
            int steps = usedDodge / GameBalance.WIND_STRIKE_DODGE_PER_BONUS;
            int baseW = isT1 ? GameBalance.WIND_STRIKE_LOW_WEAKEN_PCT : GameBalance.WIND_STRIKE_MID_WEAKEN_PCT;
            int maxW = isT1 ? GameBalance.WIND_STRIKE_T1_MAX_WEAKEN_PCT : GameBalance.WIND_STRIKE_T2_MAX_WEAKEN_PCT;
            int weaken = Math.min(maxW, baseW + steps * GameBalance.WIND_STRIKE_WEAKEN_PER_STEP);
            return "Deals " + totalDmg + " damage (" + usedChg + " Wind) & applies " + weaken + "% Weaken (" + usedDodge + "% Dodge).";
        }
        if (card == CardType.ARMOR_1 || card == CardType.ARMOR_2 || card == CardType.ARMOR_3) {
            return p.hasUsedArmorCardThisBattle()
                    ? "Shifted: grants permanent +Crit instead of Armor."
                    : "First play this battle: grants permanent Armor.";
        }
        return null;
    }
    private static List<String[]> buildContextualLegend(CardType card) {
        List<String[]> list = new ArrayList<>();
        if (card.getMaxDamage() > 0 || card.isShieldBashChainCard() || card.isWindStrikeChainCard()) {
            list.add(new String[]{"⚔", "#f7768e", "Physical Damage (reduced by enemy Armor first; triggers Thorns)."});
        }
        if (card == CardType.POISON_CATALYST) {
            list.add(new String[]{"✦", "#fde047", "True Damage: Ignores enemy Armor & Block completely."});
        }
        if (card.getMaxBlock() > 0 || card.isShieldBashChainCard() || card == CardType.POISON_CATALYST) {
            list.add(new String[]{"⛨", "#7aa2f7", "Block: Absorbs damage after Armor until next turn."});
        }
        if (card.getCategory() == CardType.CardCategory.BLOCK || card == CardType.ARMOR_1 || card == CardType.ARMOR_2 || card == CardType.ARMOR_3 || card.isShieldBashChainCard()) {
            list.add(new String[]{"◈", "#7dcfff", "Armor: Reduces every incoming hit before Block."});
        }
        if (card == CardType.UTILITY_FORTIFY_1 || card == CardType.UTILITY_FORTIFY_2 || card == CardType.UTILITY_FORTIFY_3
                || card == CardType.UTILITY_UPWIND_1 || card == CardType.UTILITY_UPWIND_2 || card == CardType.UTILITY_ZEPHYR_DANCE
                || card == CardType.UTILITY_VENOMVEINS_1 || card == CardType.UTILITY_VENOMVEINS_2 || card == CardType.UTILITY_VENOMVEINS_3
                || card.isShieldBashChainCard() || card.isWindStrikeChainCard()) {
            list.add(new String[]{"⏳", "#cbd5e1", "Duration in turns (or per-turn trigger)."});
        }
        if (card == CardType.DODGE_STEP_1 || card == CardType.DODGE_STEP_2
                || card == CardType.UTILITY_UPWIND_1 || card == CardType.UTILITY_UPWIND_2 || card == CardType.UTILITY_ZEPHYR_DANCE
                || card == CardType.UTILITY_VENOMVEINS_1 || card == CardType.UTILITY_VENOMVEINS_2 || card == CardType.UTILITY_VENOMVEINS_3
                || card.isWindStrikeChainCard()) {
            list.add(new String[]{"»", "#9ece6a", "Combat Dodge %: Evades hits & Poison completely."});
        }
        if (card.isWindStrikeChainCard()) {
            list.add(new String[]{"🌪", "#bb9af7", "Wind Charges: Built by attacks; powers up Wind Strike."});
        }
        if (card.isPoisonJabChainCard() || card == CardType.UTILITY_VENOMVEINS_1 || card == CardType.UTILITY_VENOMVEINS_2 || card == CardType.UTILITY_VENOMVEINS_3) {
            list.add(new String[]{"✦", "#bef264", "Venom Charges: +" + GameBalance.CRIT_PER_VENOM_CHARGE + "% Crit each; consumed on hit for bonus Poison."});
        }
        if (card.getCategory() == CardType.CardCategory.POISON || card == CardType.POISON_CATALYST
                || card == CardType.POISON_DARTS_1 || card == CardType.POISON_DARTS_2) {
            list.add(new String[]{"☠", "#9ece6a", "Poison: True damage at turn end (ignores Block & Armor)."});
        }
        return list;
    }
}