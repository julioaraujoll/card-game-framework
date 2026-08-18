package com.blackjack.config;

/**
 * Configuracoes de regras para uma partida de Blackjack.
 * Segue o principio de configuracao sobre modificacao.
 */
public record BlackjackConfig(
    int deckCount,
    double blackjackPayout,
    boolean dealerHitsSoft17,
    int maxSplits,
    boolean allowDoubleDown,
    boolean allowDoubleAfterSplit,
    boolean allowResplitAces,
    boolean allowHitSplitAces,
    boolean splitByValue,
    int initialChips
) {
    /**
     * @return Configuracao padrao de Blackjack (Las Vegas Strip style aproximado).
     */
    public static BlackjackConfig defaultRules() {
        return new BlackjackConfig(
            1,      // deckCount
            1.5,    // blackjackPayout (3:2)
            false,  // dealerHitsSoft17 (Stands on all 17)
            3,      // maxSplits
            true,   // allowDoubleDown
            false,  // allowDoubleAfterSplit
            false,  // allowResplitAces
            false,  // allowHitSplitAces
            true,   // splitByValue (J and K can split)
            1000    // initialChips
        );
    }
}
