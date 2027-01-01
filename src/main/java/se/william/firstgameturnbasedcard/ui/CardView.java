package se.william.firstgameturnbasedcard.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.CacheHint;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.TextAlignment;
import se.william.firstgameturnbasedcard.model.CardType;
import se.william.firstgameturnbasedcard.model.GameBalance;

import java.util.ArrayList;
import java.util.List;

public class CardView extends StackPane {

    private static final double CARD_W = 128;
    private static final double CARD_H = 178;

    public CardView(CardType card, boolean affordable) {
        this(card, affordable, false, 0);
    }

    public CardView(CardType card, boolean affordable, boolean armorShifted) {
        this(card, affordable, armorShifted, 0);
    }

    public CardView(CardType card, boolean affordable, boolean armorShifted, int bonusDamage) {

        setPrefSize(CARD_W, CARD_H);
        setMinSize(CARD_W, CARD_H);
        setMaxSize(CARD_W, CARD_H);

        String catColor = getCardFrameColor(card);

        boolean isEvolvedElite = (card.getTier() == CardType.CardTier.ELITE_EVOLVED);
        boolean isArmorShiftCard = (card == CardType.ARMOR_1 || card == CardType.ARMOR_2 || card == CardType.ARMOR_3);
        String opacity = affordable ? "1.0" : "0.55";

        if (isEvolvedElite) {
            setStyle("-fx-background-color: #16161e; "
                    + "-fx-border-color: linear-gradient(to bottom right, #fde047, #bb9af7, #fde047); "
                    + "-fx-border-width: 3.5; -fx-border-radius: 11; -fx-background-radius: 11; "
                    + "-fx-cursor: hand; -fx-opacity: " + opacity + ";");
            DropShadow eliteGlow = new DropShadow(16, Color.web("#e0af68", 0.85));
            eliteGlow.setSpread(0.25);
            setEffect(eliteGlow);
        } else if (isArmorShiftCard && armorShifted) {
            setStyle("-fx-background-color: #16161e; -fx-border-color: #ff9e64; "
                    + "-fx-border-width: 2.5; -fx-border-radius: 10; -fx-background-radius: 10; "
                    + "-fx-cursor: hand; -fx-opacity: " + opacity + ";");
            setEffect(new DropShadow(10, Color.BLACK));
        } else {
            setStyle("-fx-background-color: #16161e; -fx-border-color: " + catColor + "; "
                    + "-fx-border-width: 2.5; -fx-border-radius: 10; -fx-background-radius: 10; "
                    + "-fx-cursor: hand; -fx-opacity: " + opacity + ";");
            setEffect(new DropShadow(10, Color.BLACK));
        }

        // 1. BAKGRUNDSBILD ÖVER HELA KORTETS YTA
        ImageView fullArt = loadFullCardArt(card, CARD_W - 4, CARD_H - 4);
        if (fullArt != null) {
            getChildren().add(fullArt);
        }

        // Subtil vinjett för läsbar text i topp och botten medan mitten visar konsten fritt
        Region vignette = new Region();
        vignette.setPrefSize(CARD_W - 4, CARD_H - 4);
        vignette.setStyle("-fx-background-color: linear-gradient(to bottom, rgba(12,16,28,0.65) 0%, rgba(12,16,28,0.0) 42%, rgba(10,13,22,0.75) 100%); -fx-background-radius: 8;");
        getChildren().add(vignette);

        // 2. HUVUDINNEHÅLL (Namn i topp -> Fri konst i mitten -> ConditionTag + Effekt-ruta i botten)
        VBox content = new VBox(3);
        content.setAlignment(Pos.TOP_CENTER);
        content.setPadding(new Insets(6, 5, 6, 5));

        Label nameLbl = new Label(card.getCardName());
        nameLbl.setWrapText(true);
        nameLbl.setMaxWidth(Double.MAX_VALUE);
        nameLbl.setAlignment(Pos.CENTER);
        nameLbl.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-line-spacing: -1.5px; -fx-text-fill: #f8fafc; -fx-text-alignment: center; -fx-background-color: rgba(14, 18, 30, 0.68); -fx-padding: 4 8 4 22; -fx-background-radius: 6; -fx-border-color: " + catColor + "66; -fx-border-radius: 6;");

        Region artSpacer = new Region();
        VBox.setVgrow(artSpacer, Priority.ALWAYS);

        VBox effectBox = new VBox(2.5);
        effectBox.setAlignment(Pos.CENTER);
        effectBox.setMaxWidth(CARD_W - 12);
        effectBox.setPadding(new Insets(4, 4, 4, 4));
        effectBox.setStyle("-fx-background-color: rgba(14, 18, 30, 0.78); -fx-border-color: " + catColor + "88; -fx-border-width: 1.2; -fx-border-radius: 7; -fx-background-radius: 7;");
        effectBox.getChildren().addAll(buildRichEffectLines(card, armorShifted, bonusDamage));

        Node conditionTag = buildConditionTag(card, armorShifted);
        if (conditionTag != null) {
            content.getChildren().addAll(nameLbl, artSpacer, conditionTag, effectBox);
        } else {
            content.getChildren().addAll(nameLbl, artSpacer, effectBox);
        }
        getChildren().add(content);

        // 3. 3D-ENERGIKULA I ÖVRE VÄNSTRA HÖRNET
        StackPane energyOrb = createEnergyOrb(card.getEnergyCost());
        StackPane.setAlignment(energyOrb, Pos.TOP_LEFT);
        StackPane.setMargin(energyOrb, new Insets(-2, 0, 0, -2));
        getChildren().add(energyOrb);

        // 4. DISKRET EVOLUTION TIER-INDIKATOR I NEDRE HÖRNET
        Node tierBadge = createTierBadge(card.getTier());
        if (tierBadge != null) {
            StackPane.setAlignment(tierBadge, Pos.BOTTOM_RIGHT);
            StackPane.setMargin(tierBadge, new Insets(0, -6, -6, 0));
            getChildren().add(tierBadge);
        }

        setCache(true);
        setCacheHint(CacheHint.SPEED);
        setOnMouseClicked(e -> {
            if (e.getButton() == javafx.scene.input.MouseButton.SECONDARY) {
                e.consume();
                CardDetailPopup.show(this, card, null);
            }
        });
    }

    public static String getCardFrameColor(CardType card) {
        return switch (card) {
            // Iron Vanguard signaturkort (Isblå / Stål-cyan)
            case UTILITY_FORTIFY_1, UTILITY_FORTIFY_2, UTILITY_FORTIFY_3,
                 UTILITY_SHIELD_BASH_1, UTILITY_SHIELD_BASH_2 -> "#7dcfff";

            // Phantom Dancer signaturkort (Storm-lila)
            case UTILITY_UPWIND_1, UTILITY_UPWIND_2, UTILITY_ZEPHYR_DANCE,
                 UTILITY_WIND_STRIKE_1, UTILITY_WIND_STRIKE_2 -> "#bb9af7";

            // Venomancer signaturkort (Giftgrön)
            case UTILITY_VENOMVEINS_1, UTILITY_VENOMVEINS_2, UTILITY_VENOMVEINS_3,
                 POISON_JAB_1, POISON_JAB_2, POISON_CATALYST -> "#9ece6a";

            // Neutrala kategorifärger
            default -> switch (card.getCategory()) {
                case ATTACK -> "#f7768e";                   // Coral-red
                case BLOCK -> "#7aa2f7";                    // Blue
                case COMBO -> "#bb9af7";                    // Purple
                case POISON -> "#9ece6a";                   // Green
                case UTILITY, UTILITY_TARGET -> "#e0af68";  // Gold
            };
        };
    }

    private Node buildConditionTag(CardType card, boolean armorShifted) {
        String borderHex = switch (card) {
            case UTILITY_SHIELD_BASH_1, UTILITY_SHIELD_BASH_2 -> "#c084fc"; // Lila (Armor Shred)
            case UTILITY_WIND_STRIKE_1, UTILITY_WIND_STRIKE_2 -> "#bb9af7"; // Lila (Weaken)
            case UTILITY_VENOMVEINS_1, UTILITY_VENOMVEINS_2, UTILITY_VENOMVEINS_3 -> "#9ece6a"; // Grön (Poison)
            case UTILITY_FORTIFY_1, UTILITY_FORTIFY_2, UTILITY_FORTIFY_3 -> "#7dcfff"; // Isblå (Block/Fortify)
            case UTILITY_UPWIND_1, UTILITY_UPWIND_2, UTILITY_ZEPHYR_DANCE -> "#bb9af7"; // Lila (Wind/Dodge)
            default -> "rgba(148, 163, 184, 0.45)";
        };

        HBox tag = new HBox(3);
        tag.setAlignment(Pos.CENTER);
        tag.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        tag.setStyle("-fx-background-color: rgba(10, 13, 22, 0.90); "
                + "-fx-border-color: " + borderHex + "; -fx-border-width: 1.3; "
                + "-fx-border-radius: 5; -fx-background-radius: 5; -fx-padding: 1.5 6;");

        if (card == CardType.UTILITY_FORTIFY_1 || card == CardType.UTILITY_FORTIFY_2 || card == CardType.UTILITY_FORTIFY_3) {
            tag.getChildren().addAll(
                    makeTagText("FOR " + GameBalance.FORTIFICATION_TURNS),
                    makeInlineIcon("/images/icons/turns_hourglass.png", "⏳", "#cbd5e1"),
                    makeTagText("(MAX " + GameBalance.MAX_FORTIFICATION_TURNS + ")")
            );
            return tag;
        }
        if (card == CardType.UTILITY_UPWIND_1 || card == CardType.UTILITY_UPWIND_2 || card == CardType.UTILITY_ZEPHYR_DANCE
                || card == CardType.UTILITY_VENOMVEINS_1 || card == CardType.UTILITY_VENOMVEINS_2 || card == CardType.UTILITY_VENOMVEINS_3) {
            int turns = (card == CardType.UTILITY_ZEPHYR_DANCE) ? GameBalance.MAX_UPWIND_TURNS : GameBalance.UPWIND_TURNS;
            tag.getChildren().addAll(
                    makeTagText("FOR " + turns),
                    makeInlineIcon("/images/icons/turns_hourglass.png", "⏳", "#cbd5e1"),
                    makeTagText("(MAX " + GameBalance.MAX_UPWIND_TURNS + ")")
            );
            return tag;
        }
        if (card == CardType.ARMOR_1 || card == CardType.ARMOR_2 || card == CardType.ARMOR_3) {
            tag.getChildren().add(makeTagText(armorShifted ? "SHIFTED: CRIT" : "1x ARMOR • ELSE CRIT"));
            return tag;
        }
        if (card.isShieldBashChainCard()) {
            int maxShred = (card == CardType.UTILITY_SHIELD_BASH_1)
                    ? GameBalance.SHIELD_BASH_T1_HIGH_SHRED
                    : GameBalance.SHIELD_BASH_T2_HIGH_SHRED;
            tag.getChildren().addAll(
                    makeInlineIcon("/images/icons/armor_break.png", "◈", "#c084fc"),
                    makeTagText("1-" + maxShred + " ▼ • -50%"),
                    makeInlineIcon("/images/icons/icon_block.png", "⛨", "#7aa2f7")
            );
            return tag;
        }
        if (card.isWindStrikeChainCard()) {
            int baseWeaken = (card == CardType.UTILITY_WIND_STRIKE_1)
                    ? GameBalance.WIND_STRIKE_LOW_WEAKEN_PCT
                    : GameBalance.WIND_STRIKE_MID_WEAKEN_PCT;
            int maxWeaken = (card == CardType.UTILITY_WIND_STRIKE_1)
                    ? GameBalance.WIND_STRIKE_T1_MAX_WEAKEN_PCT
                    : GameBalance.WIND_STRIKE_T2_MAX_WEAKEN_PCT;
            tag.getChildren().addAll(
                    makeInlineIcon("/images/icons/icon_weaken.png", "▼", "#38bdf8"),
                    makeTagText(baseWeaken + "-" + maxWeaken + "% • -12%"),
                    makeInlineIcon("/images/icons/icon_dodge.png", "»", "#9ece6a")
            );
            return tag;
        }
        return null;
    }

    private Label makeTagText(String txt) {
        Label l = new Label(txt);
        l.setStyle("-fx-font-size: 8.5px; -fx-font-weight: bold; -fx-text-fill: #cbd5e1;");
        return l;
    }

    private StackPane createEnergyOrb(int cost) {
        StackPane energyOrb = new StackPane();
        energyOrb.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        RadialGradient orbGrad = new RadialGradient(
                0, 0, 0.32, 0.32, 0.7, true, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#fff8d6")),
                new Stop(0.55, Color.web("#e0af68")),
                new Stop(1.0, Color.web("#7a5014"))
        );
        Circle orb = new Circle(13, orbGrad);
        orb.setStroke(Color.web("#fff3b0"));
        orb.setStrokeWidth(1.5);
        orb.setEffect(new DropShadow(8, Color.BLACK));
        Circle innerRing = new Circle(10.5, Color.TRANSPARENT);
        innerRing.setStroke(Color.web("#16161e", 0.35));
        innerRing.setStrokeWidth(1.0);
        Label costLbl = new Label(String.valueOf(cost));
        costLbl.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #16161e;");
        energyOrb.getChildren().addAll(orb, innerRing, costLbl);
        return energyOrb;
    }

    private Node createTierBadge(CardType.CardTier tier) {
        if (tier == null || tier == CardType.CardTier.STARTER) {
            return null;
        }
        String iconPath = switch (tier) {
            case TIER_1 -> "/images/icons/tier_1.png";
            case TIER_2 -> "/images/icons/tier_2.png";
            case TIER_3 -> "/images/icons/tier_3.png";
            case ELITE -> "/images/icons/tier_elite.png";
            case ELITE_EVOLVED -> "/images/icons/tier_elite_plus.png";
            default -> null;
        };
        if (iconPath != null) {
            double badgeSize = (tier == CardType.CardTier.ELITE_EVOLVED) ? 28 : 24;
            ImageView iv = UIUtils.loadImageView(iconPath, badgeSize, badgeSize);
            if (iv != null) {
                iv.setEffect(new DropShadow(8, tier == CardType.CardTier.ELITE_EVOLVED ? Color.web("#fde047") : Color.BLACK));
                return iv;
            }
        }
        String text = switch (tier) {
            case TIER_1 -> "◆ I";
            case TIER_2 -> "◆ II";
            case TIER_3 -> "◆ III";
            case ELITE -> "★ ELITE";
            case ELITE_EVOLVED -> "✦ ELITE+";
            default -> "";
        };
        String accent = switch (tier) {
            case TIER_1 -> "#94a3b8";
            case TIER_2 -> "#7dcfff";
            case TIER_3 -> "#e0af68";
            case ELITE -> "#bb9af7";
            case ELITE_EVOLVED -> "#fde047";
            default -> "#cbd5e1";
        };
        Label badge = new Label(text);
        badge.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        badge.setStyle("-fx-font-size: 8.5px; -fx-font-weight: bold; -fx-text-fill: " + accent + "; "
                + "-fx-background-color: #16161e; -fx-border-color: " + accent + "; "
                + "-fx-border-width: 1.2; -fx-border-radius: 6; -fx-background-radius: 6; "
                + "-fx-padding: 0.5 6 0.5 6;");
        return badge;
    }

    private static String formatDamageText(CardType card, int bonusDamage) {
        if (bonusDamage <= 0) {
            return card.getDamageText();
        }
        int min = card.getDamage() + bonusDamage;
        int max = card.getMaxDamage() + bonusDamage;
        return (min == max) ? String.valueOf(min) : (min + "-" + max);
    }

    private List buildRichEffectLines(CardType card, boolean armorShifted, int bonusDamage) {
        List lines = new ArrayList<>();
        if (card.getTier() == CardType.CardTier.ELITE || card.getTier() == CardType.CardTier.ELITE_EVOLVED) {
            if (card.getCategory() == CardType.CardCategory.POISON) {
                lines.add(makeIconValueRow("/images/icons/icon_poison.png", "☠", card.getDamageText() + " poison", "#9ece6a"));
            } else if (card.getMaxDamage() > 0) {
                lines.add(makeIconValueRow("/images/icons/icon_attack.png", "⚔", formatDamageText(card, bonusDamage) + " dmg", "#f7768e"));
            }
            if (card.getMaxBlock() > 0) {
                lines.add(makeIconValueRow("/images/icons/icon_block.png", "⛨", card.getBlockText() + " block", "#7aa2f7"));
            }
            if (!card.getDescription().isEmpty()) {
                String extraText = card.getDescription()
                        .replaceAll("Apply \\d+-\\d+ Poison & gain \\d+ Block", "")
                        .trim();
                if (!extraText.isEmpty()) {
                    Label bonusLbl = new Label(extraText);
                    bonusLbl.setWrapText(true);
                    bonusLbl.setStyle("-fx-font-size: 9.5px; -fx-font-weight: bold; -fx-text-fill: #e0af68; -fx-text-alignment: center;");
                    lines.add(bonusLbl);
                }
            }
            return lines;
        }
        if (card.getCategory() == CardType.CardCategory.COMBO) {
            lines.add(makeIconValueRow("/images/icons/icon_attack.png", "⚔", formatDamageText(card, bonusDamage) + " dmg", "#f7768e"));
            lines.add(makeIconValueRow("/images/icons/icon_block.png", "⛨", card.getBlockText() + " block", "#7aa2f7"));
            return lines;
        }
        if (card.getCategory() == CardType.CardCategory.ATTACK) {
            lines.add(makeIconValueRow("/images/icons/icon_attack.png", "⚔", formatDamageText(card, bonusDamage) + " dmg", "#f7768e"));
            return lines;
        }
        if (card == CardType.ARMOR_1 || card == CardType.ARMOR_2 || card == CardType.ARMOR_3) {
            int armorGain = switch (card) {
                case ARMOR_1 -> GameBalance.CHITIN_PLATING_ARMOR;
                case ARMOR_2 -> GameBalance.IRON_CARAPACE_ARMOR;
                default -> GameBalance.ADAMANTINE_PLATE_ARMOR;
            };
            int repeatCrit = switch (card) {
                case ARMOR_1 -> GameBalance.CHITIN_PLATING_REPEAT_CRIT;
                case ARMOR_2 -> GameBalance.IRON_CARAPACE_REPEAT_CRIT;
                default -> GameBalance.ADAMANTINE_PLATE_REPEAT_CRIT;
            };
            lines.add(makeIconValueRow("/images/icons/icon_block.png", "⛨", card.getBlockText() + " block", "#7aa2f7"));
            if (armorShifted) {
                lines.add(makeIconValueRow("/images/icons/icon_crit.png", "✦", "+" + repeatCrit + "% crit", "#ff9e64"));
            } else {
                lines.add(makeIconValueRow("/images/icons/icon_armor.png", "◈", "+" + armorGain + " armor (+" + repeatCrit + "%)", "#7dcfff"));
            }
            return lines;
        }
        if (card == CardType.DODGE_STEP_1 || card == CardType.DODGE_STEP_2) {
            int dodgeGain = (card == CardType.DODGE_STEP_1) ? GameBalance.DODGE_STEP_T1_DODGE : GameBalance.DODGE_STEP_T2_DODGE;
            int critGain = (card == CardType.DODGE_STEP_1) ? GameBalance.DODGE_STEP_T1_CRIT : GameBalance.DODGE_STEP_T2_CRIT;
            HBox row1 = new HBox(3);
            row1.setAlignment(Pos.CENTER);
            row1.getChildren().addAll(
                    makeInlineIcon("/images/icons/icon_block.png", "⛨", "#7aa2f7"),
                    makeText(card.getBlockText() + " •"),
                    makeInlineIcon("/images/icons/icon_dodge.png", "»", "#9ece6a"),
                    makeText("+" + dodgeGain + "%")
            );
            lines.add(row1);
            lines.add(makeIconValueRow("/images/icons/icon_crit.png", "✦", "+" + critGain + "% next crit", "#ff9e64"));
            return lines;
        }

        if (card == CardType.UTILITY_FORTIFY_1 || card == CardType.UTILITY_FORTIFY_2 || card == CardType.UTILITY_FORTIFY_3) {
            int perTurn = switch (card) {
                case UTILITY_FORTIFY_1 -> GameBalance.FORTIFICATION_T1_BLOCK_PER_TURN;
                case UTILITY_FORTIFY_2 -> GameBalance.FORTIFICATION_T2_BLOCK_PER_TURN;
                default -> GameBalance.FORTIFICATION_T3_BLOCK_PER_TURN;
            };
            int cap = (card == CardType.UTILITY_FORTIFY_3)
                    ? GameBalance.FORTIFICATION_BLOCK_CAP_T3
                    : GameBalance.FORTIFICATION_BLOCK_CAP_T1_T2;
            HBox row1 = new HBox(2);
            row1.setAlignment(Pos.CENTER);
            row1.getChildren().addAll(
                    makeInlineIcon("/images/icons/icon_block.png", "⛨", "#7aa2f7"),
                    makeText(card.getBlockText() + " + " + perTurn + "/"),
                    makeInlineIcon("/images/icons/turns_hourglass.png", "⏳", "#cbd5e1")
            );
            lines.add(row1);
            HBox row2 = new HBox(2);
            row2.setAlignment(Pos.CENTER);
            row2.getChildren().addAll(
                    makeText("Max stack:"),
                    makeInlineIcon("/images/icons/icon_block.png", "⛨", "#7aa2f7"),
                    makeText(cap + "/"),
                    makeInlineIcon("/images/icons/turns_hourglass.png", "⏳", "#cbd5e1")
            );
            lines.add(row2);
            return lines;
        }
        if (card == CardType.UTILITY_UPWIND_1 || card == CardType.UTILITY_UPWIND_2 || card == CardType.UTILITY_ZEPHYR_DANCE) {
            int blkPerTurn = switch (card) {
                case UTILITY_UPWIND_1 -> GameBalance.UPWIND_T1_BLOCK_PER_TURN;
                case UTILITY_UPWIND_2 -> GameBalance.UPWIND_T2_BLOCK_PER_TURN;
                default -> GameBalance.UPWIND_T3_BLOCK_PER_TURN;
            };
            int dodgePerTurn = switch (card) {
                case UTILITY_UPWIND_1 -> GameBalance.UPWIND_T1_DODGE_PER_TURN;
                case UTILITY_UPWIND_2 -> GameBalance.UPWIND_T2_DODGE_PER_TURN;
                default -> GameBalance.UPWIND_T3_DODGE_PER_TURN;
            };
            int blkCap = (card == CardType.UTILITY_ZEPHYR_DANCE)
                    ? GameBalance.PHANTOM_BLOCK_CAP_T3
                    : GameBalance.PHANTOM_BLOCK_CAP_T1_T2;
            int dodgeCap = (card == CardType.UTILITY_ZEPHYR_DANCE)
                    ? GameBalance.PHANTOM_DODGE_CAP_T3
                    : GameBalance.PHANTOM_DODGE_CAP_T1_T2;
            HBox row1 = new HBox(2);
            row1.setAlignment(Pos.CENTER);
            row1.getChildren().addAll(
                    makeInlineIcon("/images/icons/icon_block.png", "⛨", "#7aa2f7"),
                    makeText(card.getBlockText() + "+" + blkPerTurn + "/"),
                    makeInlineIcon("/images/icons/turns_hourglass.png", "⏳", "#cbd5e1"),
                    makeInlineIcon("/images/icons/icon_dodge.png", "»", "#9ece6a"),
                    makeText("+" + dodgePerTurn + "%/"),
                    makeInlineIcon("/images/icons/turns_hourglass.png", "⏳", "#cbd5e1")
            );
            lines.add(row1);
            HBox row2 = new HBox(2);
            row2.setAlignment(Pos.CENTER);
            row2.getChildren().addAll(
                    makeText("Max:"),
                    makeInlineIcon("/images/icons/icon_block.png", "⛨", "#7aa2f7"),
                    makeText(String.valueOf(blkCap)),
                    makeInlineIcon("/images/icons/icon_dodge.png", "»", "#9ece6a"),
                    makeText(dodgeCap + "%/"),
                    makeInlineIcon("/images/icons/turns_hourglass.png", "⏳", "#cbd5e1")
            );
            lines.add(row2);
            return lines;
        }
        if (card.getCategory() == CardType.CardCategory.BLOCK) {
            lines.add(makeIconValueRow("/images/icons/icon_block.png", "⛨", card.getBlockText() + " block", "#7aa2f7"));
            return lines;
        }
        if (card.isPoisonJabChainCard()) {
            int poisonStacks = switch (card) {
                case POISON_JAB_1 -> GameBalance.POISON_JAB_T1_POISON;
                case POISON_JAB_2 -> GameBalance.POISON_JAB_T2_POISON;
                default -> GameBalance.POISON_JAB_T3_POISON;
            };
            int charges = switch (card) {
                case POISON_JAB_1 -> GameBalance.POISON_JAB_T1_VENOM_CHARGES;
                case POISON_JAB_2 -> GameBalance.POISON_JAB_T2_VENOM_CHARGES;
                default -> GameBalance.POISON_JAB_T3_VENOM_CHARGES;
            };
            HBox row1 = new HBox(3);
            row1.setAlignment(Pos.CENTER);
            row1.getChildren().addAll(
                    makeInlineIcon("/images/icons/icon_attack.png", "⚔", "#f7768e"),
                    makeText(formatDamageText(card, bonusDamage) + " •"),
                    makeInlineIcon("/images/icons/icon_poison.png", "☠", "#9ece6a"),
                    makeText("+" + poisonStacks + " poison")
            );
            lines.add(row1);
            if (charges > 0) {
                lines.add(makeIconValueRow("/images/icons/icon_crit.png", "✦", "+" + charges + " venom charge" + (charges > 1 ? "s" : ""), "#bef264"));
            }
            return lines;
        }
        
        if (card == CardType.POISON_DARTS_1 || card == CardType.POISON_DARTS_2) {
            int darts = (card == CardType.POISON_DARTS_1) ? GameBalance.POISON_DARTS_T1_COUNT : GameBalance.POISON_DARTS_T2_COUNT;
            int stacks = (card == CardType.POISON_DARTS_1) ? GameBalance.POISON_DARTS_T1_STACKS : GameBalance.POISON_DARTS_T2_STACKS;
            lines.add(makeIconValueRow("/images/icons/icon_poison.png", "☠", darts + "x " + stacks + " poison", "#9ece6a"));
            lines.add(makeText("Random targets"));
            return lines;
        }
        if (card == CardType.UTILITY_VENOMVEINS_1 || card == CardType.UTILITY_VENOMVEINS_2 || card == CardType.UTILITY_VENOMVEINS_3) {
            int charges = switch (card) {
                case UTILITY_VENOMVEINS_1 -> GameBalance.VENOM_VEINS_T1_CHARGES;
                case UTILITY_VENOMVEINS_2 -> GameBalance.VENOM_VEINS_T2_CHARGES;
                default -> GameBalance.VENOM_VEINS_T3_CHARGES;
            };
            int dodgePerTurn = switch (card) {
                case UTILITY_VENOMVEINS_1 -> GameBalance.VENOM_VEINS_T1_DODGE_PER_TURN;
                case UTILITY_VENOMVEINS_2 -> GameBalance.VENOM_VEINS_T2_DODGE_PER_TURN;
                default -> GameBalance.VENOM_VEINS_T3_DODGE_PER_TURN;
            };
            int dodgeCap = (card == CardType.UTILITY_VENOMVEINS_3)
                    ? GameBalance.VENOM_DODGE_CAP_T3
                    : GameBalance.VENOM_DODGE_CAP_T1_T2;
            HBox row1 = new HBox(2);
            row1.setAlignment(Pos.CENTER);
            row1.getChildren().addAll(
                    makeInlineIcon("/images/icons/icon_block.png", "⛨", "#7aa2f7"),
                    makeText(card.getBlockText()),
                    makeInlineIcon("/images/icons/icon_poison.png", "☠", "#9ece6a"),
                    makeText("+" + charges),
                    makeInlineIcon("/images/icons/icon_dodge.png", "»", "#9ece6a"),
                    makeText("+" + dodgePerTurn + "%/"),
                    makeInlineIcon("/images/icons/turns_hourglass.png", "⏳", "#cbd5e1")
            );
            lines.add(row1);
            HBox row2 = new HBox(2);
            row2.setAlignment(Pos.CENTER);
            row2.getChildren().addAll(
                    makeText("Max stack:"),
                    makeInlineIcon("/images/icons/icon_dodge.png", "»", "#9ece6a"),
                    makeText(dodgeCap + "%/"),
                    makeInlineIcon("/images/icons/turns_hourglass.png", "⏳", "#cbd5e1")
            );
            lines.add(row2);
            return lines;
        }
        if (card.getCategory() == CardType.CardCategory.POISON) {
            lines.add(makeIconValueRow("/images/icons/icon_poison.png", "☠", card.getDamageText() + " poison", "#9ece6a"));
            if (card.getMaxBlock() > 0) {
                lines.add(makeIconValueRow("/images/icons/icon_block.png", "⛨", card.getBlockText() + " block", "#7aa2f7"));
            }
            return lines;
        }
        if (card.isBlockDrawChainCard()) {
            int drawCount = switch (card) {
                case UTILITY_DRAW_1 -> GameBalance.BLOCK_DRAW_T1_CARDS;
                case UTILITY_DRAW_2 -> GameBalance.BLOCK_DRAW_T2_CARDS;
                default -> GameBalance.BLOCK_DRAW_T3_CARDS;
            };
            int dodgeGain = switch (card) {
                case UTILITY_DRAW_1 -> GameBalance.BLOCK_DRAW_T1_DODGE;
                case UTILITY_DRAW_2 -> GameBalance.BLOCK_DRAW_T2_DODGE;
                default -> GameBalance.BLOCK_DRAW_T3_DODGE;
            };
            HBox row1 = new HBox(3);
            row1.setAlignment(Pos.CENTER);
            row1.getChildren().addAll(
                    makeInlineIcon("/images/icons/icon_block.png", "⛨", "#7aa2f7"),
                    makeText(card.getBlockText() + " •"),
                    makeInlineIcon("/images/icons/icon_dodge.png", "»", "#9ece6a"),
                    makeText("+" + dodgeGain + "%")
            );
            lines.add(row1);
            lines.add(makeIconValueRow("/images/icons/icon_draw.png", "🃏", "Draw " + drawCount + (drawCount == 1 ? " card" : " cards"), "#7dcfff"));
            return lines;
        }

        if (card.isEnergyChainCard()) {
            int energy = (card == CardType.UTILITY_ENERGY_1) ? GameBalance.ENERGY_CARD_T1_ENERGY : GameBalance.ENERGY_CARD_T2_ENERGY;
            int draw = (card == CardType.UTILITY_ENERGY_1) ? GameBalance.ENERGY_CARD_T1_DRAW : GameBalance.ENERGY_CARD_T2_DRAW;
            lines.add(makeIconValueRow("/images/icons/icon_energy.png", "⚡", "+" + energy + " energy", "#e0af68"));
            lines.add(makeIconValueRow("/images/icons/icon_draw.png", "🃏", "Draw " + draw + (draw == 1 ? " card" : " cards"), "#7dcfff"));
            return lines;
        }
        if (card.isShieldBashChainCard()) {
            int blockPct = (int) Math.round((card == CardType.UTILITY_SHIELD_BASH_1
                    ? GameBalance.SHIELD_BASH_T1_BLOCK_RATIO
                    : GameBalance.SHIELD_BASH_T2_BLOCK_RATIO) * 100);
            HBox formulaRow = new HBox(2);
            formulaRow.setAlignment(Pos.CENTER);
            formulaRow.getChildren().addAll(
                    makeInlineIcon("/images/icons/icon_attack.png", "⚔", "#f7768e"),
                    makeText(blockPct + "%"),
                    makeInlineIcon("/images/icons/icon_block.png", "⛨", "#7aa2f7"),
                    makeText("+"),
                    makeInlineIcon("/images/icons/icon_armor.png", "◈", "#7dcfff")
            );
            if (bonusDamage > 0) {
                formulaRow.getChildren().add(makeText("+" + bonusDamage));
            }
            lines.add(formulaRow);
            HBox subRow = new HBox(2);
            subRow.setAlignment(Pos.CENTER);
            subRow.getChildren().addAll(
                    makeInlineIcon("/images/icons/turns_hourglass.png", "⏳", "#cbd5e1"),
                    makeText(GameBalance.FINISHER_LOW_DEBUFF_TURNS + "-" + GameBalance.FINISHER_HIGH_DEBUFF_TURNS + " • Kill: +⛨")
            );
            lines.add(subRow);
            return lines;
        }
        if (card.isWindStrikeChainCard()) {
            boolean isT1 = (card == CardType.UTILITY_WIND_STRIKE_1);
            int baseDmg = (isT1 ? GameBalance.WIND_STRIKE_T1_BASE_DMG : GameBalance.WIND_STRIKE_T2_BASE_DMG) + bonusDamage;
            int dmgPerCharge = isT1 ? GameBalance.WIND_STRIKE_T1_DMG_PER_CHARGE : GameBalance.WIND_STRIKE_T2_DMG_PER_CHARGE;
            int maxCharges = isT1 ? GameBalance.WIND_STRIKE_T1_MAX_CHARGES : GameBalance.WIND_STRIKE_T2_MAX_CHARGES;
            HBox dmgRow = new HBox(2);
            dmgRow.setAlignment(Pos.CENTER);
            dmgRow.getChildren().addAll(
                    makeInlineIcon("/images/icons/icon_attack.png", "⚔", "#f7768e"),
                    makeText(baseDmg + " (+" + dmgPerCharge + "/" + maxCharges),
                    makeInlineIcon("/images/icons/wind_swirl.png", "🌪", "#bb9af7"),
                    makeText(")")
            );
            lines.add(dmgRow);

            HBox subRow = new HBox(2);
            subRow.setAlignment(Pos.CENTER);
            subRow.getChildren().addAll(
                    makeInlineIcon("/images/icons/turns_hourglass.png", "⏳", "#cbd5e1"),
                    makeText(GameBalance.FINISHER_LOW_DEBUFF_TURNS + "-" + GameBalance.FINISHER_HIGH_DEBUFF_TURNS + " • Max " + maxCharges),
                    makeInlineIcon("/images/icons/wind_swirl.png", "🌪", "#bb9af7")
            );
            lines.add(subRow);
            return lines;
        }
        if (card == CardType.POISON_CATALYST) {
            int consumePct = (int) Math.round(GameBalance.POISON_CATALYST_CONSUME_RATIO * 100);
            HBox dmgRow = new HBox(2);
            dmgRow.setAlignment(Pos.CENTER);
            dmgRow.getChildren().addAll(
                    makeInlineIcon("/images/icons/icon_attack.png", "⚔", "#f7768e"),
                    makeText(GameBalance.POISON_CATALYST_DMG_MULT + "x (" + consumePct + "%"),
                    makeInlineIcon("/images/icons/icon_poison.png", "☠", "#9ece6a"),
                    makeText(")")
            );
            lines.add(dmgRow);
            Label killLbl = new Label("Kill: spread ☠");
            killLbl.setStyle("-fx-font-size: 9.5px; -fx-font-weight: bold; -fx-text-fill: #9ece6a;");
            lines.add(killLbl);
            return lines;
        }
        Label descLbl = new Label(buildCardEffectText(card));
        descLbl.setWrapText(true);
        descLbl.setAlignment(Pos.CENTER);
        descLbl.setStyle("-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: #e2e8f0; -fx-text-alignment: center;");
        lines.add(descLbl);
        return lines;
    }

    private HBox makeIconValueRow(String iconPath, String fallback, String text, String hex) {
        HBox row = new HBox(4);
        row.setAlignment(Pos.CENTER);
        Label txt = new Label(text);
        txt.setWrapText(true);
        txt.setTextAlignment(TextAlignment.CENTER);
        txt.setStyle("-fx-font-size: 10.5px; -fx-font-weight: bold; -fx-text-fill: " + hex + ";");
        row.getChildren().addAll(makeInlineIcon(iconPath, fallback, hex), txt);
        return row;
    }

    private Label makeText(String txt) {
        Label l = new Label(txt);
        l.setWrapText(true);
        l.setTextAlignment(TextAlignment.CENTER);
        l.setStyle("-fx-font-size: 9.5px; -fx-font-weight: bold; -fx-text-fill: #e2e8f0;");
        return l;
    }

    private Node makeInlineIcon(String path, String fallback, String hex) {
        ImageView iv = UIUtils.loadImageView(path, 11, 11);
        if (iv != null) return iv;
        Label l = new Label(fallback);
        l.setStyle("-fx-font-size: 9.5px; -fx-font-weight: bold; -fx-text-fill: " + hex + ";");
        return l;
    }

    private ImageView tryLoadAnyExtension(String basePathWithoutExt, double targetW, double targetH, double zoomFactor) {
        for (String ext : new String[]{".png", ".jpg", ".jpeg"}) {
            ImageView iv = UIUtils.loadImageView(basePathWithoutExt + ext, targetW * zoomFactor, targetH * zoomFactor);
            if (iv != null && iv.getImage() != null) {
                double imgW = iv.getImage().getWidth();
                double imgH = iv.getImage().getHeight();
                double scale = Math.max(targetW / imgW, targetH / imgH) * zoomFactor;
                double drawW = imgW * scale;
                double drawH = imgH * scale;
                iv.setPreserveRatio(true);
                iv.setFitWidth(drawW);
                iv.setFitHeight(drawH);
                double cropX = (drawW - targetW) / 2.0;
                double cropY = (drawH - targetH) / 2.0;
                Rectangle clip = new Rectangle(cropX, cropY, targetW, targetH);
                clip.setArcWidth(16);
                clip.setArcHeight(16);
                iv.setClip(clip);
                return iv;
            }
        }
        return null;
    }

    private ImageView loadFullCardArt(CardType card, double width, double height) {
        if (card.getSourceEnemy() != null) {
            String cleanEnemyName = card.getSourceEnemy().getName().toLowerCase().replaceAll("[^a-z0-9]", "");
            ImageView enemyImg = tryLoadAnyExtension("/images/enemies/" + cleanEnemyName, width, height, 1.24);
            if (enemyImg != null) return enemyImg;
        }
// Speciella familjekopplingar
        if (card == CardType.UTILITY_ZEPHYR_DANCE) {
            ImageView upwindImg = tryLoadAnyExtension("/images/cards/utility_upwind", width, height, 1.0);
            if (upwindImg != null) return upwindImg;
        }
        if (card == CardType.UTILITY_OVERDRIVE) {
            ImageView energyImg = tryLoadAnyExtension("/images/cards/utility_energy", width, height, 1.0);
            if (energyImg != null) return energyImg;
        }
        String cleanName = card.name().toLowerCase();
        ImageView specificImg = tryLoadAnyExtension("/images/cards/" + cleanName, width, height, 1.0);
        if (specificImg != null) return specificImg;
// Dela bild mellan Tier 1, 2 och 3 (t.ex. utility_fortify_1 -> utility_fortify, armor_1 -> armor, dodge_step_1 -> dodge_step)
        String baseFamilyName = cleanName.replaceAll("_[123]$", "");
        if (!baseFamilyName.equals(cleanName)) {
            ImageView familyImg = tryLoadAnyExtension("/images/cards/" + baseFamilyName, width, height, 1.0);
            if (familyImg != null) return familyImg;
        }
        String catFile = (card == CardType.POISON_DARTS_1 || card == CardType.POISON_DARTS_2) ? "cat_poison" : switch (card.getCategory()) {
            case ATTACK -> "cat_attack";
            case BLOCK -> "cat_block";
            case COMBO -> "cat_combo";
            case POISON -> "cat_poison";
            case UTILITY, UTILITY_TARGET -> "cat_utility";
        };
        return tryLoadAnyExtension("/images/cards/" + catFile, width, height, 1.0);
    }

    public static String buildCardEffectText(CardType card) {
        if (!card.getDescription().isEmpty()) {
            return card.getDescription();
        }
        List parts = new ArrayList<>();
        if (card.getCategory() == CardType.CardCategory.POISON) {
            parts.add("Apply " + card.getDamageText() + " Poison");
        } else if (card.getDamage() > 0) {
            parts.add("Deal " + card.getDamageText() + " Damage");
        }
        if (card.getBlock() > 0) {
            parts.add("Gain " + card.getBlockText() + " Block");
        }
        return String.join("\n", parts);
    }
}