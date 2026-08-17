package com.cardframework.factory;

import com.cardframework.deck.Deck;

/**
 * ABSTRACT FACTORY - responsavel por montar o baralho inicial de uma partida.
 *
 * <p>Enquanto {@link CardFactory} sabe criar cartas, {@link DeckFactory} sabe
 * montar o produto composto: quantas cartas, quais, em que ordem e se ja saem
 * embaralhadas. As regras do jogo apenas declaram qual fabrica usar
 * ({@code GameRules.getDeckFactory()}), e a partida monta o baralho sem
 * conhecer o jogo.</p>
 *
 * <p><b>PONTO DE EXTENSAO 4 - composicao do baralho.</b> Um Blackjack com seis
 * maços, um Truco com baralho reduzido ou um Uno com cartas especiais mudam
 * apenas esta implementacao.</p>
 */
@FunctionalInterface
public interface DeckFactory {

    /**
     * Monta um baralho novo, pronto para o inicio de uma partida.
     *
     * @return baralho recem-criado, nunca compartilhado entre partidas
     */
    Deck createDeck();
}
