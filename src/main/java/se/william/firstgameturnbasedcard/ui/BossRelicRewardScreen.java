package se.william.firstgameturnbasedcard.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;
import se.william.firstgameturnbasedcard.SoundManager;
import se.william.firstgameturnbasedcard.model.Biome;
import se.william.firstgameturnbasedcard.model.GameBalance;
import se.william.firstgameturnbasedcard.model.Player;

public class BossRelicRewardScreen extends VBox {

    public BossRelicRewardScreen(Player player, int currentAct, int nextAct, Runnable onComplete) {
        this(player, Biome.getStandardBiomeForAct(currentAct), currentAct, nextAct, onComplete);
    }

    public BossRelicRewardScreen(Player player, Biome biome, int currentAct, int nextAct, Runnable onComplete) {
        super(0);
        setAlignment(Pos.CENTER);
        setPadding(new Insets(30));
        SoundManager.playTitleMusic();

        ImageView transitionBg = SpriteLoader.loadTransitionBackground(currentAct);
        if (transitionBg != null && transitionBg.getImage() != null && transitionBg.getImage().getUrl() != null) {
            setStyle("-fx-background-image: url('" + transitionBg.getImage().getUrl() + "'); "
                    + "-fx-background-size: cover; -fx-background-position: center center;");
        } else {
            setStyle(UIUtils.getBackgroundImageStyle("", currentAct));
        }

        VBox panel = new VBox(20);
        panel.setAlignment(Pos.CENTER);
        panel.setPadding(new Insets(28, 38, 32, 38));
        panel.setMaxWidth(980);
        panel.setStyle(UIUtils.getTranslucentPanelCss("rgba(224, 175, 104, 0.75)", 2.0, 20));

        Label header = new Label("★ Act " + currentAct + " Boss Defeated! ★");
        header.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: #e0af68;");
        header.setEffect(new DropShadow(10, Color.BLACK));

        int hpBonus = GameBalance.BOSS_EVO_HP_BONUS;
        boolean gainsAct1Energy = (currentAct == 1 && player.getBaseEnergy() < player.getMaxEnergy());
        if (gainsAct1Energy) {
            player.increaseBaseEnergy(1);
        }


        String evoText = gainsAct1Energy
                ? "❤ Evolution Bonus: +" + hpBonus + " Max HP & ⚡ +1 Base Energy Permanently Gained!"
                : "❤ Evolution Bonus: +" + hpBonus + " Max HP Permanently Gained!";

        Label evoBonusBadge = new Label(evoText);
        evoBonusBadge.setStyle("-fx-font-size: 13.5px; -fx-font-weight: bold; -fx-text-fill: #9ece6a; "
                + "-fx-background-color: rgba(158, 206, 106, 0.14); -fx-border-color: #9ece6a88; "
                + "-fx-border-width: 1.5; -fx-padding: 5 16; -fx-background-radius: 12; -fx-border-radius: 12;");

        Label sub = new Label("Choose one permanent evolutionary blessing before entering Act " + nextAct + ":");
        sub.setStyle("-fx-font-size: 14px; -fx-text-fill: #cbd5e1;");

        HBox optionsRow = new HBox(18);
        optionsRow.setAlignment(Pos.CENTER);

        int armorPicked = player.getClaimedBossRelicCount("ARMOR");
        if (armorPicked < 1 && player.getBaseArmor() < player.getMaxArmor()) {
            optionsRow.getChildren().add(createRelicCard(
                    "/images/icons/icon_armor.png", "⛨", "#7dcfff",
                    "CARAPACE MUTATION (" + armorPicked + "/1)",
                    "+1 Base Armor",
                    "Reduce all unblocked damage by +1 permanently\n(Current: " + player.getBaseArmor() + " → " + (player.getBaseArmor() + 1) + ")",
                    () -> {
                        SoundManager.play(SoundManager.SoundEffect.BLOCK);
                        player.claimBossRelic("ARMOR");
                        player.increaseBaseArmor(1);
                        onComplete.run();
                    }
            ));
        }

        int penPicked = player.getClaimedBossRelicCount("ARMOR_PEN");
        int penCritBonus = GameBalance.BOSS_RELIC_PEN_CRIT_BONUS;
        if (penPicked < 1) {
            optionsRow.getChildren().add(createRelicCard(
                    "/images/icons/armor_break.png", "⚔", "#f7768e",
                    "PIERCING MUTATION (" + penPicked + "/1)",
                    "+1 Armor Pen • +" + penCritBonus + "% Crit",
                    "Your attacks ignore +1 enemy Armor and gain +" + penCritBonus + "% Base Crit permanently\n(Pen: " + player.getArmorPenetration() + " → " + (player.getArmorPenetration() + 1) + ")",
                    () -> {
                        SoundManager.play(SoundManager.SoundEffect.ATTACK);
                        player.claimBossRelic("ARMOR_PEN");
                        player.increaseArmorPenetration(1);
                        player.increasePermanentCritChance(penCritBonus);
                        onComplete.run();
                    }
            ));
        }

        int dodgePicked = player.getClaimedBossRelicCount("DODGE");
        int maxDodgeCap = GameBalance.PLAYER_ABSOLUTE_MAX_DODGE;
        int dodgeBonus = GameBalance.BOSS_RELIC_DODGE_BONUS;
        int critBonus = GameBalance.BOSS_RELIC_CRIT_BONUS;
        if (dodgePicked < 1 && player.getMaxDodge() < maxDodgeCap) {
            optionsRow.getChildren().add(createRelicCard(
                    "/images/icons/icon_dodge.png", "»", "#bb9af7",
                    "ZEPHYR SWIFTNESS (" + dodgePicked + "/1)",
                    "+" + dodgeBonus + "% Base & Max Dodge • +" + critBonus + "% Crit",
                    "Increase Dodge floor & cap by +" + dodgeBonus + "% and Base Crit by +" + critBonus + "%\n(Cap: " + player.getMaxDodge() + "% → " + Math.min(maxDodgeCap, player.getMaxDodge() + dodgeBonus) + "%)",
                    () -> {
                        SoundManager.play(SoundManager.SoundEffect.DODGE);
                        player.claimBossRelic("DODGE");
                        player.increaseMaxDodge(dodgeBonus);
                        player.increaseBaseDodge(dodgeBonus);
                        player.increasePermanentCritChance(critBonus);
                        onComplete.run();
                    }
            ));
        }

        int healGold = GameBalance.getBossRelicHealGold(currentAct);
        int bossHealAmount = Math.max(1, (int) Math.round(player.getMaxHealth() * GameBalance.BOSS_RELIC_HEAL_PERCENT));
        optionsRow.getChildren().add(createRelicCard(
                "/images/icons/icon_heart.png", "❤", "#9ece6a",
                "VITAL REGENERATION",
                "Heal +" + bossHealAmount + " HP (50%) & +" + healGold + " Gold",
                "Restore 50% of Max HP (" + player.getHp() + " → " + Math.min(player.getMaxHealth(), player.getHp() + bossHealAmount) + " HP)\nand claim +" + healGold + " Gold for the shop",
                () -> {
                    SoundManager.play(SoundManager.SoundEffect.HEAL);
                    player.restoreHealth(bossHealAmount);
                    player.gainCredits(healGold);
                    onComplete.run();
                }
        ));

        panel.getChildren().addAll(header, evoBonusBadge, sub, optionsRow);
        getChildren().add(panel);
    }

    private VBox createRelicCard(String iconPath, String fallback, String accentHex,
                                 String tag, String heading, String description, Runnable onSelect) {
        VBox card = new VBox(12);
        card.setAlignment(Pos.TOP_CENTER);
        card.setPadding(new Insets(18, 16, 18, 16));
        card.setPrefSize(218, 250);
        card.setMinSize(218, 250);
        card.setMaxSize(218, 250);

        String baseStyle = "-fx-background-color: linear-gradient(to bottom, rgba(18, 22, 36, 0.48), rgba(11, 13, 22, 0.68)); "
                + "-fx-border-color: " + accentHex + "66; -fx-border-width: 1.5; -fx-border-radius: 16; -fx-background-radius: 16; -fx-cursor: hand;";

        String hoverStyle = "-fx-background-color: linear-gradient(to bottom, rgba(38, 44, 72, 0.98), rgba(20, 23, 38, 0.99)); "
                + "-fx-border-color: #fde047; "
                + "-fx-border-width: 2.5; -fx-border-radius: 16; -fx-background-radius: 16; -fx-cursor: hand;";

        DropShadow baseShadow = new DropShadow(14, Color.color(0, 0, 0, 0.75));
        DropShadow hoverShadow = new DropShadow(22, Color.web(accentHex, 0.65));
        hoverShadow.setSpread(0.2);

        card.setStyle(baseStyle);
        card.setEffect(baseShadow);

        Label tagLbl = new Label(tag);
        tagLbl.setStyle("-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: " + accentHex + "; "
                + "-fx-background-color: rgba(13, 15, 24, 0.85); -fx-padding: 3 10; "
                + "-fx-background-radius: 8; -fx-border-color: " + accentHex + "55; -fx-border-radius: 8;");

        StackPane iconMedallion = new StackPane();
        iconMedallion.setPrefSize(66, 66);
        iconMedallion.setMinSize(66, 66);
        iconMedallion.setMaxSize(66, 66);
        iconMedallion.setStyle("-fx-background-color: #131624; -fx-border-color: " + accentHex + "; "
                + "-fx-border-width: 2.0; -fx-border-radius: 33; -fx-background-radius: 33;");
        iconMedallion.setEffect(new DropShadow(12, Color.web(accentHex, 0.45)));

        ImageView iv = UIUtils.loadImageView(iconPath, 38, 38);
        if (iv != null) {
            iconMedallion.getChildren().add(iv);
        } else {
            Label fb = new Label(fallback);
            fb.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: " + accentHex + ";");
            iconMedallion.getChildren().add(fb);
        }

        Label hLbl = new Label(heading);
        hLbl.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #f8fafc;");
        hLbl.setEffect(new DropShadow(6, Color.BLACK));

        Label dLbl = new Label(description);
        dLbl.setWrapText(true);
        dLbl.setTextAlignment(TextAlignment.CENTER);
        dLbl.setAlignment(Pos.CENTER);
        dLbl.setStyle("-fx-font-size: 12px; -fx-text-fill: #cbd5e1;");

        card.getChildren().addAll(tagLbl, iconMedallion, hLbl, dLbl);

        card.setOnMouseEntered(e -> {
            SoundManager.play(SoundManager.SoundEffect.CARD_HOVER);
            card.setStyle(hoverStyle);
            card.setEffect(hoverShadow);
            card.setScaleX(1.04);
            card.setScaleY(1.04);
            card.setTranslateY(-4);
        });
        card.setOnMouseExited(e -> {
            card.setStyle(baseStyle);
            card.setEffect(baseShadow);
            card.setScaleX(1.0);
            card.setScaleY(1.0);
            card.setTranslateY(0);
        });
        card.setOnMouseClicked(e -> {
            SoundManager.play(SoundManager.SoundEffect.CARD_PICK);
            onSelect.run();
        });

        return card;
    }
}
