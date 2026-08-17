package com.cardframework.factory;

import com.cardframework.card.Card;
import com.cardframework.exception.CardNotFoundException;
import java.util.List;

/**
 * FACTORY METHOD - responsavel por criar cartas.
 *
 * <p>Problema resolvido: o nucleo do framework (baralho, distribuicao, partida)
 * precisa criar cartas sem conhecer as classes concretas de cada jogo. Se o
 * baralho usasse {@code new StandardCard(...)} diretamente, seria impossivel
 * reaproveita-lo em Uno ou Super Trunfo. A fabrica isola essa decisao,
 * atendendo ao Principio da Inversao de Dependencia.</p>
 *
 * <p><b>PONTO DE EXTENSAO 3 - criacao de cartas.</b> Cada jogo fornece sua
 * fabrica, normalmente herdando de {@link AbstractCardFactory}.</p>
 *
 * <p>O metodo {@link #createRandomCard()} atende ao requisito de geracao
 * aleatoria de cartas, usado por jogos com compra aleatoria e pela API para
 * gerar cartas avulsas.</p>
 *
 * @see AbstractCardFactory
 * @see StandardCardFactory
 */
public interface CardFactory {

    /**
     * @return nome da fabrica, usado em log, em console e como identificador na
     *         API
     */
    String getFactoryName();

    /**
     * Cria uma carta a partir de uma especificacao textual.
     *
     * <p>O formato da especificacao e definido por cada implementacao; para
     * {@link StandardCardFactory} e {@code RANK-SUIT}, como {@code ACE-SPADES}.</p>
     *
     * @param specification descricao da carta desejada
     * @return a carta criada
     * @throws CardNotFoundException se a especificacao nao corresponder a
     *                               nenhuma carta do catalogo
     */
    Card createCard(String specification);

    /**
     * Cria uma carta aleatoria dentro do catalogo desta fabrica.
     *
     * @return uma carta sorteada
     */
    Card createRandomCard();

    /**
     * Cria varias cartas aleatorias.
     *
     * @param quantity quantidade desejada
     * @return lista imutavel de cartas sorteadas
     * @throws IllegalArgumentException se {@code quantity} for negativa
     */
    List<Card> createRandomCards(int quantity);

    /**
     * Cria o conjunto completo de cartas do jogo (o baralho "de fabrica").
     *
     * @return lista imutavel com todas as cartas, sem repeticao de
     *         identificador
     */
    List<Card> createFullSet();
}
