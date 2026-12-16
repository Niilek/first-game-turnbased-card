package se.william.firstgameturnbasedcard.ui;

import javafx.scene.control.Alert;
import javafx.scene.control.ChoiceDialog;
import se.william.firstgameturnbasedcard.model.CardType;
import se.william.firstgameturnbasedcard.model.ItemType;
import se.william.firstgameturnbasedcard.model.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class GameDialogs {

    public static void openInventoryDialog(Player player, Runnable onEmpty, Consumer<ItemType> onItemUsed) {
        if (player.getInventory().isEmpty()) {
            onEmpty.run();
            return;
        }
        ChoiceDialog<ItemType> dialog = new ChoiceDialog<>(player.getInventory().get(0), player.getInventory());
        dialog.setTitle("Consumables");
        dialog.setHeaderText("Choose an item to use:");
        dialog.showAndWait().ifPresent(item -> {
            player.useItem(item);
            onItemUsed.accept(item);
        });
    }

    public static void openRemoveCardDialog(Player player, int cost, Runnable onComplete) {
        List<CardType> deck = new ArrayList<>(player.getDeck().getPlayerDeck());
        if (deck.isEmpty()) return;

        ChoiceDialog<CardType> dialog = new ChoiceDialog<>(deck.get(0), deck);
        dialog.setTitle("Burn Card");
        dialog.setHeaderText("Select a card to permanently remove (" + cost + " credits):");
        dialog.showAndWait().ifPresent(card -> {
            if (player.spendCredits(cost)) {
                player.getDeck().removeCard(card);
                onComplete.run();
            }
        });
    }

    public static void showDeckViewerDialog(Player player) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Your Deck");
        alert.setHeaderText("Permanent Deck (" + player.getDeck().getPlayerDeck().size() + " cards) | Remaining in Draw Pile: " + player.getDeck().getCombatDeck().size());

        StringBuilder sb = new StringBuilder();
        for (CardType c : player.getDeck().getPlayerDeck()) {
            sb.append("• ").append(c.getCardName())
                    .append(" [Cost ").append(c.getEnergyCost()).append("] — ")
                    .append(CardView.buildCardEffectText(c).replace("\n", ", ")).append("\n");
        }
        alert.setContentText(sb.toString());
        alert.showAndWait();
    }
}
