package com.cardframework.card;

import java.util.Map;
import java.util.Objects;

/**
 * Carta do baralho frances tradicional (naipe + valor).
 *
 * <p>Componente reutilizavel pronto para uso: um jogo de Poker, Blackjack ou
 * Truco nao precisa declarar nenhum tipo de carta proprio.</p>
 */
public final class StandardCard extends AbstractCard {

    private final Suit suit;
    private final Rank rank;

    /**
     * Cria a carta virada para baixo.
     *
     * @param suit naipe
     * @param rank valor
     * @throws NullPointerException se algum argumento for nulo
     */
    public StandardCard(Suit suit, Rank rank) {
        this(suit, rank, false);
    }

    /**
     * Cria a carta definindo sua visibilidade inicial.
     *
     * @param suit   naipe
     * @param rank   valor
     * @param faceUp {@code true} para iniciar virada para cima
     * @throws NullPointerException se algum argumento for nulo
     */
    public StandardCard(Suit suit, Rank rank, boolean faceUp) {
        super(buildId(suit, rank), faceUp);
        this.suit = suit;
        this.rank = rank;
    }

    private static String buildId(Suit suit, Rank rank) {
        Objects.requireNonNull(suit, "O naipe nao pode ser nulo.");
        Objects.requireNonNull(rank, "O valor da carta nao pode ser nulo.");
        return rank.name() + "-" + suit.name();
    }

    /**
     * @return naipe da carta
     */
    public Suit getSuit() {
        return suit;
    }

    /**
     * @return valor da carta
     */
    public Rank getRank() {
        return rank;
    }

    @Override
    public String getDisplayName() {
        return rank.getSymbol() + suit.getSymbol();
    }

    @Override
    protected Map<String, Object> buildAttributes() {
        Map<String, Object> attributes = super.buildAttributes();
        attributes.put("suit", suit.name());
        attributes.put("rank", rank.name());
        attributes.put("value", rank.getDefaultValue());
        return attributes;
    }
}
