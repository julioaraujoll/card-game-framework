package com.blackjack.rules;

import com.cardframework.event.GameEvent;
import com.cardframework.event.GameEventType;
import com.cardframework.match.GamePhase;
import com.cardframework.match.MatchContext;
import java.util.Map;

/**
 * Fase de distribuicao: delega a {@link BlackjackDealStrategy} configurada
 * nas regras, exatamente como a fase padrao do framework faz para qualquer
 * outro jogo.
 */
public class BlackjackDealPhase implements GamePhase {

    @Override
    public String getName() {
        return "distribuicao";
    }

    @Override
    public GamePhase execute(MatchContext context) {
        context.getRules().getDealStrategy().deal(context.getDeck(), context.getPlayers());
        context.publish(GameEvent.of(GameEventType.CARDS_DEALT,
                "Cartas distribuidas.",
                Map.of("remainingInDeck", context.getDeck().size())));
        return new BlackjackCheckPhase();
    }
}
