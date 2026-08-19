package com.blackjack.rules;

import com.blackjack.model.BlackjackHand;
import com.blackjack.model.BlackjackMatchState;
import com.blackjack.model.HandStatus;
import com.cardframework.action.GameAction;
import com.cardframework.match.GamePhase;
import com.cardframework.match.MatchContext;
import com.cardframework.player.Player;
import com.cardframework.rules.GameRules;
import java.util.List;

/**
 * Fase de turnos dos jogadores.
 *
 * <p>Substitui a {@code TurnPhase} generica do framework porque, no
 * Blackjack, um jogador executa varias acoes seguidas (HIT, HIT, STAND, ...)
 * e pode chegar a jogar mais de uma mao apos um SPLIT, antes de passar a vez
 * - a fase padrao executa exatamente uma acao por jogador e ja troca de
 * jogador em seguida, o que nao serve aqui. Este e o ponto de extensao
 * "estados/fluxo do jogo" descrito na arquitetura do framework.</p>
 *
 * <p>Cada decisao continua passando por {@link Player#chooseAction} e por
 * {@link GameRules#getLegalActions}, entao o framework continua no controle
 * de validar e restringir toda jogada - so a orquestracao de "quem decide
 * agora" e propria do jogo.</p>
 */
public class BlackjackPlayerTurnPhase implements GamePhase {

    @Override
    public String getName() {
        return "turnos-jogadores";
    }

    @Override
    public GamePhase execute(MatchContext context) {
        GameRules rules = context.getRules();
        BlackjackMatchState state = BlackjackBettingPhase.requireState(context);

        for (Player player : context.getPlayers()) {
            if (!state.hasHands(player.getId())) {
                continue; // jogador de fora da rodada (sem aposta ou dealer com Blackjack ja resolvido)
            }

            context.setCurrentPlayer(player);
            rules.onTurnStart(context, player);

            int index = 0;
            while (index < state.getHands(player.getId()).size()) {
                playHand(context, rules, state, player, index);
                index++;
            }

            rules.onTurnEnd(context, player);
        }

        state.setCurrentHand(null);
        return new BlackjackDealerPhase();
    }

    /**
     * Joga a mao na posicao {@code index} ate ela atingir um estado terminal.
     * Reconsulta a lista de maos do jogador a cada acao: se a acao escolhida
     * foi um SPLIT, a mao original foi substituida por duas novas maos na
     * mesma posicao, e a proxima leitura ja enxerga a primeira delas.
     */
    private void playHand(MatchContext context, GameRules rules, BlackjackMatchState state, Player player, int index) {
        while (true) {
            List<BlackjackHand> hands = state.getHands(player.getId());
            BlackjackHand hand = hands.get(index);
            if (hand.getStatus() != HandStatus.ACTIVE) {
                return;
            }
            state.setCurrentHand(hand);

            List<GameAction> legalActions = rules.getLegalActions(context, player);
            GameAction chosen = player.chooseAction(context, legalActions);
            chosen.execute(context);
        }
    }
}
