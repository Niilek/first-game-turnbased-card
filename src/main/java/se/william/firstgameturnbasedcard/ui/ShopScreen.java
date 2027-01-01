package se.william.firstgameturnbasedcard.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import se.william.firstgameturnbasedcard.SoundManager;
import se.william.firstgameturnbasedcard.model.GameBalance;
import se.william.firstgameturnbasedcard.model.ItemType;
import se.william.firstgameturnbasedcard.model.NarrativeManager;
import se.william.firstgameturnbasedcard.model.Player;

import java.util.function.BiConsumer;

import se.william.firstgameturnbasedcard.model.CardType;

public class ShopScreen extends Pane {

    private static final String FONT_STACK = "'Segoe UI', 'Inter', 'Helvetica Neue', Arial, sans-serif";
    private final StackPane floatingTooltipSlot = new StackPane();

    public ShopScreen(Player player, int currentAct,
                      BiConsumer<Integer, Runnable> onOpenRemoveCardDialog,
                      BiConsumer<Integer, Runnable> onOpenUpgradeCardDialog,
                      Runnable onRefreshShop,
                      Runnable onLeaveShop) {
        setPrefSize(1580, 840);
        setStyle(UIUtils.getBackgroundImageStyle("/images/backgrounds/bg_shop.jpg", currentAct)
                + " -fx-font-family: " + FONT_STACK + ";");

        floatingTooltipSlot.setMouseTransparent(true);
        floatingTooltipSlot.setVisible(false);

        // 0. SHOPKEEPER DIALOG-RUTA UPPTILL I MITTEN
        int estimatedLevel = Math.max(1, (currentAct - 1) * 4 + 2);
        VBox merchantBubble = createMerchantDialogueBox(player, currentAct, estimatedLevel);
        merchantBubble.setLayoutX(455);
        merchantBubble.setLayoutY(74);
        getChildren().add(merchantBubble);

        // Liten träskylt/hint vid potion-hyllan
        Label potionSign = new Label("🧪 Healing potions can be drunk right here via your Bag!");
        potionSign.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 11px; -fx-font-weight: bold; "
                + "-fx-text-fill: #9ece6a; -fx-background-color: rgba(14, 17, 29, 0.88); "
                + "-fx-border-color: #9ece6a66; -fx-border-width: 1.2; -fx-padding: 4 10; "
                + "-fx-background-radius: 8; -fx-border-radius: 8;");
        potionSign.setEffect(new DropShadow(8, Color.BLACK));
        potionSign.setLayoutX(95);
        potionSign.setLayoutY(282);
        getChildren().add(potionSign);

        // 1. VÄNSTRA BOKHYLLAN — MITTENHYLLAN (Healing Potions)
        double[][] potionCoords = {
                {110, 326}, // Small healing potion
                {220, 326}, // Medium healing potion
                {320, 327}  // Large healing potion
        };
        int potionIdx = 0;

        // 2. HYLLAN DIREKT TILL HÖGER OM HANDLAREN
        double[][] energyCoords = {
                {740, 447}, // Small energy stim
                {840, 445}  // Adrenaline vial
        };
        int energyIdx = 0;

        double[][] combatBuffCoords = {
                {620, 328}, // Aegis flask
                {740, 330}, // Iron juice
                {840, 331}  // Smoke bomb
        };
        int combatBuffIdx = 0;

        // 3. HÖGRA VITRINSKÅPET (Unique Gear)
        double[][] uniqueCabinetCoords = {
                {1122, 250}, // Översta vänster: Piercing fang (Armor Pen)
                {1225, 250}, // Översta mitten: Ring of regeneration
                {1122, 348}, // Mellersta vänster: Wind cloak (Dodge)
                {1122, 446}  // Understa vänster: Chainmail -> Dragon scale (Armor-kedja)
        };

        int uniqueIdx = 0;

        ItemType[] orderedItems = {
                ItemType.SMALL_HEALINGPOTION,
                ItemType.MEDIUM_HEALINGPOTION,
                ItemType.LARGE_HEALINGPOTION,
                ItemType.ENERGY_STIM,
                ItemType.ADRENALINE_VIAL,
                ItemType.AEGIS_FLASK,
                ItemType.IRON_JUICE,
                ItemType.SMOKE_BOMB,
                ItemType.PIERCING_FANG,
                ItemType.RING_OF_REGEN,
                ItemType.CHAINMAIL,
                //ItemType.DRAGON_SCALE
        };

        for (ItemType item : orderedItems) {
            if (player.hasUniqueItem(item)) continue;
            if (item.getCategory() == ItemType.ItemCategory.POTION && potionIdx < potionCoords.length) {
                VBox spot = createShelfItemNode(item, player, onRefreshShop);
                spot.setLayoutX(potionCoords[potionIdx][0]);
                spot.setLayoutY(potionCoords[potionIdx][1]);
                getChildren().add(spot);
                potionIdx++;
            } else if (item.getCategory() == ItemType.ItemCategory.ENERGY && energyIdx < energyCoords.length) {
                VBox spot = createShelfItemNode(item, player, onRefreshShop);
                spot.setLayoutX(energyCoords[energyIdx][0]);
                spot.setLayoutY(energyCoords[energyIdx][1]);
                getChildren().add(spot);
                energyIdx++;
            } else if (item.isUnique() && uniqueIdx < uniqueCabinetCoords.length) {
                VBox spot = createShelfItemNode(item, player, onRefreshShop);
                spot.setLayoutX(uniqueCabinetCoords[uniqueIdx][0]);
                spot.setLayoutY(uniqueCabinetCoords[uniqueIdx][1]);
                getChildren().add(spot);
                uniqueIdx++;
            } else if (!item.isUnique() && combatBuffIdx < combatBuffCoords.length) {
                VBox spot = createShelfItemNode(item, player, onRefreshShop);
                spot.setLayoutX(combatBuffCoords[combatBuffIdx][0]);
                spot.setLayoutY(combatBuffCoords[combatBuffIdx][1]);
                getChildren().add(spot);
                combatBuffIdx++;
            }

        }
        // 3b. SPECIALKORT I VITRINSKÅPET (Mellersta hyllan, mitten: {1225, 348})
        if (!player.getDeck().isCappedInDeck(CardType.UTILITY_ENERGY_1)) {
            VBox energyCardShelfNode = createShelfCardNode(
                    CardType.UTILITY_ENERGY_1,
                    GameBalance.SHOP_ENERGY_CARD_COST,
                    "/images/cards/utility_energy.png",
                    player,
                    onRefreshShop
            );
            energyCardShelfNode.setLayoutX(1225);
            energyCardShelfNode.setLayoutY(348);
            getChildren().add(energyCardShelfNode);
        }
        // 4. TRE FRISTÅENDE ACTION-KORT VID DISKEN
        HBox actionCardsRow = new HBox(24);
        actionCardsRow.setAlignment(Pos.CENTER);
        actionCardsRow.setLayoutX(475);
        actionCardsRow.setLayoutY(595);
        actionCardsRow.setPrefWidth(630);

        int burnCost = GameBalance.getShopBurnCost(currentAct);
        boolean canBurn = player.getGold() >= burnCost && player.getDeck().getPlayerDeck().size() > 1;
        StackPane burnCard = createCounterActionCard(
                "BURN CARD",
                "/images/cards/icon_draw.png",
                "🔥",
                "Remove 1 card from deck",
                burnCost + "g",
                canBurn,
                true,
                "#f7768e",
                "Permanently remove 1 card from your deck to keep draws consistent.",
                () -> onOpenRemoveCardDialog.accept(burnCost, onRefreshShop)
        );

        int upgradeCost = GameBalance.getShopUpgradeCost(currentAct);
        boolean canUpgrade = player.getGold() >= upgradeCost;
        StackPane upgradeCard = createCounterActionCard(
                "UPGRADE TIER",
                "/images/icons/tier_2.png",
                "⬆",
                "Evolve 1 card to next tier",
                upgradeCost + "g",
                canUpgrade,
                true,
                "#7aa2f7",
                "Evolve 1 card in your deck to a higher tier with stronger stats.",
                () -> onOpenUpgradeCardDialog.accept(upgradeCost, onRefreshShop)
        );

        StackPane leaveCard = createCounterActionCard(
                "LEAVE SHOP",
                "/images/icons/icon_attack.png",
                "⚔",
                "Continue to Battle",
                "READY ➔",
                true,
                false,
                "#9ece6a",
                "Exit the shop and advance to your next battle.",
                onLeaveShop
        );

        actionCardsRow.getChildren().addAll(burnCard, upgradeCard, leaveCard);

        // 5. HP, GULD, DECK & BACKPACK NERE I HÖGRA HÖRNET
        HBox bottomRightHud = new HBox(10);
        bottomRightHud.setAlignment(Pos.CENTER_RIGHT);
        bottomRightHud.setLayoutX(1035);
        bottomRightHud.setLayoutY(765);

        Label hpBadge = new Label("❤ " + player.getHp() + "/" + player.getMaxHealth());
        hpBadge.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #9ece6a; "
                + "-fx-background-color: rgba(22, 22, 30, 0.92); -fx-border-color: #9ece6a77; "
                + "-fx-border-width: 1.3; -fx-padding: 5 12; -fx-background-radius: 9; -fx-border-radius: 9;");

        Node shopGoldBadge = UIUtils.createCoinBadge(player.getCredits());

        Button deckBtn = UIUtils.createStyledButton(
                "🃏 Deck (" + player.getDeck().getPlayerDeck().size() + ")", "#7aa2f7"
        );
        deckBtn.setOnAction(_ -> GameDialogs.showDeckViewerDialog(player));

        Button bagBtn = UIUtils.createCosmicButton(
                "🎒 Bag (" + player.getInventory().size() + ")", "#1e2235", "#131624", "#e0af68"
        );
        bagBtn.setOnAction(_ -> {
            SoundManager.play(SoundManager.SoundEffect.CARD_PICK);
            GameDialogs.openShopInventoryDialog(player, onRefreshShop);
        });

        bottomRightHud.getChildren().addAll(hpBadge, shopGoldBadge, deckBtn, bagBtn);
        getChildren().addAll(actionCardsRow, bottomRightHud, floatingTooltipSlot);
    }

    private VBox createShelfCardNode(CardType card, int cost, String iconPath, Player player, Runnable onRefreshShop) {
        boolean canAfford = player.getGold() >= cost;
        String borderHex = "#e0af68";
        String tagText = cost + " Gold  •  RARE SKILL CARD (MAX 1 IN DECK)";

        VBox box = new VBox(2);
        box.setAlignment(Pos.CENTER);
        box.setPrefWidth(92);
        box.setPadding(new Insets(4));
        box.setPickOnBounds(true);
        box.setStyle("-fx-background-color: rgba(0,0,0,0.004); -fx-cursor: " + (canAfford ? "hand" : "default") + ";");

        StackPane iconMedallion = new StackPane();
        iconMedallion.setPrefSize(58, 58);
        iconMedallion.setMaxSize(58, 58);
        String ringColor = canAfford ? "#e0af68" : "#64748b";
        iconMedallion.setStyle("-fx-background-color: #131624; -fx-border-color: " + ringColor + "; "
                + "-fx-border-width: 2.0; -fx-border-radius: 29; -fx-background-radius: 29;");
        iconMedallion.setEffect(new DropShadow(12, Color.BLACK));

        DropShadow baseIconShadow = new DropShadow(12, Color.color(0, 0, 0, 0.95));
        DropShadow hoverIconGlow = new DropShadow(18, Color.web("#fde047"));
        hoverIconGlow.setSpread(0.35);

        ImageView loaded = UIUtils.loadImageView(iconPath, 34, 46);
        final ImageView icon = (loaded != null)
                ? loaded
                : UIUtils.loadImageView("/images/cards/card_back.png", 34, 46);
        if (icon != null) {
            icon.setEffect(baseIconShadow);
            iconMedallion.getChildren().add(icon);
        }

        box.getChildren().add(iconMedallion);

        Label priceLbl = new Label(cost + "g ✦");
        priceLbl.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 12px; -fx-font-weight: bold; "
                + "-fx-text-fill: " + (canAfford ? "#fde047" : "#f7768e") + "; "
                + "-fx-background-color: rgba(13, 16, 28, 0.85); -fx-padding: 1 8; -fx-background-radius: 8;");
        priceLbl.setEffect(new DropShadow(8, Color.BLACK));
        box.getChildren().add(priceLbl);

        String body = card.getDescription() + "\nAdds this 0-Cost card permanently to your deck (can be upgraded to Overdrive)."
                + "\nRight-click to inspect full card.";
        box.setOnMouseEntered(_ -> {
            showFloatingTooltip(box, card.getCardName() + " (Card)", tagText, body, borderHex);
            iconMedallion.setScaleX(1.10);
            iconMedallion.setScaleY(1.10);
            if (icon != null) {
                icon.setEffect(hoverIconGlow);
            }
            SoundManager.play(SoundManager.SoundEffect.CARD_HOVER);
        });
        box.setOnMouseExited(_ -> {
            hideFloatingTooltip();
            iconMedallion.setScaleX(1.0);
            iconMedallion.setScaleY(1.0);
            if (icon != null) {
                icon.setEffect(baseIconShadow);
            }
        });

        box.setOnMouseClicked(e -> {
            if (e.getButton() == javafx.scene.input.MouseButton.SECONDARY) {
                hideFloatingTooltip();
                CardDetailPopup.show(box, card, player);
                return;
            }
            if (e.getButton() == javafx.scene.input.MouseButton.PRIMARY && canAfford) {
                if (player.spendGold(cost)) {
                    hideFloatingTooltip();
                    SoundManager.play(SoundManager.SoundEffect.COIN);
                    player.getDeck().addCard(card);
                    onRefreshShop.run();
                }
            }
        });
        return box;
    }

    private VBox createMerchantDialogueBox(Player player, int currentAct, int currentLevel) {
        VBox box = new VBox(5);
        box.setPrefWidth(670);
        box.setMaxWidth(670);
        box.setAlignment(Pos.CENTER_LEFT);
        box.setPadding(new Insets(10, 18, 10, 18));
        box.setStyle("-fx-background-color: rgba(14, 17, 29, 0.90); "
                + "-fx-border-color: #e0af6888; -fx-border-width: 1.6; "
                + "-fx-border-radius: 14; -fx-background-radius: 14; -fx-cursor: hand;");
        box.setEffect(new DropShadow(16, Color.color(0, 0, 0, 0.85)));
        HBox topRow = new HBox(8);
        topRow.setAlignment(Pos.CENTER_LEFT);
        Label speakerLbl = new Label("✦ MERCHANT'S WHISPER");
        speakerLbl.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #e0af68; -fx-letter-spacing: 0.8px;");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Label hintTag = new Label("Click for another omen");
        hintTag.setStyle("-fx-font-size: 10px; -fx-text-fill: #94a3b8;");
        topRow.getChildren().addAll(speakerLbl, spacer, hintTag);
        Label quoteLbl = new Label(NarrativeManager.getShopkeeperLine(player, currentAct, currentLevel));
        quoteLbl.setWrapText(true);
        quoteLbl.setStyle("-fx-font-size: 13.5px; -fx-font-style: italic; -fx-text-fill: #f1f5f9;");
        box.getChildren().addAll(topRow, quoteLbl);
        box.setOnMouseClicked(_ -> {
            SoundManager.play(SoundManager.SoundEffect.CARD_HOVER);
            quoteLbl.setText(NarrativeManager.getShopkeeperLine(player, currentAct, currentLevel));
        });
        return box;
    }

    private void showFloatingTooltip(Node anchor, String title, String subtitle, String body, String accentHex) {
        VBox card = UIUtils.createRichTooltipCard(title, subtitle, body, accentHex);
        floatingTooltipSlot.getChildren().setAll(card);
        var bounds = anchor.localToParent(anchor.getBoundsInLocal());
        if (anchor.getParent() != this && anchor.getParent() != null) {
            bounds = anchor.getParent().localToParent(bounds);
        }
        double tipX;
        if (bounds.getMinX() > 850) {
            tipX = bounds.getMinX() - 325;
        } else {
            tipX = bounds.getMaxX() + 14;
        }
        tipX = Math.max(20, Math.min(1580 - 330, tipX));
        double tipY = bounds.getMinY() - 10;
        tipY = Math.max(20, Math.min(840 - 160, tipY));
        floatingTooltipSlot.setLayoutX(tipX);
        floatingTooltipSlot.setLayoutY(tipY);
        floatingTooltipSlot.setVisible(true);
    }

    private void hideFloatingTooltip() {
        floatingTooltipSlot.setVisible(false);
    }

    private StackPane createCounterActionCard(String titleText, String iconPath, String fallbackGlyph,
                                              String subText, String badgeText, boolean enabled,
                                              boolean useCardBackArt, String accentHex,
                                              String tooltipBody, Runnable onClick) {
        double cardW = 190;
        double cardH = 176;
        StackPane cardRoot = new StackPane();
        cardRoot.setPrefSize(cardW, cardH);
        cardRoot.setMinSize(cardW, cardH);
        cardRoot.setMaxSize(cardW, cardH);
        String borderColor = enabled ? accentHex : "#475569";
        String baseStyle = "-fx-background-color: linear-gradient(to bottom, rgba(24, 28, 46, 0.95), rgba(12, 14, 24, 0.98)); "
                + "-fx-border-color: " + borderColor + (enabled ? "cc" : "66") + "; "
                + "-fx-border-width: 2; -fx-border-radius: 14; -fx-background-radius: 14; "
                + "-fx-cursor: " + (enabled ? "hand" : "default") + "; "
                + (enabled ? "" : "-fx-opacity: 0.62;");
        String hoverStyle = "-fx-background-color: linear-gradient(to bottom, rgba(34, 40, 64, 0.98), rgba(16, 19, 32, 0.99)); "
                + "-fx-border-color: #fde047; "
                + "-fx-border-width: 2.3; -fx-border-radius: 14; -fx-background-radius: 14; -fx-cursor: hand;";
        DropShadow baseShadow = new DropShadow(16, Color.color(0, 0, 0, 0.88));
        DropShadow hoverShadow = new DropShadow(22, Color.web(accentHex, 0.72));
        hoverShadow.setSpread(0.22);
        cardRoot.setStyle(baseStyle);
        cardRoot.setEffect(baseShadow);
        if (useCardBackArt) {
            ImageView cardBackBg = UIUtils.loadImageView("/images/cards/card_back.png", cardW - 6, cardH - 6);
            if (cardBackBg != null) {
                cardBackBg.setOpacity(0.24);
                cardBackBg.setPreserveRatio(false);
                cardRoot.getChildren().add(cardBackBg);
            }
            Region darkScrim = new Region();
            darkScrim.setStyle("-fx-background-color: radial-gradient(center 50% 50%, radius 70%, rgba(14, 17, 28, 0.45), rgba(10, 12, 20, 0.82)); "
                    + "-fx-background-radius: 12;");
            cardRoot.getChildren().add(darkScrim);
        }
        VBox content = new VBox(8);
        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(12, 14, 12, 14));
        Label titleLbl = new Label(titleText);
        titleLbl.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 13px; -fx-font-weight: bold; "
                + "-fx-text-fill: " + (enabled ? "#ffffff" : "#94a3b8") + "; -fx-letter-spacing: 0.5px;");
        titleLbl.setEffect(new DropShadow(6, Color.BLACK));
        StackPane iconCircle = new StackPane();
        iconCircle.setPrefSize(56, 56);
        iconCircle.setMinSize(56, 56);
        iconCircle.setMaxSize(56, 56);
        iconCircle.setStyle("-fx-background-color: radial-gradient(center 50% 45%, radius 65%, " + accentHex + "33, #111422); "
                + "-fx-border-color: " + borderColor + "; -fx-border-width: 1.8; "
                + "-fx-border-radius: 28; -fx-background-radius: 28;");
        ImageView iv = UIUtils.loadImageView(iconPath, 34, 34);
        if (iv != null) {
            iv.setEffect(new DropShadow(8, Color.BLACK));
            iconCircle.getChildren().add(iv);
        } else {
            Label fb = new Label(fallbackGlyph);
            fb.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: " + accentHex + ";");
            iconCircle.getChildren().add(fb);
        }
        Label subLbl = new Label(subText);
        subLbl.setWrapText(true);
        subLbl.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 11px; -fx-font-weight: bold; "
                + "-fx-text-fill: #e2e8f0; -fx-text-alignment: center;");
        subLbl.setEffect(new DropShadow(5, Color.BLACK));
        Label pillLbl = new Label(badgeText);
        pillLbl.setMaxWidth(Double.MAX_VALUE);
        pillLbl.setAlignment(Pos.CENTER);
        pillLbl.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 12px; -fx-font-weight: bold; "
                + "-fx-text-fill: " + (enabled ? accentHex : "#f7768e") + "; "
                + "-fx-background-color: rgba(11, 13, 22, 0.92); -fx-padding: 4 10; "
                + "-fx-background-radius: 8; -fx-border-color: " + borderColor + "55; -fx-border-radius: 8;");
        content.getChildren().addAll(titleLbl, iconCircle, subLbl, pillLbl);
        cardRoot.getChildren().add(content);
        cardRoot.setOnMouseEntered(_ -> {
            showFloatingTooltip(cardRoot, titleText, badgeText, tooltipBody, accentHex);
            if (!enabled) return;
            SoundManager.play(SoundManager.SoundEffect.CARD_HOVER);
            cardRoot.setStyle(hoverStyle);
            cardRoot.setEffect(hoverShadow);
        });
        cardRoot.setOnMouseExited(_ -> {
            hideFloatingTooltip();
            if (!enabled) return;
            cardRoot.setStyle(baseStyle);
            cardRoot.setEffect(baseShadow);
        });
        if (enabled) {
            cardRoot.setOnMouseClicked(_ -> {
                hideFloatingTooltip();
                SoundManager.play(SoundManager.SoundEffect.CARD_PICK);
                onClick.run();
            });
        }
        return cardRoot;
    }

    private VBox createShelfItemNode(ItemType item, Player player, Runnable onRefreshShop) {
        boolean canAfford = player.getGold() >= item.getItemCost();
        Color glowColor = item.isUnique() ? Color.web("#bb9af7") : Color.web("#fde047");
        String borderHex = item.isUnique() ? "#bb9af7" : "#e0af68";
        String tagText = item.getItemCost() + " Gold  •  "
                + (item.isUnique() ? "UNIQUE PASSIVE"
                : (item.getCategory() == ItemType.ItemCategory.POTION ? "POTION (USABLE IN SHOP OR COMBAT)" : "COMBAT CONSUMABLE"));
        VBox box = new VBox(2);
        box.setAlignment(Pos.CENTER);
        box.setPrefWidth(92);
        box.setPadding(new Insets(4));
        box.setPickOnBounds(true);
        box.setStyle("-fx-background-color: rgba(0,0,0,0.004); -fx-cursor: " + (canAfford ? "hand" : "default") + ";");
        StackPane iconMedallion = new StackPane();
        iconMedallion.setPrefSize(58, 58);
        iconMedallion.setMaxSize(58, 58);
        String ringColor = item.isUnique() ? "#bb9af7" : (canAfford ? "#e0af68" : "#64748b");
        iconMedallion.setStyle("-fx-background-color: #131624; -fx-border-color: " + ringColor + "; "
                + "-fx-border-width: 2.0; -fx-border-radius: 29; -fx-background-radius: 29;");
        iconMedallion.setEffect(new DropShadow(12, Color.BLACK));
        DropShadow baseIconShadow = new DropShadow(12, Color.color(0, 0, 0, 0.95));
        DropShadow hoverIconGlow = new DropShadow(18, glowColor);
        hoverIconGlow.setSpread(0.35);
        ImageView icon = getItemIconView(item);
        if (icon != null) {
            icon.setFitWidth(38);
            icon.setFitHeight(38);
            icon.setEffect(baseIconShadow);
            iconMedallion.getChildren().add(icon);
        }
        box.getChildren().add(iconMedallion);
        Label priceLbl = new Label(item.getItemCost() + "g" + (item.isUnique() ? " ★" : ""));
        priceLbl.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 12px; -fx-font-weight: bold; "
                + "-fx-text-fill: " + (canAfford ? "#fde047" : "#f7768e") + "; "
                + "-fx-background-color: rgba(13, 16, 28, 0.85); -fx-padding: 1 8; -fx-background-radius: 8;");
        priceLbl.setEffect(new DropShadow(8, Color.BLACK));
        box.getChildren().add(priceLbl);
        box.setOnMouseEntered(_ -> {
            showFloatingTooltip(box, item.getItemName(), tagText, item.getDescription(), borderHex);
            iconMedallion.setScaleX(1.10);
            iconMedallion.setScaleY(1.10);
            if (icon != null) {
                icon.setEffect(hoverIconGlow);
            }
            SoundManager.play(SoundManager.SoundEffect.CARD_HOVER);
        });
        box.setOnMouseExited(_ -> {
            hideFloatingTooltip();
            iconMedallion.setScaleX(1.0);
            iconMedallion.setScaleY(1.0);
            if (icon != null) {
                icon.setEffect(baseIconShadow);
            }
        });
        if (canAfford) {
            box.setOnMouseClicked(_ -> {
                if (player.spendGold(item.getItemCost())) {
                    hideFloatingTooltip();
                    SoundManager.play(SoundManager.SoundEffect.COIN);
                    if (item.isUnique()) player.addUniqueItem(item);
                    else player.addItem(item);
                    onRefreshShop.run();
                }
            });
        }
        return box;
    }

    private ImageView getItemIconView(ItemType item) {
        if (item.isUnique()) {
            String nameLower = item.getItemName().toLowerCase();
            String uniquePath;
            if (nameLower.contains("dragon")) {
                uniquePath = "/images/icons/item_dragonscale.png";
            } else if (nameLower.contains("ring")) {
                uniquePath = "/images/icons/item_ring_regen.png";
            } else if (nameLower.contains("fang") || nameLower.contains("pierc")) {
                uniquePath = "/images/icons/item_piercing_fang.png";
            } else {
                uniquePath = "/images/icons/item_chainmail.png";
            }
            ImageView uIv = UIUtils.loadImageView(uniquePath, 42, 42);
            if (uIv != null) return uIv;
        }
        String path = switch (item.getCategory()) {
            case POTION -> "/images/icons/item_heal_potion.png";
            case ENERGY -> "/images/icons/item_energy_stim.png";
            case DODGE, DODGE_GEAR -> "/images/icons/item_dodge_smoke.png";
            case BLOCK -> "/images/icons/item_block_flask.png";
            case ARMOR -> "/images/icons/item_armor_tonic.png";
            case BASE_ARMOR -> "/images/icons/item_chainmail.png";
            case REGEN_GEAR -> "/images/icons/icon_heart.png";
            case ARMOR_PEN_GEAR -> "/images/icons/armor_break.png";
        };
        ImageView iv = UIUtils.loadImageView(path, 40, 40);
        if (iv == null) {
            String fallbackPath = switch (item.getCategory()) {
                case POTION, REGEN_GEAR -> "/images/icons/icon_heart.png";
                case ENERGY -> "/images/icons/icon_energy.png";
                case DODGE, DODGE_GEAR -> "/images/icons/icon_dodge.png";
                case BLOCK -> "/images/icons/icon_block.png";
                case ARMOR, BASE_ARMOR -> "/images/icons/icon_armor.png";
                case ARMOR_PEN_GEAR -> "/images/icons/item_armor_tonic.png";
            };
            iv = UIUtils.loadImageView(fallbackPath, 38, 38);
        }
        return iv;
    }
}