package com.blackjack.action;

import com.blackjack.model.BlackjackMatchState;
import com.cardframework.action.AbstractGameAction;
import com.cardframework.match.MatchContext;
import com.cardframework.player.Player;

/**
 * Base para todas as acoes do Blackjack.
 */
public abstract class AbstractBlackjackAction extends AbstractGameAction {

    protected AbstractBlackjackAction(String name, Player actor) {
        super(name, actor);
    }

    protected BlackjackMatchState getBlackjackState(MatchContext context) {
        return context.getState("blackjack_state", BlackjackMatchState.class)
                .orElseThrow(() -> new IllegalStateException("Estado do Blackjack nao encontrado no contexto."));
    }
}
