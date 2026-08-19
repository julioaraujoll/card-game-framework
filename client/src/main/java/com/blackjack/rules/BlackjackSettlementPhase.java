package com.blackjack.rules;

import com.cardframework.match.EndPhase;
import com.cardframework.match.GamePhase;
import com.cardframework.match.MatchContext;
import com.cardframework.match.MatchResult;

/**
 * Liquidacao da rodada: delega a {@link BlackjackWinCondition} configurada
 * nas regras (comparacao das maos, calculo dos pagamentos e atualizacao dos
 * saldos) e entao devolve o controle a {@link EndPhase} padrao do framework,
 * que ja sabe publicar o encerramento a partir de um resultado definido.
 */
public class BlackjackSettlementPhase implements GamePhase {

    @Override
    public String getName() {
        return "liquidacao";
    }

    @Override
    public GamePhase execute(MatchContext context) {
        MatchResult result = context.getRules().getWinCondition().evaluate(context)
                .orElseThrow(() -> new IllegalStateException(
                        "A liquidacao do Blackjack deveria sempre produzir um resultado."));
        context.setResult(result);
        return new EndPhase();
    }
}
