package com.cardframework.card;

/**
 * Naipes do baralho frances de 52 cartas.
 *
 * <p>Componente reutilizavel: serve a Poker, Blackjack, Truco e qualquer jogo
 * que use o baralho tradicional. Jogos com outra estrutura de cartas
 * simplesmente nao usam este enum.</p>
 */
public enum Suit {

    /** Copas. */
    HEARTS("Copas", "H"),
    /** Ouros. */
    DIAMONDS("Ouros", "D"),
    /** Paus. */
    CLUBS("Paus", "C"),
    /** Espadas. */
    SPADES("Espadas", "S");

    private final String label;
    private final String symbol;

    Suit(String label, String symbol) {
        this.label = label;
        this.symbol = symbol;
    }

    /**
     * @return nome do naipe em portugues
     */
    public String getLabel() {
        return label;
    }

    /**
     * @return simbolo curto usado em console e na API
     */
    public String getSymbol() {
        return symbol;
    }
}
