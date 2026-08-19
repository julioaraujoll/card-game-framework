package com.blackjack.model;

import com.cardframework.player.Player;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Representa o estado completo de uma partida de Blackjack, injetado no
 * {@link com.cardframework.match.MatchContext} do framework.
 *
 * <p>O dealer nao e um {@link Player} do framework - ele nao tem saldo, nao
 * escolhe entre acoes legais e segue uma estrategia fixa executada
 * diretamente pelas fases do Blackjack. Por isso sua mao vive aqui como um
 * campo dedicado, e nao dentro do mapa de maos dos jogadores.</p>
 */
public class BlackjackMatchState {
    private final Map<String, List<BlackjackHand>> playerHands = new LinkedHashMap<>();
    private final Map<String, Integer> bankrolls = new HashMap<>();
    private BlackjackHand dealerHand = new BlackjackHand();
    private BlackjackHand currentHand;
    private boolean dealerPlayed = false;
    private boolean awaitingBet = false;

    /** Registra um jogador na partida, com o saldo inicial informado. */
    public void registerPlayer(Player player, int initialChips) {
        bankrolls.put(player.getId(), initialChips);
        playerHands.put(player.getId(), new ArrayList<>());
    }

    /** Limpa as maos da rodada anterior e prepara o estado para uma nova rodada. */
    public void startNewRound() {
        for (List<BlackjackHand> hands : playerHands.values()) {
            hands.clear();
        }
        dealerHand = new BlackjackHand();
        dealerPlayed = false;
    }

    /** @return {@code true} se o jogador possui saldo suficiente para a aposta minima. */
    public boolean isEligible(String playerId, int minBet) {
        return getBankroll(playerId) >= minBet;
    }

    /** @return copia imutavel das maos do jogador (vazia se ele nao participa da rodada). */
    public List<BlackjackHand> getHands(String playerId) {
        List<BlackjackHand> hands = playerHands.get(playerId);
        return hands == null ? List.of() : List.copyOf(hands);
    }

    /** @return {@code true} se o jogador possui ao menos uma mao na rodada atual. */
    public boolean hasHands(String playerId) {
        List<BlackjackHand> hands = playerHands.get(playerId);
        return hands != null && !hands.isEmpty();
    }

    /** Adiciona uma nova mao ao jogador (usado pela aposta inicial). */
    public void addHand(String playerId, BlackjackHand hand) {
        playerHands.computeIfAbsent(playerId, id -> new ArrayList<>()).add(hand);
    }

    /**
     * Substitui, na mesma posicao, a mao original pelas duas maos resultantes
     * do SPLIT - preserva a ordem "mao 1 / mao 2" em que elas devem ser
     * jogadas.
     */
    public void splitHand(String playerId, BlackjackHand original, BlackjackHand first, BlackjackHand second) {
        List<BlackjackHand> hands = playerHands.get(playerId);
        int index = hands == null ? -1 : hands.indexOf(original);
        if (index < 0) {
            throw new IllegalStateException("A mao informada nao pertence ao jogador " + playerId + ".");
        }
        hands.set(index, first);
        hands.add(index + 1, second);
    }

    public int getBankroll(String playerId) {
        return bankrolls.getOrDefault(playerId, 0);
    }

    public void addChips(String playerId, int amount) {
        bankrolls.merge(playerId, amount, Integer::sum);
    }

    public void removeChips(String playerId, int amount) {
        bankrolls.merge(playerId, -amount, Integer::sum);
    }

    public BlackjackHand getDealerHand() {
        return dealerHand;
    }

    public boolean isDealerPlayed() {
        return dealerPlayed;
    }

    public void setDealerPlayed(boolean dealerPlayed) {
        this.dealerPlayed = dealerPlayed;
    }

    public boolean isAwaitingBet() {
        return awaitingBet;
    }

    public void setAwaitingBet(boolean awaitingBet) {
        this.awaitingBet = awaitingBet;
    }

    /** Mao sendo decidida no momento (definida pela fase de turnos antes de perguntar a acao). */
    public BlackjackHand getCurrentHand() {
        return currentHand;
    }

    public void setCurrentHand(BlackjackHand currentHand) {
        this.currentHand = currentHand;
    }
}
