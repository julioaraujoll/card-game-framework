package com.cardframework.deck;

import com.cardframework.card.Card;
import com.cardframework.exception.EmptyDeckException;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Abstracao de baralho: uma pilha ordenada de cartas de onde se compra.
 *
 * <p>Segue o principio do Especialista na Informacao (GRASP): o baralho e o
 * unico responsavel por saber quais cartas ainda existem, em que ordem, e por
 * entregar a proxima carta. Nenhuma outra classe manipula a colecao interna.</p>
 *
 * <p>Implementa {@link Iterable} para permitir leitura da composicao atual sem
 * expor a estrutura interna (Iterator do GoF, via colecao imutavel).</p>
 *
 * @see StandardDeck
 * @see DeckBuilder
 */
public interface Deck extends Iterable<Card> {

    /**
     * Compra a carta do topo, removendo-a do baralho.
     *
     * @return a carta comprada
     * @throws EmptyDeckException se o baralho estiver vazio
     */
    Card draw();

    /**
     * Compra varias cartas do topo.
     *
     * @param quantity quantidade de cartas
     * @return lista imutavel com as cartas compradas, na ordem de compra
     * @throws IllegalArgumentException se {@code quantity} for negativa
     * @throws EmptyDeckException       se nao houver cartas suficientes
     */
    List<Card> draw(int quantity);

    /**
     * Consulta a carta do topo sem remove-la.
     *
     * @return a carta do topo, ou {@link Optional#empty()} se o baralho estiver
     *         vazio
     */
    Optional<Card> peek();

    /**
     * Coloca uma carta no topo do baralho.
     *
     * @param card carta a inserir
     * @throws IllegalArgumentException se a carta for nula
     */
    void addToTop(Card card);

    /**
     * Coloca uma carta no fundo do baralho.
     *
     * @param card carta a inserir
     * @throws IllegalArgumentException se a carta for nula
     */
    void addToBottom(Card card);

    /**
     * Adiciona varias cartas ao fundo do baralho, na ordem informada.
     *
     * @param cards cartas a inserir
     * @throws IllegalArgumentException se a colecao ou algum elemento for nulo
     */
    void addAll(Collection<? extends Card> cards);

    /** Embaralha usando a {@link ShuffleStrategy} configurada. */
    void shuffle();

    /**
     * Embaralha usando uma estrategia especifica, sem alterar a configurada.
     *
     * @param strategy algoritmo de embaralhamento
     * @throws IllegalArgumentException se a estrategia for nula
     */
    void shuffle(ShuffleStrategy strategy);

    /**
     * @return quantidade de cartas restantes
     */
    int size();

    /**
     * @return {@code true} se nao ha cartas restantes
     */
    boolean isEmpty();

    /**
     * Fotografia da composicao atual, do topo para o fundo.
     *
     * @return lista imutavel de cartas (encapsulamento da colecao interna)
     */
    List<Card> getCards();

    /**
     * Substitui todo o conteudo do baralho.
     *
     * <p>Usado, por exemplo, quando a pilha de descarte e devolvida ao monte.</p>
     *
     * @param cards novas cartas, do topo para o fundo
     * @throws IllegalArgumentException se a colecao ou algum elemento for nulo
     */
    void reset(Collection<? extends Card> cards);
}
