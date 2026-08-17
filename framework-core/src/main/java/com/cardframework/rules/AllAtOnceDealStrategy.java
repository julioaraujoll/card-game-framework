package com.cardframework.rules;

import com.cardframework.deck.Deck;
import com.cardframework.player.Player;
import java.util.List;

/**
 * Distribuicao em bloco: cada jogador recebe todas as suas cartas de uma vez,
 * antes de passar ao proximo.
 *
 * <p>Demonstra que a mesma quantidade de cartas pode ser entregue de formas
 * diferentes, e que essa diferenca e uma decisao do jogo, nao do framework.</p>
 */
public class AllAtOnceDealStrategy implements DealStrategy {

    private final int cardsPerPlayer;

    /**
     * @param cardsPerPlayer quantidade de cartas por jogador
     * @throws IllegalArgumentException se a quantidade nao for positiva
     */
    public AllAtOnceDealStrategy(int cardsPerPlayer) {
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
        for (Player player : players) {
            player.getHand().addAll(deck.draw(cardsPerPlayer));
        }
    }
}
