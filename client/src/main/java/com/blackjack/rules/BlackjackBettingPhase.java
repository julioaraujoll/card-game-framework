package com.blackjack.rules;

import com.blackjack.config.BlackjackConfig;
import com.blackjack.model.BlackjackMatchState;
import com.cardframework.action.GameAction;
import com.cardframework.exception.RuleConfigurationException;
import com.cardframework.match.EndPhase;
import com.cardframework.match.GamePhase;
import com.cardframework.match.MatchContext;
import com.cardframework.match.MatchResult;
import com.cardframework.player.Player;
import java.util.ArrayList;
import java.util.List;

/**
 * Fase inicial: cada jogador com saldo suficiente escolhe uma aposta atraves
 * do mesmo mecanismo de {@code GameAction}/{@code DecisionStrategy} usado
 * para as jogadas da mao (Hit, Stand, ...), o que mantem a aposta como uma
 * jogada de primeira classe do framework em vez de um passo especial.
 *
 * <p>Jogadores sem saldo para a aposta minima ficam de fora da rodada.
 * Se ninguem puder apostar, a partida encerra sem resultado positivo.</p>
 */
public class BlackjackBettingPhase implements GamePhase {

    @Override
    public String getName() {
        return "apostas";
    }

    @Override
    public GamePhase execute(MatchContext context) {
        BlackjackMatchState state = requireState(context);
        BlackjackConfig config = requireConfig(context);

        state.startNewRound();

        List<Player> eligible = new ArrayList<>();
        for (Player player : context.getPlayers()) {
            if (state.isEligible(player.getId(), config.minBet())) {
                eligible.add(player);
            }
        }

        if (eligible.isEmpty()) {
            context.setResult(MatchResult.of(List.of(), "Nenhum jogador possui saldo para apostar.", context.getPlayers()));
            return new EndPhase();
        }

        state.setAwaitingBet(true);
        for (Player player : eligible) {
            context.setCurrentPlayer(player);
            List<GameAction> options = context.getRules().getLegalActions(context, player);
            GameAction chosen = player.chooseAction(context, options);
            chosen.execute(context);
        }
        state.setAwaitingBet(false);

        return new BlackjackDealPhase();
    }

    static BlackjackMatchState requireState(MatchContext context) {
        return context.getState("blackjack_state", BlackjackMatchState.class)
                .orElseThrow(() -> new RuleConfigurationException("Estado do Blackjack ausente no contexto."));
    }

    static BlackjackConfig requireConfig(MatchContext context) {
        return context.getState("blackjack_config", BlackjackConfig.class)
                .orElseThrow(() -> new RuleConfigurationException("Configuracao do Blackjack ausente no contexto."));
    }
}
