package com.cardframework.deck;

import com.cardframework.card.Card;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * BUILDER - construcao fluente e validada de baralhos.
 *
 * <p>Problema resolvido: a montagem de um baralho tem muitas variacoes
 * opcionais (quais cartas, quantos maços, embaralhar ou nao, qual algoritmo de
 * embaralhamento). Um construtor telescopico seria ilegivel e propenso a erro.
 * O Builder concentra essa complexidade em um unico lugar e devolve um
 * {@link Deck} ja consistente.</p>
 *
 * <p>Exemplo:</p>
 * <pre>
 * Deck deck = DeckBuilder.newDeck()
 *         .withCards(cardFactory.createFullSet())
 *         .shuffleStrategy(new RandomShuffleStrategy(42L))
 *         .shuffled()
 *         .build();
 * </pre>
 */
public final class DeckBuilder {

    private final List<Card> cards = new ArrayList<>();
    private ShuffleStrategy shuffleStrategy = new RandomShuffleStrategy();
    private boolean shuffleOnBuild;

    private DeckBuilder() {
    }

    /**
     * Ponto de entrada do builder.
     *
     * @return nova instancia vazia
     */
    public static DeckBuilder newDeck() {
        return new DeckBuilder();
    }

    /**
     * Adiciona uma carta.
     *
     * @param card carta a incluir
     * @return este builder
     * @throws IllegalArgumentException se a carta for nula
     */
    public DeckBuilder withCard(Card card) {
        if (card == null) {
            throw new IllegalArgumentException("Nao e possivel adicionar uma carta nula ao baralho.");
        }
        cards.add(card);
        return this;
    }

    /**
     * Adiciona um conjunto de cartas.
     *
     * @param newCards cartas a incluir
     * @return este builder
     * @throws IllegalArgumentException se a colecao ou algum elemento for nulo
     */
    public DeckBuilder withCards(Collection<? extends Card> newCards) {
        if (newCards == null) {
            throw new IllegalArgumentException("A colecao de cartas nao pode ser nula.");
        }
        newCards.forEach(this::withCard);
        return this;
    }

    /**
     * Define o algoritmo de embaralhamento do baralho resultante.
     *
     * @param strategy estrategia de embaralhamento
     * @return este builder
     * @throws IllegalArgumentException se a estrategia for nula
     */
    public DeckBuilder shuffleStrategy(ShuffleStrategy strategy) {
        if (strategy == null) {
            throw new IllegalArgumentException("A estrategia de embaralhamento nao pode ser nula.");
        }
        this.shuffleStrategy = strategy;
        return this;
    }

    /**
     * Solicita que o baralho ja saia embaralhado de {@link #build()}.
     *
     * @return este builder
     */
    public DeckBuilder shuffled() {
        this.shuffleOnBuild = true;
        return this;
    }

    /**
     * @return quantidade de cartas acumuladas ate o momento
     */
    public int size() {
        return cards.size();
    }

    /**
     * Constroi o baralho.
     *
     * @return baralho configurado; a lista interna do builder nao e
     *         compartilhada com o objeto criado
     */
    public Deck build() {
        Deck deck = new StandardDeck(new ArrayList<>(cards), shuffleStrategy);
        if (shuffleOnBuild) {
            deck.shuffle();
        }
        return deck;
    }
}
