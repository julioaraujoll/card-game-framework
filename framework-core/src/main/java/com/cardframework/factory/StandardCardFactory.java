package com.cardframework.factory;

import com.cardframework.card.Card;
import com.cardframework.card.Rank;
import com.cardframework.card.StandardCard;
import com.cardframework.card.Suit;
import com.cardframework.exception.CardNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Fabrica concreta do baralho frances de 52 cartas.
 *
 * <p>Componente reutilizavel: Blackjack, Poker e Truco usam esta fabrica sem
 * escrever uma linha de codigo de criacao de cartas.</p>
 */
public class StandardCardFactory extends AbstractCardFactory {

    /** Cria a fabrica com sorteio nao determinista. */
    public StandardCardFactory() {
        super();
    }

    /**
     * Cria a fabrica com semente fixa (sorteio reproduzivel).
     *
     * @param seed semente do gerador aleatorio
     */
    public StandardCardFactory(long seed) {
        super(seed);
    }

    /**
     * Cria a fabrica com um gerador especifico.
     *
     * @param random gerador de numeros aleatorios
     */
    public StandardCardFactory(Random random) {
        super(random);
    }

    @Override
    public String getFactoryName() {
        return "baralho-frances-52";
    }

    /**
     * {@inheritDoc}
     *
     * @param specification texto no formato {@code RANK-SUIT}, por exemplo
     *                      {@code ACE-SPADES} ou {@code TEN-HEARTS}
     */
    @Override
    public Card createCard(String specification) {
        if (specification == null || specification.isBlank()) {
            throw new CardNotFoundException("A especificacao da carta nao pode ser nula ou vazia.");
        }
        String[] parts = specification.trim().toUpperCase().split("-");
        if (parts.length != 2) {
            throw new CardNotFoundException(
                    "Especificacao invalida: " + specification + ". Formato esperado: RANK-SUIT.");
        }
        try {
            Rank rank = Rank.valueOf(parts[0]);
            Suit suit = Suit.valueOf(parts[1]);
            return new StandardCard(suit, rank);
        } catch (IllegalArgumentException ex) {
            throw new CardNotFoundException(
                    "Nao existe carta correspondente a especificacao " + specification + ".");
        }
    }

    /**
     * {@inheritDoc}
     *
     * @return as 52 cartas do baralho frances, na ordem naipe/valor
     */
    @Override
    public List<Card> createFullSet() {
        List<Card> fullSet = new ArrayList<>(Suit.values().length * Rank.values().length);
        for (Suit suit : Suit.values()) {
            for (Rank rank : Rank.values()) {
                fullSet.add(new StandardCard(suit, rank));
            }
        }
        return List.copyOf(fullSet);
    }
}
