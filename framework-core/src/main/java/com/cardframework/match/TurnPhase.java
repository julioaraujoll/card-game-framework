package com.cardframework.match;

import com.cardframework.action.GameAction;
import com.cardframework.event.GameEvent;
import com.cardframework.event.GameEventType;
import com.cardframework.exception.RuleConfigurationException;
import com.cardframework.player.Player;
import com.cardframework.rules.GameRules;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Fase padrao de turnos: executa um turno por chamada e permanece nela mesma
 * ate que a condicao de vitoria seja satisfeita.
 *
 * <p>Concentra o "laco principal" de qualquer jogo de cartas por turnos:</p>
 * <ol>
 *   <li>avisa as regras que o turno comecou;</li>
 *   <li>pergunta as regras quais acoes sao legais;</li>
 *   <li>pede ao jogador que escolha uma (delegando a sua estrategia);</li>
 *   <li>executa a acao escolhida;</li>
 *   <li>avisa as regras que o turno terminou;</li>
 *   <li>consulta a condicao de vitoria;</li>
 *   <li>passa a vez conforme a politica de turnos.</li>
 * </ol>
 *
 * <p>Nenhum desses passos conhece um jogo especifico: toda variacao entra pelas
 * interfaces de regras, estrategias e acoes.</p>
 */
public class TurnPhase implements GamePhase {

    @Override
    public String getName() {
        return "turno";
    }

    @Override
    public GamePhase execute(MatchContext context) {
        GameRules rules = context.getRules();
        Player current = context.getCurrentPlayer();
        if (current == null) {
            current = rules.getTurnPolicy().first(context.getPlayers());
            context.setCurrentPlayer(current);
        }

        context.advanceTurn();
        context.publish(GameEvent.of(GameEventType.TURN_STARTED,
                "Turno " + context.getTurnNumber() + ": vez de " + current.getName() + ".",
                Map.of("playerId", current.getId(), "turn", context.getTurnNumber())));
        rules.onTurnStart(context, current);

        List<GameAction> legalActions = rules.getLegalActions(context, current);
        if (legalActions == null || legalActions.isEmpty()) {
            throw new RuleConfigurationException("As regras de " + rules.getGameName()
                    + " nao ofereceram nenhuma acao legal para " + current.getName()
                    + ". Inclua ao menos uma acao (por exemplo PassAction).");
        }

        GameAction chosen = current.chooseAction(context, legalActions);
        chosen.execute(context);

        rules.onTurnEnd(context, current);
        context.publish(GameEvent.of(GameEventType.TURN_ENDED,
                "Fim do turno de " + current.getName() + ".",
                Map.of("playerId", current.getId(), "action", chosen.getName())));

        Optional<MatchResult> result = rules.getWinCondition().evaluate(context);
        if (result.isPresent()) {
            context.setResult(result.get());
            return new EndPhase();
        }

        context.setCurrentPlayer(rules.getTurnPolicy().next(context));
        return this;
    }
}
