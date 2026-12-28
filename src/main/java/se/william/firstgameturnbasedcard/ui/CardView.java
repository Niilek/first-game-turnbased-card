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
import se.william.firstgameturnbasedcard.model.CardType;
import se.william.firstgameturnbasedcard.model.GameBalance;

import java.util.ArrayList;
import java.util.List;import javafx.scene.CacheHint;

public class CardView extends StackPane {

    private static final double CARD_W = 128;
    private static final double CARD_H = 178;

    public CardView(CardType card, boolean affordable) {
        this(card, affordable, false);
    }

    public CardView(CardType card, boolean affordable, boolean armorShifted) {
        setPrefSize(CARD_W, CARD_H);
        setMinSize(CARD_W, CARD_H);
        setMaxSize(CARD_W, CARD_H);

        String catColor = switch (card.getCategory()) {
            case ATTACK -> "#f7768e";                   // Coral-red
            case BLOCK -> "#7aa2f7";                    // Blue
            case COMBO -> "#bb9af7";                    // Purple
            case POISON -> "#9ece6a";                   // Green
            case UTILITY, UTILITY_TARGET -> "#e0af68";  // Gold
        };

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

        // Vinjett över bilden
        Region vignette = new Region();
        vignette.setPrefSize(CARD_W - 4, CARD_H - 4);
        vignette.setStyle("-fx-background-color: linear-gradient(to bottom, rgba(12,16,28,0.68) 0%, rgba(12,16,28,0.06) 45%, rgba(10,13,22,0.78) 100%); -fx-background-radius: 8;");
        getChildren().add(vignette);

        // 2. HUVUDINNEHÅLL
        VBox content = new VBox(4);
        content.setAlignment(Pos.TOP_CENTER);
        content.setPadding(new Insets(6, 6, 6, 6));

        Label nameLbl = new Label(card.getCardName());
        nameLbl.setWrapText(true);
        nameLbl.setMaxWidth(Double.MAX_VALUE);
        nameLbl.setAlignment(Pos.CENTER);
        nameLbl.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-line-spacing: -1.5px; -fx-text-fill: #f8fafc; -fx-text-alignment: center; -fx-background-color: rgba(14, 18, 30, 0.62); -fx-padding: 4 8 4 22; -fx-background-radius: 6; -fx-border-color: " + catColor + "66; -fx-border-radius: 6;");

        StackPane centerBadge = buildCenterEmblem(card, catColor, armorShifted);
        VBox.setVgrow(centerBadge, Priority.ALWAYS);

        VBox effectBox = new VBox(2.5);
        effectBox.setAlignment(Pos.CENTER);
        effectBox.setPadding(new Insets(5, 6, 5, 6));
        effectBox.setStyle("-fx-background-color: rgba(14, 18, 30, 0.62); -fx-border-color: " + catColor + "88; -fx-border-width: 1.2; -fx-border-radius: 7; -fx-background-radius: 7;");
        effectBox.getChildren().addAll(buildRichEffectLines(card, armorShifted));

        content.getChildren().addAll(nameLbl, centerBadge, effectBox);
        getChildren().add(content);

        // 3. 3D-ENERGIKULA I ÖVRE VÄNSTRA HÖRNET
        StackPane energyOrb = createEnergyOrb(card.getEnergyCost());
        StackPane.setAlignment(energyOrb, Pos.TOP_LEFT);
        StackPane.setMargin(energyOrb, new Insets(-2, 0, 0, -2));
        getChildren().add(energyOrb);

        // 4. SHIFTING-BADGE (⇄) UPPE TILL HÖGER FÖR RUSTNINGSKORT
        if (isArmorShiftCard) {
            Label shiftPill = new Label(armorShifted ? "⇄ THORNS" : "⇄ SHIFT");
            shiftPill.setStyle("-fx-font-size: 8px; -fx-font-weight: bold; "
                    + "-fx-text-fill: " + (armorShifted ? "#ff9e64" : "#fde047") + "; "
                    + "-fx-background-color: rgba(12, 16, 28, 0.90); "
                    + "-fx-border-color: " + (armorShifted ? "#ff9e64" : "#fde047") + "; "
                    + "-fx-border-width: 1; -fx-border-radius: 5; -fx-background-radius: 5; -fx-padding: 1 4;");
            StackPane.setAlignment(shiftPill, Pos.TOP_RIGHT);
            StackPane.setMargin(shiftPill, new Insets(-2, -2, 0, 0));
            getChildren().add(shiftPill);
        }

        // 5. DISKRET EVOLUTION TIER-INDIKATOR I NEDRE KANTEN
        Node tierBadge = createTierBadge(card.getTier());
        if (tierBadge != null) {
            StackPane.setAlignment(tierBadge, Pos.BOTTOM_RIGHT);
            StackPane.setMargin(tierBadge, new Insets(0, -6, -6, 0));
            getChildren().add(tierBadge);
        }

        // Cacha hela kortets grafik & DropShadow-effekter som en färdig textur
        setCache(true);
        setCacheHint(CacheHint.SPEED);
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

    private StackPane buildCenterEmblem(CardType card, String catColor, boolean armorShifted) {
        StackPane holder = new StackPane();
        holder.setAlignment(Pos.CENTER);

        String iconPath;
        String fallback;

        if (card.isShieldBashChainCard()) {
            int maxShred = (card == CardType.UTILITY_SHIELD_BASH_1)
                    ? GameBalance.SHIELD_BASH_T1_HIGH_SHRED
                    : GameBalance.SHIELD_BASH_T2_HIGH_SHRED;
            holder.getChildren().add(buildCenterIconWithBadge(
                    "/images/icons/armor_break.png", "⛨", "#c084fc",
                    "-1–" + maxShred
            ));
            return holder;
        } else if (card == CardType.ARMOR_1 || card == CardType.ARMOR_2 || card == CardType.ARMOR_3) {
            iconPath = armorShifted ? "/images/icons/icon_attack.png" : "/images/icons/icon_armor.png";
            fallback = armorShifted ? "⚔" : "◈";
            catColor = armorShifted ? "#ff9e64" : "#7dcfff";
        } else if (card.isWindStrikeChainCard()) {
            int baseWeaken = (card == CardType.UTILITY_WIND_STRIKE_1)
                    ? GameBalance.WIND_STRIKE_LOW_WEAKEN_PCT
                    : GameBalance.WIND_STRIKE_MID_WEAKEN_PCT;
            int maxWeaken = (card == CardType.UTILITY_WIND_STRIKE_1)
                    ? GameBalance.WIND_STRIKE_T1_MAX_WEAKEN_PCT
                    : GameBalance.WIND_STRIKE_T2_MAX_WEAKEN_PCT;
            holder.getChildren().add(buildCenterIconWithBadge(
                    "/images/icons/wind_swirl.png", "▼", "#38bdf8",
                    "-" + baseWeaken + "–" + maxWeaken + "%"
            ));
            return holder;
        } else if (card.isBlockDrawChainCard()) {
            iconPath = "/images/icons/icon_block.png";
            fallback = "⛨";
        } else if (card.isDodgeDrawChainCard()
                || card == CardType.UTILITY_UPWIND_1
                || card == CardType.UTILITY_UPWIND_2
                || card == CardType.UTILITY_ZEPHYR_DANCE) {
            iconPath = "/images/icons/icon_dodge.png";
            fallback = "»";
        } else if (card.isEnergyChainCard()) {
            iconPath = "/images/icons/icon_energy.png";
            fallback = "⚡";
        } else if (card == CardType.POISON_DARTS_1 || card == CardType.POISON_CATALYST || card.getCategory() == CardType.CardCategory.POISON) {
            iconPath = "/images/icons/icon_poison.png";
            fallback = "☠";
        } else if (card.getCategory() == CardType.CardCategory.ATTACK) {
            iconPath = "/images/icons/icon_attack.png";
            fallback = "⚔";
        } else if (card.getCategory() == CardType.CardCategory.BLOCK) {
            iconPath = "/images/icons/icon_block.png";
            fallback = "⛨";
        } else if (card.getCategory() == CardType.CardCategory.COMBO) {
            HBox comboIcons = new HBox(2);
            comboIcons.setAlignment(Pos.CENTER);
            Node atk = loadLargeIcon("/images/icons/icon_attack.png", "⚔", "#f7768e", 34);
            Node blk = loadLargeIcon("/images/icons/icon_block.png", "⛨", "#7aa2f7", 34);
            comboIcons.getChildren().addAll(atk, blk);
            holder.getChildren().add(comboIcons);
            return holder;
        } else {
            iconPath = "/images/icons/icon_energy.png";
            fallback = "✦";
        }
        Node iconNode = loadLargeIcon(iconPath, fallback, catColor, 42);
        holder.getChildren().add(iconNode);
        return holder;
    }
    private Node buildCenterIconWithBadge(String iconPath, String fallback, String accentHex, String badgeText) {
        StackPane stack = new StackPane();
        stack.setAlignment(Pos.CENTER);
        Node bigIcon = loadLargeIcon(iconPath, fallback, accentHex, 44);
        Label badge = new Label(badgeText);
        badge.setStyle("-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: #f8fafc; "
                + "-fx-background-color: rgba(12, 16, 28, 0.88); "
                + "-fx-border-color: " + accentHex + "; -fx-border-width: 1.2; "
                + "-fx-border-radius: 6; -fx-background-radius: 6; -fx-padding: 1 5;");
        badge.setEffect(new DropShadow(6, Color.BLACK));
        StackPane.setAlignment(badge, Pos.BOTTOM_CENTER);
        StackPane.setMargin(badge, new Insets(0, 0, -2, 0));
        stack.getChildren().addAll(bigIcon, badge);
        return stack;
    }
    private Node loadLargeIcon(String path, String fallback, String hex, double size) {
        ImageView iv = UIUtils.loadImageView(path, size, size);
        if (iv != null) {
            iv.setEffect(new DropShadow(10, Color.BLACK));
            return iv;
        }
        Label lbl = new Label(fallback);
        lbl.setStyle("-fx-font-size: " + (int) (size * 0.7) + "px; -fx-text-fill: " + hex + ";");
        lbl.setEffect(new DropShadow(8, Color.BLACK));
        return lbl;
    }
    private List<Node> buildRichEffectLines(CardType card, boolean armorShifted) {
        List<Node> lines = new ArrayList<>();
        if (card.getTier() == CardType.CardTier.ELITE || card.getTier() == CardType.CardTier.ELITE_EVOLVED) {
            if (card.getCategory() == CardType.CardCategory.POISON) {
                lines.add(makeIconValueRow("/images/icons/icon_poison.png", "☠", card.getDamageText() + " poison", "#9ece6a"));
            } else if (card.getMaxDamage() > 0) {
                lines.add(makeIconValueRow("/images/icons/icon_attack.png", "⚔", card.getDamageText() + " dmg", "#f7768e"));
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
            lines.add(makeIconValueRow("/images/icons/icon_attack.png", "⚔", card.getDamageText() + " dmg", "#f7768e"));
            lines.add(makeIconValueRow("/images/icons/icon_block.png", "⛨", card.getBlockText() + " block", "#7aa2f7"));
            return lines;
        }
        if (card.getCategory() == CardType.CardCategory.ATTACK) {
            lines.add(makeIconValueRow("/images/icons/icon_attack.png", "⚔", card.getDamageText() + " dmg", "#f7768e"));
            return lines;
        }
        if (card == CardType.ARMOR_1 || card == CardType.ARMOR_2 || card == CardType.ARMOR_3) {
            int armorGain = switch (card) {
                case ARMOR_1 -> GameBalance.CHITIN_PLATING_ARMOR;
                case ARMOR_2 -> GameBalance.IRON_CARAPACE_ARMOR;
                default -> GameBalance.ADAMANTINE_PLATE_ARMOR;
            };
            int thornsGain = switch (card) {
                case ARMOR_1 -> GameBalance.CHITIN_PLATING_REPEAT_THORNS;
                case ARMOR_2 -> GameBalance.IRON_CARAPACE_REPEAT_THORNS;
                default -> GameBalance.ADAMANTINE_PLATE_REPEAT_THORNS;
            };
            lines.add(makeIconValueRow("/images/icons/icon_block.png", "⛨", card.getBlockText() + " block", "#7aa2f7"));
            if (armorShifted) {
                lines.add(makeIconValueRow("/images/icons/icon_attack.png", "⚔", "+" + thornsGain + " thorns (1t)", "#ff9e64"));
            } else {
                HBox shiftRow = new HBox(3);
                shiftRow.setAlignment(Pos.CENTER);
                shiftRow.getChildren().addAll(
                        makeInlineIcon("/images/icons/icon_armor.png", "◈", "#7dcfff"),
                        makeText("+" + armorGain + " ⇄"),
                        makeInlineIcon("/images/icons/icon_attack.png", "⚔", "#ff9e64"),
                        makeText("+" + thornsGain)
                );
                lines.add(shiftRow);
            }
            return lines;
        }
        if (card == CardType.DODGE_STEP_1 || card == CardType.DODGE_STEP_2) {
            int dodgeGain = (card == CardType.DODGE_STEP_1) ? GameBalance.DODGE_STEP_T1_DODGE : GameBalance.DODGE_STEP_T2_DODGE;
            lines.add(makeIconValueRow("/images/icons/icon_block.png", "⛨", card.getBlockText() + " block", "#7aa2f7"));
            lines.add(makeIconValueRow("/images/icons/icon_dodge.png", "»", "+" + dodgeGain + "% dodge", "#9ece6a"));
            return lines;
        }
        if (card == CardType.UTILITY_FORTIFY_1 || card == CardType.UTILITY_FORTIFY_2) {
            int perTurn = (card == CardType.UTILITY_FORTIFY_1)
                    ? GameBalance.FORTIFICATION_T1_BLOCK_PER_TURN
                    : GameBalance.FORTIFICATION_T2_BLOCK_PER_TURN;
            lines.add(makeIconValueRow("/images/icons/icon_block.png", "⛨", "+" + perTurn + " / turn", "#7aa2f7"));
            lines.add(makeDurationRow(GameBalance.FORTIFICATION_TURNS, GameBalance.MAX_FORTIFICATION_TURNS));
            return lines;
        }
        if (card == CardType.UTILITY_UPWIND_1 || card == CardType.UTILITY_UPWIND_2) {
            int perTurn = (card == CardType.UTILITY_UPWIND_1)
                    ? GameBalance.UPWIND_T1_DODGE_PER_TURN
                    : GameBalance.UPWIND_T2_DODGE_PER_TURN;
            if (card.getMaxBlock() > 0) {
                lines.add(makeIconValueRow("/images/icons/icon_block.png", "⛨", card.getBlockText() + " block", "#7aa2f7"));
            }
            lines.add(makeIconValueRow("/images/icons/icon_dodge.png", "»", "+" + perTurn + "% / turn", "#9ece6a"));
            lines.add(makeDurationRow(GameBalance.UPWIND_TURNS, GameBalance.MAX_UPWIND_TURNS));
            return lines;
        }

        if (card.getCategory() == CardType.CardCategory.BLOCK) {
            lines.add(makeIconValueRow("/images/icons/icon_block.png", "⛨", card.getBlockText() + " block", "#7aa2f7"));
            return lines;
        }
        if (card == CardType.POISON_JAB_1 || card == CardType.POISON_JAB_2) {
            int charges = (card == CardType.POISON_JAB_1)
                    ? GameBalance.POISON_JAB_T1_VENOM_CHARGES
                    : GameBalance.POISON_JAB_T2_VENOM_CHARGES;
            lines.add(makeIconValueRow("/images/icons/icon_attack.png", "⚔", card.getDamageText() + " dmg", "#f7768e"));
            lines.add(makeIconValueRow("/images/icons/icon_poison.png", "☠", card.getDamageText() + " poison • +" + charges + " chg", "#9ece6a"));
            return lines;
        }
        if (card == CardType.POISON_DARTS_1 || card == CardType.POISON_DARTS_2) {
            int darts = (card == CardType.POISON_DARTS_1) ? GameBalance.POISON_DARTS_T1_COUNT : GameBalance.POISON_DARTS_T2_COUNT;
            int stacks = (card == CardType.POISON_DARTS_1) ? GameBalance.POISON_DARTS_T1_STACKS : GameBalance.POISON_DARTS_T2_STACKS;
            lines.add(makeIconValueRow("/images/icons/icon_poison.png", "☠", darts + "x " + stacks + " poison", "#9ece6a"));
            lines.add(makeText("Random targets"));
            return lines;
        }
        if (card == CardType.UTILITY_VENOMVEINS_1 || card == CardType.UTILITY_VENOMVEINS_2) {
            int charges = (card == CardType.UTILITY_VENOMVEINS_1) ? GameBalance.VENOM_VEINS_T1_CHARGES : GameBalance.VENOM_VEINS_T2_CHARGES;
            lines.add(makeIconValueRow("/images/icons/icon_block.png", "⛨", card.getBlockText() + " block", "#7aa2f7"));
            lines.add(makeIconValueRow("/images/icons/icon_poison.png", "☠", "+" + charges + " venom", "#9ece6a"));
            return lines;
        }
        if (card.getCategory() == CardType.CardCategory.POISON) {
            lines.add(makeIconValueRow("/images/icons/icon_poison.png", "☠", card.getDamageText() + " poison", "#9ece6a"));
            if (card.getMaxBlock() > 0) {
                lines.add(makeIconValueRow("/images/icons/icon_block.png", "⛨", card.getBlockText() + " block", "#7aa2f7"));
            }
            return lines;
        }
        if (card.isDodgeDrawChainCard()) {
            int drawCount = switch (card) {
                case UTILITY_DODGE_DRAW_1 -> GameBalance.DODGE_DRAW_T1_CARDS;
                case UTILITY_DODGE_DRAW_2 -> GameBalance.DODGE_DRAW_T2_CARDS;
                default -> GameBalance.DODGE_DRAW_T3_CARDS;
            };
            int dodgeGain = switch (card) {
                case UTILITY_DODGE_DRAW_1 -> GameBalance.DODGE_DRAW_T1_DODGE;
                case UTILITY_DODGE_DRAW_2 -> GameBalance.DODGE_DRAW_T2_DODGE;
                default -> GameBalance.DODGE_DRAW_T3_DODGE;
            };
            lines.add(makeIconValueRow("/images/cards/icon_draw.png", "🃏", "Draw " + drawCount + " cards", "#7dcfff"));
            lines.add(makeIconValueRow("/images/icons/icon_dodge.png", "»", "+" + dodgeGain + "% dodge", "#9ece6a"));
            return lines;
        }
        if (card.isEnergyChainCard()) {
            int energy = (card == CardType.UTILITY_ENERGY_1) ? GameBalance.ENERGY_CARD_T1_ENERGY : GameBalance.ENERGY_CARD_T2_ENERGY;
            int draw = (card == CardType.UTILITY_ENERGY_1) ? GameBalance.ENERGY_CARD_T1_DRAW : GameBalance.ENERGY_CARD_T2_DRAW;
            lines.add(makeIconValueRow("/images/icons/icon_energy.png", "⚡", "+" + energy + " energy", "#e0af68"));
            lines.add(makeIconValueRow("/images/cards/icon_draw.png", "🃏", draw == 1 ? "Draw 1 card" : "Draw " + draw + " cards", "#7dcfff"));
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
            lines.add(formulaRow);
            HBox subRow = new HBox(3);
            subRow.setAlignment(Pos.CENTER);
            subRow.getChildren().addAll(
                    makeText("Uses 50%"),
                    makeInlineIcon("/images/icons/icon_block.png", "⛨", "#7aa2f7"),
                    makeText("•"),
                    makeInlineIcon("/images/icons/turns_hourglass.png", "⏳", "#cbd5e1"),
                    makeText(GameBalance.FINISHER_LOW_DEBUFF_TURNS + "-" + GameBalance.FINISHER_HIGH_DEBUFF_TURNS)
            );
            lines.add(subRow);
            return lines;
        }
        if (card.isWindStrikeChainCard()) {
            boolean isT1 = (card == CardType.UTILITY_WIND_STRIKE_1);
            int baseDmg = isT1 ? GameBalance.WIND_STRIKE_T1_BASE_DMG : GameBalance.WIND_STRIKE_T2_BASE_DMG;
            int dmgPerCharge = isT1 ? GameBalance.WIND_STRIKE_T1_DMG_PER_CHARGE : GameBalance.WIND_STRIKE_T2_DMG_PER_CHARGE;
            int maxCharges = isT1 ? GameBalance.WIND_STRIKE_T1_MAX_CHARGES : GameBalance.WIND_STRIKE_T2_MAX_CHARGES;
            int maxConsume = isT1 ? GameBalance.WIND_STRIKE_T1_MAX_CONSUME : GameBalance.WIND_STRIKE_T2_MAX_CONSUME;
            HBox dmgRow = new HBox(2);
            dmgRow.setAlignment(Pos.CENTER);
            dmgRow.getChildren().addAll(
                    makeInlineIcon("/images/icons/icon_attack.png", "⚔", "#f7768e"),
                    makeText(baseDmg + " (+" + dmgPerCharge + "/"),
                    makeInlineIcon("/images/icons/wind_swirl.png", "🌪", "#bb9af7"),
                    makeText(" max " + maxCharges + ")")
            );
            lines.add(dmgRow);
            HBox consumeRow = new HBox(3);
            consumeRow.setAlignment(Pos.CENTER);
            consumeRow.getChildren().addAll(
                    makeText("Uses up to " + maxConsume + "%"),
                    makeInlineIcon("/images/icons/icon_dodge.png", "»", "#9ece6a")
            );
            lines.add(consumeRow);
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
            Label killLbl = new Label("Kill: spread rest ☠");
            killLbl.setStyle("-fx-font-size: 9.5px; -fx-font-weight: bold; -fx-text-fill: #9ece6a;");
            lines.add(killLbl);
            return lines;
        }
        Label descLbl = new Label(buildCardEffectText(card));
        descLbl.setWrapText(true);
        descLbl.setAlignment(Pos.CENTER);
        descLbl.setStyle("-fx-font-size: 10.5px; -fx-font-weight: bold; -fx-text-fill: #e2e8f0; -fx-text-alignment: center;");
        lines.add(descLbl);
        return lines;
    }
    private HBox makeDurationRow(int turns, int maxTurns) {
        HBox row = new HBox(2);
        row.setAlignment(Pos.CENTER);
        row.getChildren().addAll(
                makeText(String.valueOf(turns)),
                makeInlineIcon("/images/icons/turns_hourglass.png", "⏳", "#cbd5e1"),
                makeText("(max " + maxTurns),
                makeInlineIcon("/images/icons/turns_hourglass.png", "⏳", "#cbd5e1"),
                makeText(")")
        );
        return row;
    }
    private HBox makeIconValueRow(String iconPath, String fallback, String text, String hex) {
        HBox row = new HBox(5);
        row.setAlignment(Pos.CENTER);
        Label txt = new Label(text);
        txt.setStyle("-fx-font-size: 11.5px; -fx-font-weight: bold; -fx-text-fill: " + hex + ";");
        row.getChildren().addAll(makeInlineIcon(iconPath, fallback, hex), txt);
        return row;
    }
    private Label makeText(String txt) {
        Label l = new Label(txt);
        l.setStyle("-fx-font-size: 10.5px; -fx-font-weight: bold; -fx-text-fill: #e2e8f0;");
        return l;
    }
    private Node makeInlineIcon(String path, String fallback, String hex) {
        ImageView iv = UIUtils.loadImageView(path, 13, 13);
        if (iv != null) return iv;
        Label l = new Label(fallback);
        l.setStyle("-fx-font-size: 10.5px; -fx-font-weight: bold; -fx-text-fill: " + hex + ";");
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
        String cleanName = card.name().toLowerCase();
        ImageView specificImg = tryLoadAnyExtension("/images/cards/" + cleanName, width, height, 1.0);
        if (specificImg != null) return specificImg;
        String catFile = (card == CardType.POISON_DARTS_1) ? "cat_poison" : switch (card.getCategory()) {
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