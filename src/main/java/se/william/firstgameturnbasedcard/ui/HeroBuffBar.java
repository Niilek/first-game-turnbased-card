package se.william.firstgameturnbasedcard.ui;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import se.william.firstgameturnbasedcard.model.ActiveBuff;
import se.william.firstgameturnbasedcard.model.GameBalance;
import se.william.firstgameturnbasedcard.model.ItemType;
import se.william.firstgameturnbasedcard.model.Player;

public final class HeroBuffBar {

    private HeroBuffBar() {}

    public static HBox create(Player player) {
        HBox bar = new HBox(5);
        bar.setAlignment(Pos.CENTER);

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

        // Wind Charges (Phantom Dancer / Wind Strike)
        if (player.getWindCharges() > 0) {
            int charges = player.getWindCharges();
            HBox pill = createBuffPill(
                    "/images/icons/icon_dodge.png",
                    "»",
                    charges + "/" + GameBalance.MAX_WIND_CHARGES,
                    "#bb9af7",
                    true,
                    0
            );
            UIUtils.attachRichTooltip(
                    pill,
                    "Wind Charges (" + charges + "/" + GameBalance.MAX_WIND_CHARGES + ")",
                    "CLASS RESOURCE",
                    "Consumed by Wind Strike to deal bonus damage. Earned Combat Dodge controls Weaken strength.",
                    "#bb9af7"
            );
            bar.getChildren().add(pill);
        }

        // Venom Charges (Venomancer)
        if (player.getVenomCharges() > 0) {
            int vCharges = player.getVenomCharges();
            HBox pill = createBuffPill(
                    "/images/icons/icon_poison.png",
                    "☠",
                    vCharges + "/3 Venom",
                    "#9ece6a",
                    true,
                    0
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

        // 2. Bulwark Stance (nästa turs kort-Block-bonus)
        if (player.getNextTurnCardBlockBonus() > 0) {
            int bonus = player.getNextTurnCardBlockBonus();
            HBox pill = createBuffPill(
                    "/images/icons/icon_block.png",
                    "⛨",
                    "+" + bonus + " Next",
                    "#7dcfff",
                    true,
                    0
            );
            UIUtils.attachRichTooltip(
                    pill,
                    "Bulwark Stance (+" + bonus + " Block)",
                    "PREPARED FOR NEXT TURN",
                    "Your Block and Combo cards played next turn will grant +" + bonus + " extra Block.",
                    "#7dcfff"
            );
            bar.getChildren().add(pill);
        }

        // 3. Aktiv kort-Block-bonus denna tur
        if (player.getActiveCardBlockBonus() > 0) {
            int bonus = player.getActiveCardBlockBonus();
            HBox pill = createBuffPill(
                    "/images/icons/icon_block.png",
                    "⛨",
                    "+" + bonus + " Cards",
                    "#38bdf8",
                    true,
                    1
            );
            UIUtils.attachRichTooltip(
                    pill,
                    "Bulwark Active (+" + bonus + " Block)",
                    "ACTIVE THIS TURN",
                    "Every Block and Combo card you play this turn gains +" + bonus + " extra Block.",
                    "#38bdf8"
            );
            bar.getChildren().add(pill);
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
}