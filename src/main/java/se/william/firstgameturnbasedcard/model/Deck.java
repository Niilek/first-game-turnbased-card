package se.william.firstgameturnbasedcard.model;


import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static se.william.firstgameturnbasedcard.model.CardType.*;

public class Deck {
    private final List<CardType> playerDeck;
    private final List<CardType> combatDeck;

    public Deck() {
        this.playerDeck = new ArrayList<>();
        this.combatDeck = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            playerDeck.add(QUICK_ATTACK);
            playerDeck.add(MEDIUM_ATTACK);
            playerDeck.add(QUICK_BLOCK);
            playerDeck.add(MEDIUM_BLOCK);
            playerDeck.add(QUICK_COMBO);
            playerDeck.add(MEDIUM_COMBO);
        }
    }

    public List<CardType> shuffleDeck() {
        combatDeck.clear();
        combatDeck.addAll(playerDeck);
        Collections.shuffle(combatDeck);
        return combatDeck;
    }

    public CardType drawCard() {
        if (combatDeck.isEmpty()) {
            shuffleDeck();
        }
        return combatDeck.remove(0);
    }

    //All getters
    public List<CardType> getPlayerDeck() {
        return playerDeck;
    }

    public List<CardType> getCombatDeck() {
        return combatDeck;
    }

}