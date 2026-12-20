package se.william.firstgameturnbasedcard.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.util.Duration;
import se.william.firstgameturnbasedcard.SoundManager;
import se.william.firstgameturnbasedcard.model.GameBalance;
import se.william.firstgameturnbasedcard.model.ItemType;
import se.william.firstgameturnbasedcard.model.Player;

import java.util.function.BiConsumer;

public class ShopScreen extends Pane {

    private final Label inspectNameLbl;
    private final Label inspectDescLbl;

    public ShopScreen(Player player, int currentAct,
                      BiConsumer<Integer, Runnable> onOpenRemoveCardDialog,
                      BiConsumer<Integer, Runnable> onOpenUpgradeCardDialog,
                      Runnable onRefreshShop,
                      Runnable onLeaveShop) {
        setPrefSize(1580, 840);
        setStyle(UIUtils.getBackgroundImageStyle("/images/backgrounds/bg_shop.jpg", currentAct));

        // 1. TOPP-INFO PÅ DISKEN (Visar guld + vad du håller muspekaren över)
        VBox counterInfoBox = new VBox(4);
        counterInfoBox.setAlignment(Pos.CENTER);
        counterInfoBox.setLayoutX(540);
        counterInfoBox.setLayoutY(36);
        counterInfoBox.setPrefWidth(500);
        counterInfoBox.setPadding(new Insets(10, 18, 10, 18));
        counterInfoBox.setStyle("-fx-background-color: rgba(13, 16, 28, 0.78); "
                + "-fx-border-color: rgba(224, 175, 104, 0.75); -fx-border-width: 1.5; "
                + "-fx-border-radius: 14; -fx-background-radius: 14;");
        counterInfoBox.setEffect(new DropShadow(16, Color.color(0, 0, 0, 0.85)));

        HBox topHeader = new HBox(14);
        topHeader.setAlignment(Pos.CENTER);
        Label title = new Label("Merchant's Shop");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #e0af68;");
        topHeader.getChildren().addAll(title, UIUtils.createCoinBadge(player.getGold()));

        inspectNameLbl = new Label("Hover over an item on the shelves to inspect");
        inspectNameLbl.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #f8fafc;");

        inspectDescLbl = new Label("Potions & Stimulants on the left  •  Armor & Shields in the right cabinet");
        inspectDescLbl.setStyle("-fx-font-size: 11.5px; -fx-text-fill: #94a3b8;");

        counterInfoBox.getChildren().addAll(topHeader, inspectNameLbl, inspectDescLbl);
        getChildren().add(counterInfoBox);

        // 2. VÄNSTRA BOKHYLLORNA
        double[][] leftCoords = {
                {116, 178},
                {226, 185},
                {324, 192},
                {116, 300},
                {226, 302},
                {324, 305}
        };
        int leftIdx = 0;

        // 3. HÖGRA VITRINSKÅPET
        double[][] rightCoords = {
                {1124, 260}, {1340, 240},
                {1125, 345}, {1340, 350}
        };
        int rightIdx = 0;

        for (ItemType item : ItemType.values()) {
            if (player.hasUniqueItem(item)) continue;

            boolean isLeftShelf = (item.getCategory() == ItemType.ItemCategory.POTION
                    || item.getCategory() == ItemType.ItemCategory.ENERGY
                    || item.getCategory() == ItemType.ItemCategory.DODGE);

            if (isLeftShelf && leftIdx < leftCoords.length) {
                VBox spot = createShelfItemNode(item, player, onRefreshShop);
                spot.setLayoutX(leftCoords[leftIdx][0]);
                spot.setLayoutY(leftCoords[leftIdx][1]);
                getChildren().add(spot);
                leftIdx++;
            } else if (!isLeftShelf && rightIdx < rightCoords.length) {
                VBox spot = createShelfItemNode(item, player, onRefreshShop);
                spot.setLayoutX(rightCoords[rightIdx][0]);
                spot.setLayoutY(rightCoords[rightIdx][1]);
                getChildren().add(spot);
                rightIdx++;
            }
        }

        // 4. DISKEN I UNDERKANT (Burn Card, Upgrade Tier & Leave Shop)
        HBox counterBar = new HBox(14);
        counterBar.setAlignment(Pos.CENTER);
        counterBar.setLayoutX(430);
        counterBar.setLayoutY(690);
        counterBar.setPrefWidth(720);
        counterBar.setPadding(new Insets(12, 20, 12, 20));
        counterBar.setStyle("-fx-background-color: rgba(13, 16, 28, 0.84); "
                + "-fx-border-color: rgba(224, 175, 104, 0.65); -fx-border-width: 1.5; "
                + "-fx-border-radius: 14; -fx-background-radius: 14;");
        counterBar.setEffect(new DropShadow(18, Color.color(0, 0, 0, 0.9)));

        int burnCost = GameBalance.getShopBurnCost(currentAct);
        Button burnBtn = UIUtils.createStyledButton("🔥 Burn Card (" + burnCost + "g)", "#f7768e");
        burnBtn.setDisable(player.getGold() < burnCost);
        burnBtn.setOnAction(e -> onOpenRemoveCardDialog.accept(burnCost, onRefreshShop));

        int upgradeCost = GameBalance.getShopUpgradeCost(currentAct);
        Button upgradeBtn = UIUtils.createStyledButton("⬆ Upgrade Tier (" + upgradeCost + "g)", "#7aa2f7");
        upgradeBtn.setDisable(player.getGold() < upgradeCost);
        upgradeBtn.setOnAction(e -> onOpenUpgradeCardDialog.accept(upgradeCost, onRefreshShop));

        Button leaveBtn = UIUtils.createStyledButton("Leave Shop ->", "#9ece6a");
        leaveBtn.setOnAction(e -> onLeaveShop.run());

        counterBar.getChildren().addAll(burnBtn, upgradeBtn, leaveBtn);
        getChildren().add(counterBar);
    }

    private VBox createShelfItemNode(ItemType item, Player player, Runnable onRefreshShop) {
        boolean canAfford = player.getGold() >= item.getItemCost();
        Color glowColor = item.isUnique() ? Color.web("#bb9af7") : Color.web("#fde047");

        VBox box = new VBox(2);
        box.setAlignment(Pos.CENTER);
        box.setPrefWidth(92);
        box.setPadding(new Insets(4));
        box.setStyle("-fx-background-color: transparent; -fx-cursor: " + (canAfford ? "hand" : "default") + ";");

        StackPane iconMedallion = new StackPane();
        iconMedallion.setPrefSize(58, 58);
        iconMedallion.setMaxSize(58, 58);
        String ringColor = item.isUnique() ? "#bb9af7" : (canAfford ? "#e0af68" : "#64748b");
        iconMedallion.setStyle("-fx-background-color: #131624; -fx-border-color: " + ringColor + "; "
                + "-fx-border-width: 2.0; -fx-border-radius: 29; -fx-background-radius: 29;");
        iconMedallion.setEffect(new DropShadow(12, Color.BLACK));

        ImageView icon = getItemIconView(item);
        if (icon != null) {
            icon.setFitWidth(38);
            icon.setFitHeight(38);
            iconMedallion.getChildren().add(icon);
        }
        box.getChildren().add(iconMedallion);

        Label priceLbl = new Label(item.getItemCost() + "g" + (item.isUnique() ? " ★" : ""));
        priceLbl.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; "
                + "-fx-text-fill: " + (canAfford ? "#fde047" : "#f7768e") + "; "
                + "-fx-background-color: rgba(13, 16, 28, 0.85); -fx-padding: 1 8; -fx-background-radius: 8;");
        priceLbl.setEffect(new DropShadow(8, Color.BLACK));
        box.getChildren().add(priceLbl);

        String uniqueText = item.isUnique() ? " [UNIQUE PASSIVE]" : " (Combat Item)";
        String effectDesc = item.getDescription() + uniqueText;

        Tooltip tip = new Tooltip(item.getItemName() + " — " + item.getItemCost() + " Gold\n" + effectDesc);
        tip.setShowDelay(Duration.millis(150));
        Tooltip.install(box, tip);

        box.setOnMouseEntered(e -> {
            box.setScaleX(1.14);
            box.setScaleY(1.14);
            if (icon != null) {
                DropShadow hoverGlow = new DropShadow(18, glowColor);
                hoverGlow.setSpread(0.35);
                icon.setEffect(hoverGlow);
            }
            inspectNameLbl.setText(item.getItemName() + "  (" + item.getItemCost() + " Gold)");
            inspectDescLbl.setText(effectDesc);
            SoundManager.play(SoundManager.SoundEffect.CARD_HOVER);
        });
        box.setOnMouseExited(e -> {
            box.setScaleX(1.0);
            box.setScaleY(1.0);
            if (icon != null) {
                DropShadow baseShadow = new DropShadow(14, Color.color(0, 0, 0, 0.95));
                baseShadow.setSpread(0.2);
                icon.setEffect(baseShadow);
            }
        });

        if (canAfford) {
            box.setOnMouseClicked(e -> {
                if (player.spendGold(item.getItemCost())) {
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
            } else if (nameLower.contains("wind") || nameLower.contains("cloak")) {
                uniquePath = "/images/icons/item_dodge_smoke.png";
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
        };
        ImageView iv = UIUtils.loadImageView(path, 40, 40);
        if (iv == null) {
            String fallbackPath = switch (item.getCategory()) {
                case POTION -> "/images/icons/icon_heart.png";
                case ENERGY -> "/images/icons/icon_energy.png";
                case DODGE, DODGE_GEAR -> "/images/icons/icon_dodge.png";
                case BLOCK -> "/images/icons/icon_block.png";
                case ARMOR, BASE_ARMOR -> "/images/icons/icon_armor.png";
            };
            iv = UIUtils.loadImageView(fallbackPath, 38, 38);
        }
        return iv;
    }

}