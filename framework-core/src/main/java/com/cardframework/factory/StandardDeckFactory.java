package com.cardframework.factory;

import com.cardframework.card.Card;
import com.cardframework.deck.Deck;
import com.cardframework.deck.DeckBuilder;
import com.cardframework.deck.RandomShuffleStrategy;
import com.cardframework.deck.ShuffleStrategy;
import java.util.ArrayList;
import java.util.List;

/**
 * Fabrica de baralhos completos, montada sobre uma {@link CardFactory}.
 *
 * <p>Permite repetir o catalogo varias vezes (um Blackjack de cassino usa de
 * quatro a oito maços). Como o framework exige identificadores unicos, cada
 * copia recebe um sufixo do tipo {@code #2}, delegado a
 * {@link DuplicatedCard}.</p>
 */
public class StandardDeckFactory implements DeckFactory {

    private final CardFactory cardFactory;
    private final ShuffleStrategy shuffleStrategy;
    private final int copies;
    private final boolean shuffled;

    /**
     * Cria a fabrica com um maço, ja embaralhado.
     *
     * @param cardFactory fabrica de cartas usada como catalogo
     */
    public StandardDeckFactory(CardFactory cardFactory) {
        this(cardFactory, 1, true, new RandomShuffleStrategy());
    }

    /**
     * Cria a fabrica com configuracao completa.
     *
     * @param cardFactory     fabrica de cartas usada como catalogo
     * @param copies          quantidade de copias do catalogo
     * @param shuffled        {@code true} para devolver o baralho embaralhado
     * @param shuffleStrategy algoritmo de embaralhamento
     * @throws IllegalArgumentException se algum argumento for invalido
     */
    public StandardDeckFactory(CardFactory cardFactory, int copies, boolean shuffled,
                               ShuffleStrategy shuffleStrategy) {
        if (cardFactory == null) {
            throw new IllegalArgumentException("A fabrica de cartas nao pode ser nula.");
        }
        if (shuffleStrategy == null) {
            throw new IllegalArgumentException("A estrategia de embaralhamento nao pode ser nula.");
        }
        if (copies <= 0) {
            throw new IllegalArgumentException("A quantidade de copias deve ser positiva.");
        }
        this.cardFactory = cardFactory;
        this.copies = copies;
        this.shuffled = shuffled;
        this.shuffleStrategy = shuffleStrategy;
    }

    @Override
    public Deck createDeck() {
        List<Card> cards = new ArrayList<>();
        for (int copy = 1; copy <= copies; copy++) {
            for (Card card : cardFactory.createFullSet()) {
                cards.add(copy == 1 ? card : new DuplicatedCard(card, copy));
            }
        }
        DeckBuilder builder = DeckBuilder.newDeck()
                .withCards(cards)
                .shuffleStrategy(shuffleStrategy);
        if (shuffled) {
            builder.shuffled();
        }
        return builder.build();
    }
}
