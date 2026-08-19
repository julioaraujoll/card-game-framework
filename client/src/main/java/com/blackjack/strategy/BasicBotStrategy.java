package com.blackjack.strategy;

import com.blackjack.action.BetAction;
import com.blackjack.action.HitAction;
import com.blackjack.action.StandAction;
import com.blackjack.model.BlackjackHand;
import com.blackjack.model.BlackjackMatchState;
import com.cardframework.action.GameAction;
import com.cardframework.match.MatchContext;
import com.cardframework.player.DecisionStrategy;
import com.cardframework.player.Player;
import java.util.List;

/**
 * Bot simples: sempre aposta o minimo disponivel e joga suas maos com a
 * mesma regra fixa do dealer (pede carta abaixo de 17, para a partir de 17).
 *
 * <p>Demonstra o ponto de extensao "inteligencia do jogador" do framework -
 * um bot mais sofisticado (por exemplo, contagem de cartas) seria apenas
 * outra {@link DecisionStrategy}, sem mudar nada mais na partida.</p>
 */
public class BasicBotStrategy implements DecisionStrategy {

    @Override
    public GameAction decide(MatchContext context, Player player, List<GameAction> legalActions) {
        for (GameAction action : legalActions) {
            if (action instanceof BetAction) {
                return legalActions.get(0); // menor aposta disponivel
            }
        }

        int score = currentHandScore(context);
        if (score < 17) {
            for (GameAction action : legalActions) {
                if (action instanceof HitAction) {
                    return action;
                }
            }
        }
        for (GameAction action : legalActions) {
            if (action instanceof StandAction) {
                return action;
            }
        }
        return legalActions.get(0);
    }

    private int currentHandScore(MatchContext context) {
        return context.getState("blackjack_state", BlackjackMatchState.class)
                .map(BlackjackMatchState::getCurrentHand)
                .map(BlackjackHand::getScore)
                .orElse(21);
    }

    @Override
    public String getName() {
        return "bot-basico";
    }
}
