package com.blackjack.model;

import com.cardframework.player.Player;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Representa o estado completo de uma partida de Blackjack, injetado no MatchContext.
 */
public class BlackjackMatchState {
    private final Map<String, List<BlackjackHand>> playerHands = new HashMap<>();
    private final Map<String, Integer> bankrolls = new HashMap<>();
    private final BlackjackHand dealerHand = new BlackjackHand();
    private String currentPlayerId;
    private int currentHandIndex;
    private boolean dealerPlayed = false;
    private boolean bettingPhase = false;

    public boolean isDealerPlayed() {
        return dealerPlayed;
    }

    public void setDealerPlayed(boolean dealerPlayed) {
        this.dealerPlayed = dealerPlayed;
    }

    public boolean allPlayersFinished() {
        for (String playerId : playerHands.keySet()) {
            if (playerId.equals("p2")) continue; // Ignora o Dealer aqui
            for (BlackjackHand hand : playerHands.get(playerId)) {
                if (hand.getStatus() == HandStatus.ACTIVE) return false;
            }
        }
        return true;
    }

    public void addPlayer(Player player, int initialChips) {
        List<BlackjackHand> hands = new ArrayList<>();
        hands.add(new BlackjackHand());
        playerHands.put(player.getId(), hands);
        bankrolls.put(player.getId(), initialChips);
    }

    public List<BlackjackHand> getHands(String playerId) {
        return playerHands.get(playerId);
    }

    public void addHand(String playerId, BlackjackHand hand) {
        playerHands.get(playerId).add(hand);
    }

    public void clearHands(String playerId) {
        playerHands.get(playerId).clear();
    }

    public int getBankroll(String playerId) {
        return bankrolls.getOrDefault(playerId, 0);
    }

    public void addChips(String playerId, int amount) {
        bankrolls.put(playerId, getBankroll(playerId) + amount);
    }

    public void removeChips(String playerId, int amount) {
        bankrolls.put(playerId, getBankroll(playerId) - amount);
    }

    public BlackjackHand getDealerHand() {
        return dealerHand;
    }

    public String getCurrentPlayerId() {
        return currentPlayerId;
    }

    public void setCurrentPlayerId(String currentPlayerId) {
        this.currentPlayerId = currentPlayerId;
        this.currentHandIndex = 0;
    }

    public int getCurrentHandIndex() {
        return currentHandIndex;
    }

    public void setCurrentHandIndex(int currentHandIndex) {
        this.currentHandIndex = currentHandIndex;
    }

    public BlackjackHand getCurrentHand() {
        List<BlackjackHand> hands = playerHands.get(currentPlayerId);
        if (hands != null && currentHandIndex < hands.size()) {
            return hands.get(currentHandIndex);
        }
        return null;
    }

    public boolean isBettingPhase() {
        return bettingPhase;
    }

    public void setBettingPhase(boolean bettingPhase) {
        this.bettingPhase = bettingPhase;
    }
}
