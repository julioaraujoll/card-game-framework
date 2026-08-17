package com.cardframework.rules;

import com.cardframework.deck.Deck;
import com.cardframework.player.Player;
import java.util.List;

/**
 * Distribuicao alternada: uma carta para cada jogador por vez, ate completar a
 * quantidade configurada.
 *
 * <p>E a forma tradicional na maioria dos jogos de mesa (Blackjack, Truco,
 * Poker).</p>
 */
public class RoundRobinDealStrategy implements DealStrategy {

    private final int cardsPerPlayer;

    /**
     * @param cardsPerPlayer quantidade de cartas por jogador
     * @throws IllegalArgumentException se a quantidade nao for positiva
     */
    public RoundRobinDealStrategy(int cardsPerPlayer) {
        if (cardsPerPlayer <= 0) {
            throw new IllegalArgumentException("A quantidade de cartas por jogador deve ser positiva.");
        }
        this.cardsPerPlayer = cardsPerPlayer;
    }

    /**
     * @return quantidade de cartas entregue a cada jogador
     */
    public int getCardsPerPlayer() {
        return cardsPerPlayer;
    }

    @Override
    public void deal(Deck deck, List<Player> players) {
        for (int round = 0; round < cardsPerPlayer; round++) {
            for (Player player : players) {
                player.getHand().add(deck.draw());
            }
        }
    }
}
