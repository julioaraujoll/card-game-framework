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
 * Acao de dobrar a aposta e receber exatamente mais uma carta (DOUBLE DOWN).
 */
public class DoubleDownAction extends AbstractBlackjackAction {

    public DoubleDownAction(Player actor) {
        super("Dobrar (Double Down)", actor);
    }

    @Override
    public boolean isLegal(MatchContext context) {
        BlackjackHand hand = getBlackjackState(context).getCurrentHand();
        if (hand == null || hand.getStatus() != HandStatus.ACTIVE || hand.getCards().size() != 2) {
            return false;
        }
        return getBlackjackState(context).getBankroll(getActor().getId()) >= hand.getBet();
    }

    @Override
    protected void doExecute(MatchContext context) {
        BlackjackMatchState state = getBlackjackState(context);
        BlackjackHand currentHand = state.getCurrentHand();
        Player actor = getActor();

        int currentBet = currentHand.getBet();
        state.removeChips(actor.getId(), currentBet);
        currentHand.setBet(currentBet * 2);
        currentHand.setDoubled(true);

        Card card = context.getDeck().draw();
        if (card instanceof AbstractCard ac) {
            ac.reveal();
        }
        currentHand.addCard(card);
        currentHand.forceStand();

        context.publish(GameEvent.of(GameEventType.CUSTOM,
                actor.getName() + " dobrou e recebeu " + card + " (mao agora: " + currentHand + ").",
                Map.of("playerId", actor.getId(), "card", card.getId())));
    }
}
