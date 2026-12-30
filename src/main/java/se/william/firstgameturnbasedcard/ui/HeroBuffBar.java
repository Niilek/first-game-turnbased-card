package se.william.firstgameturnbasedcard.ui;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import se.william.firstgameturnbasedcard.model.*;

import java.util.List;

public final class HeroBuffBar {

    private HeroBuffBar() {}

    public static VBox create(Player player) {
        return create(player, java.util.List.of());
    }

    public static VBox create(Player player, java.util.List<se.william.firstgameturnbasedcard.model.Enemy> enemies) {
        VBox bar = new VBox(4);
        bar.setAlignment(Pos.CENTER);
        bar.setFillWidth(false); // Viktigt: hindrar smalare pills från att sträckas ut till bredaste pillens bredd


        // 1. Multi-turn buffs (Fortification, Armor Juice, Smoke Bomb, Energy Stim)
        for (ActiveBuff buff : player.getActiveBuffs()) {
            if (buff.isExpired()) continue;
            int displayTurns = (buff.getType() == ItemType.ItemCategory.BLOCK)
                    ? Math.max(1, buff.getTurnsRemaining() - 1)
                    : buff.getTurnsRemaining();
            switch (buff.getType()) {
                case BLOCK -> {
                    HBox pill = createBuffPill(
                            "/images/icons/icon_block.png",
                            "⛨",
                            "+" + buff.getPower(),
                            "#7aa2f7",
                            true,
                            displayTurns
                    );
                    UIUtils.attachRichTooltip(
                            pill,
                            "Fortification (+" + buff.getPower() + " Block/turn)",
                            "ACTIVE BUFF  •  " + displayTurns + " TURN(S) LEFT",
                            "Grants +" + buff.getPower() + " Block automatically at the start of your next " + displayTurns + " turn(s) (stacks up to " + GameBalance.MAX_FORTIFICATION_TURNS + "t).",
                            "#7aa2f7"
                    );
                    bar.getChildren().add(pill);
                }
                case ARMOR -> {
                    HBox pill = createBuffPill(
                            "/images/icons/icon_armor.png",
                            "◈",
                            "+" + buff.getPower(),
                            "#7dcfff",
                            true,
                            displayTurns
                    );
                    UIUtils.attachRichTooltip(
                            pill,
                            "Reinforced Armor (+" + buff.getPower() + ")",
                            "ACTIVE BUFF  •  " + displayTurns + " TURN(S) LEFT",
                            "Reduces all incoming physical damage by " + buff.getPower() + " for " + displayTurns + " more turn(s).",
                            "#7dcfff"
                    );
                    bar.getChildren().add(pill);
                }
                case DODGE -> {
                    HBox pill = createBuffPill(
                            "/images/icons/icon_dodge.png",
                            "»",
                            "+" + buff.getPower() + "%",
                            "#9ece6a",
                            true,
                            displayTurns
                    );
                    UIUtils.attachRichTooltip(
                            pill,
                            "Evasion Boost (+" + buff.getPower() + "% Dodge)",
                            "ACTIVE BUFF  •  " + displayTurns + " TURN(S) LEFT",
                            "Increases your active Dodge chance by +" + buff.getPower() + "% for " + displayTurns + " more turn(s).",
                            "#9ece6a"
                    );
                    bar.getChildren().add(pill);
                }
                case ENERGY -> {
                    HBox pill = createBuffPill(
                            "/images/icons/icon_energy.png",
                            "⚡",
                            "+" + buff.getPower(),
                            "#e0af68",
                            true,
                            displayTurns
                    );
                    UIUtils.attachRichTooltip(
                            pill,
                            "Surge Energy (+" + buff.getPower() + ")",
                            "ACTIVE BUFF  •  " + displayTurns + " TURN(S) LEFT",
                            "Grants +" + buff.getPower() + " extra Energy at the start of your next " + displayTurns + " turn(s).",
                            "#e0af68"
                    );
                    bar.getChildren().add(pill);
                }
                default -> {}
            }
        }

        // Thorns (aktiv denna runda)
        if (player.getThorns() > 0) {
            int thorns = player.getThorns();
            HBox pill = createBuffPill(
                    "/images/icons/icon_attack.png",
                    "⚔",
                    "+" + thorns + " Thorns",
                    "#ff9e64",
                    true,
                    1
            );
            UIUtils.attachRichTooltip(
                    pill,
                    "Thorns (+" + thorns + " Damage)",
                    "ACTIVE THIS TURN (1t)",
                    "Reflects " + thorns + " damage back to any enemy that hits you this turn.",
                    "#ff9e64"
            );
            bar.getChildren().add(pill);
        }

        // Wind Charges (6 visuella noder för Phantom Dancer / Wind-kort)
        if (player.getPlayerClass() == PlayerClass.PHANTOM_DANCER || player.getWindCharges() > 0) {
            int charges = player.getWindCharges();
            HBox pill = createChargePipsPill(
                    "/images/icons/wind_swirl.png",
                    "🌪",
                    charges,
                    Player.MAX_WIND_CHARGES, // 6 noder
                    "#bb9af7"
            );
            UIUtils.attachRichTooltip(
                    pill,
                    "Wind Charges (" + charges + "/" + Player.MAX_WIND_CHARGES + ")",
                    "CLASS RESOURCE",
                    "Consumed by Wind Strike (max 3) and Gale Tempest (max 5) for +1 damage & +3% Weaken per charge.",
                    "#bb9af7"
            );
            bar.getChildren().add(pill);
        }

        // 1. Venom Charges (5 visuella noder för Venomancer — syns alltid, även vid 0/5)
        if (player.getPlayerClass() == PlayerClass.VENOMANCER || player.getVenomCharges() > 0) {
            int vCharges = player.getVenomCharges();
            HBox pill = createChargePipsPill(
                    "/images/icons/icon_poison.png",
                    "☠",
                    vCharges,
                    5,
                    "#9ece6a"
            );
            UIUtils.attachRichTooltip(
                    pill,
                    "Venom Charges (" + vCharges + "/5)",
                    "CLASS RESOURCE",
                    "Spent on direct attacks to apply Poison (respects enemy Poison Resistance).",
                    "#9ece6a"
            );
            bar.getChildren().add(pill);
        }

        // 2. Toxic Splash (aktiv 1-turs buff från klassknappen)
        if (player.isVenomSplashActive()) {
            HBox splashPill = createBuffPill(
                    "/images/icons/icon_poison.png",
                    "☠",
                    "+1 Splash",
                    "#9ece6a",
                    true,
                    1
            );
            UIUtils.attachRichTooltip(
                    splashPill,
                    "Toxic Splash Active",
                    "ACTIVE THIS TURN (1t)",
                    "Every direct attack you play this turn also applies +1 Poison to all other alive enemies.",
                    "#9ece6a"
            );
            bar.getChildren().add(splashPill);
        }

        // 3. Toxic Siphon (live-förhandsvisning av Block vid End Turn)
        if (player.getPlayerClass() == PlayerClass.VENOMANCER && enemies != null) {
            int totalBoardPoison = enemies.stream()
                    .filter(e -> e != null && e.isAlive())
                    .mapToInt(se.william.firstgameturnbasedcard.model.Enemy::getPoison)
                    .sum();
            int maxSiphon = GameBalance.VENOMANCER_TOXIC_SIPHON_MAX_BLOCK;
            int siphonBlock = Math.min(maxSiphon, totalBoardPoison / 2);
            int nextThreshold = (siphonBlock < maxSiphon) ? ((siphonBlock + 1) * 2) : (maxSiphon * 2);

            if (siphonBlock > 0) {
                HBox siphonPill = createBuffPill(
                        "/images/icons/icon_block.png",
                        "⛨",
                        "Siphon +" + siphonBlock,
                        "#7aa2f7",
                        true,
                        0
                );
                String nextInfo = (siphonBlock < maxSiphon)
                        ? "\nNext tier: +" + (siphonBlock + 1) + " Block at " + nextThreshold + " total Poison."
                        : "\nMaximum Siphon cap (+" + maxSiphon + " Block) reached!";
                UIUtils.attachRichTooltip(
                        siphonPill,
                        "Toxic Siphon (+" + siphonBlock + " Block)",
                        "END OF TURN PASSIVE • " + totalBoardPoison + " BOARD POISON",
                        "Grants +1 Block per 2 active Poison stacks across all enemies when you end your turn (max +" + maxSiphon + ")."
                                + nextInfo,
                        "#7aa2f7"
                );
                bar.getChildren().add(siphonPill);
            }
        }

        // 4. Temp Turn Dodge
        if (player.getTempTurnDodge() > 0) {
            int tempDodge = player.getTempTurnDodge();
            HBox pill = createBuffPill(
                    "/images/icons/icon_dodge.png",
                    "»",
                    "+" + tempDodge + "%",
                    "#9ece6a",
                    true,
                    1
            );
            UIUtils.attachRichTooltip(
                    pill,
                    "Fleet Footwork (+" + tempDodge + "% Dodge)",
                    "ACTIVE THIS TURN (1t)",
                    "Grants +" + tempDodge + "% temporary Dodge until the end of this enemy turn.",
                    "#9ece6a"
            );
            bar.getChildren().add(pill);
        }

        // 5. 2x Dodge Boost
        if (player.isDodgeDoubledActive()) {
            HBox pill = createBuffPill(
                    "/images/icons/icon_dodge.png",
                    "»",
                    "2x",
                    "#bb9af7",
                    true,
                    1
            );
            UIUtils.attachRichTooltip(
                    pill,
                    "2x Dodge Boost Active",
                    "ACTIVE THIS TURN (1t)",
                    "Your total Dodge is doubled (up to " + GameBalance.PLAYER_ABSOLUTE_MAX_DODGE + "%) for this turn!",
                    "#bb9af7"
            );
            bar.getChildren().add(pill);
        }

        // 6. Ring of Regeneration
        if (player.hasUniqueItem(ItemType.RING_OF_REGEN)) {
            int regenTurnsLeft = Math.max(0, GameBalance.RING_OF_REGEN_TURNS - player.getCombatTurnCount());
            if (regenTurnsLeft > 0) {
                int healAmt = ItemType.RING_OF_REGEN.getEffectPower();
                HBox pill = createBuffPill(
                        "/images/icons/icon_heart.png",
                        "♥",
                        "+" + healAmt,
                        "#9ece6a",
                        true,
                        regenTurnsLeft
                );
                UIUtils.attachRichTooltip(
                        pill,
                        "Ring of Regeneration (+" + healAmt + " HP)",
                        "RELIC BUFF  •  " + regenTurnsLeft + " TURN(S) LEFT",
                        "Restores +" + healAmt + " HP at the start of your next " + regenTurnsLeft + " turn(s) in this battle.",
                        "#9ece6a"
                );
                bar.getChildren().add(pill);
            }
        }

        return bar;
    }

    private static HBox createBuffPill(String iconPath, String fallback, String text, String accentHex,
                                       boolean showUpArrow, int turnsLeft) {
        HBox pill = new HBox(4);
        pill.setAlignment(Pos.CENTER);
        pill.setMinWidth(Region.USE_PREF_SIZE);
        pill.setStyle("-fx-background-color: rgba(12, 16, 28, 0.78); "
                + "-fx-border-color: " + accentHex + "cc; -fx-border-width: 1.3; "
                + "-fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 3 8;");
        pill.setEffect(new DropShadow(6, Color.BLACK));

        ImageView icon = UIUtils.loadImageView(iconPath, 18, 18);
        if (icon != null) {
            icon.setEffect(new DropShadow(4, Color.BLACK));
            pill.getChildren().add(icon);
        } else {
            Label fb = new Label(fallback);
            fb.setStyle("-fx-font-size: 12.5px; -fx-font-weight: bold; -fx-text-fill: " + accentHex + ";");
            pill.getChildren().add(fb);
        }

        if (showUpArrow) {
            Label arrow = new Label("▲");
            arrow.setStyle("-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: #4ade80;");
            pill.getChildren().add(arrow);
        }

        Label valLbl = new Label(text);
        valLbl.setStyle("-fx-font-size: 12.5px; -fx-font-weight: bold; -fx-text-fill: #f8fafc;");
        valLbl.setEffect(new DropShadow(3, Color.BLACK));
        pill.getChildren().add(valLbl);

        if (turnsLeft > 0) {
            ImageView clock = UIUtils.loadImageView("/images/icons/turns_hourglass.png", 14, 14);
            if (clock != null) {
                pill.getChildren().add(clock);
            }
            Label turnLbl = new Label(String.valueOf(turnsLeft));
            turnLbl.setStyle("-fx-font-size: 11.5px; -fx-font-weight: bold; -fx-text-fill: #cbd5e1;");
            pill.getChildren().add(turnLbl);
        }
        return pill;
    }

    private static HBox createChargePipsPill(String iconPath, String fallback, int current, int max, String accentHex) {
        HBox pill = new HBox(5);
        pill.setAlignment(Pos.CENTER);
        pill.setMinWidth(Region.USE_PREF_SIZE);
        pill.setStyle("-fx-background-color: rgba(12, 16, 28, 0.82); "
                + "-fx-border-color: " + accentHex + "cc; -fx-border-width: 1.3; "
                + "-fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 4 8;");
        pill.setEffect(new DropShadow(6, Color.BLACK));

        ImageView icon = UIUtils.loadImageView(iconPath, 16, 16);
        if (icon != null) {
            icon.setEffect(new DropShadow(4, Color.BLACK));
            pill.getChildren().add(icon);
        } else {
            Label fb = new Label(fallback);
            fb.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: " + accentHex + ";");
            pill.getChildren().add(fb);
        }

        HBox pipsRow = new HBox(3.5);
        pipsRow.setAlignment(Pos.CENTER);
        for (int i = 0; i < max; i++) {
            boolean filled = i < current;
            Circle pip = new Circle(4.2);
            if (filled) {
                pip.setFill(Color.web(accentHex));
                pip.setStroke(Color.web("#ffffff", 0.85));
                pip.setStrokeWidth(1.0);
                DropShadow glow = new DropShadow(6, Color.web(accentHex, 0.9));
                glow.setSpread(0.25);
                pip.setEffect(glow);
            } else {
                pip.setFill(Color.rgb(15, 20, 32, 0.85));
                pip.setStroke(Color.web(accentHex, 0.45));
                pip.setStrokeWidth(1.1);
            }
            pipsRow.getChildren().add(pip);
        }

        pill.getChildren().add(pipsRow);
        return pill;
    }
}