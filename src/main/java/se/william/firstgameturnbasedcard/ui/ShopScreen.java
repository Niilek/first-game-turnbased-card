package se.william.firstgameturnbasedcard.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import se.william.firstgameturnbasedcard.SoundManager;
import se.william.firstgameturnbasedcard.model.ItemType;
import se.william.firstgameturnbasedcard.model.Player;

import java.util.function.BiConsumer;

public class ShopScreen extends VBox {

    public ShopScreen(Player player, int currentAct,
                      BiConsumer<Integer, Runnable> onOpenRemoveCardDialog,
                      BiConsumer<Integer, Runnable> onOpenUpgradeCardDialog,
                      Runnable onRefreshShop,
                      Runnable onLeaveShop) {
        super(0);
        setAlignment(Pos.CENTER);
        setPadding(new Insets(25));
        setStyle(UIUtils.getBackgroundImageStyle("/images/backgrounds/shop.jpg", currentAct));

        VBox shopPanel = new VBox(16);
        shopPanel.setAlignment(Pos.CENTER);
        shopPanel.setPadding(new Insets(24, 34, 26, 34));
        shopPanel.setMaxWidth(940);
        shopPanel.setStyle("-fx-background-color: rgba(13, 16, 28, 0.80); "
                + "-fx-border-color: rgba(224, 175, 104, 0.70); -fx-border-width: 1.8; "
                + "-fx-border-radius: 18; -fx-background-radius: 18;");
        shopPanel.setEffect(new DropShadow(22, Color.color(0, 0, 0, 0.88)));

        HBox coinRow = new HBox(UIUtils.createCoinBadge(player.getCredits()));
        coinRow.setAlignment(Pos.CENTER);

        Label title = new Label("Merchant's Shop");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #e0af68;");

        FlowPane itemsPane = new FlowPane(14, 14);
        itemsPane.setAlignment(Pos.CENTER);
        itemsPane.setMaxWidth(880);

        for (ItemType item : ItemType.values()) {
            if (player.hasUniqueItem(item)) continue;

            String durText = item.getDuration() > 1 ? " (" + item.getDuration() + " turns)" : "";
            String uniqueTag = item.isUnique() ? " [UNIQUE]" : "";

            Button itemBtn = new Button(
                    item.getItemName() + uniqueTag + " — " + item.getItemCost() + "c\n" +
                            "+" + item.getEffectPower() + " " + item.getCategory() + durText
            );
            itemBtn.setPrefWidth(275);
            itemBtn.setWrapText(true);

            ImageView itemIcon = getItemIconView(item.getCategory());
            if (itemIcon != null) {
                itemBtn.setGraphic(itemIcon);
                itemBtn.setGraphicTextGap(12);
            }

            String baseStyle = "-fx-background-color: #1f2335; -fx-text-fill: #c0caf5; -fx-font-size: 13px; " +
                    "-fx-font-weight: bold; -fx-padding: 10 14; -fx-background-radius: 8; " +
                    "-fx-border-color: " + (item.isUnique() ? "#bb9af7" : "#e0af68") + "; -fx-border-width: 2; -fx-border-radius: 8; -fx-cursor: hand;";
            String hoverStyle = "-fx-background-color: #292e42; -fx-text-fill: #ffffff; -fx-font-size: 13px; " +
                    "-fx-font-weight: bold; -fx-padding: 10 14; -fx-background-radius: 8; " +
                    "-fx-border-color: #7aa2f7; -fx-border-width: 2; -fx-border-radius: 8; -fx-cursor: hand;";

            itemBtn.setStyle(baseStyle);
            itemBtn.setOnMouseEntered(e -> {
                itemBtn.setStyle(hoverStyle);
                SoundManager.play(SoundManager.SoundEffect.CARD_HOVER);
            });
            itemBtn.setOnMouseExited(e -> itemBtn.setStyle(baseStyle));

            itemBtn.setDisable(player.getCredits() < item.getItemCost());
            itemBtn.setOnAction(e -> {
                if (player.spendCredits(item.getItemCost())) {
                    SoundManager.play(SoundManager.SoundEffect.COIN);

                    if (item.isUnique()) player.addUniqueItem(item);
                    else player.addItem(item);
                    onRefreshShop.run();
                }
            });
            itemsPane.getChildren().add(itemBtn);
        }

        // Korttjänster: Bränn kort eller Uppgradera Tier
        int burnCost = 15 + (currentAct - 1) * 5;
        Button burnBtn = UIUtils.createStyledButton("🔥 Burn a Card (" + burnCost + " Credits)", "#f7768e");
        burnBtn.setDisable(player.getCredits() < burnCost);
        burnBtn.setOnAction(e -> onOpenRemoveCardDialog.accept(burnCost, onRefreshShop));

        int upgradeCost = 25 + (currentAct - 1) * 5;
        Button upgradeBtn = UIUtils.createStyledButton("⬆ Upgrade Card Tier (" + upgradeCost + " Credits)", "#7aa2f7");
        upgradeBtn.setDisable(player.getCredits() < upgradeCost);
        upgradeBtn.setOnAction(e -> onOpenUpgradeCardDialog.accept(upgradeCost, onRefreshShop));

        HBox serviceRow = new HBox(14, burnBtn, upgradeBtn);
        serviceRow.setAlignment(Pos.CENTER);

        Button leaveBtn = UIUtils.createStyledButton("Leave Shop -> Next Battle", "#9ece6a");
        leaveBtn.setOnAction(e -> onLeaveShop.run());

        shopPanel.getChildren().addAll(title, coinRow, itemsPane, serviceRow, leaveBtn);
        getChildren().add(shopPanel);
    }

    private ImageView getItemIconView(ItemType.ItemCategory category) {
        String path = switch (category) {
            case POTION -> "/images/icons/icon_potion.png";
            case ENERGY -> "/images/icons/icon_energy.png";
            case DODGE -> "/images/icons/icon_dodge.png";
            case BLOCK -> "/images/icons/icon_block.png";
            case ARMOR, BASE_ARMOR -> "/images/icons/icon_armor.png";
        };
        ImageView iv = UIUtils.loadImageView(path, 34, 34);
        if (iv == null && category == ItemType.ItemCategory.POTION) {
            iv = UIUtils.loadImageView("/images/icons/icon_backpack.png", 34, 34);
        }
        return iv;
    }
}
