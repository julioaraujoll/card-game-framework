package com.blackjack.action;

import com.blackjack.model.BlackjackHand;
import com.blackjack.model.BlackjackMatchState;
import com.blackjack.model.HandStatus;
import com.cardframework.card.AbstractCard;
import com.cardframework.card.Card;
import com.cardframework.event.GameEvent;
import com.cardframework.event.GameEventType;
import com.cardframework.match.MatchContext;
import com.cardframework.player.Player;
import java.util.Map;

/**
 * Acao de pedir mais uma carta (HIT).
 */
public class HitAction extends AbstractBlackjackAction {

    public HitAction(Player actor) {
        super("Pedir Carta (Hit)", actor);
    }

    @Override
    public boolean isLegal(MatchContext context) {
        BlackjackHand hand = getBlackjackState(context).getCurrentHand();
        return hand != null && hand.getStatus() == HandStatus.ACTIVE;
    }

    @Override
    protected void doExecute(MatchContext context) {
        BlackjackMatchState state = getBlackjackState(context);
        BlackjackHand currentHand = state.getCurrentHand();

        Card card = context.getDeck().draw();
        if (card instanceof AbstractCard ac) {
            ac.reveal();
        }
        currentHand.addCard(card);
        context.publish(GameEvent.of(GameEventType.CARD_DRAWN,
                getActor().getName() + " pediu carta: " + card + " (mao agora: " + currentHand + ").",
                Map.of("playerId", getActor().getId(), "card", card.getId())));
    }
}
