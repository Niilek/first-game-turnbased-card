package se.william.firstgameturnbasedcard.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.function.Predicate;

public class Deck {
    private static final Random RAND = new Random();
    private final List<CardType> playerDeck;
    private final List<CardType> combatDeck;
    private final List<CardType> discardPile;

    public Deck() {
        this.playerDeck = new ArrayList<>();
        this.combatDeck = new ArrayList<>();
        this.discardPile = new ArrayList<>();

        // 10 universella startkort:
        playerDeck.add(CardType.ATTACK_1);
        playerDeck.add(CardType.ATTACK_1);
        playerDeck.add(CardType.ATTACK_1);
        playerDeck.add(CardType.ATTACK_2);

        playerDeck.add(CardType.BLOCK_1);
        playerDeck.add(CardType.BLOCK_1);
        playerDeck.add(CardType.BLOCK_1);
        playerDeck.add(CardType.BLOCK_2);

        playerDeck.add(CardType.COMBO_1);
        playerDeck.add(CardType.COMBO_1);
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

    public int countCardsMatching(Predicate<CardType> filter) {
        int count = 0;
        for (CardType c : playerDeck) {
            if (filter.test(c)) {
                count++;
            }
        }
        return count;
    }

    public boolean isCappedInDeck(CardType card) {
        if (card.isArmorChainCard()) {
            return countCardsMatching(CardType::isArmorChainCard) >= GameBalance.MAX_ARMOR_CARDS_IN_DECK;
        }
        if (card.isFortifyChainCard()) {
            return countCardsMatching(CardType::isFortifyChainCard) >= GameBalance.MAX_FORTIFY_CARDS_IN_DECK;
        }
        if (card.isUpwindChainCard()) {
            return countCardsMatching(CardType::isUpwindChainCard) >= GameBalance.MAX_UPWIND_CARDS_IN_DECK;
        }
        if (card.isVenomVeinsChainCard()) {
            return countCardsMatching(CardType::isVenomVeinsChainCard) >= GameBalance.MAX_VENOM_VEINS_CARDS_IN_DECK;
        }
        if (card.isEnergyChainCard()) {
            return countCardsMatching(CardType::isEnergyChainCard) >= GameBalance.MAX_ENERGY_CARDS_IN_DECK;
        }
        if (card.isBlockDrawChainCard()) {
            return countCardsMatching(CardType::isBlockDrawChainCard) >= GameBalance.MAX_BLOCK_DRAW_CARDS_IN_DECK;
        }
        if (card.isShieldBashChainCard()) {
            return countCardsMatching(CardType::isShieldBashChainCard) >= GameBalance.MAX_SHIELD_BASH_CARDS_IN_DECK;
        }
        if (card.isWindStrikeChainCard()) {
            return countCardsMatching(CardType::isWindStrikeChainCard) >= GameBalance.MAX_WIND_STRIKE_CARDS_IN_DECK;
        }
        if (card.isDodgeStepChainCard()) {
            return countCardsMatching(CardType::isDodgeStepChainCard) >= GameBalance.MAX_DODGE_STEP_CARDS_IN_DECK;
        }
        return false;
    }

    public List<CardType> offerCardReward(int amount, CardType.CardTier tier) {
        return offerCardReward(amount, tier, null);
    }

    public List<CardType> offerCardReward(int amount, CardType.CardTier tier, PlayerClass playerClass) {
        List<CardType> rewardOptions = new ArrayList<>();
        for (CardType card : CardType.values()) {
            if (card.getTier() == tier
                    && !card.isEnergyChainCard()
                    && !isCappedInDeck(card)
                    && isAllowedForClass(card, playerClass)) {
                rewardOptions.add(card);
            }
        }
        Collections.shuffle(rewardOptions);
        return rewardOptions.subList(0, Math.min(amount, rewardOptions.size()));
    }
    /**
     * Startdraften tillåter max 1 tempo-/utility-kort bland de 3 valen
     * och respekterar samtliga lek-tak.
     */
    public List<CardType> offerStartingDraft(int amount) {
        return offerStartingDraft(amount, null);
    }

    public List<CardType> offerStartingDraft(int amount, PlayerClass playerClass) {
        List<CardType> pool = new ArrayList<>();
        for (CardType card : CardType.values()) {
            if (card.getTier() == CardType.CardTier.TIER_1
                    && !card.isEnergyChainCard()
                    && !isCappedInDeck(card)
                    && !playerDeck.contains(card)
                    && isAllowedForClass(card, playerClass)) {
                pool.add(card);
            }
        }
        Collections.shuffle(pool);

        List<CardType> selected = new ArrayList<>();
        boolean hasUtilityOption = false;
        for (CardType candidate : pool) {
            if (selected.size() >= amount) break;
            if (candidate.isDraftUtilityCard()) {
                if (hasUtilityOption) continue;
                hasUtilityOption = true;
            }
            selected.add(candidate);
        }
        return selected;
    }

    public List<CardType> offerWeightedCardReward(int amount, int currentAct, boolean isBoss) {
        return offerWeightedCardReward(amount, currentAct, isBoss, null);
    }

    public List<CardType> offerWeightedCardReward(int amount, int currentAct, boolean isBoss, PlayerClass playerClass) {
        List<CardType> selected = new ArrayList<>();
        boolean hasUtilityOption = false;
        int safety = 0;

        while (selected.size() < amount && safety < 80) {
            safety++;
            CardType.CardTier rolledTier = rollTierForAct(currentAct, isBoss);
            List<CardType> pool = new ArrayList<>();
            for (CardType card : CardType.values()) {
                if (card.getTier() == rolledTier
                        && !card.isEnergyChainCard()
                        && !selected.contains(card)
                        && !isCappedInDeck(card)
                        && isAllowedForClass(card, playerClass)) {
                    if (card.isDraftUtilityCard() && hasUtilityOption) {
                        continue;
                    }
                    pool.add(card);
                }
            }
            if (!pool.isEmpty()) {
                CardType picked = pool.get(RAND.nextInt(pool.size()));
                selected.add(picked);
                if (picked.isDraftUtilityCard()) {
                    hasUtilityOption = true;
                }
            }
        }
        return selected;
    }

    public void applyPlayerClass(PlayerClass pClass) {
        if (pClass == null) return;
        List<CardType> startingCards = pClass.getStartingClassCards();
        playerDeck.removeAll(startingCards);
        playerDeck.addAll(startingCards);
        shuffleDeck();
    }

    private CardType.CardTier rollTierForAct(int act, boolean isBoss) {
        int roll = RAND.nextInt(100);
        if (isBoss) {
            if (act == 1) {
                return CardType.CardTier.TIER_2;
            }
            if (act == 2) {
                return (roll < 65) ? CardType.CardTier.TIER_2 : CardType.CardTier.TIER_3;
            }
            return (roll < 25) ? CardType.CardTier.TIER_2 : CardType.CardTier.TIER_3;
        }
        return switch (act) {
            case 1 -> (roll < 90) ? CardType.CardTier.TIER_1 : CardType.CardTier.TIER_2;
            case 2 -> (roll < 55) ? CardType.CardTier.TIER_1 : CardType.CardTier.TIER_2;
            case 3 ->
                    (roll < 25) ? CardType.CardTier.TIER_1 : (roll < 85 ? CardType.CardTier.TIER_2 : CardType.CardTier.TIER_3);
            default ->
                    (roll < 15) ? CardType.CardTier.TIER_1 : (roll < 65 ? CardType.CardTier.TIER_2 : CardType.CardTier.TIER_3);
        };
    }

    public boolean isAllowedForClass(CardType card, PlayerClass playerClass) {
        if (card == null) return false;
        if (playerClass == null) return true;

        // Iron Vanguard-exklusiva kort (Armor, Fortify, Shield Bash)
        boolean isVanguardCard = card == CardType.ARMOR_1 || card == CardType.ARMOR_2 || card == CardType.ARMOR_3
                || card == CardType.UTILITY_FORTIFY_1 || card == CardType.UTILITY_FORTIFY_2 || card == CardType.UTILITY_FORTIFY_3
                || card.isShieldBashChainCard();
        if (isVanguardCard) {
            return playerClass == PlayerClass.IRON_VANGUARD;
        }

        // Phantom Dancer-exklusiva kort (Dodge Step, Upwind, Zephyr Dance, Wind Strike)
        boolean isDancerCard = card == CardType.DODGE_STEP_1 || card == CardType.DODGE_STEP_2
                || card == CardType.UTILITY_UPWIND_1 || card == CardType.UTILITY_UPWIND_2
                || card == CardType.UTILITY_ZEPHYR_DANCE
                || card.isWindStrikeChainCard();
        if (isDancerCard) {
            return playerClass == PlayerClass.PHANTOM_DANCER;
        }

        // Venomancer-exklusiva kort (alla Poison-kort + Venom Veins)
        boolean isVenomCard = card.getCategory() == CardType.CardCategory.POISON
                || card == CardType.POISON_JAB_1 || card == CardType.POISON_JAB_2
                || card == CardType.POISON_DARTS_1 || card == CardType.POISON_DARTS_2
                || card == CardType.UTILITY_VENOMVEINS_1 || card == CardType.UTILITY_VENOMVEINS_2 || card == CardType.UTILITY_VENOMVEINS_3
                || card == CardType.POISON_CATALYST;
        if (isVenomCard) {
            return playerClass == PlayerClass.VENOMANCER;
        }

        // Övriga (Attack, Block, Combo, Energy, Block+Draw) är universella för alla klasser
        return true;
    }


    public int size() {return playerDeck.size();}

    public List<CardType> getPlayerDeck() {return playerDeck;}

    public List<CardType> getCombatDeck() {return combatDeck;}

    public List<CardType> getDiscardPile() {return discardPile;}
}
