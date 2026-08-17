package com.cardframework.rules;

import com.cardframework.match.MatchContext;
import com.cardframework.match.MatchResult;
import java.util.Optional;

/**
 * STRATEGY - criterio de encerramento e de vitoria da partida.
 *
 * <p><b>PONTO DE EXTENSAO 11 - forma de vencer.</b> Ganhar pode significar
 * ficar sem cartas (Uno), somar 21 sem estourar (Blackjack), ter a maior mao
 * (Poker) ou atingir doze pontos (Truco). A condicao e consultada ao fim de
 * cada turno pelo motor da partida.</p>
 *
 * <p>Devolver {@link Optional#empty()} significa "a partida continua".</p>
 */
@FunctionalInterface
public interface WinCondition {

    /**
     * Avalia se a partida deve terminar.
     *
     * @param context estado corrente da partida
     * @return o resultado, se a partida terminou; caso contrario,
     *         {@link Optional#empty()}
     */
    Optional<MatchResult> evaluate(MatchContext context);
}
