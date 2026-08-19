package com.blackjack.config;

/**
 * Configuracoes de regras para uma partida de Blackjack.
 * Segue o principio de configuracao sobre modificacao.
 */
public record BlackjackConfig(
    int deckCount,
    double blackjackPayout,
    boolean dealerHitsSoft17,
    boolean allowSplit,
    boolean allowDoubleDown,
    boolean allowDoubleAfterSplit,
    boolean allowHitSplitAces,
    int minBet,
    int initialChips
) {
    /**
     * @return Configuracao padrao de Blackjack, conforme docs/BLACKJACK-RULES.md:
     *         um baralho, Blackjack 3:2, dealer para em qualquer 17 (inclusive
     *         soft 17), um split por mao sem resplit, sem hit apos split de Ases
     *         e sem double apos split.
     */
    public static BlackjackConfig defaultRules() {
        return new BlackjackConfig(
            1,      // deckCount
            1.5,    // blackjackPayout (3:2)
            false,  // dealerHitsSoft17 (para em qualquer 17)
            true,   // allowSplit (uma unica vez por mao; nunca ha resplit)
            true,   // allowDoubleDown
            false,  // allowDoubleAfterSplit
            false,  // allowHitSplitAces
            10,     // minBet
            1000    // initialChips
        );
    }
}
