package com.cardframework.rules;

import com.cardframework.deck.Deck;
import com.cardframework.player.Player;
import java.util.List;

/**
 * STRATEGY - forma de distribuir as cartas iniciais.
 *
 * <p><b>PONTO DE EXTENSAO 10 - distribuicao.</b> Cada jogo distribui de um
 * jeito: duas cartas alternadas no Blackjack, sete de uma vez no Uno, tres no
 * Truco com uma virada. Trocar a estrategia troca a distribuicao sem tocar no
 * motor da partida.</p>
 */
@FunctionalInterface
public interface DealStrategy {

    /**
     * Distribui as cartas iniciais.
     *
     * @param deck    baralho de onde as cartas sao compradas
     * @param players jogadores, na ordem de assento
     * @throws com.cardframework.exception.EmptyDeckException se o baralho nao
     *         tiver cartas suficientes
     */
    void deal(Deck deck, List<Player> players);
}
