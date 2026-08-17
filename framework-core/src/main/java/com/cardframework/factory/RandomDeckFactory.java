package com.cardframework.factory;

import com.cardframework.card.Card;
import com.cardframework.deck.Deck;
import com.cardframework.deck.DeckBuilder;
import com.cardframework.deck.NoShuffleStrategy;
import java.util.ArrayList;
import java.util.List;

/**
 * Fabrica que monta um baralho com cartas sorteadas, e nao com o catalogo
 * completo.
 *
 * <p>E a aplicacao direta do requisito "usar Factory para gerar cartas
 * aleatorias": o tamanho do monte e definido por parametro e cada carta e
 * sorteada por {@link CardFactory#createRandomCard()}. Serve a jogos com monte
 * infinito/aleatorio, a modos de treino e ao endpoint de geracao de cartas
 * avulsas da API.</p>
 *
 * <p>Como o sorteio e feito com reposicao, cartas repetidas recebem
 * identificador unico atraves de {@link DuplicatedCard}.</p>
 */
public class RandomDeckFactory implements DeckFactory {

    private final CardFactory cardFactory;
    private final int deckSize;

    /**
     * @param cardFactory fabrica que sorteia as cartas
     * @param deckSize    quantidade de cartas do monte
     * @throws IllegalArgumentException se a fabrica for nula ou o tamanho nao
     *                                  for positivo
     */
    public RandomDeckFactory(CardFactory cardFactory, int deckSize) {
        if (cardFactory == null) {
            throw new IllegalArgumentException("A fabrica de cartas nao pode ser nula.");
        }
        if (deckSize <= 0) {
            throw new IllegalArgumentException("O tamanho do baralho deve ser positivo.");
        }
        this.cardFactory = cardFactory;
        this.deckSize = deckSize;
    }

    @Override
    public Deck createDeck() {
        List<Card> drawn = new ArrayList<>(cardFactory.createRandomCards(deckSize));
        List<Card> unique = new ArrayList<>(drawn.size());
        List<String> usedIds = new ArrayList<>(drawn.size());
        for (Card card : drawn) {
            Card candidate = card;
            int copy = 1;
            while (usedIds.contains(candidate.getId())) {
                copy++;
                candidate = new DuplicatedCard(card, copy);
            }
            usedIds.add(candidate.getId());
            unique.add(candidate);
        }
        // O monte ja nasce aleatorio; embaralhar de novo seria redundante.
        return DeckBuilder.newDeck()
                .withCards(unique)
                .shuffleStrategy(new NoShuffleStrategy())
                .build();
    }
}
