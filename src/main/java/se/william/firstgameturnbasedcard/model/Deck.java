package se.william.firstgameturnbasedcard.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Deck {
    private final List<CardType> playerDeck;
    private final List<CardType> combatDeck;
    private final List<CardType> discardPile;

    public Deck() {
        this.playerDeck = new ArrayList<>();
        this.combatDeck = new ArrayList<>();
        this.discardPile = new ArrayList<>();

        for (CardType card : CardType.values()) {
            if (card.getTier() == CardType.CardTier.STARTER) {
                if (card.getCategory() == CardType.CardCategory.UTILITY) {
                    playerDeck.add(card);
                } else {
                    playerDeck.add(card);
                    playerDeck.add(card);
                }
            }
        }
    }

    // Körs vid start av varje strid
    public List<CardType> shuffleDeck() {
        combatDeck.clear();
        discardPile.clear();
        combatDeck.addAll(playerDeck);
        Collections.shuffle(combatDeck);
        return combatDeck;
    }

    public void discard(CardType card) {
        if (card != null) {
            discardPile.add(card);
        }
    }

    public void discardAll(List<CardType> cards) {
        if (cards != null) {
            discardPile.addAll(cards);
        }
    }

    public CardType drawCard() {
        if (combatDeck.isEmpty()) {
            if (discardPile.isEmpty()) {
                return null; // Alla kort i leken sitter redan på handen!
            }
            combatDeck.addAll(discardPile);
            discardPile.clear();
            Collections.shuffle(combatDeck);
        }
        return combatDeck.remove(0);
    }

    public void addCard(CardType card) {
        playerDeck.add(card);
    }

    public void removeCard(CardType card) {
        playerDeck.remove(card);
    }

    public List<CardType> offerCardReward(int amount, CardType.CardTier tier) {
        List<CardType> rewardOptions = new ArrayList<>();
        for (CardType card : CardType.values()) {
            if (card.getTier() == tier) {
                rewardOptions.add(card);
            }
        }
        Collections.shuffle(rewardOptions);
        return rewardOptions.subList(0, Math.min(amount, rewardOptions.size()));
    }

    public List<CardType> getPlayerDeck() {
        return playerDeck;
    }

    public List<CardType> getCombatDeck() {
        return combatDeck;
    }

    public List<CardType> getDiscardPile() {
        return discardPile;
    }
}
