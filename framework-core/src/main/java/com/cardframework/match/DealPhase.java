package com.cardframework.match;

import com.cardframework.event.GameEvent;
import com.cardframework.event.GameEventType;
import java.util.Map;

/**
 * Fase padrao de distribuicao: delega a
 * {@link com.cardframework.rules.DealStrategy} configurada nas regras.
 *
 * <p>Repare que a fase nao sabe quantas cartas cada jogador recebe nem em que
 * ordem - essa decisao pertence a estrategia de distribuicao. A fase apenas
 * coordena e publica o evento correspondente.</p>
 */
public class DealPhase implements GamePhase {

    @Override
    public String getName() {
        return "distribuicao";
    }

    @Override
    public GamePhase execute(MatchContext context) {
        context.getRules().getDealStrategy().deal(context.getDeck(), context.getPlayers());
        context.publish(GameEvent.of(GameEventType.CARDS_DEALT,
                "Cartas distribuidas aos jogadores.",
                Map.of("remainingInDeck", context.getDeck().size())));
        context.setCurrentPlayer(context.getRules().getTurnPolicy().first(context.getPlayers()));
        return new TurnPhase();
    }
}
