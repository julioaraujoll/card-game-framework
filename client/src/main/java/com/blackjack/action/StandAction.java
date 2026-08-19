package com.blackjack.action;

import com.blackjack.model.BlackjackHand;
import com.blackjack.model.BlackjackMatchState;
import com.blackjack.model.HandStatus;
import com.cardframework.event.GameEvent;
import com.cardframework.event.GameEventType;
import com.cardframework.match.MatchContext;
import com.cardframework.player.Player;
import java.util.Map;

/**
 * Acao de parar de pedir cartas (STAND).
 */
public class StandAction extends AbstractBlackjackAction {

    public StandAction(Player actor) {
        super("Parar (Stand)", actor);
    }

    @Override
    public boolean isLegal(MatchContext context) {
        BlackjackHand hand = getBlackjackState(context).getCurrentHand();
        return hand != null && hand.getStatus() == HandStatus.ACTIVE;
    }

    @Override
    protected void doExecute(MatchContext context) {
        BlackjackHand currentHand = getBlackjackState(context).getCurrentHand();
        currentHand.setStatus(HandStatus.STOOD);
        context.publish(GameEvent.of(GameEventType.CUSTOM,
                getActor().getName() + " parou com " + currentHand.getScore() + ".",
                Map.of("playerId", getActor().getId())));
    }
}
