package com.cardframework.player;

import com.cardframework.action.GameAction;
import com.cardframework.match.MatchContext;
import java.util.List;

/**
 * Estrategia deterministica: escolhe sempre a primeira acao legal.
 *
 * <p>Como as regras controlam a ordem da lista de acoes, esta estrategia
 * equivale a "seguir a recomendacao do jogo". E tambem a estrategia ideal para
 * testes automatizados, por eliminar aleatoriedade.</p>
 */
public class FirstLegalDecisionStrategy implements DecisionStrategy {

    @Override
    public GameAction decide(MatchContext context, Player player, List<GameAction> legalActions) {
        return legalActions.get(0);
    }

    @Override
    public String getName() {
        return "primeira-legal";
    }
}
