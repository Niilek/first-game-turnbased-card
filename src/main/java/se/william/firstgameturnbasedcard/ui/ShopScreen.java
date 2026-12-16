package se.william.firstgameturnbasedcard.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import se.william.firstgameturnbasedcard.model.ItemType;
import se.william.firstgameturnbasedcard.model.Player;

import java.util.function.BiConsumer;

public class ShopScreen extends VBox {

    public ShopScreen(Player player, int currentAct,
                      BiConsumer<Integer, Runnable> onOpenRemoveCardDialog,
                      Runnable onRefreshShop,
                      Runnable onLeaveShop) {
        super(16);
        setAlignment(Pos.CENTER);
        setPadding(new Insets(25));
        setStyle(UIUtils.getActBackgroundStyle(currentAct));

        HBox coinRow = new HBox(UIUtils.createCoinBadge(player.getCredits()));
        coinRow.setAlignment(Pos.CENTER);

        Label title = new Label("Merchant's Shop");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #e0af68;");

        FlowPane itemsPane = new FlowPane(14, 14);
        itemsPane.setAlignment(Pos.CENTER);
        itemsPane.setMaxWidth(800);

        for (ItemType item : ItemType.values()) {
            if (player.hasUniqueItem(item)) continue;
            String durText = item.getDuration() > 1 ? " (" + item.getDuration() + " turns)" : "";
            Button itemBtn = UIUtils.createStyledButton(
                    item.getItemName() + " — " + item.getItemCost() + "c\n+" + item.getEffectPower() + " " + item.getCategory() + durText,
                    "#1f2335"
            );
            itemBtn.setStyle(itemBtn.getStyle() + "-fx-border-color: #e0af68; -fx-border-width: 2; -fx-text-fill: white;");
            itemBtn.setDisable(player.getCredits() < item.getItemCost());
            itemBtn.setOnAction(e -> {
                if (player.spendCredits(item.getItemCost())) {
                    if (item.isUnique()) player.addUniqueItem(item);
                    else player.addItem(item);
                    onRefreshShop.run();
                }
            });
            itemsPane.getChildren().add(itemBtn);
        }

        Button burnBtn = UIUtils.createStyledButton("Burn a Card from Deck (15 Credits)", "#f7768e");
        burnBtn.setDisable(player.getCredits() < 15);
        burnBtn.setOnAction(e -> onOpenRemoveCardDialog.accept(15, onRefreshShop));

        Button leaveBtn = UIUtils.createStyledButton("Leave Shop -> Next Battle", "#9ece6a");
        leaveBtn.setOnAction(e -> onLeaveShop.run());

        getChildren().addAll(title, coinRow, itemsPane, burnBtn, leaveBtn);
    }
}
