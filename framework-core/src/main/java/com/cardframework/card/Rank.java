package com.cardframework.card;

/**
 * Valores (ranks) do baralho frances de 52 cartas.
 *
 * <p>O campo {@code defaultValue} e apenas uma sugestao de peso, usada por
 * comparadores genericos. Cada jogo pode reinterpretar o valor: no Blackjack o
 * As vale 1 ou 11, no Truco a ordem e completamente diferente. Essa
 * reinterpretacao pertence as regras do jogo, nao a carta.</p>
 */
public enum Rank {

    /** Dois. */
    TWO("2", 2),
    /** Tres. */
    THREE("3", 3),
    /** Quatro. */
    FOUR("4", 4),
    /** Cinco. */
    FIVE("5", 5),
    /** Seis. */
    SIX("6", 6),
    /** Sete. */
    SEVEN("7", 7),
    /** Oito. */
    EIGHT("8", 8),
    /** Nove. */
    NINE("9", 9),
    /** Dez. */
    TEN("10", 10),
    /** Valete. */
    JACK("J", 11),
    /** Dama. */
    QUEEN("Q", 12),
    /** Rei. */
    KING("K", 13),
    /** As. */
    ACE("A", 14);

    private final String symbol;
    private final int defaultValue;

    Rank(String symbol, int defaultValue) {
        this.symbol = symbol;
        this.defaultValue = defaultValue;
    }

    /**
     * @return simbolo curto da carta
     */
    public String getSymbol() {
        return symbol;
    }

    /**
     * @return peso sugerido, do 2 (menor) ao As (maior)
     */
    public int getDefaultValue() {
        return defaultValue;
    }
}
