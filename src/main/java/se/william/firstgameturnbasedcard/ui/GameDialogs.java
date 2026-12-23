package se.william.firstgameturnbasedcard.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.Window;
import se.william.firstgameturnbasedcard.model.CardType;
import se.william.firstgameturnbasedcard.model.GameBalance;
import se.william.firstgameturnbasedcard.model.ItemType;
import se.william.firstgameturnbasedcard.model.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class GameDialogs {

    private static Stage createDarkModalStage(String titleText, String subtitleText, Node bodyContent, double width, double height) {
        Stage stage = new Stage();
        stage.initStyle(StageStyle.TRANSPARENT);
        stage.initModality(Modality.APPLICATION_MODAL);

        Window owner = Window.getWindows().stream().filter(Window::isShowing).findFirst().orElse(null);
        if (owner != null) {
            stage.initOwner(owner);
        }

        VBox container = new VBox(14);
        container.setAlignment(Pos.TOP_CENTER);
        container.setPadding(new Insets(22, 24, 20, 24));
        container.setPrefSize(width, height);
        container.setMaxSize(width, height);
        container.setStyle("-fx-background-color: linear-gradient(to bottom, #1f2335, #141622); "
                + "-fx-border-color: #e0af68; -fx-border-width: 2; -fx-border-radius: 16; -fx-background-radius: 16;");
        container.setEffect(new DropShadow(24, Color.BLACK));

        Label titleLbl = new Label(titleText);
        titleLbl.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #e0af68;");

        VBox headerBox = new VBox(4, titleLbl);
        headerBox.setAlignment(Pos.CENTER);

        if (subtitleText != null && !subtitleText.isEmpty()) {
            Label subLbl = new Label(subtitleText);
            subLbl.setStyle("-fx-font-size: 13px; -fx-text-fill: #a9b1d6;");
            headerBox.getChildren().add(subLbl);
        }

        VBox.setVgrow(bodyContent, Priority.ALWAYS);

        Button closeBtn = UIUtils.createCosmicButton("Close", "#292e42", "#1a1b26", "#7aa2f7");
        closeBtn.setPrefWidth(140);
        closeBtn.setOnAction(e -> stage.close());

        container.getChildren().addAll(headerBox, bodyContent, closeBtn);

        StackPane root = new StackPane(container);
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color: rgba(10, 11, 18, 0.72);");

        Scene scene = new Scene(root);
        scene.setFill(Color.TRANSPARENT);
        stage.setScene(scene);

        if (owner != null) {
            stage.setX(owner.getX() + (owner.getWidth() - (width + 40)) / 2.0);
            stage.setY(owner.getY() + (owner.getHeight() - (height + 40)) / 2.0);
        }
        return stage;
    }

    private static ScrollPane wrapInDarkScrollPane(Node content) {
        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent; -fx-border-color: transparent;");
        return scroll;
    }

    public static void openInventoryDialog(Player player, Runnable onEmpty, Consumer<ItemType> onItemUsed) {
        if (player.getInventory().isEmpty()) {
            onEmpty.run();
            return;
        }

        VBox listBox = new VBox(10);
        listBox.setAlignment(Pos.TOP_CENTER);
        listBox.setPadding(new Insets(6));

        Stage[] stageRef = new Stage[1];

        for (ItemType item : new ArrayList<ItemType>(player.getInventory())) {
            HBox row = new HBox(14);
            row.setAlignment(Pos.CENTER_LEFT);
            row.setPadding(new Insets(10, 14, 10, 14));
            row.setStyle("-fx-background-color: #16161e; -fx-border-color: #7aa2f766; -fx-border-width: 1.5; -fx-border-radius: 10; -fx-background-radius: 10;");

            VBox info = new VBox(3);
            Label nameLbl = new Label(item.getItemName());
            nameLbl.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #f8fafc;");
            Label descLbl = new Label(buildItemEffectText(item));

            descLbl.setWrapText(true);
            descLbl.setStyle("-fx-font-size: 12px; -fx-text-fill: #a9b1d6;");
            info.getChildren().addAll(nameLbl, descLbl);
            HBox.setHgrow(info, Priority.ALWAYS);

            Button useBtn = UIUtils.createCosmicButton("Use", "#1e3a2f", "#13261f", "#9ece6a");
            useBtn.setOnAction(e -> {
                stageRef[0].close();
                player.useItem(item);
                onItemUsed.accept(item);
            });

            row.getChildren().addAll(info, useBtn);
            listBox.getChildren().add(row);
        }

        stageRef[0] = createDarkModalStage(
                "Consumables",
                "Choose an item to use in battle (max 1 per combat):",
                wrapInDarkScrollPane(listBox),
                480, 380
        );
        stageRef[0].showAndWait();
    }

    public static void openShopInventoryDialog(Player player, Runnable onUpdate) {
        if (player.getInventory().isEmpty()) {
            Label emptyLbl = new Label("Your backpack is currently empty.");
            emptyLbl.setStyle("-fx-font-size: 14px; -fx-text-fill: #c0caf5;");
            createDarkModalStage("Backpack", "", new StackPane(emptyLbl), 420, 200).showAndWait();
            return;
        }

        VBox listBox = new VBox(10);
        listBox.setAlignment(Pos.TOP_CENTER);
        listBox.setPadding(new Insets(6));

        Stage[] stageRef = new Stage[1];

        for (ItemType item : new ArrayList<>(player.getInventory())) {
            HBox row = new HBox(14);
            row.setAlignment(Pos.CENTER_LEFT);
            row.setPadding(new Insets(10, 14, 10, 14));
            row.setStyle("-fx-background-color: #16161e; -fx-border-color: #7aa2f766; -fx-border-width: 1.5; -fx-border-radius: 10; -fx-background-radius: 10;");

            VBox info = new VBox(3);
            Label nameLbl = new Label(item.getItemName());
            nameLbl.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #f8fafc;");
            Label descLbl = new Label(buildItemEffectText(item));
            descLbl.setWrapText(true);
            descLbl.setStyle("-fx-font-size: 12px; -fx-text-fill: #a9b1d6;");
            info.getChildren().addAll(nameLbl, descLbl);
            HBox.setHgrow(info, Priority.ALWAYS);

            if (item.getCategory() == ItemType.ItemCategory.POTION) {
                Button drinkBtn = UIUtils.createCosmicButton("Drink", "#1e3a2f", "#13261f", "#9ece6a");
                drinkBtn.setOnAction(_ -> {
                    stageRef[0].close();
                    player.useItem(item);
                    onUpdate.run();
                });
                row.getChildren().addAll(info, drinkBtn);
            } else {
                Label combatTag = new Label("Combat Only");
                combatTag.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #64748b; "
                        + "-fx-background-color: #1f2335; -fx-padding: 4 10; -fx-background-radius: 8;");
                row.getChildren().addAll(info, combatTag);
            }

            listBox.getChildren().add(row);
        }

        stageRef[0] = createDarkModalStage(
                "Backpack (" + player.getInventory().size() + ")",
                "Healing potions can be consumed now; combat items are saved for battle:",
                wrapInDarkScrollPane(listBox),
                500, 380
        );
        stageRef[0].showAndWait();
    }

    public static void openRemoveCardDialog(Player player, int cost, Runnable onComplete) {
        List<CardType> deck = new ArrayList<>(player.getDeck().getPlayerDeck());
        if (deck.isEmpty()) return;

        FlowPane grid = new FlowPane(14, 14);
        grid.setAlignment(Pos.CENTER);
        grid.setPadding(new Insets(10));

        Stage[] stageRef = new Stage[1];

        for (CardType card : deck) {
            VBox slot = new VBox(8);
            slot.setAlignment(Pos.CENTER);

            CardView cardVisual = new CardView(card, true);
            Button burnBtn = UIUtils.createCosmicButton("Burn (" + cost + "g)", "#3b1d26", "#241117", "#f7768e");
            burnBtn.setOnAction(e -> {
                if (player.spendCredits(cost)) {
                    player.getDeck().removeCard(card);
                    stageRef[0].close();
                    onComplete.run();
                }
            });

            slot.getChildren().addAll(cardVisual, burnBtn);
            grid.getChildren().add(slot);
        }

        stageRef[0] = createDarkModalStage(
                "Burn Card",
                "Select a card to permanently remove from your deck (" + cost + " gold):",
                wrapInDarkScrollPane(grid),
                760, 520
        );
        stageRef[0].showAndWait();
    }

    public static void openUpgradeCardDialog(Player player, int cost, Runnable onComplete) {
        List<CardType> upgradable = player.getDeck().getPlayerDeck().stream()
                .filter(CardType::canUpgrade)
                .distinct()
                .toList();

        if (upgradable.isEmpty()) {
            Label emptyLbl = new Label("All cards in your deck are already at maximum tier!");
            emptyLbl.setStyle("-fx-font-size: 14px; -fx-text-fill: #c0caf5;");
            StackPane center = new StackPane(emptyLbl);
            createDarkModalStage("Upgrade Card", "", center, 440, 220).showAndWait();
            return;
        }

        VBox listBox = new VBox(14);
        listBox.setAlignment(Pos.TOP_CENTER);
        listBox.setPadding(new Insets(8));

        Stage[] stageRef = new Stage[1];

        for (CardType card : upgradable) {
            CardType upgraded = card.getUpgradedCard();
            if (upgraded == null) continue;

            HBox row = new HBox(16);
            row.setAlignment(Pos.CENTER);
            row.setPadding(new Insets(10));
            row.setStyle("-fx-background-color: #16161e; -fx-border-color: #bb9af755; -fx-border-width: 1.5; -fx-border-radius: 12; -fx-background-radius: 12;");

            CardView currentView = new CardView(card, true);
            Label arrow = new Label("➔");
            arrow.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #e0af68;");
            CardView upgradedView = new CardView(upgraded, true);

            Button upgBtn = UIUtils.createCosmicButton("Upgrade\n(" + cost + "g)", "#2e2447", "#1c152e", "#bb9af7");
            upgBtn.setStyle(upgBtn.getStyle() + " -fx-text-alignment: center;");
            upgBtn.setOnAction(e -> {
                if (player.spendCredits(cost)) {
                    player.getDeck().removeCard(card);
                    player.getDeck().addCard(upgraded);
                    stageRef[0].close();
                    onComplete.run();
                }
            });

            row.getChildren().addAll(currentView, arrow, upgradedView, upgBtn);
            listBox.getChildren().add(row);
        }

        stageRef[0] = createDarkModalStage(
                "Upgrade Card Tier",
                "Choose a card to evolve (" + cost + " gold):",
                wrapInDarkScrollPane(listBox),
                620, 520
        );
        stageRef[0].showAndWait();
    }

    public static void showDeckViewerDialog(Player player) {
        FlowPane grid = new FlowPane(18, 18);
        grid.setAlignment(Pos.CENTER);
        grid.setPadding(new Insets(12));

        List<CardType> fullDeck = player.getDeck().getPlayerDeck();
        List<CardType> drawPile = player.getDeck().getCombatDeck();

        // Räkna antal per unikt kort i leken och hur många som är kvar i draghögen
        java.util.Map<CardType, Integer> totalCounts = new java.util.LinkedHashMap<>();
        for (CardType c : fullDeck) {
            totalCounts.put(c, totalCounts.getOrDefault(c, 0) + 1);
        }

        java.util.Map<CardType, Integer> drawCounts = new java.util.HashMap<>();
        for (CardType c : drawPile) {
            drawCounts.put(c, drawCounts.getOrDefault(c, 0) + 1);
        }

        for (java.util.Map.Entry<CardType, Integer> entry : totalCounts.entrySet()) {
            CardType card = entry.getKey();
            int total = entry.getValue();
            int remainingInDraw = drawCounts.getOrDefault(card, 0);

            // Om kortet är helt slut i draghögen just nu, tona ner det lätt i visaren
            CardView cardView = new CardView(card, remainingInDraw > 0);

            StackPane cardHolder = new StackPane(cardView);
            cardHolder.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);

            // Tydlig "x3"-bricka uppe i högra hörnet av kortet
            Label countBadge = new Label("x" + total);
            countBadge.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #16161e; "
                    + "-fx-background-color: #fde047; -fx-border-color: #16161e; -fx-border-width: 1.5; "
                    + "-fx-border-radius: 10; -fx-background-radius: 10; -fx-padding: 2 8;");
            countBadge.setEffect(new DropShadow(6, Color.BLACK));
            StackPane.setAlignment(countBadge, Pos.TOP_RIGHT);
            StackPane.setMargin(countBadge, new Insets(-6, -6, 0, 0));
            cardHolder.getChildren().add(countBadge);

            // Undertext som visar hur många som är kvar i draghögen just nu
            Label subCount = new Label("Draw pile: " + remainingInDraw + " / " + total);
            subCount.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: "
                    + (remainingInDraw > 0 ? "#7dcfff;" : "#64748b;"));

            VBox itemBox = new VBox(6, cardHolder, subCount);
            itemBox.setAlignment(Pos.CENTER);
            grid.getChildren().add(itemBox);
        }

        String subtitle = "Total Deck: " + fullDeck.size() + " cards (" + totalCounts.size() + " unique)"
                + "   |   Draw Pile: " + drawPile.size()
                + "   |   Discard: " + player.getDeck().getDiscardPile().size();

        createDarkModalStage(
                "Your Deck",
                subtitle,
                wrapInDarkScrollPane(grid),
                780, 540
        ).showAndWait();
    }

    private static String buildItemEffectText(ItemType item) {
        return switch (item.getCategory()) {
            case POTION ->
                    "Restore " + item.getEffectPower() + " HP & cure up to " + GameBalance.POTION_POISON_CLEANSE + " Poison";
            case ENERGY -> "Gain +" + item.getEffectPower() + " Energy this turn";
            case BLOCK -> "Gain +" + item.getEffectPower() + " Block";
            case DODGE -> "Gain +" + item.getEffectPower() + "% Combat Dodge for " + item.getDuration() + " turns";
            case ARMOR -> "Gain +" + item.getEffectPower() + " Armor for " + item.getDuration() + " turns";
            case BASE_ARMOR -> "Permanently gain +" + item.getEffectPower() + " Base Armor";
            case DODGE_GEAR -> "Permanently gain +" + item.getEffectPower() + "% Base & Max Dodge";
            case REGEN_GEAR ->
                    "Heal +" + item.getEffectPower() + " HP at the start of your first " + GameBalance.RING_OF_REGEN_TURNS + " turns";
            case ARMOR_PEN_GEAR -> "Permanently gain +" + item.getEffectPower() + " Armor penetration";
        };
    }
}
