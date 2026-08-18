package com.blackjack.action;

import com.blackjack.model.BlackjackHand;
import com.blackjack.model.BlackjackMatchState;
import com.blackjack.model.HandStatus;
import com.cardframework.match.MatchContext;
import com.cardframework.player.Player;

/**
 * Acao de parar de pedir cartas (STAND).
 */
public class StandAction extends AbstractBlackjackAction {

    public StandAction(Player actor) {
        super("Parar (Stand)", actor);
    }

    @Override
    protected void doExecute(MatchContext context) {
        BlackjackMatchState state = getBlackjackState(context);
        BlackjackHand currentHand = state.getCurrentHand();
        currentHand.setStatus(HandStatus.STOOD);
    }
}
