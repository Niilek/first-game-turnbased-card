package se.william.firstgameturnbasedcard.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class Deck {
    private static final Random RAND = new Random();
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
                return null;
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

    /**
     * Startdraften exkluderar rena Draw/Energy-kort så att spelaren väljer en tydlig stridsarketyp
     * utan att kunna snöbolla kortdragning och energi redan på Level 1.
     */
    public List<CardType> offerStartingDraft(int amount) {
        List<CardType> pool = new ArrayList<>();
        for (CardType card : CardType.values()) {
            if (card.getTier() == CardType.CardTier.TIER_1
                    && card != CardType.UTILITY_DRAW_1
                    && card != CardType.UTILITY_ENERGY_1) {
                pool.add(card);
            }
        }
        Collections.shuffle(pool);
        return pool.subList(0, Math.min(amount, pool.size()));
    }

    public List<CardType> offerWeightedCardReward(int amount, int currentAct, boolean isBoss) {
        List<CardType> selected = new ArrayList<>();
        int safety = 0;

        while (selected.size() < amount && safety < 60) {
            safety++;
            CardType.CardTier rolledTier = rollTierForAct(currentAct, isBoss);
            List<CardType> pool = new ArrayList<>();
            for (CardType card : CardType.values()) {
                if (card.getTier() == rolledTier && !selected.contains(card)) {
                    // I Act 1 får rena Draw/Energy-kort något lägre vikt så de inte dominerar
                    if (currentAct == 1 && (card == CardType.UTILITY_DRAW_1 || card == CardType.UTILITY_ENERGY_1)
                            && RAND.nextInt(100) < 45) {
                        continue;
                    }
                    pool.add(card);
                }
            }
            if (!pool.isEmpty()) {
                selected.add(pool.get(RAND.nextInt(pool.size())));
            }
        }
        return selected;
    }

    private CardType.CardTier rollTierForAct(int act, boolean isBoss) {
        int roll = RAND.nextInt(100);
        if (isBoss) {
            if (act == 1) {
                // Act 1 Boss ger alltid Tier 2 (inga Tier 3-kort redan efter första bossen)
                return CardType.CardTier.TIER_2;
            }
            if (act == 2) {
                return (roll < 65) ? CardType.CardTier.TIER_2 : CardType.CardTier.TIER_3;
            }
            return (roll < 25) ? CardType.CardTier.TIER_2 : CardType.CardTier.TIER_3;
        }
        return switch (act) {
            case 1 -> (roll < 90) ? CardType.CardTier.TIER_1 : CardType.CardTier.TIER_2;
            case 2 -> (roll < 55) ? CardType.CardTier.TIER_1 : (roll < 94 ? CardType.CardTier.TIER_2 : CardType.CardTier.TIER_3);
            case 3 -> (roll < 25) ? CardType.CardTier.TIER_1 : (roll < 75 ? CardType.CardTier.TIER_2 : CardType.CardTier.TIER_3);
            default -> (roll < 15) ? CardType.CardTier.TIER_1 : (roll < 55 ? CardType.CardTier.TIER_2 : CardType.CardTier.TIER_3);
        };
    }

    public List<CardType> getPlayerDeck() { return playerDeck; }
    public List<CardType> getCombatDeck() { return combatDeck; }
    public List<CardType> getDiscardPile() { return discardPile; }
}
